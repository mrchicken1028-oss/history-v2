package com.example.data

import com.example.model.DrillMode
import com.example.model.MapLocation
import com.example.model.MapType
import com.example.model.MarkingRule
import com.example.model.PastPaperSet
import com.example.model.PlaceCategory
import com.example.model.PracticeDrillCard
import com.example.model.SyllabusUnit

object PastPapersRepository {

    val allLocations: List<MapLocation> = SriLankaLocations.all + WorldLocations.all

    private val locationById: Map<String, MapLocation> = allLocations.associateBy { it.id }

    fun getById(id: String): MapLocation? = locationById[id]

    fun getLocations(mapType: MapType): List<MapLocation> =
        when (mapType) {
            MapType.SRI_LANKA -> SriLankaLocations.all
            MapType.WORLD -> WorldLocations.all
        }

    fun getCategories(mapType: MapType): List<PlaceCategory> =
        PlaceCategory.entries.filter { it.mapType == mapType }

    /**
     * Authentic G.C.E. O/L History Paper II Question 1(a)(i) [12 Sri Lanka] & 1(a)(ii) [6 World]
     * curated from Department of Examinations past papers (2016–2024).
     */
    val pastPapers: List<PastPaperSet> = listOf(
        PastPaperSet(
            year = 2024,
            label = "G.C.E. O/L 2024",
            sriLankaIds = listOf(
                "sl_mahaweli", "sl_deduru_oya", "sl_kelani", "sl_nilwala",
                "sl_parakrama_samudra", "sl_kala_wewa", "sl_senanayake_samudra",
                "sl_polonnaruwa", "sl_dambadeniya", "sl_kandy", "sl_jaffna", "sl_godawaya"
            ),
            worldIds = listOf(
                "wd_britain", "wd_germany", "wd_suez_canal",
                "wd_constantinople", "wd_calicut", "wd_hiroshima"
            ),
            focusSummary = "Strong emphasis on rivers, Polonnaruwa & Dambadeniya capitals, Suez route & WWII Japan."
        ),
        PastPaperSet(
            year = 2023,
            label = "G.C.E. O/L 2023",
            sriLankaIds = listOf(
                "sl_malwathu", "sl_kala_oya", "sl_walawe", "sl_gal_oya",
                "sl_minneriya", "sl_yoda_wewa", "sl_anuradhapura", "sl_sigiriya",
                "sl_kotte", "sl_trincomalee", "sl_jambukolapattana", "sl_batticaloa"
            ),
            worldIds = listOf(
                "wd_portugal", "wd_france", "wd_netherlands",
                "wd_mediterranean", "wd_goa", "wd_nagasaki"
            ),
            focusSummary = "Tests ancient northern ports (Jambukolapattana), Rajarata tanks, and European colonial homelands."
        ),
        PastPaperSet(
            year = 2022,
            label = "G.C.E. O/L 2022",
            sriLankaIds = listOf(
                "sl_mahaweli", "sl_kelani", "sl_yan_oya", "sl_parakrama_samudra",
                "sl_kantalai", "sl_nuwara_wewa", "sl_polonnaruwa", "sl_yapahuwa",
                "sl_kandy", "sl_sitawaka", "sl_mantota", "sl_galle"
            ),
            worldIds = listOf(
                "wd_britain", "wd_spain", "wd_germany",
                "wd_suez_canal", "wd_strait_of_malacca", "wd_constantinople"
            ),
            focusSummary = "Classic blend of medieval shifting capitals (Yapahuwa, Sitawaka) and maritime chokepoints."
        ),
        PastPaperSet(
            year = 2021,
            label = "G.C.E. O/L 2021",
            sriLankaIds = listOf(
                "sl_malwathu", "sl_deduru_oya", "sl_walawe", "sl_menik_ganga",
                "sl_minneriya", "sl_kala_wewa", "sl_padaviya", "sl_anuradhapura",
                "sl_dambadeniya", "sl_kandy", "sl_jaffna", "sl_godawaya"
            ),
            worldIds = listOf(
                "wd_portugal", "wd_netherlands", "wd_russia",
                "wd_suez_canal", "wd_madras", "wd_hiroshima"
            ),
            focusSummary = "Focuses on Ruhuna rivers (Walawe, Menik), Padaviya tank, Madras Presidency & WWII."
        ),
        PastPaperSet(
            year = 2020,
            label = "G.C.E. O/L 2020",
            sriLankaIds = listOf(
                "sl_mahaweli", "sl_kala_oya", "sl_kalu_ganga", "sl_nilwala",
                "sl_parakrama_samudra", "sl_yoda_wewa", "sl_senanayake_samudra",
                "sl_polonnaruwa", "sl_sigiriya", "sl_kotte", "sl_mantota", "sl_uva_wellassa"
            ),
            worldIds = listOf(
                "wd_britain", "wd_italy", "wd_venice",
                "wd_red_sea", "wd_calicut", "wd_batavia_spice"
            ),
            focusSummary = "Renaissance trade hubs (Venice, Red Sea, Calicut, Batavia) plus 1818 Uva-Wellassa."
        ),
        PastPaperSet(
            year = 2019,
            label = "G.C.E. O/L 2019",
            sriLankaIds = listOf(
                "sl_malwathu", "sl_kelani", "sl_walawe", "sl_gal_oya",
                "sl_minneriya", "sl_kala_wewa", "sl_anuradhapura", "sl_yapahuwa",
                "sl_kandy", "sl_magama", "sl_trincomalee", "sl_batticaloa"
            ),
            worldIds = listOf(
                "wd_portugal", "wd_france", "wd_rome",
                "wd_suez_canal", "wd_goa", "wd_japan"
            ),
            focusSummary = "Eastern ports (Trincomalee, Batticaloa), Magama/Ruhuna, and European/Asian powers."
        ),
        PastPaperSet(
            year = 2018,
            label = "G.C.E. O/L 2018",
            sriLankaIds = listOf(
                "sl_mahaweli", "sl_deduru_oya", "sl_yan_oya", "sl_parakrama_samudra",
                "sl_kantalai", "sl_yoda_wewa", "sl_polonnaruwa", "sl_dambadeniya",
                "sl_kotte", "sl_mantota", "sl_colombo", "sl_uva_wellassa"
            ),
            worldIds = listOf(
                "wd_britain", "wd_netherlands", "wd_italy",
                "wd_constantinople", "wd_strait_of_malacca", "wd_china"
            ),
            focusSummary = "Heavy dry-zone tank testing (Kantalai, Yoda Wewa) and Silk Road / spice straits."
        ),
        PastPaperSet(
            year = 2017,
            label = "G.C.E. O/L 2017",
            sriLankaIds = listOf(
                "sl_kala_oya", "sl_kelani", "sl_walawe", "sl_menik_ganga",
                "sl_minneriya", "sl_kala_wewa", "sl_padaviya", "sl_anuradhapura",
                "sl_sigiriya", "sl_kandy", "sl_trincomalee", "sl_galle"
            ),
            worldIds = listOf(
                "wd_portugal", "wd_germany", "wd_suez_canal",
                "wd_persian_gulf", "wd_calcutta", "wd_nagasaki"
            ),
            focusSummary = "Balanced Grade 10 ancient sites with British India (Calcutta) and WWII."
        ),
        PastPaperSet(
            year = 2016,
            label = "G.C.E. O/L 2016",
            sriLankaIds = listOf(
                "sl_mahaweli", "sl_malwathu", "sl_kalu_ganga", "sl_gal_oya",
                "sl_parakrama_samudra", "sl_kantalai", "sl_kala_wewa", "sl_anuradhapura",
                "sl_polonnaruwa", "sl_kotte", "sl_mantota", "sl_mihintale"
            ),
            worldIds = listOf(
                "wd_britain", "wd_france", "wd_russia",
                "wd_mediterranean", "wd_constantinople", "wd_calicut"
            ),
            focusSummary = "Core foundational O/L map set covering all flagship Rajarata & Renaissance landmarks."
        )
    )

