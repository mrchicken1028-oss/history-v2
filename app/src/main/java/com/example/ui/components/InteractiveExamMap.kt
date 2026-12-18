package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CenterFocusStrong
import androidx.compose.material.icons.rounded.Label
import androidx.compose.material.icons.rounded.LabelOff
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.MapLocation
import com.example.model.MapPoint
import com.example.model.MapType
import com.example.model.MarkGrade
import com.example.model.MarkingAttempt
import com.example.model.PlaceCategory
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.KingdomBurgundy
import com.example.ui.theme.MapPaperWarm
import com.example.ui.theme.MaritimeTeal
import com.example.ui.theme.PinAmber
import com.example.ui.theme.PinCrimson
import com.example.ui.theme.PinEmerald
import com.example.ui.theme.PlusJakartaFontFamily
import com.example.ui.theme.PortOchre
import com.example.ui.theme.RiverCobalt
import com.example.ui.theme.SigiriyaTerracotta
import com.example.ui.theme.SitePlum
import com.example.ui.theme.TankCerulean
import com.example.viewmodel.AtlasViewModel

fun categoryColor(category: PlaceCategory): Color = when (category) {
    PlaceCategory.RIVERS -> RiverCobalt
    PlaceCategory.ANCIENT_TANKS -> TankCerulean
    PlaceCategory.KINGDOMS -> KingdomBurgundy
    PlaceCategory.ANCIENT_PORTS -> PortOchre
    PlaceCategory.HISTORICAL_SITES -> SitePlum
    PlaceCategory.EUROPE_POWERS -> MaritimeTeal
    PlaceCategory.SEAS_STRAITS -> RiverCobalt
    PlaceCategory.TRADE_PORTS -> PortOchre
    PlaceCategory.ASIA_COLONIAL -> KingdomBurgundy
    PlaceCategory.WORLD_WARS -> SigiriyaTerracotta
}

@Stable
private class MapTransformState {
    var scale by mutableFloatStateOf(1f)
    var offset by mutableStateOf(Offset.Zero)

    fun reset() {
        scale = 1f
        offset = Offset.Zero
    }
}

private class LazyLabelCache(private val measurer: TextMeasurer) {
    private val normalCache = HashMap<String, TextLayoutResult>(32)
    private val selectedCache = HashMap<String, TextLayoutResult>(16)
    private val numberCache = HashMap<Int, TextLayoutResult>(16)

    private val normalStyle = TextStyle(
        fontFamily = PlusJakartaFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 10.sp,
        color = Color(0xFF1A2328)
    )
    private val selectedStyle = TextStyle(
        fontFamily = PlusJakartaFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 11.5.sp,
        color = Color.White
    )
    private val numberStyle = TextStyle(
        fontFamily = JetBrainsMonoFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 9.5.sp,
        color = Color.White
    )

    fun getNormal(text: String): TextLayoutResult =
        normalCache.getOrPut(text) { measurer.measure(text, style = normalStyle) }

    fun getSelected(text: String): TextLayoutResult =
        selectedCache.getOrPut(text) { measurer.measure(text, style = selectedStyle) }

    fun getNumber(num: Int): TextLayoutResult =
        numberCache.getOrPut(num) { measurer.measure(num.toString(), style = numberStyle) }
}

/**
 * Ultra-responsive interactive G.C.E. O/L Examination Map Canvas.
 * - No BoxWithConstraints (avoids nested SubcomposeLayout overhead)
 * - No onDoubleTap (eliminates 300ms tap latency)
 * - Static map Image isolated in its own hardware graphicsLayer
 * - Sibling 1:1 native-resolution Canvas with viewport culling & lazy on-demand text caching
 */
