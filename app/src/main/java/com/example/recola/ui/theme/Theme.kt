package com.example.recola.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle

private val DarkColorScheme = darkColorScheme(
    primary = Purple80,
    secondary = PurpleGrey80,
    tertiary = Pink80
)

private val LightColorScheme = lightColorScheme(
    primary = Purple40,
    secondary = PurpleGrey40,
    tertiary = Pink40
)

private val HighContrastDarkColors = darkColorScheme(
    primary = Color.White,
    onPrimary = Color.Black,
    background = Color.Black,
    onBackground = Color.White,
    surface = Color.Black,
    onSurface = Color.White
)

private val HighContrastLightColors = lightColorScheme(
    primary = Color.Black,
    onPrimary = Color.White,
    background = Color.White,
    onBackground = Color.Black,
    surface = Color.White,
    onSurface = Color.Black
)

@Composable
fun RecolaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    highContrast: Boolean = false,
    textScale: Float = 1f,
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current

    val colorScheme = when {
        highContrast && darkTheme -> HighContrastDarkColors
        highContrast && !darkTheme -> HighContrastLightColors
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S ->
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    val scaledTypography = Typography.copy(
        displayLarge = Typography.displayLarge.scale(textScale),
        displayMedium = Typography.displayMedium.scale(textScale),
        displaySmall = Typography.displaySmall.scale(textScale),
        headlineLarge = Typography.headlineLarge.scale(textScale),
        headlineMedium = Typography.headlineMedium.scale(textScale),
        headlineSmall = Typography.headlineSmall.scale(textScale),
        titleLarge = Typography.titleLarge.scale(textScale),
        titleMedium = Typography.titleMedium.scale(textScale),
        titleSmall = Typography.titleSmall.scale(textScale),
        bodyLarge = Typography.bodyLarge.scale(textScale),
        bodyMedium = Typography.bodyMedium.scale(textScale),
        bodySmall = Typography.bodySmall.scale(textScale),
        labelLarge = Typography.labelLarge.scale(textScale),
        labelMedium = Typography.labelMedium.scale(textScale),
        labelSmall = Typography.labelSmall.scale(textScale),
    )

    MaterialTheme(
        colorScheme = colorScheme,
        typography = scaledTypography,
        content = content
    )
}

private fun TextStyle.scale(scale: Float): TextStyle {
    return this.copy(fontSize = this.fontSize * scale)
}
