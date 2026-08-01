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
    primary = DarkEmeraldPrimary,
    onPrimary = Color(0xFF003825),
    primaryContainer = Color(0xFF005238),
    onPrimaryContainer = MintGreenContainer,
    secondary = GhanaGoldAccent,
    onSecondary = Color(0xFF3E2C00),
    secondaryContainer = Color(0xFF594100),
    onSecondaryContainer = GhanaGoldContainer,
    background = DarkBg,
    onBackground = OffWhiteBg,
    surface = DarkSurface,
    onSurface = OffWhiteBg,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = Color(0xFFC0D0C7),
    outline = Color(0xFF8A9A90)
)

private val LightColorScheme = lightColorScheme(
    primary = EmeraldGreenPrimary,
    onPrimary = PureWhite,
    primaryContainer = MintGreenContainer,
    onPrimaryContainer = OnMintGreenContainer,
    secondary = GhanaGoldAccent,
    onSecondary = TextDarkPrimary,
    secondaryContainer = GhanaGoldContainer,
    onSecondaryContainer = Color(0xFF422006),
    tertiary = EmeraldGreenLight,
    background = OffWhiteBg,
    onBackground = TextDarkPrimary,
    surface = SoftCardBg,
    onSurface = TextDarkPrimary,
    surfaceVariant = SurfaceVariantGreen,
    onSurfaceVariant = TextDarkSecondary,
    outline = Color(0xFFB0C4B8)
)

@Composable
fun EduMateTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false, // Enforce brand green and white palette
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

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    EduMateTheme(darkTheme = darkTheme, dynamicColor = dynamicColor, content = content)
}

