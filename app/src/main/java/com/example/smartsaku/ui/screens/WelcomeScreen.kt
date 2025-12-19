package com.example.smartsaku.ui.screens
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clipToBounds
import kotlinx.coroutines.delay
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.Image
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.res.painterResource
import kotlinx.coroutines.delay
import com.example.smartsaku.R

@Composable
fun TypewriterText(
    text: String,
    modifier: Modifier = Modifier,
    style: androidx.compose.ui.text.TextStyle = MaterialTheme.typography.headlineLarge,
    textAlign: TextAlign = TextAlign.Start,
    typingDelayMs: Long = 50L
) {
    var displayedText by remember { mutableStateOf("") }
    var isTypingComplete by remember { mutableStateOf(false) }

    val infiniteTransition = rememberInfiniteTransition(label = "cursor_blink")
    val cursorAlpha by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = 800,
                easing = LinearEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "cursor_alpha"
    )

    LaunchedEffect(text) {
        displayedText = ""
        isTypingComplete = false

        text.forEachIndexed { index, _ ->
            delay(typingDelayMs)
            displayedText = text.substring(0, index + 1)
        }

        isTypingComplete = true
    }

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.Bottom
    ) {
        Text(
            text = displayedText,
            style = style,
            textAlign = textAlign,
            modifier = Modifier.clipToBounds()
        )

        Box(
            modifier = Modifier
                .width(4.dp)
                .size(
                    width = 4.dp,
                    height = (style.fontSize.value * 0.8).dp
                )
                .alpha(if (isTypingComplete) cursorAlpha else 1f)
                .background(
                    color = colorResource(R.color.primary_blue),
                    shape = RoundedCornerShape(2.dp)
                )
        )
    }
}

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
    SimpleOnboardingScreen(
        onContinue = onGetStarted
    )
}

@Composable
fun SimpleOnboardingScreen(
    onContinue: () -> Unit
) {
    val isDarkMode = isSystemInDarkTheme()
    val onboardingImage = if (isDarkMode) {
        R.drawable.animate_light
    } else {
        R.drawable.animate_dark
    }

    var animationPhase by remember { mutableStateOf(0) } // 0: initial, 1: zoom in, 2: zoom out
    var showContent by remember { mutableStateOf(false) }

    val logoScale by animateFloatAsState(
        targetValue = when (animationPhase) {
            0 -> 0.2f
            1 -> 1.2f
            else -> 0f
        },
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessVeryLow
        ),
        label = "logo_scale"
    )

    val logoRotation by animateFloatAsState(
        targetValue = when (animationPhase) {
            0 -> 0f
            1 -> 360f
            else -> 720f
        },
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessVeryLow
        ),
        label = "logo_rotation"
    )

    LaunchedEffect(Unit) {
        delay(500)
        animationPhase = 1
        delay(2000)
        animationPhase = 2
        delay(800)
        showContent = true
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(colorResource(R.color.background_light))
        )

        if (!showContent) {
            Box(
                modifier = Modifier
                    .fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = onboardingImage),
                    contentDescription = "Smartsaku Logo",
                    modifier = Modifier
                        .size(120.dp)
                        .scale(logoScale)
                        .rotate(logoRotation)
                )
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                val isDarkModeContent = isSystemInDarkTheme()
                val logoContent = if (isDarkModeContent) {
                    R.drawable.logo_light
                } else {
                    R.drawable.logo_dark
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 40.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = logoContent),
                        contentDescription = "Smartsaku Logo",
                        modifier = Modifier.size(108.dp),
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp),
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(320.dp)
                            .padding(bottom = 16.dp)
                    ) {
                        TypewriterText(
                            text = "Hindari pengeluaran yang terlewat!",
                            style = MaterialTheme.typography.headlineLarge.copy(
                                color = colorResource(R.color.text_primary),
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 58.sp,
                                lineHeight = 1.2.em,
                            ),
                            textAlign = TextAlign.Start,
                            typingDelayMs = 60L,
                            modifier = Modifier
                                .fillMaxWidth()
                        )
                    }

                    Text(
                        text = "Dengan Smartsaku, satu bubble chat aja, pengeluaranmu langsung tersimpan",
                        style = MaterialTheme.typography.bodyLarge.copy(
                            color = colorResource(R.color.text_secondary),
                            fontSize = 20.sp,
                            lineHeight = 1.4.em
                        ),
                        textAlign = TextAlign.Start,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 32.dp)
                    )

                    Button(
                        onClick = onContinue,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colorResource(R.color.primary_blue),
                            contentColor = colorResource(R.color.text_on_primary)
                        )
                    ) {
                        Text(
                            text = "Lanjutkan",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                    }
                }

                Box(modifier = Modifier.height(60.dp))
            }
        }
    }
}
