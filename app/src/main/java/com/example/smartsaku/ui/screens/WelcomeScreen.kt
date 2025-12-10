package com.example.smartsaku.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.smartsaku.R
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

data class OnboardingPage(
    val title: String,
    val description: String,
    val icon: ImageVector,
    val gradient: List<androidx.compose.ui.graphics.Color>
)

@Composable
fun WelcomeScreen(
    onGetStarted: () -> Unit,
    onSkip: () -> Unit
) {
    var isVisible by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        delay(200)
        isVisible = true
    }

    val pages = listOf(
        OnboardingPage(
            title = "AI-Powered Finance",
            description = "Kelola keuangan dengan bantuan AI yang cerdas dan natural",
            icon = Icons.Default.Psychology,
            gradient = listOf(
                colorResource(R.color.primary_blue),
                colorResource(R.color.primary_blue_dark)
            )
        ),
        OnboardingPage(
            title = "Scan Receipt OCR",
            description = "Scan struk belanja dengan kamera untuk pencatatan otomatis",
            icon = Icons.Default.CameraAlt,
            gradient = listOf(
                colorResource(R.color.accent_green),
                colorResource(R.color.accent_green_dark)
            )
        ),
        OnboardingPage(
            title = "Smart Analytics",
            description = "Analisis pengeluaran dengan insight yang mendalam",
            icon = Icons.AutoMirrored.Filled.TrendingUp,
            gradient = listOf(
                colorResource(R.color.primary_blue),
                colorResource(R.color.primary_blue_light)
            )
        )
    )

    var currentPage by remember { mutableIntStateOf(0) }
    val scope = rememberCoroutineScope()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        colorResource(R.color.primary_blue),
                        colorResource(R.color.primary_blue_dark)
                    )
                )
            )
    ) {
        AnimatedVisibility(
            visible = isVisible,
            enter = fadeIn(animationSpec = tween(800)) + slideInVertically(
                initialOffsetY = { it / 2 },
                animationSpec = tween(800)
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Smart Saku",
                        style = MaterialTheme.typography.titleLarge.copy(
                            color = colorResource(R.color.text_on_primary),
                            fontWeight = FontWeight.Bold,
                            fontSize = 24.sp
                        )
                    )

                    TextButton(onClick = onSkip) {
                        Text(
                            text = "Skip",
                            color = colorResource(R.color.text_on_primary).copy(alpha = 0.8f),
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.Medium
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))

                Box(modifier = Modifier.weight(1f)) {
                    OnboardingPageContent(pages[currentPage])
                }

                Spacer(modifier = Modifier.height(32.dp))

                Row(
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.padding(vertical = 16.dp)
                ) {
                    repeat(pages.size) { index ->
                        val isSelected = currentPage == index
                        Box(
                            modifier = Modifier
                                .padding(horizontal = 4.dp)
                                .width(if (isSelected) 24.dp else 8.dp)
                                .height(8.dp)
                                .clip(CircleShape)
                                .background(
                                    color = if (isSelected) {
                                        colorResource(R.color.accent_green)
                                    } else {
                                        colorResource(R.color.text_on_primary).copy(alpha = 0.3f)
                                    }
                                )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))


                Button(
                    onClick = {
                        if (currentPage < pages.size - 1) {
                            currentPage++
                        } else {
                            onGetStarted()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colorResource(R.color.accent_green),
                        contentColor = colorResource(R.color.text_on_primary)
                    ),
                    elevation = ButtonDefaults.buttonElevation(
                        defaultElevation = 8.dp,
                        pressedElevation = 12.dp
                    )
                ) {
                    Text(
                        text = if (currentPage < pages.size - 1) "Lanjut" else "Mulai Sekarang",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 16.sp
                        )
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun OnboardingPageContent(page: OnboardingPage) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier.fillMaxSize()
    ) {

        Card(
            modifier = Modifier.size(120.dp),
            shape = CircleShape,
            colors = CardDefaults.cardColors(
                containerColor = colorResource(R.color.surface_white)
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 16.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        brush = Brush.radialGradient(
                            colors = page.gradient
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = page.icon,
                    contentDescription = null,
                    modifier = Modifier.size(48.dp),
                    tint = colorResource(R.color.text_on_primary)
                )
            }
        }

        Spacer(modifier = Modifier.height(48.dp))

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = colorResource(R.color.surface_white).copy(alpha = 0.1f)
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier.padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = page.title,
                    style = MaterialTheme.typography.headlineSmall.copy(
                        color = colorResource(R.color.text_on_primary),
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        fontSize = 28.sp
                    )
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = page.description,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        color = colorResource(R.color.text_on_primary).copy(alpha = 0.9f),
                        textAlign = TextAlign.Center,
                        lineHeight = 24.sp
                    )
                )

                Spacer(modifier = Modifier.height(24.dp))


                when (page.icon) {
                    Icons.Default.Psychology -> AIFeatureHighlights()
                    Icons.Default.CameraAlt -> OCRFeatureHighlights()
                    Icons.AutoMirrored.Filled.TrendingUp -> AnalyticsFeatureHighlights()
                    else -> AIFeatureHighlights()
                }
            }
        }
    }
}

@Composable
private fun AIFeatureHighlights() {
    Column(horizontalAlignment = Alignment.Start) {
        FeatureItem("💬", "Chat natural dengan AI")
        FeatureItem("🧠", "Analisis pengeluaran otomatis")
        FeatureItem("💡", "Tips keuangan personal")
    }
}

@Composable
private fun OCRFeatureHighlights() {
    Column(horizontalAlignment = Alignment.Start) {
        FeatureItem("📸", "Scan struk dengan kamera")
        FeatureItem("✨", "Deteksi teks otomatis")
        FeatureItem("📝", "Edit sebelum menyimpan")
    }
}

@Composable
private fun AnalyticsFeatureHighlights() {
    Column(horizontalAlignment = Alignment.Start) {
        FeatureItem("📊", "Visualisasi pengeluaran")
        FeatureItem("📈", "Trend analisis")
        FeatureItem("🎯", "Goal tracking")
    }
}

@Composable
private fun FeatureItem(emoji: String, text: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(vertical = 4.dp)
    ) {
        Text(
            text = emoji,
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(end = 12.dp)
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium.copy(
                color = colorResource(R.color.text_on_primary).copy(alpha = 0.8f)
            )
        )
    }
}