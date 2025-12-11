package com.example.smartsaku.ui.screens
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.layout.ContentScale
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import com.example.smartsaku.R
import com.example.smartsaku.ui.theme.AppTypography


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
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Image(
                painter = painterResource(id = onboardingImage),
                contentDescription = "Onboarding illustration",
                modifier = Modifier
                    .fillMaxWidth().padding(bottom = 42.dp),
                contentScale = ContentScale.FillWidth
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 48.dp)
            ) {
                Text(
                    text = "Hindari pengeluaran yang kelewat!",
                    style = MaterialTheme.typography.headlineLarge.copy(
                        color = colorResource(R.color.primary_blue),
                        fontWeight = FontWeight.Bold,
                        fontSize = 42.sp,
                        lineHeight = 1.2.em,
                    ),
                    textAlign = TextAlign.Start,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp)
                )

                Text(
                    text = "Cukup catat pengeluaran kayak lagi chat aja. Dengan SmartSaku, satu bubble chat aja, pengeluaranmu langsung kesimpan",
                    style = MaterialTheme.typography.bodyLarge.copy(
                        color = colorResource(R.color.text_secondary),
                        fontSize = 20.sp,
                        lineHeight = 1.4.em
                    ),
                    textAlign = TextAlign.Start,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 42.dp)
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
