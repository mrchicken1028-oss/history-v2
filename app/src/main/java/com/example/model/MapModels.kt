package com.example.model

enum class MapType {
    SRI_LANKA,
    WORLD
}

enum class PlaceCategory(
    val displayName: String,
    val shortName: String,
    val mapType: MapType
) {
    // Sri Lanka O/L History Categories
    RIVERS("Major Rivers", "Rivers", MapType.SRI_LANKA),
    ANCIENT_TANKS("Ancient Tanks & Reservoirs", "Tanks", MapType.SRI_LANKA),
    KINGDOMS("Kingdoms & Capitals", "Kingdoms", MapType.SRI_LANKA),
    ANCIENT_PORTS("Ancient & Colonial Ports", "Ports", MapType.SRI_LANKA),
    HISTORICAL_SITES("Historical & Sacred Sites", "Sites", MapType.SRI_LANKA),

    // World O/L History Categories
    EUROPE_POWERS("Europe & Powers", "Europe", MapType.WORLD),
    SEAS_STRAITS("Seas, Straits & Canals", "Waters", MapType.WORLD),
    TRADE_PORTS("Trade Centres & Ports", "Ports", MapType.WORLD),
    ASIA_COLONIAL("Asia & Middle East", "Asia", MapType.WORLD),
    WORLD_WARS("World Wars & Modern", "Wars", MapType.WORLD)
}

data class MapPoint(
    val x: Float,
    val y: Float
)

data class MapLocation(
    val id: String,
    val name: String,
    val alternateNames: List<String> = emptyList(),
    val mapType: MapType,
    val category: PlaceCategory,
    val grade: String,
    val point: MapPoint,
    val pathPoints: List<MapPoint> = emptyList(),
    val hitRadius: Float = 0.048f,
    val examAnchorTip: String,
    val historicalNote: String,
    val pastPaperYears: List<Int> = emptyList()
) {
    val isLinearFeature: Boolean get() = pathPoints.size >= 2
    val frequencyCount: Int get() = pastPaperYears.size
    val displayTitle: String
        get() = if (alternateNames.isNotEmpty()) "$name (${alternateNames.first()})" else name
}

data class PastPaperSet(
    val year: Int,
    val label: String,
    val sriLankaIds: List<String>,
    val worldIds: List<String>,
    val focusSummary: String
)

enum class DrillMode {
    FULL_OL_MOCK,
    SRI_LANKA_HIGH_FREQ,
    SRI_LANKA_RIVERS_TANKS,
    SRI_LANKA_KINGDOMS,
    SRI_LANKA_PORTS_SITES,
    WORLD_HIGH_FREQ,
    WORLD_EUROPE_WARS,
    WORLD_SEAS_TRADE,
    BOOKMARKED_ONLY,
    PAST_PAPER_SL,
    PAST_PAPER_WORLD,
    CUSTOM_RETRY
}

data class PracticeDrillCard(
    val mode: DrillMode,
    val title: String,
    val subtitle: String,
    val mapLabel: String,
    val questionCountLabel: String,
    val isFeatured: Boolean = false
)

enum class MarkGrade {
    EXACT,
    CLOSE,
    MISSED
}

data class MarkingAttempt(
    val location: MapLocation,
    val tappedPoint: MapPoint,
    val normalizedDistance: Float,
    val grade: MarkGrade
)

data class MarkingRule(
    val number: String,
    val title: String,
    val detail: String
)

data class SyllabusUnit(
    val grade: String,
    val unitTitle: String,
    val mapType: MapType,
    val locationIds: List<String>
)