    val practiceDrills: List<PracticeDrillCard> = listOf(
        PracticeDrillCard(
            mode = DrillMode.FULL_OL_MOCK,
            title = "Full O/L Paper Q1 (a) Mock",
            subtitle = "12 Sri Lanka + 6 World marks — exact exam structure",
            mapLabel = "18 Marks • Combined",
            questionCountLabel = "18 Places",
            isFeatured = true
        ),
        PracticeDrillCard(
            mode = DrillMode.SRI_LANKA_HIGH_FREQ,
            title = "Sri Lanka Top Repeated",
            subtitle = "Most frequently examined places from 2016–2024 papers",
            mapLabel = "Sri Lanka Q1(a)(i)",
            questionCountLabel = "12 Places"
        ),
        PracticeDrillCard(
            mode = DrillMode.WORLD_HIGH_FREQ,
            title = "World Top Repeated",
            subtitle = "Must-know straits, colonial powers, ports & WWII sites",
            mapLabel = "World Q1(a)(ii)",
            questionCountLabel = "10 Places"
        ),
        PracticeDrillCard(
            mode = DrillMode.SRI_LANKA_RIVERS_TANKS,
            title = "Rivers & Ancient Tanks",
            subtitle = "Mahaweli, Malwathu, Kala Wewa, Parakrama Samudra & more",
            mapLabel = "Sri Lanka Q1(a)(i)",
            questionCountLabel = "12 Places"
        ),
        PracticeDrillCard(
            mode = DrillMode.SRI_LANKA_KINGDOMS,
            title = "Ancient & Medieval Capitals",
            subtitle = "Anuradhapura to Kotte, Sitawaka, Jaffna & Kandy",
            mapLabel = "Sri Lanka Q1(a)(i)",
            questionCountLabel = "12 Places"
        ),
        PracticeDrillCard(
            mode = DrillMode.SRI_LANKA_PORTS_SITES,
            title = "Ports & Historical Sites",
            subtitle = "Mantota, Gokanna, Godawaya, Galle, Mihintale, Uva",
            mapLabel = "Sri Lanka Q1(a)(i)",
            questionCountLabel = "12 Places"
        ),
        PracticeDrillCard(
            mode = DrillMode.WORLD_EUROPE_WARS,
            title = "Europe, Renaissance & Wars",
            subtitle = "Britain, Portugal, France, Germany, Italy, Russia, Japan",
            mapLabel = "World Q1(a)(ii)",
            questionCountLabel = "10 Places"
        ),
        PracticeDrillCard(
            mode = DrillMode.WORLD_SEAS_TRADE,
            title = "Seas, Straits & Spice Trade",
            subtitle = "Suez Canal, Malacca, Constantinople, Calicut, Goa, Madras",
            mapLabel = "World Q1(a)(ii)",
            questionCountLabel = "10 Places"
        )
    )

