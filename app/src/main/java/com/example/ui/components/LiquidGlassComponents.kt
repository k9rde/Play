package com.example.ui.components

import android.os.Build
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.audio.LocalUiSound
import com.example.audio.UiSoundType
import com.example.ui.theme.AbyssTeal
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.IndigoMist
import com.example.ui.theme.LocalGlassConfig
import com.example.ui.theme.MidnightOcean
import com.example.ui.theme.NeonTeal
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SkyGlow
import com.example.ui.theme.VioletAura

/**
 * 120Hz-friendly GPU-accelerated Liquid Glass ambient backdrop.
 * Heavy blur is applied ONLY to static/slow ambient orbs so foreground scrolling stays locked at 120fps.
 */
@Composable
fun LiquidGlassBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val glass = LocalGlassConfig.current
    val infiniteTransition = rememberInfiniteTransition(label = "liquid_orbs")

    val drift by if (glass.smooth120Hz) {
        infiniteTransition.animateFloat(
            initialValue = -26f,
            targetValue = 26f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 8000, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "orb_drift",
        )
    } else {
        remember { androidx.compose.runtime.mutableFloatStateOf(0f) }
    }

    val blurModifier = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && glass.blurIntensity > 0.05f) {
        Modifier.blur((28f + glass.blurIntensity * 44f).dp)
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(DeepNavy, MidnightOcean, AbyssTeal.copy(alpha = 0.85f), DeepNavy)
                )
            )
    ) {
        // Ambient glowing orbs behind frosted glass surfaces (GPU transform only)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(blurModifier)
        ) {
            Box(
                modifier = Modifier
                    .size(280.dp)
                    .align(Alignment.TopEnd)
                    .graphicsLayer {
                        translationX = 60f + drift
                        translationY = -40f - drift * 0.5f
                    }
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(ElectricCyan.copy(alpha = 0.28f), Color.Transparent)
                        )
                    )
            )
            Box(
                modifier = Modifier
                    .size(260.dp)
                    .align(Alignment.CenterStart)
                    .graphicsLayer {
                        translationX = -80f - drift * 0.7f
                        translationY = drift
                    }
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(VioletAura.copy(alpha = 0.24f), Color.Transparent)
                        )
                    )
            )
            Box(
                modifier = Modifier
                    .size(240.dp)
                    .align(Alignment.BottomEnd)
                    .graphicsLayer {
                        translationX = 40f - drift * 0.4f
                        translationY = 70f + drift * 0.6f
                    }
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(NeonTeal.copy(alpha = 0.22f), Color.Transparent)
                        )
                    )
            )
        }

        content()
    }
}

@Composable
fun LiquidGlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(24.dp),
    accentColor: Color = ElectricCyan,
    elevated: Boolean = false,
    onClick: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(18.dp),
    content: @Composable ColumnScope.() -> Unit,
) {
    val glass = LocalGlassConfig.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (isPressed && onClick != null) 0.975f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessHigh,
        ),
        label = "glass_press_scale",
    )

    val fillAlpha = if (elevated) glass.elevatedAlpha else glass.cardAlpha
    val surfaceBrush = Brush.linearGradient(
        colors = listOf(
            PureWhite.copy(alpha = fillAlpha + 0.04f),
            accentColor.copy(alpha = fillAlpha * 0.45f),
            MidnightOcean.copy(alpha = (fillAlpha + 0.28f).coerceAtMost(0.75f)),
        )
    )
    val borderBrush = Brush.verticalGradient(
        colors = listOf(
            PureWhite.copy(alpha = glass.borderAlpha + 0.14f),
            accentColor.copy(alpha = glass.borderAlpha * 0.7f),
            PureWhite.copy(alpha = 0.06f),
        )
    )

    val uiSound = LocalUiSound.current
    val clickableModifier = if (onClick != null) {
        Modifier.clickable(
            interactionSource = interactionSource,
            indication = androidx.compose.material3.ripple(color = accentColor.copy(alpha = 0.35f)),
            onClick = {
                uiSound.play(UiSoundType.TAP)
                onClick()
            },
        )
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .graphicsLayer {
                if (glass.smooth120Hz && onClick != null) {
                    scaleX = scale
                    scaleY = scale
                }
            }
            .clip(shape)
            .background(surfaceBrush)
            .border(width = 1.dp, brush = borderBrush, shape = shape)
            .then(clickableModifier)
            .padding(contentPadding)
    ) {
        Column(content = content)
    }
}

