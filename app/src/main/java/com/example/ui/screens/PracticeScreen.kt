package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.getValue
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.PastPapersRepository
import com.example.model.DrillMode
import com.example.model.MapPoint
import com.example.model.MarkGrade
import com.example.model.PracticeDrillCard
import com.example.ui.components.FrostedScrollHeader
import com.example.ui.components.InteractiveExamMap
import com.example.ui.components.materialYouBounceClickable
import com.example.ui.components.rememberScrollProgress
import com.example.ui.components.scrollBlurCollapse
import com.example.ui.theme.MaritimeTeal
import com.example.ui.theme.MaritimeTealDark
import com.example.ui.theme.PinAmber
import com.example.ui.theme.PinCrimson
import com.example.ui.theme.PinEmerald
import com.example.ui.theme.SigiriyaTerracotta
import com.example.viewmodel.AtlasUiState
import com.example.viewmodel.PracticeSessionState

@Composable
fun PracticeScreen(
    uiState: AtlasUiState,
    onStartDrill: (DrillMode) -> Unit,
    onPlaceDraftMark: (MapPoint) -> Unit,
    onConfirmMark: () -> Unit,
    onRevealHint: () -> Unit,
    onNextQuestion: () -> Unit,
    onRetryMissed: () -> Unit,
    onExitSession: () -> Unit,
    onInspectOnAtlas: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val session = uiState.practiceSession

    if (session != null) {
        BackHandler { onExitSession() }
        if (session.isFinished) {
            ExamMarksheetView(
                session = session,
                onRetryMissed = onRetryMissed,
                onExitSession = onExitSession,
                onInspectOnAtlas = onInspectOnAtlas,
                modifier = modifier
            )
        } else {
            ActiveExamMarkingView(
                session = session,
                resetNonce = uiState.mapResetNonce,
                hintsEnabled = uiState.preferences.hintsEnabled,
                onPlaceDraftMark = onPlaceDraftMark,
                onConfirmMark = onConfirmMark,
                onRevealHint = onRevealHint,
                onNextQuestion = onNextQuestion,
                onExitSession = onExitSession,
                modifier = modifier
            )
        }
    } else {
        PracticeLobbyView(
            bookmarkedCount = uiState.preferences.bookmarkedIds.size,
            strictMode = uiState.preferences.strictExaminerMode,
            onStartDrill = onStartDrill,
            modifier = modifier
        )
    }
}

@Composable
private fun PracticeLobbyView(
    bookmarkedCount: Int,
    strictMode: Boolean,
    onStartDrill: (DrillMode) -> Unit,
    modifier: Modifier = Modifier
) {
    val drills = PastPapersRepository.practiceDrills
    val featured = drills.first()
    val otherDrills = drills.drop(1)
    val listState = rememberLazyListState()
    val scrollProgress = rememberScrollProgress(listState)
    val subtitleText = if (strictMode) {
        "Strict Examiner Tolerance • Pinch, zoom & pin exact O/L spots"
    } else {
        "Standard O/L Tolerance • Mark on authentic blank exam maps"
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 74.dp, bottom = 18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Hero Featured Full O/L Paper Mock Card with progressive scroll blur + bounce press
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    shadowElevation = 4.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .scrollBlurCollapse(listState)
                        .testTag("drill_full_ol_mock")
                        .materialYouBounceClickable { onStartDrill(featured.mode) }
                ) {
                    Box(
                        modifier = Modifier
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(MaritimeTeal, MaritimeTealDark)
                                )
                            )
                            .padding(20.dp)
                    ) {
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = Color.White.copy(alpha = 0.16f)
                                ) {
                                    Text(
                                        text = featured.mapLabel.uppercase(),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFFFBE7BD),
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                                Icon(
                                    imageVector = Icons.Rounded.EmojiEvents,
                                    contentDescription = null,
                                    tint = Color(0xFFEBC066),
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = featured.title,
                                style = MaterialTheme.typography.headlineSmall,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = featured.subtitle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White.copy(alpha = 0.84f)
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Button(
                                onClick = { onStartDrill(featured.mode) },
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFFE8B855),
                                    contentColor = Color(0xFF1A2328)
                                ),
                                modifier = Modifier.testTag("start_full_mock_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PlayArrow,
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Sit 18-Mark Exam Mock", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }
            }

            // Personal Bookmarks Practice Card (if bookmarks exist)
            if (bookmarkedCount > 0) {
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.tertiaryContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("drill_bookmarked_only")
                            .clickable { onStartDrill(DrillMode.BOOKMARKED_ONLY) }
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Bookmark,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier.size(28.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Saved Revision Shortlist",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer
                                )
                                Text(
                                    text = "Drill your $bookmarkedCount bookmarked places",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.8f)
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                        }
                    }
                }
            }

            item {
                Text(
                    text = "Focused O/L Topic Drills",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            items(otherDrills, key = { it.mode.name }) { drill ->
                DrillTopicCard(
                    drill = drill,
                    onClick = { onStartDrill(drill.mode) }
                )
            }
        }

        FrostedScrollHeader(
            title = "Map Marking Trainer",
            subtitle = subtitleText,
            scrollProgress = scrollProgress,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .widthIn(max = 720.dp)
        )
    }
}