    val markingRules: List<MarkingRule> = listOf(
        MarkingRule(
            number = "01",
            title = "Mark Cities & Ports with a Crisp Dot",
            detail = "Place a clear dot (•) on the exact coastal or inland spot—never draw a giant circle or tick that covers half a province."
        ),
        MarkingRule(
            number = "02",
            title = "Trace Rivers & Indicate Flow",
            detail = "For rivers like Mahaweli Ganga or Walawe Ganga, trace neatly over the printed river line and write the name parallel along it."
        ),
        MarkingRule(
            number = "03",
            title = "Use Coastal Tank Outlines as Anchors",
            detail = "The O/L Sri Lanka sheet already prints key tanks (Yoda Wewa, Kantalai, Minneriya, Parakrama Samudra, Nuwara Wewa). Use them as reference beacons for nearby capitals."
        ),
        MarkingRule(
            number = "04",
            title = "Use Clean Horizontal Labels & Pointer Lines",
            detail = "When marking crowded coastal areas (Colombo, Kotte, Sitawaka, or Calicut, Goa, Madras), draw a neat straight arrow into the sea and print the name clearly."
        ),
        MarkingRule(
            number = "05",
            title = "Shade or Bracket Seas & Straits Clearly",
            detail = "For Strait of Malacca, Suez Canal, or Strait of Gibraltar, place your arrow tip precisely inside the narrow channel—not on the adjoining continent."
        )
    )

