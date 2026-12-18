package com.example.ui.components

import android.os.Build
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.example.model.MapType
import com.example.viewmodel.AppTab
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Living Material You changing gradient background.
 * Smoothly morphs color harmonies per destination/map and gently drifts ambient radial orbs
 * strictly in the draw phase (drawBehind) to guarantee 60fps with zero recompositions.
 */
@Composable
fun AnimatedAmbientBackground(
    selectedTab: AppTab,
    activeMapType: MapType,
    modifier: Modifier = Modifier,
    darkTheme: Boolean = isSystemInDarkTheme()
) {
    val targetPalette = remember(selectedTab, activeMapType, darkTheme) {
        if (darkTheme) {
            when (selectedTab) {
                AppTab.ATLAS -> if (activeMapType == MapType.SRI_LANKA) {
                    Triple(Color(0xFF0E181B), Color(0xFF144B53), Color(0xFF5A3F16))
                } else {
                    Triple(Color(0xFF0E1520), Color(0xFF183D5D), Color(0xFF5A2A1E))
                }
                AppTab.PRACTICE -> Triple(Color(0xFF171312), Color(0xFF6B2D1B), Color(0xFF184950))
                AppTab.PAPERS -> Triple(Color(0xFF161510), Color(0xFF5C4212), Color(0xFF14424A))
                AppTab.SYLLABUS -> Triple(Color(0xFF0F1815), Color(0xFF17523C), Color(0xFF4F3C15))
            }
        } else {
            when (selectedTab) {
                AppTab.ATLAS -> if (activeMapType == MapType.SRI_LANKA) {
                    Triple(Color(0xFFF6F1E7), Color(0xFFBEE3E8), Color(0xFFF8E1B4))
                } else {
                    Triple(Color(0xFFF3F4F8), Color(0xFFC2DBF2), Color(0xFFFAD7C8))
                }
                AppTab.PRACTICE -> Triple(Color(0xFFF9F2EC), Color(0xFFFBD1C2), Color(0xFFC5E6EA))
                AppTab.PAPERS -> Triple(Color(0xFFF8F3E8), Color(0xFFF7E0AE), Color(0xFFC9E4E7))
                AppTab.SYLLABUS -> Triple(Color(0xFFF3F6F1), Color(0xFFC6E8D8), Color(0xFFF5E3BA))
            }
        }
    }

    val colorSpec = tween<Color>(durationMillis = 750, easing = FastOutSlowInEasing)
    val baseColorState = animateColorAsState(targetPalette.first, colorSpec, label = "bgBase")
    val orbAState = animateColorAsState(targetPalette.second, colorSpec, label = "bgOrbA")
    val orbBState = animateColorAsState(targetPalette.third, colorSpec, label = "bgOrbB")

    val infinite = rememberInfiniteTransition(label = "ambientGradientDrift")
    val phaseState = infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 16000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "gradientPhase"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .drawBehind {
                val baseColor = baseColorState.value
                val orbA = orbAState.value
                val orbB = orbBState.value
                val phase = phaseState.value

                drawRect(color = baseColor)
                val w = size.width
                val h = size.height

                // Orb 1: top-right gentle orbital sweep
                val cx1 = w * (0.78f + 0.14f * cos(phase))
                val cy1 = h * (0.16f + 0.08f * sin(phase))
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(orbA.copy(alpha = if (darkTheme) 0.45f else 0.72f), Color.Transparent),
                        center = Offset(cx1, cy1),
                        radius = w.coerceAtLeast(h) * 0.72f
                    )
                )

                // Orb 2: bottom-left counter-sweep
                val cx2 = w * (0.20f + 0.15f * sin(phase * 0.85f))
                val cy2 = h * (0.82f + 0.09f * cos(phase * 0.85f))
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(orbB.copy(alpha = if (darkTheme) 0.36f else 0.62f), Color.Transparent),
                        center = Offset(cx2, cy2),
                        radius = w.coerceAtLeast(h) * 0.68f
                    )
                )
            }
    )
}