@Composable
fun LiquidGlassPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    accentStart: Color = ElectricCyan,
    accentEnd: Color = SkyGlow,
) {
    val glass = LocalGlassConfig.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled) 0.97f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessHigh),
        label = "btn_scale",
    )

    val shape = RoundedCornerShape(18.dp)
    val brush = if (enabled) {
        Brush.horizontalGradient(listOf(accentStart, accentEnd))
    } else {
        Brush.horizontalGradient(listOf(Color.Gray.copy(alpha = 0.4f), Color.Gray.copy(alpha = 0.3f)))
    }

    val uiSound = LocalUiSound.current
    Box(
        modifier = modifier
            .defaultMinSize(minHeight = 52.dp)
            .graphicsLayer {
                if (glass.smooth120Hz) {
                    scaleX = scale
                    scaleY = scale
                }
            }
            .clip(shape)
            .background(brush)
            .border(
                width = 1.dp,
                color = PureWhite.copy(alpha = if (enabled) 0.45f else 0.12f),
                shape = shape,
            )
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(color = PureWhite),
                onClick = {
                    uiSound.play(UiSoundType.PRIMARY)
                    onClick()
                },
            )
            .padding(horizontal = 20.dp, vertical = 14.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = DeepNavy,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(Modifier.width(8.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = if (enabled) DeepNavy else PureWhite.copy(alpha = 0.5f),
            )
        }
    }
}

@Composable
fun LiquidGlassSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    tint: Color = ElectricCyan,
    enabled: Boolean = true,
) {
    val shape = RoundedCornerShape(18.dp)
    val glass = LocalGlassConfig.current
    val uiSound = LocalUiSound.current
    Surface(
        onClick = {
            uiSound.play(UiSoundType.TAP)
            onClick()
        },
        enabled = enabled,
        shape = shape,
        color = tint.copy(alpha = glass.cardAlpha + 0.04f),
        border = BorderStroke(1.dp, tint.copy(alpha = glass.borderAlpha + 0.1f)),
        modifier = modifier.defaultMinSize(minHeight = 48.dp),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier.size(19.dp),
                )
                Spacer(Modifier.width(8.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                color = if (enabled) PureWhite else PureWhite.copy(alpha = 0.45f),
            )
        }
    }
}

@Composable
fun LiquidGlassChip(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = ElectricCyan,
    icon: ImageVector? = null,
    selected: Boolean = false,
    onClick: (() -> Unit)? = null,
) {
    val glass = LocalGlassConfig.current
    val uiSound = LocalUiSound.current
    val shape = RoundedCornerShape(50)
    val bgAlpha = if (selected) 0.28f else (glass.cardAlpha + 0.04f)
    val borderAlpha = if (selected) 0.7f else glass.borderAlpha

    Row(
        modifier = modifier
            .defaultMinSize(minHeight = 36.dp)
            .clip(shape)
            .background(color.copy(alpha = bgAlpha))
            .border(1.dp, color.copy(alpha = borderAlpha), shape)
            .then(
                if (onClick != null) {
                    Modifier.clickable {
                        uiSound.play(UiSoundType.TOGGLE)
                        onClick()
                    }
                } else {
                    Modifier
                }
            )
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(15.dp),
            )
            Spacer(Modifier.width(5.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = PureWhite,
        )
    }
}

@Composable
fun SectionHeader(
    title: String,
    subtitle: String? = null,
    trailing: (@Composable RowScope.() -> Unit)? = null,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = PureWhite,
            )
            if (!subtitle.isNullOrBlank()) {
                Spacer(Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.78f),
                )
            }
        }
        if (trailing != null) {
            Row(content = trailing)
        }
    }
}

@Composable
fun GlassDivider(
    modifier: Modifier = Modifier,
    height: Dp = 1.dp,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .background(
                Brush.horizontalGradient(
                    listOf(
                        Color.Transparent,
                        PureWhite.copy(alpha = 0.16f),
                        IndigoMist.copy(alpha = 0.22f),
                        Color.Transparent,
                    )
                )
            )
    )
}
