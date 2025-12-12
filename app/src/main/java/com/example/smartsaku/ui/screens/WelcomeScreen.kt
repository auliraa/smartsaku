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
        R.drawable.onboarding_dark
    } else {
        R.drawable.onboarding_light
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

        Column(
            modifier = Modifier
                .fillMaxSize(),
            verticalArrangement = Arrangement.Center
        ) {

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(320.dp)
                        .padding(bottom = 16.dp)
                ) {
                    TypewriterText(
                        text = "Hindari pengeluaran yang kelewat!",
                        style = MaterialTheme.typography.headlineLarge.copy(
                            color = colorResource(R.color.text_primary),
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 60.sp,
                            lineHeight = 1.2.em,
                        ),
                        textAlign = TextAlign.Start,
                        typingDelayMs = 60L,
                        modifier = Modifier
                            .fillMaxWidth()
                    )
                }

                Text(
                    text = "Dengan SmartSaku, satu bubble chat aja, pengeluaranmu langsung kesimpan",
                    style = MaterialTheme.typography.bodyLarge.copy(
                        color = colorResource(R.color.text_secondary),
                        fontSize = 20.sp,
                        lineHeight = 1.4.em
                    ),
                    textAlign = TextAlign.Start,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 24.dp)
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
        }
    }
}
