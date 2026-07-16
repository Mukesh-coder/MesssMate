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
    primary = PrimarySaffron,
    onPrimary = BackgroundCream,
    primaryContainer = PrimarySaffronContainer,
    onPrimaryContainer = OnPrimarySaffronContainer,
    secondary = SecondaryGreen,
    onSecondary = BackgroundCream,
    secondaryContainer = SecondaryGreenContainer,
    onSecondaryContainer = OnSecondaryGreenContainer,
    tertiary = TertiaryCrimson,
    background = OnBackgroundDark,
    onBackground = BackgroundCream,
    surface = OnBackgroundDark,
    onSurface = BackgroundCream,
    surfaceVariant = OnBackgroundDark,
    onSurfaceVariant = BackgroundCream,
    outline = OutlineSaffron,
    outlineVariant = OutlineSaffronVariant
)

private val LightColorScheme = lightColorScheme(
    primary = PrimarySaffron,
    onPrimary = BackgroundCream,
    primaryContainer = PrimarySaffronContainer,
    onPrimaryContainer = OnPrimarySaffronContainer,
    secondary = SecondaryGreen,
    onSecondary = BackgroundCream,
    secondaryContainer = SecondaryGreenContainer,
    onSecondaryContainer = OnSecondaryGreenContainer,
    tertiary = TertiaryCrimson,
    onTertiary = BackgroundCream,
    background = BackgroundCream,
    onBackground = OnBackgroundDark,
    surface = BackgroundCream,
    onSurface = OnBackgroundDark,
    surfaceVariant = SurfaceContainer,
    onSurfaceVariant = TextMuted,
    outline = OutlineSaffron,
    outlineVariant = OutlineSaffronVariant
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Disable dynamic colors to enforce branding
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
