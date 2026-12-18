package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.TrackChanges
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.DrillMode
import com.example.ui.components.AnimatedAmbientBackground
import com.example.ui.components.LaunchSplashOverlay
import com.example.ui.screens.AtlasScreen
import com.example.ui.screens.PastPapersScreen
import com.example.ui.screens.PracticeScreen
import com.example.ui.screens.SyllabusScreen
import com.example.ui.theme.OLMapAtlasTheme
import com.example.viewmodel.AppTab
import com.example.viewmodel.AtlasViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            OLMapAtlasTheme {
                OLMapAtlasApp()
            }
        }
    }
}

private data class NavDestination(
    val tab: AppTab,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val AppDestinations = listOf(
    NavDestination(
        tab = AppTab.ATLAS,
        label = "Atlas",
        selectedIcon = Icons.Rounded.Explore,
        unselectedIcon = Icons.Outlined.Explore,
        testTag = "nav_tab_atlas"
    ),
    NavDestination(
        tab = AppTab.PRACTICE,
        label = "Practice",
        selectedIcon = Icons.Rounded.TrackChanges,
        unselectedIcon = Icons.Outlined.TrackChanges,
        testTag = "nav_tab_practice"
    ),
    NavDestination(
        tab = AppTab.PAPERS,
        label = "Papers",
        selectedIcon = Icons.Rounded.Description,
        unselectedIcon = Icons.Outlined.Description,
        testTag = "nav_tab_papers"
    ),
    NavDestination(
        tab = AppTab.SYLLABUS,
        label = "Syllabus",
        selectedIcon = Icons.Rounded.MenuBook,
        unselectedIcon = Icons.Outlined.MenuBook,
        testTag = "nav_tab_syllabus"
    )
)

@Composable
fun OLMapAtlasApp(viewModel: AtlasViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val inActiveExam = uiState.selectedTab == AppTab.PRACTICE && uiState.practiceSession != null
    val activeBgMapType = uiState.practiceSession?.activeMapType ?: uiState.activeMapType
    var showLaunchSplash by rememberSaveable { mutableStateOf(true) }

    Box(modifier = Modifier.fillMaxSize()) {
        // Living Material You changing gradient background behind all screens
        AnimatedAmbientBackground(
            selectedTab = uiState.selectedTab,
            activeMapType = activeBgMapType
        )

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useNavRail = maxWidth >= 680.dp

            if (useNavRail) {
                Scaffold(
                    containerColor = Color.Transparent,
                    contentWindowInsets = WindowInsets.safeDrawing
                ) { innerPadding ->
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        if (!inActiveExam) {
                            NavigationRail(
                                containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.84f),
                                modifier = Modifier.fillMaxHeight()
                            ) {
                                AppDestinations.forEach { dest ->
                                    val selected = uiState.selectedTab == dest.tab
                                    NavigationRailItem(
                                        selected = selected,
                                        onClick = { viewModel.selectTab(dest.tab) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                                contentDescription = dest.label
                                            )
                                        },
                                        label = { Text(dest.label) },
                                        modifier = Modifier.testTag(dest.testTag)
                                    )
                                }
                            }
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        ) {
                            AppTabContent(uiState = uiState, isWide = true, viewModel = viewModel)
                        }
                    }
                }
            } else {
                Scaffold(
                    containerColor = Color.Transparent,
                    contentWindowInsets = WindowInsets.safeDrawing,
                    bottomBar = {
                        if (!inActiveExam) {
                            NavigationBar(
                                containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
                                tonalElevation = 0.dp
                            ) {
                                AppDestinations.forEach { dest ->
                                    val selected = uiState.selectedTab == dest.tab
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { viewModel.selectTab(dest.tab) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                                contentDescription = dest.label
                                            )
                                        },
                                        label = { Text(dest.label) },
                                        modifier = Modifier.testTag(dest.testTag)
                                    )
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        AppTabContent(uiState = uiState, isWide = false, viewModel = viewModel)
                    }
                }
            }
        }

        if (showLaunchSplash) {
            LaunchSplashOverlay(
                onFinished = { showLaunchSplash = false }
            )
        }
    }
}

@Composable
private fun AppTabContent(
    uiState: com.example.viewmodel.AtlasUiState,
    isWide: Boolean,
    viewModel: AtlasViewModel
) {
    val springSlide = spring<IntOffset>(
        dampingRatio = Spring.DampingRatioLowBouncy,
        stiffness = Spring.StiffnessMediumLow
    )
    AnimatedContent(
        targetState = uiState.selectedTab,
        transitionSpec = {
            val forward = targetState.ordinal >= initialState.ordinal
            val dir = if (forward) 1 else -1
            (slideInHorizontally(springSlide) { it / 14 * dir } +
                fadeIn(tween(210)) +
                scaleIn(initialScale = 0.985f, animationSpec = spring(stiffness = Spring.StiffnessMediumLow)))
                .togetherWith(
                    slideOutHorizontally(tween(170)) { -it / 16 * dir } + fadeOut(tween(150))
                )
        },
        label = "materialYouTabTransition"
    ) { tab ->
        when (tab) {
            AppTab.ATLAS -> AtlasScreen(
                uiState = uiState,
                isWide = isWide,
                onSwitchMap = viewModel::switchMapType,
                onSelectCategory = viewModel::selectCategory,
                onToggleHighFreq = viewModel::toggleHighFreqOnly,
                onSearchQueryChange = viewModel::updateSearchQuery,
                onSelectLocation = viewModel::selectLocation,
                onToggleBookmark = viewModel::toggleBookmark,
                onToggleLabels = viewModel::toggleAtlasLabels,
                onClearAnswerKey = viewModel::clearAnswerKeyFilter,
                onPracticeLocation = viewModel::startSinglePlacePractice
            )

            AppTab.PRACTICE -> PracticeScreen(
                uiState = uiState,
                onStartDrill = { mode -> viewModel.startDrill(mode) },
                onPlaceDraftMark = viewModel::placeDraftMark,
                onConfirmMark = viewModel::confirmCurrentMark,
                onRevealHint = viewModel::revealHint,
                onNextQuestion = viewModel::nextPracticeQuestion,
                onRetryMissed = viewModel::retryMissedFromSession,
                onExitSession = viewModel::exitPracticeSession,
                onInspectOnAtlas = viewModel::selectLocation
            )

            AppTab.PAPERS -> PastPapersScreen(
                onSitSriLankaPaper = { year ->
                    viewModel.startDrill(DrillMode.PAST_PAPER_SL, paperYear = year)
                },
                onSitWorldPaper = { year ->
                    viewModel.startDrill(DrillMode.PAST_PAPER_WORLD, paperYear = year)
                },
                onOpenAnswerKey = viewModel::openPastPaperAnswerKey
            )

            AppTab.SYLLABUS -> SyllabusScreen(
                uiState = uiState,
                onSelectLocationOnAtlas = viewModel::selectLocation,
                onPracticeBookmarks = { viewModel.startDrill(DrillMode.BOOKMARKED_ONLY) },
                onSetStrictMode = viewModel::setStrictMode,
                onSetHintsEnabled = viewModel::setHintsEnabled
            )
        }
    }
}
