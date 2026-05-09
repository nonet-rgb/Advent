package com.ivin.advent.ui.theme.screens.DutyRota

import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.CalendarContract
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ivin.advent.R
import com.ivin.advent.ui.theme.AdventTheme
import java.util.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

data class RotaItem(
    val id: String,
    val role: String,
    val date: Calendar,
    val location: String = "Main Sanctuary"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DutyRotaScreen(onBackClick: () -> Unit) {
    val context = LocalContext.current
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        // Handle permission result if needed
    }
    val db = FirebaseFirestore.getInstance()
    val auth = FirebaseAuth.getInstance()


    // State to hold duties from Firebase
    var myDuties by remember { mutableStateOf(listOf<RotaItem>()) }
    var isLoading by remember { mutableStateOf(true) }

    // Fetch data from Firebase Firestore
    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
        }
        val userEmail = auth.currentUser?.email
        if (userEmail != null) {
            db.collection("duties")
                .whereEqualTo("userEmail", userEmail) // Matches the email you type in Firebase
                .addSnapshotListener { snapshot, error ->
                    if (snapshot != null) {
                        val fetchedDuties = snapshot.documents.mapNotNull { doc ->
                            val cal = Calendar.getInstance().apply {
                                timeInMillis = doc.getLong("timestamp") ?: 0L
                            }
                            RotaItem(
                                id = doc.id,
                                role = doc.getString("role") ?: "No Role",
                                date = cal,
                                location = doc.getString("location") ?: "Main Sanctuary"
                            )
                        }.sortedBy { it.date.timeInMillis } // Sort by upcoming date

                        myDuties = fetchedDuties
                        isLoading = false
                    }
                }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("DUTY ROTA", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold, letterSpacing = 2.sp)) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Box(modifier = Modifier
            .fillMaxSize()
            .padding(padding)) {
            // Background Watermark
            Image(
                painter = painterResource(id = R.drawable.sda),
                contentDescription = null,
                modifier = Modifier
                    .fillMaxSize()
                    .alpha(0.05f),
                contentScale = ContentScale.Fit
            )

            Column(modifier = Modifier.padding(16.dp)) {
                // Info Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.NotificationsActive, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            "Sync your duties to your Google Calendar to receive reminders.",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                if (isLoading) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                } else if (myDuties.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("No duties assigned yet.", color = Color.Gray)
                    }
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        items(myDuties) { duty ->
                            RotaCard(duty = duty) {
                                addDutyToCalendar(context, duty)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RotaCard(duty: RotaItem, onAddToCalendar: () -> Unit) {
    val dateString = "${duty.date.get(Calendar.DAY_OF_MONTH)}/${duty.date.get(Calendar.MONTH) + 1}/${duty.date.get(Calendar.YEAR)}"

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(duty.role, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(dateString, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
                Text(duty.location, style = MaterialTheme.typography.bodySmall, color = Color.Gray)
            }

            Button(
                onClick = onAddToCalendar,
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 12.dp)
            ) {
                Icon(Icons.Default.CalendarMonth, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Sync", fontSize = 12.sp)
            }
        }
    }
}

// Logic to open Google Calendar Intent
fun addDutyToCalendar(context: Context, duty: RotaItem) {
    val intent = Intent(Intent.ACTION_INSERT)
        .setData(CalendarContract.Events.CONTENT_URI)
        .putExtra(CalendarContract.Events.TITLE, "Church Duty: ${duty.role}")
        .putExtra(CalendarContract.Events.EVENT_LOCATION, duty.location)
        .putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, duty.date.timeInMillis)
        .putExtra(CalendarContract.EXTRA_EVENT_END_TIME, duty.date.timeInMillis + (60 * 60 * 1000)) // 1 hour duration
        .putExtra(CalendarContract.Events.DESCRIPTION, "Reminder for your service at church.")
        .putExtra(CalendarContract.Events.AVAILABILITY, CalendarContract.Events.AVAILABILITY_BUSY)

    context.startActivity(intent)
}

@Preview(showBackground = true)
@Composable
fun RotaPreview() {
    AdventTheme {
        DutyRotaScreen {}
    }
}
