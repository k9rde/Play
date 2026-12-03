package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection

@Immutable
data class GlassVisualConfig(
    val transparency: Float = 0.55f, // 0.1f (almost clear) -> 0.95f (frosted dense)
    val blurIntensity: Float = 0.75f,
    val smooth120Hz: Boolean = true,
) {
    val cardAlpha: Float
        get() = (0.05f + transparency * 0.18f).coerceIn(0.05f, 0.28f)

    val elevatedAlpha: Float
        get() = (0.09f + transparency * 0.22f).coerceIn(0.08f, 0.36f)

    val borderAlpha: Float
        get() = (0.14f + transparency * 0.24f).coerceIn(0.14f, 0.42f)

    val modalAlpha: Float
        get() = (0.58f + transparency * 0.34f).coerceIn(0.55f, 0.95f)
}

val LocalGlassConfig = staticCompositionLocalOf { GlassVisualConfig() }

private val BarraDarkColorScheme = darkColorScheme(
    primary = ElectricCyan,
    onPrimary = DeepNavy,
    primaryContainer = AbyssTeal,
    onPrimaryContainer = SoftIce,
    secondary = NeonTeal,
    onSecondary = DeepNavy,
    tertiary = VioletAura,
    onTertiary = PureWhite,
    background = DeepNavy,
    onBackground = PureWhite,
    surface = MidnightOcean,
    onSurface = PureWhite,
    surfaceVariant = AbyssTeal,
    onSurfaceVariant = SoftIce,
    error = RoseImposter,
    onError = DeepNavy,
    outline = ElectricCyan.copy(alpha = 0.35f),
)

@Composable
fun BarraAlSalfahTheme(
    glassConfig: GlassVisualConfig = GlassVisualConfig(),
    forceRtl: Boolean = true,
    content: @Composable () -> Unit,
) {
    val layoutDir = if (forceRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
    CompositionLocalProvider(
        LocalGlassConfig provides glassConfig,
        LocalLayoutDirection provides layoutDir,
    ) {
        MaterialTheme(
            colorScheme = BarraDarkColorScheme,
            typography = BarraTypography,
            content = content,
        )
    }
}
