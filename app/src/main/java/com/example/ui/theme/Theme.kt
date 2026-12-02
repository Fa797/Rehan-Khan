package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = ObsidianPrimary,
    onPrimary = OnObsidianLight,
    primaryContainer = ElectricLime,
    onPrimaryContainer = OnElectricLime,
    secondary = MineralTeal,
    onSecondary = StudioSurfaceLight,
    secondaryContainer = MineralTealSoft,
    onSecondaryContainer = OnMineralTealSoft,
    tertiary = Terracotta,
    onTertiary = StudioSurfaceLight,
    tertiaryContainer = TerracottaSoft,
    onTertiaryContainer = OnTerracottaSoft,
    background = StudioBackgroundLight,
    onBackground = TextPrimaryLight,
    surface = StudioSurfaceLight,
    onSurface = TextPrimaryLight,
    surfaceVariant = StudioSurfaceVariantLight,
    onSurfaceVariant = TextSecondaryLight,
    outline = StudioOutlineLight,
    outlineVariant = StudioOutlineLight,
    error = ErrorRed
)

private val DarkColorScheme = darkColorScheme(
    primary = LimePrimaryDark,
    onPrimary = OnLimePrimaryDark,
    primaryContainer = LimeContainerDark,
    onPrimaryContainer = OnLimeContainerDark,
    secondary = MineralTealDark,
    onSecondary = OnLimePrimaryDark,
    secondaryContainer = MineralTealContainerDark,
    onSecondaryContainer = OnMineralTealContainerDark,
    tertiary = TerracottaDark,
    onTertiary = OnLimePrimaryDark,
    tertiaryContainer = TerracottaContainerDark,
    onTertiaryContainer = OnTerracottaContainerDark,
    background = StudioBackgroundDark,
    onBackground = TextPrimaryDark,
    surface = StudioSurfaceDark,
    onSurface = TextPrimaryDark,
    surfaceVariant = StudioSurfaceVariantDark,
    onSurfaceVariant = TextSecondaryDark,
    outline = StudioOutlineDark,
    outlineVariant = StudioOutlineDark,
    error = ErrorRedDark
)

val FormaShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun FormaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = FormaShapes,
        content = content
    )
}
