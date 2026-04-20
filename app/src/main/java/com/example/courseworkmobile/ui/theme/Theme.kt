package com.example.courseworkmobile.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

private val DarkColorScheme = darkColorScheme(
    primary = WeatherPrimaryDark,
    onPrimary = WeatherOnPrimaryDark,
    secondary = WeatherSecondaryDark,
    tertiary = WeatherTertiaryDark,
    background = WeatherBackgroundDark,
    surface = WeatherSurfaceDark,
    surfaceVariant = WeatherSurfaceVariantDark,
)

private val LightColorScheme = lightColorScheme(
    primary = WeatherPrimaryLight,
    onPrimary = WeatherOnPrimaryLight,
    secondary = WeatherSecondaryLight,
    tertiary = WeatherTertiaryLight,
    background = WeatherBackgroundLight,
    surface = WeatherSurfaceLight,
    surfaceVariant = WeatherSurfaceVariantLight,
)

private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(8.dp),
    large = RoundedCornerShape(8.dp),
    extraLarge = RoundedCornerShape(8.dp),
)

@Composable
fun CourseworkMobileTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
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
        shapes = AppShapes,
        typography = Typography,
        content = content
    )
}
