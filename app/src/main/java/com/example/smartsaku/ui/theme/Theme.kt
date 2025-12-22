package com.example.smartsaku.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = BluePrimary80,
    onPrimary = BluePrimaryForeground80,
    primaryContainer = BluePrimary80,
    onPrimaryContainer = BluePrimaryForeground80,
    secondary = BlueSecondary80,
    onSecondary = BlueSecondaryForeground80,
    background = BlueBackground80,
    onBackground = BlueForeground80,
    surface = BlueBackground80,
    onSurface = BlueForeground80,
    surfaceVariant = BlueMuted80,
    onSurfaceVariant = BlueMutedForeground80,
    outline = BlueBorder80
)

private val LightColorScheme = lightColorScheme(
    primary = BluePrimary,
    onPrimary = BluePrimaryForeground,
    primaryContainer = BlueSecondary,
    onPrimaryContainer = BlueSecondaryForeground,
    secondary = BlueSecondary,
    onSecondary = BlueSecondaryForeground,
    background = BlueBackground,
    onBackground = BlueForeground,
    surface = BlueBackground,
    onSurface = BlueForeground,
    surfaceVariant = BlueMuted,
    onSurfaceVariant = BlueMutedForeground,
    outline = BlueBorder
)

@Composable
fun SmartsakuTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color disabled to use blue theme
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        content = content
    )
}