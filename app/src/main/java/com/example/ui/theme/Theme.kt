package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val RaksColorScheme = lightColorScheme(
    primary = BrassGold,
    onPrimary = Color.White,
    primaryContainer = SoftGoldSurface,
    onPrimaryContainer = EspressoInk,
    secondary = EspressoInk,
    onSecondary = SandBackground,
    secondaryContainer = WarmSurfaceAlt,
    onSecondaryContainer = EspressoInk,
    tertiary = PineGreen,
    onTertiary = Color.White,
    tertiaryContainer = SoftGreenSurface,
    onTertiaryContainer = PineGreen,
    background = SandBackground,
    onBackground = EspressoInk,
    surface = WarmCard,
    onSurface = EspressoInk,
    surfaceVariant = WarmSurfaceAlt,
    onSurfaceVariant = MutedTaupe,
    outline = WarmBorder,
    outlineVariant = DisabledBorder,
    error = CrimsonRed,
    onError = Color.White,
    errorContainer = SoftRedSurface,
    onErrorContainer = CrimsonRed
)

val RaksShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp)
)

@Composable
fun RaksTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = RaksColorScheme,
        typography = RaksTypography,
        shapes = RaksShapes,
        content = content
    )
}
