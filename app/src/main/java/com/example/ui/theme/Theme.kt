package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = PeacockTeal,
    onPrimary = Color.White,
    primaryContainer = PeacockMist,
    onPrimaryContainer = OnPeacockMist,
    secondary = MarigoldSaffron,
    onSecondary = Color.White,
    secondaryContainer = MarigoldBlush,
    onSecondaryContainer = OnMarigoldBlush,
    tertiary = BanyanSage,
    onTertiary = Color.White,
    tertiaryContainer = SageDew,
    onTertiaryContainer = OnSageDew,
    background = IvoryCanvas,
    onBackground = CharcoalInk,
    surface = WarmSurface,
    onSurface = CharcoalInk,
    surfaceVariant = SoftParchment,
    onSurfaceVariant = MutedSlate,
    outline = SandBorder,
    outlineVariant = Color(0xFFEDE4D7),
    error = TerracottaAlert,
    onError = Color.White,
    errorContainer = TerracottaWash,
    onErrorContainer = Color(0xFF681912)
)

private val DarkColorScheme = darkColorScheme(
    primary = AquaPrimary,
    onPrimary = DarkOnPrimary,
    primaryContainer = Color(0xFF13484B),
    onPrimaryContainer = Color(0xFFC5F2F3),
    secondary = SoftMarigold,
    onSecondary = DarkOnSecondary,
    secondaryContainer = Color(0xFF5C3110),
    onSecondaryContainer = Color(0xFFFFDEC2),
    tertiary = SoftSage,
    onTertiary = Color(0xFF10341E),
    tertiaryContainer = Color(0xFF214A31),
    onTertiaryContainer = Color(0xFFD0F0DA),
    background = DarkTealCanvas,
    onBackground = CreamInk,
    surface = DarkTealSurface,
    onSurface = CreamInk,
    surfaceVariant = DarkTealElevated,
    onSurfaceVariant = SoftMistText,
    outline = DarkSandBorder,
    outlineVariant = Color(0xFF243538),
    error = Color(0xFFF28B82),
    onError = Color(0xFF4A0E0A),
    errorContainer = Color(0xFF5B1D18),
    onErrorContainer = Color(0xFFFFDAD6)
)

val SignClassShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun SignClassTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = SignClassTypography,
        shapes = SignClassShapes,
        content = content
    )
}
