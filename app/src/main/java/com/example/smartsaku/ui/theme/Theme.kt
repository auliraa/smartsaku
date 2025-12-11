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
    primary = OrangePrimary80,
    onPrimary = OrangePrimaryForeground80,
    primaryContainer = OrangePrimary80,
    onPrimaryContainer = OrangePrimaryForeground80,
    secondary = OrangeSecondary80,
    onSecondary = OrangeSecondaryForeground80,
    background = OrangeBackground80,
    onBackground = OrangeForeground80,
    surface = OrangeBackground80,
    onSurface = OrangeForeground80,
    surfaceVariant = OrangeMuted80,
    onSurfaceVariant = OrangeMutedForeground80,
    outline = OrangeBorder80
)

private val LightColorScheme = lightColorScheme(
    primary = OrangePrimary,
    onPrimary = OrangePrimaryForeground,
    primaryContainer = OrangeSecondary,
    onPrimaryContainer = OrangeSecondaryForeground,
    secondary = OrangeSecondary,
    onSecondary = OrangeSecondaryForeground,
    background = OrangeBackground,
    onBackground = OrangeForeground,
    surface = OrangeBackground,
    onSurface = OrangeForeground,
    surfaceVariant = OrangeMuted,
    onSurfaceVariant = OrangeMutedForeground,
    outline = OrangeBorder
)

@Composable
fun SmartsakuTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color disabled to use Shadcn Orange theme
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