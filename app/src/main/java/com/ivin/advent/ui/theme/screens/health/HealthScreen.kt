package com.ivin.advent.ui.theme.screens.health

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.DirectionsRun
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.ivin.advent.models.HealthViewModel
import com.ivin.advent.ui.theme.AdventTheme

data class HealthLaw(
    val title: String,
    val description: String,
    val icon: ImageVector,
    val color: Color,
    val mohLink: String
)

val HealthLaws = listOf(
    HealthLaw("Pure Air", "Breath of life for the body.", Icons.Default.Air, Color(0xFF4FC3F7), "https://egwwritings.org/book/b135?m=1&pagenumber=271"),
    HealthLaw("Sunlight", "Nature's own tonic.", Icons.Default.WbSunny, Color(0xFFFFB74D), "https://egwwritings.org/book/b135?m=1&pagenumber=275"),
    HealthLaw("Abstemiousness", "Temperance in all things.", Icons.Default.Block, Color(0xFF81C784), "https://egwwritings.org/book/b135?m=1&pagenumber=280"),
    HealthLaw("Rest", "Restore your energy.", Icons.Default.Bedtime, Color(0xFF9575CD), "https://egwwritings.org/book/b135?m=1&pagenumber=237"),
    HealthLaw("Exercise", "Vitality through movement.", Icons.AutoMirrored.Filled.DirectionsRun, Color(0xFFFF8A65), "https://egwwritings.org/book/b135?m=1&pagenumber=237"),
    HealthLaw("Proper Diet", "Fuel your temple.", Icons.Default.Restaurant, Color(0xFFAED581), "https://egwwritings.org/book/b135?m=1&pagenumber=295"),
    HealthLaw("Water", "The universal solvent.", Icons.Default.WaterDrop, Color(0xFF64B5F6), "https://egwwritings.org/book/b135?m=1&pagenumber=237"),
    HealthLaw("Trust in God", "The source of all healing.", Icons.Default.Favorite, Color(0xFFE57373), "https://egwwritings.org/book/b135?m=1&pagenumber=451")
)

@Composable
fun HealthScreen(
    navController: NavHostController,
    healthViewModel: HealthViewModel = viewModel()
) {
    val progressStates by healthViewModel.progressStates
    val completedCount = healthViewModel.completedCount
    val progressPercent = healthViewModel.progressPercent

    HealthScreenContent(
        progressStates = progressStates,
        completedCount = completedCount,
        progressPercent = progressPercent,
        onBackClick = { navController.popBackStack() },
        onToggleLaw = { index, checked ->
            healthViewModel.updateProgress(index, checked)
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HealthScreenContent(
    progressStates: List<Boolean>,
    completedCount: Int,
    progressPercent: Float,
    onBackClick: () -> Unit,
    onToggleLaw: (Int, Boolean) -> Unit
) {
    val animatedProgress by animateFloatAsState(targetValue = progressPercent, label = "progress")

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Advent Health", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
        ) {
            ProgressHeader(animatedProgress, completedCount, HealthLaws.size)
            
            Spacer(modifier = Modifier.height(16.dp))
            
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                itemsIndexed(HealthLaws) { index, law ->
                    HealthLawCard(
                        law = law,
                        isChecked = progressStates.getOrElse(index) { false },
                        onCheckedChange = { checked ->
                            onToggleLaw(index, checked)
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun ProgressHeader(progress: Float, completed: Int, total: Int) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f))
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Daily Goals",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "$completed of $total laws followed today",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                Text(
                    text = "${(progress * 100).toInt()}%",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(CircleShape),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
            )
        }
    }
}

@Composable
fun HealthLawCard(
    law: HealthLaw,
    isChecked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val context = LocalContext.current
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isChecked) law.color.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
        )
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(law.color.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = law.icon,
                    contentDescription = null,
                    tint = law.color,
                    modifier = Modifier.size(24.dp)
                )
            }
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = law.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = law.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                TextButton(
                    onClick = {
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(law.mohLink))
                        context.startActivity(intent)
                    },
                    contentPadding = PaddingValues(0.dp),
                    modifier = Modifier.height(32.dp)
                ) {
                    Text(
                        "Dive Deeper →",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = law.color
                    )
                }
            }
            
            Checkbox(
                checked = isChecked,
                onCheckedChange = onCheckedChange,
                colors = CheckboxDefaults.colors(checkedColor = law.color)
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun HealthScreenPreview() {
    AdventTheme {
        HealthScreenContent(
            progressStates = listOf(true, true, false, false, false, false, false, false),
            completedCount = 2,
            progressPercent = 0.25f,
            onBackClick = {},
            onToggleLaw = { _, _ -> }
        )
    }
}