@Composable
fun InteractiveExamMap(
    mapType: MapType,
    resetNonce: Int,
    modifier: Modifier = Modifier,
    // Study mode inputs
    studyLocations: List<MapLocation> = emptyList(),
    selectedLocationId: String? = null,
    numberedAnswerKey: Boolean = false,
    showLabels: Boolean = true,
    onToggleLabels: (() -> Unit)? = null,
    onSelectStudyLocation: ((String) -> Unit)? = null,
    // Practice mode inputs
    isPracticeMode: Boolean = false,
    draftPoint: MapPoint? = null,
    revealedAttempt: MarkingAttempt? = null,
    pastSessionAttempts: List<MarkingAttempt> = emptyList(),
    onTapPracticeMap: ((MapPoint) -> Unit)? = null
) {
    val mapResId = if (mapType == MapType.SRI_LANKA) {
        R.drawable.map_sri_lanka_ol
    } else {
        R.drawable.map_world_ol
    }
    val mapAspect = if (mapType == MapType.SRI_LANKA) {
        AtlasViewModel.SRI_LANKA_ASPECT
    } else {
        AtlasViewModel.WORLD_ASPECT
    }

    val transform = remember(mapType) { MapTransformState() }
    val isZoomedIn by remember(transform) {
        derivedStateOf { transform.scale > 1.05f }
    }
    var containerSize by remember { mutableStateOf(IntSize.Zero) }

    LaunchedEffect(resetNonce, mapType) {
        transform.reset()
    }

    val textMeasurer = rememberTextMeasurer()
    val labelCache = remember(textMeasurer) { LazyLabelCache(textMeasurer) }
    val density = LocalDensity.current
    val paddingPx = with(density) { 10.dp.toPx() }
    val dashEffect = remember(density.density) {
        PathEffect.dashPathEffect(floatArrayOf(8f * density.density, 6f * density.density))
    }
    // Single reusable Path object to avoid per-frame allocations inside Canvas
    val scratchPath = remember { Path() }

    val currentStudyLocations by rememberUpdatedState(studyLocations)
    val currentOnSelect by rememberUpdatedState(onSelectStudyLocation)
    val currentOnTapPractice by rememberUpdatedState(onTapPracticeMap)
    val currentIsPractice by rememberUpdatedState(isPracticeMode)

    // Derived map geometry inside viewport
    val containerW = containerSize.width.toFloat().coerceAtLeast(1f)
    val containerH = containerSize.height.toFloat().coerceAtLeast(1f)
    val availW = (containerW - paddingPx * 2f).coerceAtLeast(1f)
    val availH = (containerH - paddingPx * 2f).coerceAtLeast(1f)
    val (imgW, imgH) = if (availW / availH > mapAspect) {
        availH * mapAspect to availH
    } else {
        availW to availW / mapAspect
    }
    val imgLeft = (containerW - imgW) / 2f
    val imgTop = (containerH - imgH) / 2f
    val cx = containerW / 2f
    val cy = containerH / 2f

    fun clampOffset(raw: Offset, targetScale: Float): Offset {
        val extra = targetScale - 1f
        if (extra <= 0.01f) return Offset.Zero
        val maxX = (containerW * extra) / 2f + containerW * 0.10f * extra
        val maxY = (containerH * extra) / 2f + containerH * 0.10f * extra
        return Offset(
            x = raw.x.coerceIn(-maxX, maxX),
            y = raw.y.coerceIn(-maxY, maxY)
        )
    }

    fun screenToNormalized(tap: Offset): MapPoint {
        val s = transform.scale
        val o = transform.offset
        val ux = (tap.x - o.x - cx) / s + cx
        val uy = (tap.y - o.y - cy) / s + cy
        return MapPoint(
            x = ((ux - imgLeft) / imgW).coerceIn(0f, 1f),
            y = ((uy - imgTop) / imgH).coerceIn(0f, 1f)
        )
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(MapPaperWarm)
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.7f),
                shape = RoundedCornerShape(20.dp)
            )
            .clipToBounds()
            .onSizeChanged { containerSize = it }
            .testTag("interactive_exam_map_canvas")
            .pointerInput(mapType, containerSize) {
                detectTransformGestures { _, pan, zoom, _ ->
                    val prevScale = transform.scale
                    val newScale = (prevScale * zoom).coerceIn(1f, 4.5f)
                    if (newScale <= 1.01f) {
                        if (prevScale > 1.01f || transform.offset != Offset.Zero) {
                            transform.reset()
                        }
                    } else {
                        transform.scale = newScale
                        transform.offset = clampOffset(transform.offset + pan, newScale)
                    }
                }
            }
            .pointerInput(mapType, containerSize) {
                // Single-tap ONLY (no onDoubleTap -> zero 300ms input lag!)
                detectTapGestures(
                    onTap = { tapOffset ->
                        val norm = screenToNormalized(tapOffset)
                        if (currentIsPractice) {
                            currentOnTapPractice?.invoke(norm)
                        } else {
                            val hitThreshold = (0.068f / transform.scale.coerceAtLeast(1f))
                                .coerceAtLeast(0.025f)
                            var bestId: String? = null
                            var bestDist = Float.MAX_VALUE
                            val list = currentStudyLocations
                            for (i in list.indices) {
                                val loc = list[i]
                                val d = AtlasViewModel.distanceToLocation(norm, loc)
                                if (d < bestDist) {
                                    bestDist = d
                                    bestId = loc.id
                                }
                            }
                            if (bestId != null && bestDist <= hitThreshold) {
                                currentOnSelect?.invoke(bestId)
                            }
                        }
                    }
                )
            }
    ) {
        // 1. Isolated Skippable Hardware-Accelerated Map Image Layer (zero pixel redraw on pan/zoom/pin tap)
        ExamMapBitmapLayer(
            mapResId = mapResId,
            isSriLanka = mapType == MapType.SRI_LANKA,
            transform = transform
        )

        // 2. Crisp 1:1 Screen-Space Vector Overlay Canvas (no scaled matrix blur, viewport culled!)
        if (containerSize.width > 0 && containerSize.height > 0) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val s = transform.scale
                val ox = transform.offset.x
                val oy = transform.offset.y
                val d = density.density
                val vw = size.width
                val vh = size.height
                val cullMargin = 40f * d

                fun toScreenX(nx: Float): Float = cx + (imgLeft + nx * imgW - cx) * s + ox
                fun toScreenY(ny: Float): Float = cy + (imgTop + ny * imgH - cy) * s + oy

                if (!isPracticeMode) {
                    // 1. Draw rivers
                    for (i in studyLocations.indices) {
                        val loc = studyLocations[i]
                        if (!loc.isLinearFeature) continue
                        val isSelected = loc.id == selectedLocationId
                        scratchPath.reset()
                        val pts = loc.pathPoints
                        scratchPath.moveTo(toScreenX(pts[0].x), toScreenY(pts[0].y))
                        for (j in 1 until pts.size) {
                            scratchPath.lineTo(toScreenX(pts[j].x), toScreenY(pts[j].y))
                        }
                        if (isSelected) {
                            drawPath(
                                path = scratchPath,
                                color = RiverCobalt.copy(alpha = 0.24f),
                                style = Stroke(width = 9.5f * d, cap = StrokeCap.Round, join = StrokeJoin.Round)
                            )
                        }
                        drawPath(
                            path = scratchPath,
                            color = RiverCobalt.copy(alpha = if (isSelected) 0.95f else 0.72f),
                            style = Stroke(
                                width = (if (isSelected) 4.0f else 2.5f) * d,
                                cap = StrokeCap.Round,
                                join = StrokeJoin.Round
                            )
                        )
                    }

                    // 2. Draw unselected pins with viewport culling
                    var selectedIdx = -1
                    val baseR = 6.0f * d
                    val haloR = baseR + 2.0f * d
                    val dotR = baseR * 0.34f
                    val showAllLabels = showLabels && (studyLocations.size <= 14 || s >= 1.95f)

                    for (i in studyLocations.indices) {
                        val loc = studyLocations[i]
                        if (loc.id == selectedLocationId) {
                            selectedIdx = i
                            continue
                        }
                        val sx = toScreenX(loc.point.x)
                        val sy = toScreenY(loc.point.y)
                        if (sx < -cullMargin || sx > vw + cullMargin || sy < -cullMargin || sy > vh + cullMargin) {
                            continue
                        }
                        val pinColor = categoryColor(loc.category)
                        val center = Offset(sx, sy)
                        drawCircle(color = MapPaperWarm, radius = haloR, center = center)
                        drawCircle(color = pinColor, radius = baseR, center = center)
                        if (numberedAnswerKey) {
                            val numLayout = labelCache.getNumber(i + 1)
                            drawText(
                                textLayoutResult = numLayout,
                                topLeft = Offset(sx - numLayout.size.width / 2f, sy - numLayout.size.height / 2f)
                            )
                        } else {
                            drawCircle(color = Color.White, radius = dotR, center = center)
                        }

                        if (showAllLabels) {
                            val labelText = if (numberedAnswerKey) "${i + 1}. ${loc.name}" else loc.name
                            drawPillLabel(
                                layout = labelCache.getNormal(labelText),
                                anchorX = sx,
                                anchorY = sy,
                                accent = pinColor,
                                isSelected = false,
                                d = d,
                                vw = vw,
                                vh = vh
                            )
                        }
                    }

                    // 3. Draw selected pin + pill label cleanly on top
                    if (selectedIdx >= 0) {
                        val loc = studyLocations[selectedIdx]
                        val sx = toScreenX(loc.point.x)
                        val sy = toScreenY(loc.point.y)
                        val pinColor = categoryColor(loc.category)
                        val center = Offset(sx, sy)
                        val selR = 9.0f * d
                        drawCircle(color = pinColor.copy(alpha = 0.22f), radius = selR * 2.1f, center = center)
                        drawCircle(color = MapPaperWarm, radius = selR + 2.2f * d, center = center)
                        drawCircle(color = pinColor, radius = selR, center = center)
                        if (numberedAnswerKey) {
                            val numLayout = labelCache.getNumber(selectedIdx + 1)
                            drawText(
                                textLayoutResult = numLayout,
                                topLeft = Offset(sx - numLayout.size.width / 2f, sy - numLayout.size.height / 2f)
                            )
                        } else {
                            drawCircle(color = Color.White, radius = selR * 0.34f, center = center)
                        }
                        val labelText = if (numberedAnswerKey) "${selectedIdx + 1}. ${loc.name}" else loc.name
                        drawPillLabel(
                            layout = labelCache.getSelected(labelText),
                            anchorX = sx,
                            anchorY = sy,
                            accent = pinColor,
                            isSelected = true,
                            d = d,
                            vw = vw,
                            vh = vh
                        )
                    }
                } else {
                    // PRACTICE / EXAM MODE
                    for (i in pastSessionAttempts.indices) {
                        val past = pastSessionAttempts[i]
                        if (past.location.mapType != mapType || past == revealedAttempt) continue
                        val sx = toScreenX(past.location.point.x)
                        val sy = toScreenY(past.location.point.y)
                        val dotColor = when (past.grade) {
                            MarkGrade.EXACT -> PinEmerald.copy(alpha = 0.55f)
                            MarkGrade.CLOSE -> PinAmber.copy(alpha = 0.55f)
                            MarkGrade.MISSED -> PinCrimson.copy(alpha = 0.45f)
                        }
                        drawCircle(color = dotColor, radius = 4.2f * d, center = Offset(sx, sy))
                    }

                    if (draftPoint != null && revealedAttempt == null) {
                        val sx = toScreenX(draftPoint.x)
                        val sy = toScreenY(draftPoint.y)
                        val center = Offset(sx, sy)
                        val r = 13f * d
                        drawCircle(color = SigiriyaTerracotta.copy(alpha = 0.18f), radius = r * 1.55f, center = center)
                        drawCircle(color = SigiriyaTerracotta, radius = r, center = center, style = Stroke(width = 2.2f * d))
                        val arm = 6f * d
                        val sw = 2.5f * d
                        drawLine(SigiriyaTerracotta, Offset(sx - arm, sy - arm), Offset(sx + arm, sy + arm), sw, StrokeCap.Round)
                        drawLine(SigiriyaTerracotta, Offset(sx + arm, sy - arm), Offset(sx - arm, sy + arm), sw, StrokeCap.Round)
                    }

                    if (revealedAttempt != null && revealedAttempt.location.mapType == mapType) {
                        val target = revealedAttempt.location
                        val tx = toScreenX(revealedAttempt.tappedPoint.x)
                        val ty = toScreenY(revealedAttempt.tappedPoint.y)
                        val rx = toScreenX(target.point.x)
                        val ry = toScreenY(target.point.y)
                        val tapped = Offset(tx, ty)
                        val truePos = Offset(rx, ry)
                        val gradeColor = when (revealedAttempt.grade) {
                            MarkGrade.EXACT -> PinEmerald
                            MarkGrade.CLOSE -> PinAmber
                            MarkGrade.MISSED -> PinCrimson
                        }

                        if (target.isLinearFeature) {
                            scratchPath.reset()
                            val pts = target.pathPoints
                            scratchPath.moveTo(toScreenX(pts[0].x), toScreenY(pts[0].y))
                            for (j in 1 until pts.size) {
                                scratchPath.lineTo(toScreenX(pts[j].x), toScreenY(pts[j].y))
                            }
                            drawPath(
                                path = scratchPath,
                                color = PinEmerald.copy(alpha = 0.25f),
                                style = Stroke(width = 10f * d, cap = StrokeCap.Round, join = StrokeJoin.Round)
                            )
                            drawPath(
                                path = scratchPath,
                                color = PinEmerald,
                                style = Stroke(width = 4.2f * d, cap = StrokeCap.Round, join = StrokeJoin.Round)
                            )
                        }

                        if (revealedAttempt.grade != MarkGrade.EXACT) {
                            drawLine(
                                color = gradeColor.copy(alpha = 0.85f),
                                start = tapped,
                                end = truePos,
                                strokeWidth = 2.2f * d,
                                pathEffect = dashEffect
                            )
                        }

                        val userR = 7.5f * d
                        drawCircle(Color.White, userR + 2f * d, tapped)
                        drawCircle(gradeColor, userR, tapped)

                        val trueR = 9.5f * d
                        drawCircle(PinEmerald.copy(alpha = 0.24f), trueR * 2.1f, truePos)
                        drawCircle(Color.White, trueR + 2.2f * d, truePos)
                        drawCircle(PinEmerald, trueR, truePos)
                        drawCircle(Color.White, trueR * 0.36f, truePos)

                        drawPillLabel(
                            layout = labelCache.getSelected(target.name),
                            anchorX = rx,
                            anchorY = ry,
                            accent = PinEmerald,
                            isSelected = true,
                            d = d,
                            vw = vw,
                            vh = vh
                        )
                    }
                }
            }
        }

        // Top-left official paper badge (lightweight Box, no Surface shadow overhead)
        Text(
            text = if (mapType == MapType.SRI_LANKA) "Q1 (a)(i) • SRI LANKA" else "Q1 (a)(ii) • WORLD",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(10.dp)
                .background(
                    MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                    RoundedCornerShape(10.dp)
                )
                .border(
                    1.dp,
                    MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                    RoundedCornerShape(10.dp)
                )
                .padding(horizontal = 9.dp, vertical = 5.dp)
        )

        // Bottom-right floating tactile zoom & label controls
        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            horizontalAlignment = Alignment.End
        ) {
            if (!isPracticeMode && onToggleLabels != null) {
                MapControlButton(
                    onClick = onToggleLabels,
                    contentDescription = "Toggle map labels",
                    testTag = "map_toggle_labels_button",
                    active = showLabels
                ) {
                    Icon(
                        imageVector = if (showLabels) Icons.Rounded.Label else Icons.Rounded.LabelOff,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                MapControlButton(
                    onClick = {
                        val next = (transform.scale / 1.45f).coerceAtLeast(1f)
                        transform.scale = next
                        if (next <= 1.02f) {
                            transform.reset()
                        } else {
                            transform.offset = clampOffset(transform.offset, next)
                        }
                    },
                    contentDescription = "Zoom out",
                    testTag = "map_zoom_out_button"
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Remove,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                }

                MapControlButton(
                    onClick = {
                        val next = (transform.scale * 1.45f).coerceAtMost(4.5f)
                        transform.scale = next
                        transform.offset = clampOffset(transform.offset, next)
                    },
                    contentDescription = "Zoom in",
                    testTag = "map_zoom_in_button"
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                }

                if (isZoomedIn) {
                    MapControlButton(
                        onClick = { transform.reset() },
                        contentDescription = "Reset zoom",
                        testTag = "map_reset_zoom_button"
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CenterFocusStrong,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ExamMapBitmapLayer(
    mapResId: Int,
    isSriLanka: Boolean,
    transform: MapTransformState
) {
    Image(
        painter = painterResource(id = mapResId),
        contentDescription = if (isSriLanka) {
            "Official G.C.E. O/L Sri Lanka outline map"
        } else {
            "Official G.C.E. O/L World outline map"
        },
        contentScale = ContentScale.Fit,
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer {
                scaleX = transform.scale
                scaleY = transform.scale
                translationX = transform.offset.x
                translationY = transform.offset.y
            }
            .padding(10.dp)
    )
}

@Composable
private fun MapControlButton(
    onClick: () -> Unit,
    contentDescription: String,
    testTag: String,
    active: Boolean = false,
    content: @Composable () -> Unit
) {
    Surface(
        shape = CircleShape,
        color = if (active) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.surface.copy(alpha = 0.94f)
        },
        contentColor = if (active) {
            MaterialTheme.colorScheme.onPrimary
        } else {
            MaterialTheme.colorScheme.onSurface
        },
        border = BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
        )
    ) {
        IconButton(
            onClick = onClick,
            modifier = Modifier.testTag(testTag)
        ) {
            content()
        }
    }
}

private fun DrawScope.drawPillLabel(
    layout: TextLayoutResult,
    anchorX: Float,
    anchorY: Float,
    accent: Color,
    isSelected: Boolean,
    d: Float,
    vw: Float,
    vh: Float
) {
    val padH = (if (isSelected) 7f else 5f) * d
    val padV = (if (isSelected) 3.5f else 2.2f) * d
    val boxW = layout.size.width + padH * 2f
    val boxH = layout.size.height + padV * 2f
    val offsetY = 14f * d

    val left = (anchorX - boxW / 2f).coerceIn(4f, (vw - boxW - 4f).coerceAtLeast(4f))
    val rawTop = anchorY - offsetY - boxH
    val top = if (rawTop < 4f) {
        (anchorY + offsetY).coerceAtMost((vh - boxH - 4f).coerceAtLeast(4f))
    } else {
        rawTop
    }
    val radius = 6f * d

    drawRoundRect(
        color = if (isSelected) accent else Color(0xFFFDFBF5).copy(alpha = 0.92f),
        topLeft = Offset(left, top),
        size = Size(boxW, boxH),
        cornerRadius = CornerRadius(radius, radius)
    )
    drawRoundRect(
        color = if (isSelected) Color.White.copy(alpha = 0.9f) else accent.copy(alpha = 0.55f),
        topLeft = Offset(left, top),
        size = Size(boxW, boxH),
        cornerRadius = CornerRadius(radius, radius),
        style = Stroke(width = 1.1f * d)
    )
    drawText(
        textLayoutResult = layout,
        topLeft = Offset(left + padH, top + padV)
    )
}
