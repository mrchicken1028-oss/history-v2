package com.example.ui.components

import android.media.AudioTrack
import android.os.Build
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.SplashSoundEngine
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.PlusJakartaFontFamily
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val AppleMotionEase = CubicBezierEasing(0.16f, 1.0f, 0.30f, 1.0f)

/**
 * Apple-style smooth launch intro ("Made by Sihas.") with:
 * - Sleek obsidian-dark canvas with subtle breathing radial aura
 * - Smooth staggered letter-by-letter slide-up, optical blur-to-crisp & scale settle
 * - Luminous glowing glass bubble smoothly following the active text reveal & pulsing at the final "."
 * - Synchronized procedural studio sound design (SplashSoundEngine)
 */
@Composable
fun LaunchSplashOverlay(
    onFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    val phrase = "Made by Sihas."
    val chars = remember { phrase.toList() }

    // Master timeline 0f..1f across the text reveal + hold (1.65s)
    val revealProgress = remember { Animatable(0f) }
    val subtitleAlpha = remember { Animatable(0f) }
    val exitProgress = remember { Animatable(0f) }

    // Track exact root bounding box of the phrase so the glowing bubble tracks the letters precisely!
    var textOrigin by remember { mutableStateOf(Offset.Zero) }
    var textSize by remember { mutableStateOf(IntSize.Zero) }
    var activeTrack by remember { mutableStateOf<AudioTrack?>(null) }
    var dismissed by remember { mutableStateOf(false) }

    val density = LocalDensity.current

    fun finishOnce() {
        if (!dismissed) {
            dismissed = true
            onFinished()
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            try {
                activeTrack?.let { track ->
                    if (track.playState == AudioTrack.PLAYSTATE_PLAYING) {
                        track.stop()
                    }
                    track.release()
                }
            } catch (_: Throwable) {
                // Safe cleanup
            }
            activeTrack = null
        }
    }

    LaunchedEffect(Unit) {
        // Synthesize and start cinematic audio concurrently on background thread
        launch {
            val track = SplashSoundEngine.createPreparedTrack()
            if (track != null && !dismissed) {
                activeTrack = track
                try {
                    track.play()
                } catch (_: Throwable) {
                    // Ignore audio focus/device errors
                }
            }
        }

        // Small breath before smooth Apple-style text glide begins
        delay(160)
        revealProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 1480, easing = AppleMotionEase)
        )

        // Subtle tagline fade-in as the bubble settles on the period
        subtitleAlpha.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing)
        )

        // Clean keynote hold
        delay(680)

        // Smooth scale-out + dissolve into the Atlas
        exitProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 480, easing = FastOutSlowInEasing)
        )
        finishOnce()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .graphicsLayer {
                val e = exitProgress.value
                alpha = 1f - e
                val s = 1f + e * 0.055f
                scaleX = s
                scaleY = s
            }
            .background(Color(0xFF05080B))
            .testTag("launch_splash_overlay")
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = { finishOnce() }
            ),
        contentAlignment = Alignment.Center
    ) {
        // 1. Background Ambient Glow + Glowing Bubble Following the Text (pure draw phase!)
        Canvas(modifier = Modifier.fillMaxSize()) {
            val p = revealProgress.value
            val d = density.density
            val w = size.width
            val h = size.height

            // Subtle deep atmospheric center vignette
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF102E36).copy(alpha = 0.42f * p),
                        Color(0xFF05080B)
                    ),
                    center = Offset(w / 2f, h / 2f),
                    radius = w.coerceAtLeast(h) * 0.65f
                )
            )

            if (textSize.width > 0 && textSize.height > 0 && p > 0.005f) {
                val startX = textOrigin.x - 14f * d
                val endX = textOrigin.x + textSize.width + 6f * d
                val baseY = textOrigin.y + textSize.height * 0.50f

                // Bubble glides along the text from first letter to the period, with organic wave float
                val travelT = (p / 0.88f).coerceIn(0f, 1f)
                val settleT = ((p - 0.88f) / 0.12f).coerceIn(0f, 1f)
                val bubbleX = startX + (endX - startX) * travelT
                val waveY = sin(travelT * PI * 3.0).toFloat() * 14f * d * (1f - settleT * 0.7f)
                val orbitOffsetX = cos(settleT * PI * 1.5).toFloat() * 3f * d * settleT
                val bubbleCenter = Offset(bubbleX + orbitOffsetX, baseY + waveY)

                val entryAlpha = (p / 0.08f).coerceIn(0f, 1f)

                // Soft glowing trail following behind the bubble along the letters
                for (tIdx in 1..4) {
                    val trailT = (travelT - tIdx * 0.055f).coerceAtLeast(0f)
                    val tx = startX + (endX - startX) * trailT
                    val ty = baseY + sin(trailT * PI * 3.0).toFloat() * 14f * d * (1f - settleT * 0.7f)
                    val trailR = (26f - tIdx * 4.5f) * d
                    val trailAlpha = (0.28f - tIdx * 0.055f) * entryAlpha * (1f - settleT * 0.5f)
                    if (trailAlpha > 0.01f) {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    Color(0xFF67E8F9).copy(alpha = trailAlpha),
                                    Color(0xFF2DD4BF).copy(alpha = trailAlpha * 0.4f),
                                    Color.Transparent
                                ),
                                center = Offset(tx, ty),
                                radius = trailR
                            ),
                            radius = trailR,
                            center = Offset(tx, ty)
                        )
                    }
                }

                // Wide outer glowing halo illuminating the letters behind the bubble
                val haloRadius = (74f + settleT * 24f) * d
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF7CEEFF).copy(alpha = 0.42f * entryAlpha),
                            Color(0xFF1EB4C4).copy(alpha = 0.18f * entryAlpha),
                            Color(0xFFE8B855).copy(alpha = 0.08f * entryAlpha),
                            Color.Transparent
                        ),
                        center = bubbleCenter,
                        radius = haloRadius
                    ),
                    radius = haloRadius,
                    center = bubbleCenter
                )

                // Crisp iridescent glass bubble body
                val bubbleR = (16f + settleT * 4f) * d
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.92f * entryAlpha),
                            Color(0xFF7BE8F5).copy(alpha = 0.65f * entryAlpha),
                            Color(0xFF1995A8).copy(alpha = 0.28f * entryAlpha),
                            Color.Transparent
                        ),
                        center = Offset(bubbleCenter.x - bubbleR * 0.22f, bubbleCenter.y - bubbleR * 0.22f),
                        radius = bubbleR * 1.15f
                    ),
                    radius = bubbleR,
                    center = bubbleCenter
                )

                // Delicate luminous rim ring
                drawCircle(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.9f * entryAlpha),
                            Color(0xFF67E8F9).copy(alpha = 0.45f * entryAlpha),
                            Color(0xFFFDE68A).copy(alpha = 0.75f * entryAlpha)
                        ),
                        start = Offset(bubbleCenter.x - bubbleR, bubbleCenter.y - bubbleR),
                        end = Offset(bubbleCenter.x + bubbleR, bubbleCenter.y + bubbleR)
                    ),
                    radius = bubbleR,
                    center = bubbleCenter,
                    style = Stroke(width = 1.4f * d)
                )

                // Glossy bubble specular glint dot
                drawCircle(
                    color = Color.White.copy(alpha = 0.95f * entryAlpha),
                    radius = bubbleR * 0.24f,
                    center = Offset(bubbleCenter.x - bubbleR * 0.34f, bubbleCenter.y - bubbleR * 0.34f)
                )
            }
        }

        // 2. Crisp Apple-Keynote Staggered Smooth Text ("Made by Sihas.")
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 24.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.onGloballyPositioned { coords ->
                    textOrigin = coords.positionInRoot()
                    textSize = coords.size
                }
            ) {
                val count = chars.size
                chars.forEachIndexed { idx, ch ->
                    val startAt = (idx.toFloat() / count.toFloat()) * 0.62f
                    val charSpan = 0.34f
                    val isPeriod = ch == '.'

                    Text(
                        text = ch.toString(),
                        fontFamily = PlusJakartaFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 36.sp,
                        letterSpacing = (-0.8).sp,
                        color = if (isPeriod) Color(0xFF7BE8F5) else Color.White,
                        modifier = Modifier.graphicsLayer {
                            val p = revealProgress.value
                            val rawT = ((p - startAt) / charSpan).coerceIn(0f, 1f)
                            val eased = AppleMotionEase.transform(rawT)
                            alpha = eased
                            translationY = (1f - eased) * 28f * density.density
                            val s = 0.84f + eased * 0.16f
                            scaleX = s
                            scaleY = s
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "O/L MAP ATLAS  •  SRI LANKA",
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 11.5.sp,
                letterSpacing = 2.4.sp,
                color = Color(0xFFA7C7CD),
                modifier = Modifier.graphicsLayer {
                    val a = subtitleAlpha.value
                    alpha = a * 0.88f
                    translationY = (1f - a) * 10f * density.density
                }
            )
        }
    }
}
