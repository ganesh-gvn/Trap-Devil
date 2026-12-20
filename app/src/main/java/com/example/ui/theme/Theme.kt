package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val TrapDevilDarkColorScheme = darkColorScheme(
    primary = DevilCoral,
    onPrimary = SoftBlack,
    primaryContainer = DevilCrimson,
    onPrimaryContainer = PureWhite,
    secondary = EmberGold,
    onSecondary = SoftBlack,
    secondaryContainer = PanelSurface,
    onSecondaryContainer = WarmCream,
    tertiary = VictoryMint,
    onTertiary = SoftBlack,
    background = DeepEspresso,
    onBackground = WarmCream,
    surface = DarkPlum,
    onSurface = WarmCream,
    surfaceVariant = PanelSurface,
    onSurfaceVariant = MutedRose,
    outline = PanelBorder,
    error = DevilCrimson,
    onError = PureWhite
)

private val TrapDevilShapes = Shapes(
    small = RoundedCornerShape(4.dp),
    medium = RoundedCornerShape(8.dp),
    large = RoundedCornerShape(12.dp)
)

@Composable
fun TrapDevilTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = TrapDevilDarkColorScheme,
        typography = TrapDevilTypography,
        shapes = TrapDevilShapes,
        content = content
    )
}
