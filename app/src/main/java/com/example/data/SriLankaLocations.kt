package com.example.data

import com.example.model.MapLocation
import com.example.model.MapPoint
import com.example.model.MapType
import com.example.model.PlaceCategory

/**
 * Calibrated directly against the official G.C.E. O/L History Q1(a)(i) Sri Lanka outline map
 * (drawable-nodpi/map_sri_lanka_ol.png). Coordinates are normalized (0f..1f).
 */
object SriLankaLocations {
    val all: List<MapLocation> = listOf(
        // ==================== MAJOR RIVERS ====================
        MapLocation(
            id = "sl_mahaweli",
            name = "Mahaweli Ganga",
            mapType = MapType.SRI_LANKA,
            category = PlaceCategory.RIVERS,
            grade = "Grade 10 & 11",
            point = MapPoint(0.578f, 0.545f),
            pathPoints = listOf(
                MapPoint(0.400f, 0.742f),
                MapPoint(0.415f, 0.680f),
                MapPoint(0.445f, 0.635f),
                MapPoint(0.515f, 0.630f),
                MapPoint(0.572f, 0.642f),
                MapPoint(0.585f, 0.545f),
                MapPoint(0.612f, 0.478f),
                MapPoint(0.635f, 0.425f),
                MapPoint(0.655f, 0.388f)
            ),
            hitRadius = 0.042f,
            examAnchorTip = "Longest river in Sri Lanka: loops around Kandy in the center, runs north past Polonnaruwa, and enters Koddiyar Bay (Trincomalee).",
            historicalNote = "Lifeblood of ancient Polonnaruwa irrigation (Minipe & Elahera canals) and the modern Mahaweli Development Project.",
            pastPaperYears = listOf(2016, 2018, 2020, 2022, 2024)
        ),
        MapLocation(
            id = "sl_malwathu",
            name = "Malwathu Oya",
            alternateNames = listOf("Aruvi Aru"),
            mapType = MapType.SRI_LANKA,
            category = PlaceCategory.RIVERS,
            grade = "Grade 10",
            point = MapPoint(0.285f, 0.335f),
            pathPoints = listOf(
                MapPoint(0.385f, 0.412f),
                MapPoint(0.340f, 0.375f),
                MapPoint(0.295f, 0.335f),
                MapPoint(0.240f, 0.295f),
                MapPoint(0.180f, 0.275f)
            ),
            hitRadius = 0.042f,
            examAnchorTip = "Flows northwest past the Anuradhapura twin tanks and meets the sea just south of Mannar Island.",
            historicalNote = "Cradle of Anuradhapura civilization; Prince Vijaya's followers founded Anuradhagama along its banks.",
            pastPaperYears = listOf(2016, 2019, 2021, 2023)
        ),
        MapLocation(
            id = "sl_kala_oya",
            name = "Kala Oya",
            mapType = MapType.SRI_LANKA,
            category = PlaceCategory.RIVERS,
            grade = "Grade 10",
            point = MapPoint(0.275f, 0.430f),
            pathPoints = listOf(
                MapPoint(0.412f, 0.482f),
                MapPoint(0.345f, 0.450f),
                MapPoint(0.270f, 0.428f),
                MapPoint(0.195f, 0.408f),
                MapPoint(0.145f, 0.398f)
            ),
            hitRadius = 0.042f,
            examAnchorTip = "Flows west-northwest from Kala Wewa and enters the sea just above the Puttalam peninsula.",
            historicalNote = "King Dhatusena dammed Kala Oya to build Kala Wewa, feeding Anuradhapura via the 54-mile Yoda Ela.",
            pastPaperYears = listOf(2017, 2020, 2023)
        ),
        MapLocation(
            id = "sl_deduru_oya",
            name = "Deduru Oya",
            mapType = MapType.SRI_LANKA,
            category = PlaceCategory.RIVERS,
            grade = "Grade 10",
            point = MapPoint(0.245f, 0.558f),
            pathPoints = listOf(
                MapPoint(0.388f, 0.562f),
                MapPoint(0.315f, 0.555f),
                MapPoint(0.245f, 0.552f),
                MapPoint(0.180f, 0.558f),
                MapPoint(0.128f, 0.578f)
            ),
            hitRadius = 0.042f,
            examAnchorTip = "Major west-flowing river curving just south of Yapahuwa and reaching the coast at Chilaw.",
            historicalNote = "King Parakramabahu I built major anicuts (Kotthabaddha & Sukara Nijjhara) across Deduru Oya while ruling Dakkhinadesa.",
            pastPaperYears = listOf(2018, 2021, 2024)
        ),
        MapLocation(
            id = "sl_kelani",
            name = "Kelani Ganga",
            mapType = MapType.SRI_LANKA,
            category = PlaceCategory.RIVERS,
            grade = "Grade 10 & 11",
            point = MapPoint(0.240f, 0.728f),
            pathPoints = listOf(
                MapPoint(0.382f, 0.752f),
                MapPoint(0.325f, 0.735f),
                MapPoint(0.260f, 0.722f),
                MapPoint(0.195f, 0.732f),
                MapPoint(0.146f, 0.736f)
            ),
            hitRadius = 0.042f,
            examAnchorTip = "Flows west from the Central Highlands and enters the Indian Ocean right at Colombo.",
            historicalNote = "Vital trade river for the Kotte and Sitawaka kingdoms and historic site of Kelaniya.",
            pastPaperYears = listOf(2017, 2019, 2022, 2024)
        ),
        MapLocation(
            id = "sl_kalu_ganga",
            name = "Kalu Ganga",
            mapType = MapType.SRI_LANKA,
            category = PlaceCategory.RIVERS,
            grade = "Grade 10 & 11",
            point = MapPoint(0.255f, 0.818f),
            pathPoints = listOf(
                MapPoint(0.370f, 0.795f),
                MapPoint(0.315f, 0.808f),
                MapPoint(0.250f, 0.822f),
                MapPoint(0.175f, 0.824f)
            ),
            hitRadius = 0.042f,
            examAnchorTip = "First major river south of Kelani Ganga; flows past Ratnapura and reaches the sea at Kalutara.",
            historicalNote = "Key wet-zone gem-bearing basin and strategic frontier during Portuguese and Dutch colonial eras.",
            pastPaperYears = listOf(2016, 2020)
        ),
        MapLocation(
            id = "sl_walawe",
            name = "Walawe Ganga",
            mapType = MapType.SRI_LANKA,
            category = PlaceCategory.RIVERS,
            grade = "Grade 10 & 11",
            point = MapPoint(0.530f, 0.875f),
            pathPoints = listOf(
                MapPoint(0.452f, 0.790f),
                MapPoint(0.488f, 0.835f),
                MapPoint(0.525f, 0.880f),
                MapPoint(0.558f, 0.922f),
                MapPoint(0.580f, 0.952f)
            ),
            hitRadius = 0.042f,
            examAnchorTip = "Flows southeast down the southern plains and reaches the south coast at Ambalantota / Godawaya.",
            historicalNote = "Formed the western boundary of ancient Ruhuna; Godawaya at its mouth was a major Silk Road port.",
            pastPaperYears = listOf(2017, 2019, 2021, 2023)
        ),
        MapLocation(
            id = "sl_yan_oya",
            name = "Yan Oya",
            mapType = MapType.SRI_LANKA,
            category = PlaceCategory.RIVERS,
            grade = "Grade 10",
            point = MapPoint(0.515f, 0.345f),
            pathPoints = listOf(
                MapPoint(0.485f, 0.432f),
                MapPoint(0.495f, 0.375f),
                MapPoint(0.530f, 0.315f),
                MapPoint(0.585f, 0.252f)
            ),
            hitRadius = 0.042f,
            examAnchorTip = "Runs northeast between Anuradhapura and Trincomalee, exiting north of Trincomalee Bay.",
            historicalNote = "Supported early dry-zone Rajarata settlements and tank-cascade agriculture in the northeast.",
            pastPaperYears = listOf(2018, 2022)
        ),
        MapLocation(
            id = "sl_gal_oya",
            name = "Gal Oya",
            mapType = MapType.SRI_LANKA,
            category = PlaceCategory.RIVERS,
            grade = "Grade 11",
            point = MapPoint(0.795f, 0.675f),
            pathPoints = listOf(
                MapPoint(0.685f, 0.718f),
                MapPoint(0.745f, 0.682f),
                MapPoint(0.810f, 0.665f),
                MapPoint(0.872f, 0.652f)
            ),
            hitRadius = 0.042f,
            examAnchorTip = "East-flowing river on the lower east coast with the branching Senanayake Samudra reservoir in its middle.",
            historicalNote = "Site of Sri Lanka's first post-independence multipurpose irrigation & colonization scheme (1949) under D. S. Senanayake.",
            pastPaperYears = listOf(2016, 2019, 2023)
        ),
        MapLocation(
            id = "sl_nilwala",
            name = "Nilwala Ganga",
            mapType = MapType.SRI_LANKA,
            category = PlaceCategory.RIVERS,
            grade = "Grade 10",
            point = MapPoint(0.388f, 0.930f),
            pathPoints = listOf(
                MapPoint(0.365f, 0.885f),
                MapPoint(0.388f, 0.928f),
                MapPoint(0.395f, 0.974f)
            ),
            hitRadius = 0.040f,
            examAnchorTip = "Short southern river entering the ocean directly at Matara near the southernmost tip of Sri Lanka.",
            historicalNote = "Fertile southern valley around Matara, an important literary and Dutch-era administrative hub.",
            pastPaperYears = listOf(2020, 2024)
        ),
        MapLocation(
            id = "sl_menik_ganga",
            name = "Menik Ganga",
            mapType = MapType.SRI_LANKA,
            category = PlaceCategory.RIVERS,
            grade = "Grade 10",
            point = MapPoint(0.710f, 0.858f),
            pathPoints = listOf(
                MapPoint(0.655f, 0.778f),
                MapPoint(0.695f, 0.848f),
                MapPoint(0.735f, 0.878f),
                MapPoint(0.768f, 0.892f)
            ),
            hitRadius = 0.042f,
            examAnchorTip = "Southeast river flowing past Kataragama toward the Yala coastline.",
            historicalNote = "Sacred river of Ruhuna linked with ancient Kataragama (Kajaragama) Kshatriyas.",
            pastPaperYears = listOf(2017, 2021)
        ),

        // ==================== ANCIENT TANKS & RESERVOIRS ====================
        MapLocation(
            id = "sl_parakrama_samudra",
            name = "Parakrama Samudra",
            mapType = MapType.SRI_LANKA,
            category = PlaceCategory.ANCIENT_TANKS,
            grade = "Grade 10",
            point = MapPoint(0.568f, 0.500f),
            hitRadius = 0.046f,
            examAnchorTip = "The bottom-most of the three clearly drawn tanks running north-south near the Mahaweli bend (Polonnaruwa).",
            historicalNote = "Built by King Parakramabahu I (1153–1186) by uniting Topa Wewa, Eramudu Wewa, and Dumbutulu Wewa.",
            pastPaperYears = listOf(2016, 2018, 2020, 2022, 2024)
        ),
        MapLocation(
            id = "sl_minneriya",
            name = "Minneriya Wewa",
            mapType = MapType.SRI_LANKA,
            category = PlaceCategory.ANCIENT_TANKS,
            grade = "Grade 10",
            point = MapPoint(0.534f, 0.469f),
            hitRadius = 0.046f,
            examAnchorTip = "Clearly drawn tank polygon just northwest of Parakrama Samudra and below Kaudulla/Kantalai.",
            historicalNote = "Constructed by King Mahasen (276–303 AD), who was later venerated as 'Minneri Deviyo' for his irrigation genius.",
            pastPaperYears = listOf(2017, 2019, 2021, 2023)
        ),
        MapLocation(
            id = "sl_kantalai",
            name = "Kantalai Wewa",
            alternateNames = listOf("Gantalawa"),
            mapType = MapType.SRI_LANKA,
            category = PlaceCategory.ANCIENT_TANKS,
            grade = "Grade 10",
            point = MapPoint(0.573f, 0.384f),
            hitRadius = 0.046f,
            examAnchorTip = "The elongated oval tank drawn directly inland (west) of Trincomalee Bay.",
            historicalNote = "Built by King Aggabodhi II and later expanded by King Vijayabahu I and Parakramabahu I.",
            pastPaperYears = listOf(2016, 2018, 2022)
        ),
        MapLocation(
            id = "sl_kala_wewa",
            name = "Kala Wewa",
            mapType = MapType.SRI_LANKA,
            category = PlaceCategory.ANCIENT_TANKS,
            grade = "Grade 10",
            point = MapPoint(0.410f, 0.476f),
            hitRadius = 0.048f,
            examAnchorTip = "Located at the upper headwaters fork of the Kala Oya, southwest of Minneriya and south of Anuradhapura.",
            historicalNote = "Masterpiece of King Dhatusena (459–477 AD), connected to Tissa Wewa via the gentle-gradient Jaya Ganga (Yoda Ela).",
            pastPaperYears = listOf(2016, 2017, 2019, 2021, 2024)
        ),
        MapLocation(
            id = "sl_yoda_wewa",
            name = "Giant's Tank",
            alternateNames = listOf("Yoda Wewa"),
            mapType = MapType.SRI_LANKA,
            category = PlaceCategory.ANCIENT_TANKS,
            grade = "Grade 10",
            point = MapPoint(0.215f, 0.256f),
            hitRadius = 0.046f,
            examAnchorTip = "The isolated tank polygon drawn right on the northwest mainland just southeast of Mannar Island.",
            historicalNote = "Built by King Dhatusena to irrigate the arid Mannar rice bowl using water diverted from Malwathu Oya.",
            pastPaperYears = listOf(2018, 2020, 2023)
        ),
        MapLocation(
            id = "sl_padaviya",
            name = "Padaviya Wewa",
            mapType = MapType.SRI_LANKA,
            category = PlaceCategory.ANCIENT_TANKS,
            grade = "Grade 10",
            point = MapPoint(0.485f, 0.278f),
            hitRadius = 0.048f,
            examAnchorTip = "In the upper northeast dry zone on Ma Oya, north of Yan Oya and northeast of Anuradhapura.",
            historicalNote = "Major ancient Rajarata tank expanded by King Moggallana II and renovated by King Parakramabahu I.",
            pastPaperYears = listOf(2017, 2021)
        ),
        MapLocation(
            id = "sl_nuwara_wewa",
            name = "Nuwara Wewa / Tissa Wewa",
            alternateNames = listOf("Anuradhapura Tanks"),
            mapType = MapType.SRI_LANKA,
            category = PlaceCategory.ANCIENT_TANKS,
            grade = "Grade 10",
            point = MapPoint(0.350f, 0.390f),
            hitRadius = 0.046f,
            examAnchorTip = "Look for the pair of twin tank circles drawn side-by-side right at Anuradhapura along the Malwathu Oya.",
            historicalNote = "Tissa Wewa (King Devanampiyatissa) and Nuwara Wewa (King Vattagamini Abhaya) sustained the sacred city of Anuradhapura.",
            pastPaperYears = listOf(2019, 2022)
        ),
        MapLocation(
            id = "sl_senanayake_samudra",
            name = "Senanayake Samudra",
            alternateNames = listOf("Inginiyagala"),
            mapType = MapType.SRI_LANKA,
            category = PlaceCategory.ANCIENT_TANKS,
            grade = "Grade 11",
            point = MapPoint(0.748f, 0.682f),
            hitRadius = 0.048f,
            examAnchorTip = "Look for the jagged, branching reservoir shape midway along Gal Oya in the eastern plains.",
            historicalNote = "Largest reservoir in Sri Lanka, constructed under the Gal Oya Development Scheme (1949–1953).",
            pastPaperYears = listOf(2017, 2020, 2024)
        ),

        // ==================== KINGDOMS & CAPITALS ====================
        MapLocation(
            id = "sl_anuradhapura",
            name = "Anuradhapura",
            mapType = MapType.SRI_LANKA,
            category = PlaceCategory.KINGDOMS,
            grade = "Grade 10",
            point = MapPoint(0.340f, 0.388f),
            hitRadius = 0.048f,
            examAnchorTip = "Right at the twin tank circles on the middle stretch of Malwathu Oya in North Central Rajarata.",
            historicalNote = "First and longest-lasting kingdom of Sri Lanka (377 BC – 1017 AD), founded by King Pandukabhaya.",
            pastPaperYears = listOf(2016, 2017, 2019, 2021, 2023)
        ),
        MapLocation(
            id = "sl_polonnaruwa",
            name = "Polonnaruwa",
            mapType = MapType.SRI_LANKA,
            category = PlaceCategory.KINGDOMS,
            grade = "Grade 10",
            point = MapPoint(0.580f, 0.494f),
            hitRadius = 0.048f,
            examAnchorTip = "Immediately east of Parakrama Samudra and just west of the Mahaweli Ganga.",
            historicalNote = "Capital under Vijayabahu I, Parakramabahu I, and Nissankamalla after liberating Lanka from Chola rule.",
            pastPaperYears = listOf(2016, 2018, 2020, 2022, 2024)
        ),
        MapLocation(
            id = "sl_sigiriya",
            name = "Sigiriya",
            mapType = MapType.SRI_LANKA,
            category = PlaceCategory.KINGDOMS,
            grade = "Grade 10",
            point = MapPoint(0.478f, 0.486f),
            hitRadius = 0.048f,
            examAnchorTip = "Directly midway between Kala Wewa (left) and Minneriya/Parakrama Samudra (right).",
            historicalNote = "5th-century rock fortress and water-garden capital built by King Kashyapa I (477–495 AD).",
            pastPaperYears = listOf(2017, 2020, 2023)
        ),
        MapLocation(
            id = "sl_yapahuwa",
            name = "Yapahuwa",
            mapType = MapType.SRI_LANKA,
            category = PlaceCategory.KINGDOMS,
            grade = "Grade 10",
            point = MapPoint(0.312f, 0.518f),
            hitRadius = 0.048f,
            examAnchorTip = "Just north of the middle curve of Deduru Oya, southwest of Kala Wewa.",
            historicalNote = "Rock citadel capital established by King Bhuvanekabahu I (1272–1284); famed for its ornamental stone staircase.",
            pastPaperYears = listOf(2016, 2019, 2022)
        ),
        MapLocation(
            id = "sl_dambadeniya",
            name = "Dambadeniya",
            mapType = MapType.SRI_LANKA,
            category = PlaceCategory.KINGDOMS,
            grade = "Grade 10",
            point = MapPoint(0.248f, 0.628f),
            hitRadius = 0.048f,
            examAnchorTip = "Inland in the northwest wet-intermediate zone between Deduru Oya (north) and Maha Oya (south).",
            historicalNote = "Founded by King Vijayabahu III after Kalinga Magha's invasion; golden age of Sinhala prose under Parakramabahu II.",
            pastPaperYears = listOf(2018, 2021, 2024)
        ),
        MapLocation(
            id = "sl_kurunegala",
            name = "Kurunegala",
            mapType = MapType.SRI_LANKA,
            category = PlaceCategory.KINGDOMS,
            grade = "Grade 10",
            point = MapPoint(0.326f, 0.602f),
            hitRadius = 0.048f,
            examAnchorTip = "Just south of Deduru Oya and northeast of Dambadeniya.",
            historicalNote = "Capital under Bhuvanekabahu II and Parakramabahu IV (era of the Sinhala Jataka Potha translation).",
            pastPaperYears = listOf(2017, 2023)
        ),
        MapLocation(
            id = "sl_gampola",
            name = "Gampola",
            mapType = MapType.SRI_LANKA,
            category = PlaceCategory.KINGDOMS,
            grade = "Grade 10",
            point = MapPoint(0.408f, 0.684f),
            hitRadius = 0.048f,
            examAnchorTip = "On the upper Mahaweli Ganga, slightly southwest of Kandy.",
            historicalNote = "14th-century hill capital (Bhuvanekabahu IV & Vikramabahu III) famed for Lankatilaka and Gadaladeniya temples.",
            pastPaperYears = listOf(2016, 2020)
        ),
        MapLocation(
            id = "sl_kandy",
            name = "Kandy",
            alternateNames = listOf("Senkadagala"),
            mapType = MapType.SRI_LANKA,
            category = PlaceCategory.KINGDOMS,
            grade = "Grade 10 & 11",
            point = MapPoint(0.432f, 0.652f),
            hitRadius = 0.048f,
            examAnchorTip = "Nestled right inside the distinct U-shaped bend of the Mahaweli Ganga in the central hills.",
            historicalNote = "Last independent Sinhalese kingdom (founded by Sena Sammatha Vikramabahu; fell to the British via the 1815 Kandyan Convention).",
            pastPaperYears = listOf(2016, 2017, 2019, 2021, 2022, 2024)
        ),
        MapLocation(
            id = "sl_kotte",
            name = "Kotte",
            alternateNames = listOf("Sri Jayawardenepura"),
            mapType = MapType.SRI_LANKA,
            category = PlaceCategory.KINGDOMS,
            grade = "Grade 10 & 11",
            point = MapPoint(0.172f, 0.752f),
            hitRadius = 0.046f,
            examAnchorTip = "Immediately southeast (inland) of Colombo, just below the mouth of Kelani Ganga.",
            historicalNote = "Fortified by Alakeshvara; reached its peak under King Parakramabahu VI, the last king to unify all of Sri Lanka.",
            pastPaperYears = listOf(2016, 2018, 2020, 2023)
        ),
        MapLocation(
            id = "sl_sitawaka",
            name = "Sitawaka",
            alternateNames = listOf("Avissawella"),
            mapType = MapType.SRI_LANKA,
            category = PlaceCategory.KINGDOMS,
            grade = "Grade 10 & 11",
            point = MapPoint(0.278f, 0.735f),
            hitRadius = 0.048f,
            examAnchorTip = "Inland along the Kelani Ganga valley, east of Colombo and Kotte.",
            historicalNote = "Fierce anti-Portuguese kingdom led by Mayadunne and King Rajasinghe I (victor at the Battle of Mulleriyawa, 1562).",
            pastPaperYears = listOf(2017, 2019, 2022)
        ),
        MapLocation(
            id = "sl_raigama",
            name = "Raigama",
            mapType = MapType.SRI_LANKA,
            category = PlaceCategory.KINGDOMS,
            grade = "Grade 10",
            point = MapPoint(0.195f, 0.788f),
            hitRadius = 0.048f,
            examAnchorTip = "Just inland between the Kelani Ganga and Kalu Ganga on the southwest lowlands.",
            historicalNote = "Seat of the Alakeshvara family and briefly an independent kingdom under Raigam Bandara after the 1521 Vijayaba Kollaya.",
            pastPaperYears = listOf(2021)
        ),
        MapLocation(
            id = "sl_jaffna",
            name = "Jaffna",
            alternateNames = listOf("Nallur"),
            mapType = MapType.SRI_LANKA,
            category = PlaceCategory.KINGDOMS,
            grade = "Grade 10 & 11",
            point = MapPoint(0.205f, 0.056f),
            hitRadius = 0.048f,
            examAnchorTip = "On the southern shore of the Jaffna Peninsula at the far northern tip of Sri Lanka.",
            historicalNote = "Capital of the Aryachakravarti Kingdom of Jaffna (Nallur); later conquered by Prince Sapumal and the Portuguese (1619).",
            pastPaperYears = listOf(2016, 2018, 2021, 2024)
        ),
        MapLocation(
            id = "sl_magama",
            name = "Magama",
            alternateNames = listOf("Ruhuna / Tissamaharama"),
            mapType = MapType.SRI_LANKA,
            category = PlaceCategory.KINGDOMS,
            grade = "Grade 10",
            point = MapPoint(0.680f, 0.900f),
            hitRadius = 0.048f,
            examAnchorTip = "Near the mouth of Kirindi Oya in the deep southeast, slightly west of Menik Ganga.",
            historicalNote = "Ancient capital of the Kingdom of Ruhuna founded by Prince Mahanaga; homeland of King Kavan Tissa and Dutugemunu.",
            pastPaperYears = listOf(2017, 2019, 2022, 2024)
        ),

        // ==================== ANCIENT & COLONIAL PORTS ====================
        MapLocation(
            id = "sl_mantota",
            name = "Mantota",
            alternateNames = listOf("Mahatittha"),
            mapType = MapType.SRI_LANKA,
            category = PlaceCategory.ANCIENT_PORTS,
            grade = "Grade 10",
            point = MapPoint(0.175f, 0.242f),
            hitRadius = 0.048f,
            examAnchorTip = "On the northwest mainland coast directly facing Mannar Island, just north of Malwathu Oya mouth.",
            historicalNote = "Greatest international entrepot of the Anuradhapura era, connecting Sri Lanka to Rome, Persia, Arabia, and India.",
            pastPaperYears = listOf(2016, 2018, 2020, 2022, 2024)
        ),
        MapLocation(
            id = "sl_trincomalee",
            name = "Trincomalee",
            alternateNames = listOf("Gokanna"),
            mapType = MapType.SRI_LANKA,
            category = PlaceCategory.ANCIENT_PORTS,
            grade = "Grade 10 & 11",
            point = MapPoint(0.662f, 0.355f),
            hitRadius = 0.048f,
            examAnchorTip = "Look for the deep, prominent natural bay indentation on the northeast coast where Mahaweli Ganga empties.",
            historicalNote = "Known as Gokanna in ancient times; prized by the Dutch, French, and British for its strategic natural harbour.",
            pastPaperYears = listOf(2016, 2017, 2019, 2021, 2023)
        ),
        MapLocation(
            id = "sl_jambukolapattana",
            name = "Jambukolapattana",
            alternateNames = listOf("Dambakola Patuna"),
            mapType = MapType.SRI_LANKA,
            category = PlaceCategory.ANCIENT_PORTS,
            grade = "Grade 10",
            point = MapPoint(0.195f, 0.028f),
            hitRadius = 0.048f,
            examAnchorTip = "At the very top northern coastline of the Jaffna Peninsula.",
            historicalNote = "Ancient northern port where Sanghamitta Theri arrived from India carrying the sacred Sri Maha Bodhi sapling.",
            pastPaperYears = listOf(2017, 2020, 2023)
        ),
        MapLocation(
            id = "sl_godawaya",
            name = "Godawaya",
            mapType = MapType.SRI_LANKA,
            category = PlaceCategory.ANCIENT_PORTS,
            grade = "Grade 10",
            point = MapPoint(0.580f, 0.952f),
            hitRadius = 0.048f,
            examAnchorTip = "Right at the southern river mouth where Walawe Ganga enters the Indian Ocean.",
            historicalNote = "Ancient Ruhuna port famous for King Gajabahu I's customs-duty rock inscription and the oldest shipwreck in the Asia-Pacific.",
            pastPaperYears = listOf(2018, 2021, 2024)
        ),
        MapLocation(
            id = "sl_colombo",
            name = "Colombo",
            mapType = MapType.SRI_LANKA,
            category = PlaceCategory.ANCIENT_PORTS,
            grade = "Grade 10 & 11",
            point = MapPoint(0.145f, 0.742f),
            hitRadius = 0.046f,
            examAnchorTip = "On the west coast directly below the mouth of Kelani Ganga.",
            historicalNote = "Key Muslim spice-trade port that became the headquarters of Portuguese, Dutch, and British colonial rule.",
            pastPaperYears = listOf(2016, 2018, 2020, 2023)
        ),
        MapLocation(
            id = "sl_galle",
            name = "Galle",
            mapType = MapType.SRI_LANKA,
            category = PlaceCategory.ANCIENT_PORTS,
            grade = "Grade 10 & 11",
            point = MapPoint(0.264f, 0.952f),
            hitRadius = 0.046f,
            examAnchorTip = "On the curved southwest corner of the island, just southeast of the Gin Ganga mouth.",
            historicalNote = "Famed Silk Road port (Zheng He Trilingual Inscription) and major Portuguese/Dutch fortified harbour.",
            pastPaperYears = listOf(2017, 2019, 2022, 2024)
        ),
        MapLocation(
            id = "sl_batticaloa",
            name = "Batticaloa",
            alternateNames = listOf("Madakalapuwa"),
            mapType = MapType.SRI_LANKA,
            category = PlaceCategory.ANCIENT_PORTS,
            grade = "Grade 11",
            point = MapPoint(0.842f, 0.562f),
            hitRadius = 0.048f,
            examAnchorTip = "Along the narrow elongated lagoon drawn on the middle east coast.",
            historicalNote = "First Kandyan-linked port where Dutch Admiral Joris van Spilbergen landed in 1602 and where the 1638 Kandyan-Dutch treaty was signed.",
            pastPaperYears = listOf(2016, 2019, 2021, 2023)
        ),
        MapLocation(
            id = "sl_mannar",
            name = "Mannar",
            mapType = MapType.SRI_LANKA,
            category = PlaceCategory.ANCIENT_PORTS,
            grade = "Grade 10 & 11",
            point = MapPoint(0.140f, 0.218f),
            hitRadius = 0.048f,
            examAnchorTip = "The prominent elongated island jutting out to the northwest.",
            historicalNote = "Historic pearl-fishery hub and Portuguese/Dutch fort controlling the sea passage to South India.",
            pastPaperYears = listOf(2018, 2022)
        ),
        MapLocation(
            id = "sl_puttalam",
            name = "Puttalam",
            mapType = MapType.SRI_LANKA,
            category = PlaceCategory.ANCIENT_PORTS,
            grade = "Grade 10 & 11",
            point = MapPoint(0.122f, 0.482f),
            hitRadius = 0.046f,
            examAnchorTip = "On the inner shore of the large Puttalam Lagoon on the northwest coast.",
            historicalNote = "Major salt-producing port vital to the Kandyan Kingdom's trade before the Dutch closed its coastal outlets.",
            pastPaperYears = listOf(2017, 2020)
        ),
        MapLocation(
            id = "sl_negombo",
            name = "Negombo",
            mapType = MapType.SRI_LANKA,
            category = PlaceCategory.ANCIENT_PORTS,
            grade = "Grade 11",
            point = MapPoint(0.140f, 0.678f),
            hitRadius = 0.046f,
            examAnchorTip = "At the small coastal lagoon midway between Chilaw and Colombo.",
            historicalNote = "Renowned cinnamon-trade fort fiercely contested by the Portuguese, Dutch, and King Rajasinghe II.",
            pastPaperYears = listOf(2019, 2023)
        ),

        // ==================== HISTORICAL & SACRED SITES ====================
        MapLocation(
            id = "sl_mihintale",
            name = "Mihintale",
            mapType = MapType.SRI_LANKA,
            category = PlaceCategory.HISTORICAL_SITES,
            grade = "Grade 10",
            point = MapPoint(0.382f, 0.382f),
            hitRadius = 0.046f,
            examAnchorTip = "Immediately east of Anuradhapura (right next to the right-hand twin tank).",
            historicalNote = "Cradle of Buddhism in Sri Lanka — site of the historic Poson meeting between Arahat Mahinda and King Devanampiyatissa.",
            pastPaperYears = listOf(2016, 2020, 2024)
        ),
        MapLocation(
            id = "sl_dambulla",
            name = "Dambulla",
            mapType = MapType.SRI_LANKA,
            category = PlaceCategory.HISTORICAL_SITES,
            grade = "Grade 10 & 11",
            point = MapPoint(0.440f, 0.514f),
            hitRadius = 0.048f,
            examAnchorTip = "Slightly southwest of Sigiriya and southeast of Kala Wewa.",
            historicalNote = "Cave monastery patronized by King Valagamba (1st c. BC); also linked with the 1848 Matale Rebellion coronation of Gongalegoda Banda.",
            pastPaperYears = listOf(2018, 2021)
        ),
        MapLocation(
            id = "sl_kataragama",
            name = "Kataragama",
            mapType = MapType.SRI_LANKA,
            category = PlaceCategory.HISTORICAL_SITES,
            grade = "Grade 10",
            point = MapPoint(0.700f, 0.868f),
            hitRadius = 0.048f,
            examAnchorTip = "Along the lower Menik Ganga in southeast Ruhuna, northeast of Magama.",
            historicalNote = "Ancient Kajaragama settlement whose rulers attended the planting of the Sri Maha Bodhi in Anuradhapura.",
            pastPaperYears = listOf(2017, 2022)
        ),
        MapLocation(
            id = "sl_mahiyanganaya",
            name = "Mahiyanganaya",
            mapType = MapType.SRI_LANKA,
            category = PlaceCategory.HISTORICAL_SITES,
            grade = "Grade 10",
            point = MapPoint(0.576f, 0.638f),
            hitRadius = 0.048f,
            examAnchorTip = "Right at the sharp bend of the Mahaweli Ganga beside the small Sorabora tank polygon.",
            historicalNote = "Traditional site of the Buddha's first visit to Sri Lanka and strategic stop on King Dutugemunu's march from Ruhuna to Rajarata.",
            pastPaperYears = listOf(2019, 2023)
        ),
        MapLocation(
            id = "sl_sri_pada",
            name = "Sri Pada",
            alternateNames = listOf("Adam's Peak"),
            mapType = MapType.SRI_LANKA,
            category = PlaceCategory.HISTORICAL_SITES,
            grade = "Grade 10",
            point = MapPoint(0.382f, 0.768f),
            hitRadius = 0.048f,
            examAnchorTip = "At the highland watershed hub where Kelani Ganga, Kalu Ganga, Walawe Ganga, and Mahaweli originate.",
            historicalNote = "Revered peak visited by ancient pilgrims including Ibn Battuta and patronized by King Vijayabahu I (Ambagamuwa inscription).",
            pastPaperYears = listOf(2016, 2021)
        ),
        MapLocation(
            id = "sl_uva_wellassa",
            name = "Uva Wellassa / Badulla",
            mapType = MapType.SRI_LANKA,
            category = PlaceCategory.HISTORICAL_SITES,
            grade = "Grade 11",
            point = MapPoint(0.625f, 0.725f),
            hitRadius = 0.052f,
            examAnchorTip = "In the eastern highland Uva basin, southeast of Mahiyanganaya and west of Gal Oya.",
            historicalNote = "Heartland of the Great Uva-Wellassa Rebellion of 1817–1818 led by Keppetipola Disawe against British rule.",
            pastPaperYears = listOf(2018, 2020, 2022, 2024)
        )
    )
}