/**
 * Computes normalized scroll progress [0f..1f] over the first ~220px of a LazyColumn
 * using derivedStateOf to keep composition updates minimal.
 */
@Composable
fun rememberScrollProgress(listState: LazyListState, thresholdPx: Float = 220f): Float {
    val progress by remember(listState, thresholdPx) {
        derivedStateOf {
            when {
                listState.firstVisibleItemIndex > 0 -> 1f
                else -> (listState.firstVisibleItemScrollOffset / thresholdPx).coerceIn(0f, 1f)
            }
        }
    }
    return progress
}

/**
 * Applies progressive scroll-driven blur (API 31+ RenderEffect), subtle scale-down, and
 * alpha softening to a hero/header item as the user scrolls past it.
 */
fun Modifier.scrollBlurCollapse(
    listState: LazyListState,
    maxBlurDp: Float = 9f,
    collapseRangePx: Float = 260f
): Modifier = composed {
    val progress by remember(listState, collapseRangePx) {
        derivedStateOf {
            when {
                listState.firstVisibleItemIndex > 0 -> 1f
                else -> (listState.firstVisibleItemScrollOffset / collapseRangePx).coerceIn(0f, 1f)
            }
        }
    }
    val blurModifier = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && progress > 0.04f) {
        Modifier.blur(
            radius = (progress * maxBlurDp).dp,
            edgeTreatment = BlurredEdgeTreatment.Unbounded
        )
    } else {
        Modifier
    }
    this
        .then(blurModifier)
        .graphicsLayer {
            val scale = 1f - (progress * 0.045f)
            scaleX = scale
            scaleY = scale
            alpha = 1f - (progress * 0.52f)
            translationY = progress * 18f
        }
}

/**
 * Sticky frosted-glass header that smoothly materializes with a translucent gradient mist
 * and subtle hairline divider as the user scrolls down a list.
 */
@Composable
fun FrostedScrollHeader(
    title: String,
    subtitle: String,
    scrollProgress: Float,
    modifier: Modifier = Modifier
) {
    val smoothProgress by animateFloatAsState(
        targetValue = scrollProgress,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "headerFrostProgress"
    )
    val surfaceColor = MaterialTheme.colorScheme.surface
    val outlineColor = MaterialTheme.colorScheme.outlineVariant

    Box(
        modifier = modifier
            .fillMaxWidth()
            .drawBehind {
                if (smoothProgress > 0.01f) {
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                surfaceColor.copy(alpha = 0.92f * smoothProgress),
                                surfaceColor.copy(alpha = 0.80f * smoothProgress),
                                surfaceColor.copy(alpha = 0.0f)
                            )
                        )
                    )
                }
            }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.graphicsLayer {
                    val s = 1f - smoothProgress * 0.08f
                    scaleX = s
                    scaleY = s
                    transformOrigin = androidx.compose.ui.graphics.TransformOrigin(0f, 0.5f)
                }
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.graphicsLayer {
                    alpha = 1f - smoothProgress * 0.25f
                }
            )
        }
        if (smoothProgress > 0.25f) {
            HorizontalDivider(
                color = outlineColor.copy(alpha = ((smoothProgress - 0.25f) / 0.75f).coerceIn(0f, 0.85f)),
                modifier = Modifier
                    .align(androidx.compose.ui.Alignment.BottomCenter)
                    .fillMaxWidth()
            )
        }
    }
}

/**
 * Material You expressive spring press-scale + ripple clickable modifier.
 */
fun Modifier.materialYouBounceClickable(
    enabled: Boolean = true,
    onClick: () -> Unit
): Modifier = composed {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.972f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "bouncePressScale"
    )
    this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .clickable(
            interactionSource = interactionSource,
            indication = ripple(),
            enabled = enabled,
            onClick = onClick
        )
}
