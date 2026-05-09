package com.ivin.advent.ui.theme.screens.pledge

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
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
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ivin.advent.R
import com.ivin.advent.data.Pledge
import com.ivin.advent.models.PledgeViewModel
import com.ivin.advent.ui.theme.AdventTheme

@Composable
fun PledgeScreen(
    onBackClick: () -> Unit,
    viewModel: PledgeViewModel = viewModel()
) {
    val pledges by viewModel.pledges.collectAsState()

    PledgeContent(
        pledges = pledges,
        onBackClick = onBackClick,
        onPledgeSubmit = { amt, purp -> viewModel.makePledge(amt, purp) }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PledgeContent(
    pledges: List<Pledge>,
    onBackClick: () -> Unit,
    onPledgeSubmit: (String, String) -> Unit
) {
    var amount by remember { mutableStateOf("") }
    var purpose by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("MY PLEDGES",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.sp
                        )
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            // --- Elegant Watermark ---
            Image(
                painter = painterResource(id = R.drawable.sda),
                contentDescription = null,
                modifier = Modifier.fillMaxSize().alpha(0.05f),
                contentScale = ContentScale.Fit
            )

            Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                // --- Input Card ---
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Make a New Pledge",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedTextField(
                            value = amount,
                            onValueChange = { amount = it },
                            label = { Text("Amount (KES)") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp) // Consistent with Login
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedTextField(
                            value = purpose,
                            onValueChange = { purpose = it },
                            label = { Text("Purpose") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        )

                        Button(
                            onClick = {
                                if (amount.isNotBlank() && purpose.isNotBlank()) {
                                    onPledgeSubmit(amount, purpose)
                                    amount = ""; purpose = ""
                                }
                            },
                            modifier = Modifier.fillMaxWidth().padding(top = 16.dp).height(50.dp),
                            shape = RoundedCornerShape(16.dp) // Consistent with Get Started
                        ) {
                            Text("Submit Pledge", fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
                Text("Pledge History",
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold)
                )

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(top = 8.dp)
                ) {
                    items(pledges) { pledge ->
                        PledgeItem(pledge)
                    }
                }
            }
        }
    }
}

@Composable
fun PledgeItem(pledge: Pledge) {
    val context = LocalContext.current
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(pledge.purpose, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyLarge)
                Text("KES ${pledge.amount}", color = MaterialTheme.colorScheme.secondary)

                Surface(
                    color = (if (pledge.isPaid) Color(0xFFE8F5E9) else Color(0xFFFFEBEE)),
                    shape = RoundedCornerShape(4.dp),
                    modifier = Modifier.padding(top = 4.dp)
                ) {
                    Text(
                        text = if (pledge.isPaid) "PAID" else "PENDING",
                        color = if (pledge.isPaid) Color(0xFF2E7D32) else Color.Red,
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            if (!pledge.isPaid) {
                Button(
                    onClick = {
                        try {
                            val intent = context.packageManager.getLaunchIntentForPackage("com.android.stk")
                            if (intent != null) {
                                context.startActivity(intent)
                            } else {
                            // Fallback: instructions for manual payment
                                Toast.makeText(context, "Please open your SIM Toolkit to complete payment", Toast.LENGTH_LONG).show()
                            }
                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp)
                ) {
                    Text("Pay Now", fontSize = 12.sp)
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PledgePreview() {
    AdventTheme { // Use your project theme
        PledgeContent(
            pledges = listOf(
                Pledge(amount = "1000", purpose = "Benches", isPaid = false),
                Pledge(amount = "5000", purpose = "Church Roof", isPaid = true)
            ),
            onBackClick = {},
            onPledgeSubmit = { _, _ -> }
        )
    }
}