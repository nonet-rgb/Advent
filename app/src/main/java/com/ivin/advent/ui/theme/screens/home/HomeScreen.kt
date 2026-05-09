package com.ivin.advent.ui.theme.screens.home

import android.icu.util.Calendar
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.ivin.advent.R
import com.ivin.advent.models.AuthViewModel
import com.ivin.advent.models.HealthViewModel
import com.ivin.advent.models.ChurchNewsViewModel
import com.ivin.advent.navigation.*
import com.ivin.advent.ui.theme.AdventTheme

@Composable
fun HomeScreen(
    navController: NavHostController,
    newsViewModel: ChurchNewsViewModel = viewModel(),
    healthViewModel: HealthViewModel = viewModel()
) {
    val unreadCount by newsViewModel.unreadCount.collectAsState()
    val healthProgress = healthViewModel.progressPercent
    val context = LocalContext.current
    val authViewModel = remember { AuthViewModel(navController, context) }

    HomeScreenContent(
        unreadCount = unreadCount,
        healthProgress = healthProgress,
        userName = authViewModel.userName.value,
        onLogout = { authViewModel.logout() },
        onFetchUserName = { authViewModel.fetchUserName() },
        onNavigateToNews = { navController.navigate(ROUTE_NEWS) },
        onNavigateToHealth = { navController.navigate(ROUTE_HEALTH) },
        onNavigateToPledge = { navController.navigate(ROUTE_PLEDGE) },
        onNavigateToSabbathSchool = { navController.navigate(ROUTE_SABBATH_SCHOOL) },
        onNavigateToRoster = { navController.navigate(ROUTE_ROSTER) },
        onNavigateToLostFound = { navController.navigate(ROUTE_LOST_FOUND) }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreenContent(
    unreadCount: Int,
    healthProgress: Float,
    userName: String,
    onLogout: () -> Unit,
    onFetchUserName: () -> Unit,
    onNavigateToNews: () -> Unit,
    onNavigateToHealth: () -> Unit,
    onNavigateToPledge: () -> Unit,
    onNavigateToSabbathSchool: () -> Unit,
    onNavigateToRoster: () -> Unit,
    onNavigateToLostFound: () -> Unit
) {
    val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    val greeting = when (hour) {
        in 0..11 -> "Good Morning"
        in 12..16 -> "Good Afternoon"
        else -> "Good Evening"
    }

    LaunchedEffect(Unit) {
        onFetchUserName()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "ADVENT",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 4.sp
                        )
                    )
                },
                actions = {
                    IconButton(onClick = onNavigateToNews) {
                        BadgedBox(
                            badge = {
                                if (unreadCount > 0) {
                                    Badge(containerColor = Color.Red) {
                                        Text(unreadCount.toString(), color = Color.White)
                                    }
                                }
                            }
                        ) {
                            Icon(Icons.Default.Notifications, contentDescription = "News")
                        }
                    }
                    IconButton(onClick = onLogout) {
                        Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = "Logout")
                    }
                }
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            Image(
                painter = painterResource(id = R.drawable.sda),
                contentDescription = null,
                modifier = Modifier.fillMaxSize().alpha(0.04f),
                contentScale = ContentScale.Fit
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = "$greeting,", style = MaterialTheme.typography.bodyLarge.copy(color = Color.Gray))
                Text(
                    text = userName,
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold)
                )

                Spacer(modifier = Modifier.height(24.dp))

                SabbathCountdownCard(
                    currentTimeMillis = System.currentTimeMillis(),
                    sabbathTheme = "AMW Sabbath (Walking in Faith)"
                )

                Spacer(modifier = Modifier.height(32.dp))
                Text(text = "Your Progress", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                Spacer(modifier = Modifier.height(16.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Box(modifier = Modifier.weight(1f)) {
                        HealthBentoCard(progress = healthProgress) { onNavigateToHealth() }
                    }

                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        PledgeBentoCard { onNavigateToPledge() }
                        SmallActionCard("Sabbath School", Icons.Default.MenuBook, Color(0xFF2196F3)) {
                            onNavigateToSabbathSchool()
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    SmallActionCard("Duty Roster", Icons.Default.EventNote, Color(0xFF9C27B0), modifier = Modifier.weight(1f)) { onNavigateToRoster() }
                }

                Spacer(modifier = Modifier.height(16.dp))
                SmallActionCard("Lost & Found", Icons.Default.Search, Color(0xFF795548)) { onNavigateToLostFound() }
                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}

@Composable
fun HealthBentoCard(progress: Float, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().height(220.dp).clickable { onClick() },
        shape = RoundedCornerShape(24.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Image(
                painter = painterResource(id = R.drawable.fruits),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
            Surface(modifier = Modifier.fillMaxSize(), color = Color.White.copy(alpha = 0.7f)) {}
            Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("HEALTH", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = Color(0xFF00796B))
                Spacer(modifier = Modifier.height(12.dp))
                
                Box(contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(
                        progress = { progress }, 
                        modifier = Modifier.size(80.dp), 
                        color = Color(0xFF009688),
                        strokeWidth = 8.dp
                    )
                    Text(
                        text = "${(progress * 100).toInt()}%",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF004D40)
                    )
                }
                
                Spacer(modifier = Modifier.weight(1f))
                Text("8 Laws of Health", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun PledgeBentoCard(onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().height(104.dp).clickable { onClick() },
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF3E0))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("PLEDGES", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = Color(0xFFE65100))
            Text("Church Roof", fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
            LinearProgressIndicator(progress = { 0.6f }, modifier = Modifier.fillMaxWidth(), color = Color(0xFFFF9800))
        }
    }
}

@Composable
fun SmallActionCard(title: String, icon: ImageVector, color: Color, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Card(
        modifier = modifier.fillMaxWidth().height(100.dp).clickable { onClick() },
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.1f))
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(28.dp))
            Spacer(modifier = Modifier.height(4.dp))
            Text(title, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun SabbathCountdownCard(currentTimeMillis: Long, sabbathTheme: String) {
    var expanded by remember { mutableStateOf(false) }
    val servants = listOf("Elder" to "John Doe", "Preacher" to "Jane Smith", "Music" to "Advent Choir", "Deacon" to "Samuel Brown")

    val nextSabbath = Calendar.getInstance().apply {
        timeInMillis = currentTimeMillis
        set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0)
        if (get(Calendar.DAY_OF_WEEK) >= Calendar.SATURDAY) {
            add(Calendar.DAY_OF_YEAR, 7 - (get(Calendar.DAY_OF_WEEK) - Calendar.SATURDAY))
        } else {
            add(Calendar.DAY_OF_YEAR, Calendar.SATURDAY - get(Calendar.DAY_OF_WEEK))
        }
    }

    val diff = nextSabbath.timeInMillis - currentTimeMillis
    val countdownText = if (diff <= 0) "Happy Sabbath!" else {
        val days = diff / (24 * 60 * 60 * 1000)
        val hours = (diff % (24 * 60 * 60 * 1000)) / (60 * 60 * 1000)
        "${days}d ${hours}h to Sabbath"
    }

    Card(
        modifier = Modifier.fillMaxWidth().clickable { expanded = !expanded },
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Box(modifier = Modifier.fillMaxWidth().wrapContentHeight()) {
            Image(
                painter = painterResource(id = R.drawable.beautiful),
                contentDescription = null,
                modifier = Modifier.matchParentSize(),
                contentScale = ContentScale.Crop
            )
            Surface(modifier = Modifier.matchParentSize(), color = Color.Black.copy(alpha = 0.45f)) {}
            Column(modifier = Modifier.padding(20.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("NEXT SABBATH", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp), color = Color.White.copy(alpha = 0.8f))
                        Text(countdownText, style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold), color = Color.White)
                    }
                    Icon(imageVector = if (expanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown, contentDescription = null, tint = Color.White)
                }
                Spacer(modifier = Modifier.height(12.dp))
                Surface(color = Color.White.copy(alpha = 0.2f), shape = RoundedCornerShape(8.dp)) {
                    Text(text = "Theme: $sabbathTheme", modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp), style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold), color = Color.White)
                }
                if (expanded) {
                    HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp), thickness = 0.5.dp, color = Color.White.copy(alpha = 0.3f))
                    servants.forEach { (role, name) ->
                        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(text = role, color = Color.White.copy(alpha = 0.7f), style = MaterialTheme.typography.bodyMedium)
                            Text(text = name, color = Color.White, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    AdventTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            HomeScreenContent(
                unreadCount = 3,
                healthProgress = 0.4f,
                userName = "faithful steward",
                onLogout = {},
                onFetchUserName = {},
                onNavigateToNews = {},
                onNavigateToHealth = {},
                onNavigateToPledge = {},
                onNavigateToSabbathSchool = {},
                onNavigateToRoster = {}
            ) {}
        }
    }
}
