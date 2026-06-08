package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = PrimaryNaturalDark,
    secondary = SecondaryNaturalDark,
    tertiary = TertiaryNaturalDark,
    background = BackgroundNaturalDark,
    surface = SurfaceNaturalDark,
    surfaceVariant = ContainerNaturalDark,
    onPrimary = BackgroundNaturalDark,
    onSecondary = BackgroundNaturalDark,
    onBackground = OnBackgroundNaturalDark,
    onSurface = OnSurfaceNaturalDark,
    onSurfaceVariant = SecondaryNaturalDark,
    outline = Color(0xFF524A47),
    outlineVariant = Color(0xFF635B58),
    primaryContainer = ContainerNaturalDark,
    onPrimaryContainer = OnBackgroundNaturalDark
)

private val LightColorScheme = lightColorScheme(
    primary = PrimaryNatural,
    secondary = SecondaryNatural,
    tertiary = TertiaryNatural,
    background = BackgroundNaturalLight,
    surface = SurfaceNaturalLight,
    surfaceVariant = ContainerNaturalLight,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onBackground = OnBackgroundNaturalLight,
    onSurface = OnSurfaceNaturalLight,
    onSurfaceVariant = SecondaryNatural,
    outline = Color(0xFFD8D2CB),
    outlineVariant = Color(0xFFEBE3D9),
    primaryContainer = ContainerNaturalLight,
    onPrimaryContainer = OnBackgroundNaturalLight,
    secondaryContainer = Color(0xFFEADDFF),
    onSecondaryContainer = Color(0xFF21005D)
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Keep dynamicColor false to enforce our elegant School Theme branding
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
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
