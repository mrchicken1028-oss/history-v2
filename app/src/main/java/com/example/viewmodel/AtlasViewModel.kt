package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AtlasPreferencesRepository
import com.example.data.PastPapersRepository
import com.example.data.UserStudyPreferences
import com.example.model.DrillMode
import com.example.model.MapLocation
import com.example.model.MapPoint
import com.example.model.MapType
import com.example.model.MarkGrade
import com.example.model.MarkingAttempt
import com.example.model.PlaceCategory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.hypot
import kotlin.math.min

enum class AppTab {
    ATLAS,
    PRACTICE,
    PAPERS,
    SYLLABUS
}

data class PracticeSessionState(
    val title: String,
    val questions: List<MapLocation>,
    val currentIndex: Int = 0,
    val draftPoint: MapPoint? = null,
    val currentAttempt: MarkingAttempt? = null,
    val completedAttempts: List<MarkingAttempt> = emptyList(),
    val hintRevealed: Boolean = false,
    val isFinished: Boolean = false
) {
    val currentQuestion: MapLocation?
        get() = questions.getOrNull(currentIndex)

    val activeMapType: MapType
        get() = currentQuestion?.mapType ?: questions.firstOrNull()?.mapType ?: MapType.SRI_LANKA

    val exactCount: Int get() = completedAttempts.count { it.grade == MarkGrade.EXACT }
    val closeCount: Int get() = completedAttempts.count { it.grade == MarkGrade.CLOSE }
    val missedCount: Int get() = completedAttempts.count { it.grade == MarkGrade.MISSED }

    val totalScore: Double
        get() = exactCount.toDouble() + (closeCount * 0.5)
}

data class AtlasUiState(
    val selectedTab: AppTab = AppTab.ATLAS,
    val activeMapType: MapType = MapType.SRI_LANKA,
    val selectedCategory: PlaceCategory? = null,
    val highFreqOnly: Boolean = false,
    val searchQuery: String = "",
    val selectedLocationId: String? = "sl_anuradhapura",
    val activeAnswerKeyYear: Int? = null,
    val preferences: UserStudyPreferences = UserStudyPreferences(),
    val practiceSession: PracticeSessionState? = null,
    val mapResetNonce: Int = 0,
    val visibleAtlasLocations: List<MapLocation> = PastPapersRepository.getLocations(MapType.SRI_LANKA),
    val selectedLocation: MapLocation? = PastPapersRepository.getById("sl_anuradhapura")
) {
    fun withRecomputedAtlas(): AtlasUiState {
        val visible = computeVisibleLocations(
            activeMapType = activeMapType,
            selectedCategory = selectedCategory,
            highFreqOnly = highFreqOnly,
            searchQuery = searchQuery,
            activeAnswerKeyYear = activeAnswerKeyYear
        )
        val sel = selectedLocationId?.let { PastPapersRepository.getById(it) }
            ?.takeIf { it.mapType == activeMapType }
        return copy(visibleAtlasLocations = visible, selectedLocation = sel)
    }

    companion object {
        fun computeVisibleLocations(
            activeMapType: MapType,
            selectedCategory: PlaceCategory?,
            highFreqOnly: Boolean,
            searchQuery: String,
            activeAnswerKeyYear: Int?
        ): List<MapLocation> {
            activeAnswerKeyYear?.let { year ->
                val paper = PastPapersRepository.pastPapers.firstOrNull { it.year == year }
                if (paper != null) {
                    val ids = if (activeMapType == MapType.SRI_LANKA) paper.sriLankaIds else paper.worldIds
                    return ids.mapNotNull { PastPapersRepository.getById(it) }
                }
            }
            val base = PastPapersRepository.getLocations(activeMapType)
            val byCategory = when {
                highFreqOnly -> base.filter { it.frequencyCount >= 3 }
                selectedCategory != null && selectedCategory.mapType == activeMapType ->
                    base.filter { it.category == selectedCategory }
                else -> base
            }
            val query = searchQuery.trim()
            return if (query.isEmpty()) {
                byCategory
            } else {
                byCategory.filter { loc ->
                    loc.name.contains(query, ignoreCase = true) ||
                        loc.alternateNames.any { it.contains(query, ignoreCase = true) } ||
                        loc.category.displayName.contains(query, ignoreCase = true)
                }
            }
        }
    }
}

