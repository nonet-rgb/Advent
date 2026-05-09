package com.ivin.advent.ui.theme.screens.sabbathschool

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.ChildCare
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import coil.compose.SubcomposeAsyncImage
import com.ivin.advent.ui.theme.AdventTheme
import kotlin.math.absoluteValue

data class LessonCategory(
    val title: String,
    val description: String,
    val icon: ImageVector,
    val color: Color,
    val url: String,
    val imageUrl: String
)

val LessonCategories = listOf(
    LessonCategory(
        "Kindergarten", "Ages 0-5", Icons.Default.ChildCare, Color(0xFFF48FB1),
        "https://www.gracelink.net/kindergarten",
        "https://sabbath-school.adventech.io/api/v1/en/quarterlies/2025-01-kd/cover.png"
    ),
    LessonCategory(
        "Primary", "Ages 6-9", Icons.Default.School, Color(0xFF90CAF9),
        "https://www.gracelink.net/primary",
        "https://sabbath-school.adventech.io/api/v1/en/quarterlies/2025-01-pr/cover.png"
    ),
    LessonCategory(
        "Power Point", "Ages 10-12", Icons.AutoMirrored.Filled.MenuBook, Color(0xFFA5D6A7),
        "https://www.juniorpowerpoints.org/",
        "https://sabbath-school.adventech.io/api/v1/en/quarterlies/2025-01-pp/cover.png"
    ),
    LessonCategory(
        "Real-Time Faith", "Ages 13-14", Icons.Default.Book, Color(0xFFFFF59D),
        "https://www.realtimefaith.net/",
        "https://sabbath-school.adventech.io/api/v1/en/quarterlies/2025-01-rt/cover.png"
    ),
    LessonCategory(
        "Cornerstone", "Ages 15-18", Icons.AutoMirrored.Filled.MenuBook, Color(0xFFFFCC80),
        "https://www.cornerstoneconnections.net/",
        "https://sabbath-school.adventech.io/api/v1/en/quarterlies/2025-01-cq/cover.png"
    ),
    LessonCategory(
        "Adult Lesson", "Adults", Icons.Default.School, Color(0xFFB0BEC5),
        "https://ssnet.org/lessons/current.html",
        "https://sabbath-school.adventech.io/api/v1/en/quarterlies/2025-01/cover.png"
    )
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SabbathSchoolScreen(onBackClick: () -> Unit) {
    val pagerState = rememberPagerState(pageCount = { LessonCategories.size })

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Sabbath School", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.surface,
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.15f)
                        )
                    )
                )
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(24.dp))
                
                Text(
                    text = "Daily Spiritual Nourishment",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Swipe to find your age group",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(40.dp))

                HorizontalPager(
                    state = pagerState,
                    contentPadding = PaddingValues(horizontal = 48.dp),
                    modifier = Modifier.fillMaxWidth().weight(1f)
                ) { page ->
                    val category = LessonCategories[page]
                    val pageOffset = (
                        (pagerState.currentPage - page) + pagerState.currentPageOffsetFraction
                    )

                    LessonRotatingCard(
                        category = category,
                        pageOffset = pageOffset
                    )
                }

                Spacer(modifier = Modifier.height(40.dp))
                
                Row(
                    Modifier
                        .height(50.dp)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    repeat(LessonCategories.size) { iteration ->
                        val isSelected = pagerState.currentPage == iteration
                        val color = if (isSelected) 
                            MaterialTheme.colorScheme.primary 
                        else 
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
                        
                        Box(
                            modifier = Modifier
                                .padding(4.dp)
                                .size(if (isSelected) 24.dp else 8.dp, 8.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(color)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
fun LessonRotatingCard(
    category: LessonCategory,
    pageOffset: Float
) {
    val context = LocalContext.current
    val density = LocalDensity.current.density
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight(0.9f)
            .graphicsLayer {
                val absOffset = pageOffset.absoluteValue
                val lerpFraction = 1f - absOffset.coerceIn(0f, 1f)
                val scale = lerp(0.85f, 1f, lerpFraction)
                scaleX = scale
                scaleY = scale
                
                alpha = lerp(0.5f, 1f, lerpFraction)
                
                rotationY = lerp(30f, 0f, lerpFraction) * (if (pageOffset > 0) 1f else -1f)
                cameraDistance = 12 * density
            }
            .clickable {
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(category.url))
                context.startActivity(intent)
            },
        shape = RoundedCornerShape(32.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 12.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            SubcomposeAsyncImage(
                model = category.imageUrl,
                contentDescription = category.title,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
                loading = {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(category.color.copy(alpha = 0.1f)),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            color = category.color,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(40.dp)
                        )
                    }
                },
                error = {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(category.color.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Book,
                            contentDescription = null,
                            modifier = Modifier.size(64.dp),
                            tint = category.color.copy(alpha = 0.5f)
                        )
                    }
                }
            )

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.85f)),
                            startY = 400f
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(24.dp)
            ) {
                Surface(
                    color = category.color,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = category.description,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = category.title,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    text = "Tap to study",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.8f)
                )
            }
            
            Surface(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(24.dp),
                color = Color.Black.copy(alpha = 0.3f),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(
                    imageVector = category.icon,
                    contentDescription = null,
                    modifier = Modifier.padding(10.dp),
                    tint = Color.White
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun SabbathSchoolScreenPreview() {
    AdventTheme {
        SabbathSchoolScreen(onBackClick = {})
    }
}