@Composable
private fun DrillTopicCard(
    drill: PracticeDrillCard,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
        tonalElevation = 1.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("drill_${drill.mode.name.lowercase()}")
            .materialYouBounceClickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(46.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.MyLocation,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = drill.title,
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = drill.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh
                    ) {
                        Text(
                            text = drill.mapLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh
                    ) {
                        Text(
                            text = drill.questionCountLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                        )
                    }
                }
            }
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                contentDescription = "Start drill",
                tint = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun ActiveExamMarkingView(
    session: PracticeSessionState,
    resetNonce: Int,
    hintsEnabled: Boolean,
    onPlaceDraftMark: (MapPoint) -> Unit,
    onConfirmMark: () -> Unit,
    onRevealHint: () -> Unit,
    onNextQuestion: () -> Unit,
    onExitSession: () -> Unit,
    modifier: Modifier = Modifier
) {
    val target = session.currentQuestion ?: return
    val rawProgress = (session.currentIndex + if (session.currentAttempt != null) 1 else 0).toFloat() /
        session.questions.size.coerceAtLeast(1).toFloat()
    val progress by animateFloatAsState(
        targetValue = rawProgress,
        animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMediumLow),
        label = "examProgressSpring"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = 8.dp)
    ) {
        // Top Exam Session Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onExitSession,
                modifier = Modifier.testTag("exit_practice_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Exit practice"
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = session.title,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp)
                        .height(6.dp)
                        .clip(CircleShape),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceContainerHighest
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Text(
                    text = "${session.currentIndex + 1}/${session.questions.size}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Target Prompt Banner with Material You spring transition
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.90f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            AnimatedContent(
                targetState = target,
                transitionSpec = {
                    (slideInVertically(spring(stiffness = Spring.StiffnessMedium)) { it / 3 } + fadeIn(tween(180)))
                        .togetherWith(slideOutVertically(tween(120)) { -it / 3 } + fadeOut(tween(120)))
                },
                label = "practicePromptTransition"
            ) { animatedTarget ->
                Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "MARK ON MAP • ${animatedTarget.category.shortName.uppercase()}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.secondary
                            )
                            Text(
                                text = animatedTarget.displayTitle,
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        if (hintsEnabled && !session.hintRevealed && session.currentAttempt == null) {
                            TextButton(
                                onClick = onRevealHint,
                                modifier = Modifier.testTag("practice_hint_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Lightbulb,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.tertiary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Hint")
                            }
                        }
                    }
                    AnimatedVisibility(visible = session.hintRevealed && session.currentAttempt == null) {
                        Text(
                            text = "Anchor Clue: ${animatedTarget.examAnchorTip}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(top = 6.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Interactive Blank Exam Map Canvas
        InteractiveExamMap(
            mapType = session.activeMapType,
            resetNonce = resetNonce,
            isPracticeMode = true,
            draftPoint = session.draftPoint,
            revealedAttempt = session.currentAttempt,
            pastSessionAttempts = session.completedAttempts,
            onTapPracticeMap = onPlaceDraftMark,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Bottom Confirmation / Instant Feedback Panel
        val attempt = session.currentAttempt
        if (attempt == null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = if (session.draftPoint == null) {
                        "Pinch to zoom, then tap the map to mark"
                    } else {
                        "Tap again to refine pin, or confirm mark"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
                Button(
                    onClick = onConfirmMark,
                    enabled = session.draftPoint != null,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SigiriyaTerracotta
                    ),
                    modifier = Modifier.testTag("confirm_mark_button")
                ) {
                    Text("Confirm Mark")
                }
            }
        } else {
            val (bannerColor, icon, headline) = when (attempt.grade) {
                MarkGrade.EXACT -> Triple(PinEmerald, Icons.Rounded.CheckCircle, "Exact Exam Mark! (1 / 1)")
                MarkGrade.CLOSE -> Triple(PinAmber, Icons.Rounded.WarningAmber, "Close — Borderline (0.5 / 1)")
                MarkGrade.MISSED -> Triple(PinCrimson, Icons.Rounded.Cancel, "Missed — Check Green Pin (0 / 1)")
            }
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = bannerColor.copy(alpha = 0.13f),
                border = BorderStroke(1.dp, bannerColor.copy(alpha = 0.5f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 6.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = bannerColor,
                                modifier = Modifier.size(22.dp)
                            )
                            Text(
                                text = headline,
                                style = MaterialTheme.typography.titleMedium,
                                color = bannerColor
                            )
                        }
                        Button(
                            onClick = onNextQuestion,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                            modifier = Modifier.testTag("next_question_button")
                        ) {
                            val isLast = session.currentIndex == session.questions.lastIndex
                            Text(if (isLast) "Marksheet" else "Next")
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = target.examAnchorTip,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@Composable
private fun ExamMarksheetView(
    session: PracticeSessionState,
    onRetryMissed: () -> Unit,
    onExitSession: () -> Unit,
    onInspectOnAtlas: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val total = session.questions.size.coerceAtLeast(1)
    val percent = ((session.totalScore / total) * 100).toInt()
    val olGrade = when {
        percent >= 75 -> "A  •  Distinction"
        percent >= 65 -> "B  •  Very Good"
        percent >= 50 -> "C  •  Credit Pass"
        percent >= 35 -> "S  •  Ordinary Pass"
        else -> "Keep Practicing"
    }
    val hasRetryable = session.completedAttempts.any { it.grade != MarkGrade.EXACT }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "O/L MARKING SUMMARY",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        val scoreFormatted = if (session.totalScore % 1.0 == 0.0) {
                            "${session.totalScore.toInt()} / $total"
                        } else {
                            "${session.totalScore} / $total"
                        }
                        Text(
                            text = scoreFormatted,
                            style = MaterialTheme.typography.displaySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.primary
                        ) {
                            Text(
                                text = "$olGrade  ($percent%)",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            ScorePill("Exact", session.exactCount, PinEmerald)
                            ScorePill("Close", session.closeCount, PinAmber)
                            ScorePill("Missed", session.missedCount, PinCrimson)
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (hasRetryable) {
                        Button(
                            onClick = onRetryMissed,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("retry_missed_button")
                        ) {
                            Icon(Icons.Rounded.Replay, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Retry Missed")
                        }
                    }
                    OutlinedButton(
                        onClick = onExitSession,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("back_to_drills_button")
                    ) {
                        Text("Back to Drills")
                    }
                }
            }

            item {
                Text(
                    text = "Question Breakdown (Tap to view on Atlas)",
                    style = MaterialTheme.typography.titleMedium
                )
            }

            items(session.completedAttempts, key = { it.location.id }) { attempt ->
                val badgeColor = when (attempt.grade) {
                    MarkGrade.EXACT -> PinEmerald
                    MarkGrade.CLOSE -> PinAmber
                    MarkGrade.MISSED -> PinCrimson
                }
                val icon = when (attempt.grade) {
                    MarkGrade.EXACT -> Icons.Rounded.CheckCircle
                    MarkGrade.CLOSE -> Icons.Rounded.WarningAmber
                    MarkGrade.MISSED -> Icons.Rounded.Cancel
                }
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            onExitSession()
                            onInspectOnAtlas(attempt.location.id)
                        }
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = badgeColor,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = attempt.location.displayTitle,
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = attempt.location.examAnchorTip,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = "Inspect on atlas",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ScorePill(label: String, count: Int, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = "$count",
            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
            color = color
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onPrimaryContainer
        )
    }
}