    val syllabusUnits: List<SyllabusUnit> = listOf(
        SyllabusUnit(
            grade = "Grade 10 • Unit 2–4",
            unitTitle = "Rajarata Hydraulic Civilization & Ancient Ports",
            mapType = MapType.SRI_LANKA,
            locationIds = listOf(
                "sl_anuradhapura", "sl_mihintale", "sl_malwathu", "sl_kala_wewa",
                "sl_minneriya", "sl_yoda_wewa", "sl_mantota", "sl_jambukolapattana", "sl_godawaya"
            )
        ),
        SyllabusUnit(
            grade = "Grade 10 • Unit 5–6",
            unitTitle = "Polonnaruwa & Drift to the Southwest",
            mapType = MapType.SRI_LANKA,
            locationIds = listOf(
                "sl_polonnaruwa", "sl_parakrama_samudra", "sl_mahaweli", "sl_sigiriya",
                "sl_dambadeniya", "sl_yapahuwa", "sl_kurunegala", "sl_gampola", "sl_kotte", "sl_jaffna"
            )
        ),
        SyllabusUnit(
            grade = "Grade 10–11 • Colonial Era",
            unitTitle = "Kandyan Kingdom, Colonial Forts & Rebellions",
            mapType = MapType.SRI_LANKA,
            locationIds = listOf(
                "sl_kandy", "sl_sitawaka", "sl_colombo", "sl_galle",
                "sl_trincomalee", "sl_batticaloa", "sl_negombo", "sl_puttalam", "sl_uva_wellassa"
            )
        ),
        SyllabusUnit(
            grade = "Grade 10 • World History",
            unitTitle = "Renaissance, Fall of Constantinople & Explorations",
            mapType = MapType.WORLD,
            locationIds = listOf(
                "wd_italy", "wd_venice", "wd_rome", "wd_greece",
                "wd_constantinople", "wd_portugal", "wd_spain", "wd_calicut", "wd_goa", "wd_malacca"
            )
        ),
        SyllabusUnit(
            grade = "Grade 11 • World History",
            unitTitle = "Industrial Revolution, Colonialism & World Wars",
            mapType = MapType.WORLD,
            locationIds = listOf(
                "wd_britain", "wd_london", "wd_france", "wd_netherlands", "wd_germany",
                "wd_russia", "wd_suez_canal", "wd_madras", "wd_calcutta", "wd_japan", "wd_hiroshima", "wd_nagasaki"
            )
        )
    )

    fun buildDrillQuestions(mode: DrillMode, bookmarkedIds: Set<String>, paperYear: Int? = null): List<MapLocation> {
        return when (mode) {
            DrillMode.FULL_OL_MOCK -> {
                val sl = SriLankaLocations.all.shuffled().take(12)
                val wd = WorldLocations.all.shuffled().take(6)
                sl + wd
            }
            DrillMode.SRI_LANKA_HIGH_FREQ -> {
                SriLankaLocations.all
                    .sortedByDescending { it.frequencyCount }
                    .take(18)
                    .shuffled()
                    .take(12)
            }
            DrillMode.WORLD_HIGH_FREQ -> {
                WorldLocations.all
                    .sortedByDescending { it.frequencyCount }
                    .take(16)
                    .shuffled()
                    .take(10)
            }
            DrillMode.SRI_LANKA_RIVERS_TANKS -> {
                SriLankaLocations.all
                    .filter { it.category == PlaceCategory.RIVERS || it.category == PlaceCategory.ANCIENT_TANKS }
                    .shuffled()
                    .take(12)
            }
            DrillMode.SRI_LANKA_KINGDOMS -> {
                SriLankaLocations.all
                    .filter { it.category == PlaceCategory.KINGDOMS }
                    .shuffled()
                    .take(12)
            }
            DrillMode.SRI_LANKA_PORTS_SITES -> {
                SriLankaLocations.all
                    .filter { it.category == PlaceCategory.ANCIENT_PORTS || it.category == PlaceCategory.HISTORICAL_SITES }
                    .shuffled()
                    .take(12)
            }
            DrillMode.WORLD_EUROPE_WARS -> {
                WorldLocations.all
                    .filter { it.category == PlaceCategory.EUROPE_POWERS || it.category == PlaceCategory.WORLD_WARS }
                    .shuffled()
                    .take(10)
            }
            DrillMode.WORLD_SEAS_TRADE -> {
                WorldLocations.all
                    .filter { it.category == PlaceCategory.SEAS_STRAITS || it.category == PlaceCategory.TRADE_PORTS }
                    .shuffled()
                    .take(10)
            }
            DrillMode.BOOKMARKED_ONLY -> {
                val matched = allLocations.filter { it.id in bookmarkedIds }
                if (matched.isNotEmpty()) matched.shuffled() else SriLankaLocations.all.take(8)
            }
            DrillMode.PAST_PAPER_SL -> {
                val paper = pastPapers.firstOrNull { it.year == paperYear } ?: pastPapers.first()
                paper.sriLankaIds.mapNotNull { getById(it) }
            }
            DrillMode.PAST_PAPER_WORLD -> {
                val paper = pastPapers.firstOrNull { it.year == paperYear } ?: pastPapers.first()
                paper.worldIds.mapNotNull { getById(it) }
            }
            DrillMode.CUSTOM_RETRY -> emptyList()
        }
    }
}
