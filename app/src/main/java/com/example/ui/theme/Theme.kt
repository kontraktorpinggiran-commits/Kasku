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

private val KasKuLightColorScheme = lightColorScheme(
    primary = EmeraldDeep,
    onPrimary = Color.White,
    primaryContainer = EmeraldMintContainer,
    onPrimaryContainer = EmeraldOnContainer,
    secondary = TerracottaWarm,
    onSecondary = Color.White,
    secondaryContainer = TerracottaContainer,
    onSecondaryContainer = TerracottaOnContainer,
    tertiary = CobaltTransfer,
    onTertiary = Color.White,
    tertiaryContainer = CobaltContainer,
    onTertiaryContainer = Color(0xFF0A2552),
    error = CoralExpense,
    onError = Color.White,
    errorContainer = CoralContainer,
    onErrorContainer = Color(0xFF560A15),
    background = AlabasterBg,
    onBackground = InkOnLight,
    surface = IvorySurface,
    onSurface = InkOnLight,
    surfaceVariant = SandSurfaceVariant,
    onSurfaceVariant = MutedSlate,
    outline = HairlineOutline,
    outlineVariant = Color(0xFFE5E2D8)
)

private val KasKuDarkColorScheme = darkColorScheme(
    primary = LuminousMint,
    onPrimary = LuminousMintDarkOn,
    primaryContainer = LuminousMintContainer,
    onPrimaryContainer = EmeraldMintContainer,
    secondary = WarmAmberDark,
    onSecondary = Color(0xFF3E1B04),
    secondaryContainer = Color(0xFF5A3114),
    onSecondaryContainer = TerracottaContainer,
    tertiary = Color(0xFF8AB4F8),
    onTertiary = Color(0xFF0A2552),
    tertiaryContainer = Color(0xFF1D3E73),
    onTertiaryContainer = CobaltContainer,
    error = Color(0xFFFF8A96),
    onError = Color(0xFF560A15),
    errorContainer = Color(0xFF6B1E28),
    onErrorContainer = CoralContainer,
    background = ObsidianBg,
    onBackground = InkOnDark,
    surface = SpruceSurface,
    onSurface = InkOnDark,
    surfaceVariant = SpruceSurfaceHigh,
    onSurfaceVariant = MutedOnDark,
    outline = DarkOutline,
    outlineVariant = Color(0xFF22302C)
)

private val KasKuShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun KasKuTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) KasKuDarkColorScheme else KasKuLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = KasKuTypography,
        shapes = KasKuShapes,
        content = content
    )
}