class AtlasViewModel(application: Application) : AndroidViewModel(application) {

    private val prefsRepo = AtlasPreferencesRepository(application.applicationContext)

    private val _uiState = MutableStateFlow(AtlasUiState())
    val uiState: StateFlow<AtlasUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            prefsRepo.preferencesFlow.collect { prefs ->
                _uiState.update { it.copy(preferences = prefs) }
            }
        }
    }

    fun selectTab(tab: AppTab) {
        _uiState.update { it.copy(selectedTab = tab) }
    }

    fun switchMapType(mapType: MapType) {
        _uiState.update { state ->
            val defaultSelection = if (state.activeAnswerKeyYear != null) {
                val paper = PastPapersRepository.pastPapers.firstOrNull { it.year == state.activeAnswerKeyYear }
                val ids = if (mapType == MapType.SRI_LANKA) paper?.sriLankaIds else paper?.worldIds
                ids?.firstOrNull()
            } else {
                if (mapType == MapType.SRI_LANKA) "sl_anuradhapura" else "wd_constantinople"
            }
            state.copy(
                activeMapType = mapType,
                selectedCategory = null,
                highFreqOnly = false,
                selectedLocationId = defaultSelection,
                mapResetNonce = state.mapResetNonce + 1
            ).withRecomputedAtlas()
        }
    }

    fun selectCategory(category: PlaceCategory?) {
        _uiState.update {
            it.copy(
                selectedCategory = category,
                highFreqOnly = false,
                activeAnswerKeyYear = null
            ).withRecomputedAtlas()
        }
    }

    fun toggleHighFreqOnly() {
        _uiState.update {
            val next = !it.highFreqOnly
            it.copy(
                highFreqOnly = next,
                selectedCategory = if (next) null else it.selectedCategory,
                activeAnswerKeyYear = null
            ).withRecomputedAtlas()
        }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update {
            it.copy(searchQuery = query, activeAnswerKeyYear = null).withRecomputedAtlas()
        }
    }

    fun selectLocation(locationId: String?) {
        val loc = locationId?.let { PastPapersRepository.getById(it) }
        _uiState.update { state ->
            if (loc != null && loc.mapType != state.activeMapType) {
                state.copy(
                    selectedTab = AppTab.ATLAS,
                    activeMapType = loc.mapType,
                    selectedCategory = null,
                    highFreqOnly = false,
                    activeAnswerKeyYear = null,
                    selectedLocationId = loc.id,
                    mapResetNonce = state.mapResetNonce + 1
                ).withRecomputedAtlas()
            } else {
                state.copy(
                    selectedTab = if (loc != null) AppTab.ATLAS else state.selectedTab,
                    selectedLocationId = locationId
                ).withRecomputedAtlas()
            }
        }
    }

    fun openPastPaperAnswerKey(year: Int, mapType: MapType) {
        val paper = PastPapersRepository.pastPapers.firstOrNull { it.year == year } ?: return
        val firstId = (if (mapType == MapType.SRI_LANKA) paper.sriLankaIds else paper.worldIds).firstOrNull()
        _uiState.update {
            it.copy(
                selectedTab = AppTab.ATLAS,
                activeMapType = mapType,
                selectedCategory = null,
                highFreqOnly = false,
                searchQuery = "",
                activeAnswerKeyYear = year,
                selectedLocationId = firstId,
                mapResetNonce = it.mapResetNonce + 1
            ).withRecomputedAtlas()
        }
    }

    fun clearAnswerKeyFilter() {
        _uiState.update { it.copy(activeAnswerKeyYear = null).withRecomputedAtlas() }
    }

    fun startDrill(mode: DrillMode, customTitle: String? = null, paperYear: Int? = null) {
        val bookmarked = _uiState.value.preferences.bookmarkedIds
        val questions = PastPapersRepository.buildDrillQuestions(mode, bookmarked, paperYear)
        if (questions.isEmpty()) return
        val title = customTitle ?: when (mode) {
            DrillMode.FULL_OL_MOCK -> "Full O/L Paper Q1 (a) Mock"
            DrillMode.SRI_LANKA_HIGH_FREQ -> "Sri Lanka Top Repeated"
            DrillMode.SRI_LANKA_RIVERS_TANKS -> "Rivers & Ancient Tanks"
            DrillMode.SRI_LANKA_KINGDOMS -> "Ancient & Medieval Capitals"
            DrillMode.SRI_LANKA_PORTS_SITES -> "Ports & Historical Sites"
            DrillMode.WORLD_HIGH_FREQ -> "World Top Repeated"
            DrillMode.WORLD_EUROPE_WARS -> "Europe, Renaissance & Wars"
            DrillMode.WORLD_SEAS_TRADE -> "Seas, Straits & Spice Trade"
            DrillMode.BOOKMARKED_ONLY -> "Saved Revision Shortlist"
            DrillMode.PAST_PAPER_SL -> "O/L ${paperYear ?: ""} • Q1 (a)(i) Sri Lanka"
            DrillMode.PAST_PAPER_WORLD -> "O/L ${paperYear ?: ""} • Q1 (a)(ii) World"
            DrillMode.CUSTOM_RETRY -> "Missed Places Retry"
        }
        _uiState.update {
            it.copy(
                selectedTab = AppTab.PRACTICE,
                practiceSession = PracticeSessionState(
                    title = title,
                    questions = questions
                ),
                mapResetNonce = it.mapResetNonce + 1
            )
        }
    }

    fun startSinglePlacePractice(location: MapLocation) {
        val neighbors = PastPapersRepository.getLocations(location.mapType)
            .filter { it.id != location.id && it.category == location.category }
            .shuffled()
            .take(5)
        val questions = listOf(location) + neighbors
        _uiState.update {
            it.copy(
                selectedTab = AppTab.PRACTICE,
                practiceSession = PracticeSessionState(
                    title = "${location.category.shortName} Quick Drill",
                    questions = questions
                ),
                mapResetNonce = it.mapResetNonce + 1
            )
        }
    }

    fun placeDraftMark(point: MapPoint) {
        _uiState.update { state ->
            val session = state.practiceSession ?: return@update state
            if (session.currentAttempt != null || session.isFinished) return@update state
            state.copy(practiceSession = session.copy(draftPoint = point))
        }
    }

    fun revealHint() {
        _uiState.update { state ->
            val session = state.practiceSession ?: return@update state
            state.copy(practiceSession = session.copy(hintRevealed = true))
        }
    }

    fun confirmCurrentMark() {
        _uiState.update { state ->
            val session = state.practiceSession ?: return@update state
            val target = session.currentQuestion ?: return@update state
            val tapped = session.draftPoint ?: return@update state
            if (session.currentAttempt != null) return@update state

            val strict = state.preferences.strictExaminerMode
            val attempt = evaluateMark(target, tapped, strict)
            state.copy(
                practiceSession = session.copy(
                    currentAttempt = attempt,
                    completedAttempts = session.completedAttempts + attempt
                )
            )
        }
    }

    fun nextPracticeQuestion() {
        _uiState.update { state ->
            val session = state.practiceSession ?: return@update state
            val nextIdx = session.currentIndex + 1
            if (nextIdx >= session.questions.size) {
                state.copy(
                    practiceSession = session.copy(
                        isFinished = true,
                        draftPoint = null,
                        currentAttempt = null
                    )
                )
            } else {
                val mapChanged = session.questions[nextIdx].mapType != session.activeMapType
                state.copy(
                    practiceSession = session.copy(
                        currentIndex = nextIdx,
                        draftPoint = null,
                        currentAttempt = null,
                        hintRevealed = false
                    ),
                    mapResetNonce = if (mapChanged) state.mapResetNonce + 1 else state.mapResetNonce
                )
            }
        }
    }

    fun retryMissedFromSession() {
        val session = _uiState.value.practiceSession ?: return
        val missedOrClose = session.completedAttempts
            .filter { it.grade != MarkGrade.EXACT }
            .map { it.location }
        if (missedOrClose.isEmpty()) return
        _uiState.update {
            it.copy(
                practiceSession = PracticeSessionState(
                    title = "Retry Missed (${missedOrClose.size})",
                    questions = missedOrClose
                ),
                mapResetNonce = it.mapResetNonce + 1
            )
        }
    }

    fun exitPracticeSession() {
        _uiState.update { it.copy(practiceSession = null) }
    }

    fun toggleBookmark(locationId: String) {
        viewModelScope.launch { prefsRepo.toggleBookmark(locationId) }
    }

    fun setStrictMode(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setStrictMode(enabled) }
    }

    fun setHintsEnabled(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setHintsEnabled(enabled) }
    }

    fun toggleAtlasLabels() {
        val current = _uiState.value.preferences.showLabelsOnAtlas
        viewModelScope.launch { prefsRepo.setShowLabels(!current) }
    }

    companion object {
        // Aspect ratios of bundled official O/L maps (width / height)
        const val SRI_LANKA_ASPECT = 1000f / 1488f
        const val WORLD_ASPECT = 1400f / 884f

        fun aspectCorrectedDistance(a: MapPoint, b: MapPoint, mapType: MapType): Float {
            val aspect = if (mapType == MapType.SRI_LANKA) SRI_LANKA_ASPECT else WORLD_ASPECT
            val dx = (a.x - b.x) * aspect
            val dy = (a.y - b.y)
            return hypot(dx, dy)
        }

        private fun pointToSegmentDistance(
            p: MapPoint,
            v: MapPoint,
            w: MapPoint,
            aspect: Float
        ): Float {
            val px = p.x * aspect
            val py = p.y
            val vx = v.x * aspect
            val vy = v.y
            val wx = w.x * aspect
            val wy = w.y
            val dx = wx - vx
            val dy = wy - vy
            val lenSq = dx * dx + dy * dy
            if (lenSq == 0f) return hypot(px - vx, py - vy)
            val t = (((px - vx) * dx + (py - vy) * dy) / lenSq).coerceIn(0f, 1f)
            val projX = vx + t * dx
            val projY = vy + t * dy
            return hypot(px - projX, py - projY)
        }

        fun distanceToLocation(p: MapPoint, location: MapLocation): Float {
            val aspect = if (location.mapType == MapType.SRI_LANKA) SRI_LANKA_ASPECT else WORLD_ASPECT
            if (location.pathPoints.size >= 2) {
                var best = Float.MAX_VALUE
                for (i in 0 until location.pathPoints.lastIndex) {
                    val d = pointToSegmentDistance(
                        p,
                        location.pathPoints[i],
                        location.pathPoints[i + 1],
                        aspect
                    )
                    best = min(best, d)
                }
                return best
            }
            return aspectCorrectedDistance(p, location.point, location.mapType)
        }

        fun evaluateMark(
            target: MapLocation,
            tapped: MapPoint,
            strictMode: Boolean
        ): MarkingAttempt {
            val dist = distanceToLocation(tapped, target)
            val multiplier = if (strictMode) 0.72f else 1.0f
            val exactThreshold = target.hitRadius * multiplier
            val closeThreshold = exactThreshold * 1.65f
            val grade = when {
                dist <= exactThreshold -> MarkGrade.EXACT
                dist <= closeThreshold -> MarkGrade.CLOSE
                else -> MarkGrade.MISSED
            }
            return MarkingAttempt(
                location = target,
                tappedPoint = tapped,
                normalizedDistance = dist,
                grade = grade
            )
        }
    }
}
