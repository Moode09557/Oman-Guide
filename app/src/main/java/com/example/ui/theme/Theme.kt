package com.example.ui.theme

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
    primary = OmanGreenPrimaryDark,
    onPrimary = OmanGreenOnPrimaryDark,
    primaryContainer = OmanGreenContainerDark,
    secondary = OmanGoldSecondaryDark,
    onSecondary = OmanGoldOnSecondaryDark,
    secondaryContainer = OmanGoldContainerDark,
    tertiary = OmanRedTertiaryDark,
    background = OmanSurfaceDark,
    surface = OmanSurfaceDark,
    surfaceVariant = OmanSurfaceVariantDark,
    onBackground = OmanTextPrimaryDark,
    onSurface = OmanTextPrimaryDark,
    onSurfaceVariant = OmanTextSecondaryDark
)

private val LightColorScheme = lightColorScheme(
    primary = OmanGreenPrimary,
    onPrimary = OmanGreenOnPrimary,
    primaryContainer = OmanGreenContainer,
    onPrimaryContainer = OmanGreenOnContainer,
    secondary = OmanGoldSecondary,
    onSecondary = OmanGoldOnSecondary,
    secondaryContainer = OmanGoldContainer,
    onSecondaryContainer = OmanGoldOnContainer,
    tertiary = OmanRedTertiary,
    onTertiary = OmanRedOnTertiary,
    tertiaryContainer = OmanRedContainer,
    onTertiaryContainer = OmanRedOnContainer,
    background = OmanSurfaceLight,
    surface = OmanSurfaceLight,
    surfaceVariant = OmanSurfaceVariantLight,
    onBackground = OmanTextPrimaryLight,
    onSurface = OmanTextPrimaryLight,
    onSurfaceVariant = OmanTextSecondaryLight
)

@Composable
fun OmanGuideTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false, // Keep branded Omani identity by default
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
        typography = Typography,
        content = content
    )
}

// Backward compatibility alias
@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    OmanGuideTheme(darkTheme = darkTheme, dynamicColor = dynamicColor, content = content)
}
