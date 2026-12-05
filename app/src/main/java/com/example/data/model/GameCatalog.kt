package com.example.data.model

enum class BikeFrameStyle {
    SCOOTER,
    UNDERBONE_DRAG,
    TRAIL_OFFROAD,
    SPORT_MAXI
}

data class BikeSpec(
    val id: String,
    val name: String,
    val category: String,
    val topSpeedKmh: Float,
    val accel: Float,
    val handling: Float,
    val offroadGrip: Float,
    val primaryColorHex: Long,
    val accentColorHex: Long,
    val frameStyle: BikeFrameStyle,
    val unlockLabel: String
)

enum class QuestKind {
    DRAG_ASPAL,
    BALAP_LIAR,
    OFFROAD_GUNUNG,
    BRAWL_FIGHT,
    DELIVERY_WARUNG,
    SAMSAT_LEGAL
}

data class QuestSpec(
    val id: String,
    val isMain: Boolean,
    val number: Int,
    val title: String,
    val description: String,
    val kind: QuestKind,
    val targetX: Float,
    val targetZ: Float,
    val goalX: Float,
    val goalZ: Float,
    val rewardMoney: Long,
    val rewardBikeId: String,
    val targetCount: Int = 1
)

data class FoodItem(
    val id: String,
    val name: String,
    val price: Long,
    val healHp: Long,
    val refillNos: Boolean = false
)

data class CinematicSpot(
    val id: String,
    val name: String,
    val district: String,
    val x: Float,
    val z: Float,
    val cameraHeadingDeg: Float
)

data class WorldPoi(
    val id: String,
    val name: String,
    val kind: String, // HOME, WARUNG, BENGKEL, SAMSAT, DRAG, BALAP_LIAR, OFFROAD, SAWIT, PORT
    val x: Float,
    val z: Float
)

object GameCatalog {

    val REDEEM_CODES: Map<String, Long> = mapOf(
        "Citywalkbek26" to 20_000L,
        "MAKANNAK98" to 100_000L,
        "DOMDECER" to 30_000L,
        "RIDHOGANTENG22" to 25_000L
    )

    val FOODS: List<FoodItem> = listOf(
        FoodItem("nasi_goreng", "Nasi Goreng Kalimantan", 15_000L, 40L),
        FoodItem("soto_banjar", "Soto Banjar Komplit", 22_000L, 60L),
        FoodItem("bakso_urat", "Bakso Urat Batulicin", 12_000L, 30L),
        FoodItem("es_teh", "Es Teh Manis Segar", 5_000L, 15L),
        FoodItem("kopi_sawit", "Kopi Sawit + Full NOS", 10_000L, 25L, refillNos = true)
    )

    val CINEMATIC_SPOTS: List<CinematicSpot> = listOf(
        CinematicSpot("spot_home", "Rumah Kita - Bagasi Mia", "Pulau Panci", -120f, -80f, 35f),
        CinematicSpot("spot_bridge", "Jembatan Pulau Panci", "Pulau Panci", 0f, -10f, 65f),
        CinematicSpot("spot_drag", "Lintasan Drag Aspal 400m", "Batulicin Tengah", 140f, 40f, 0f),
        CinematicSpot("spot_sawit", "Perkebunan Sawit Selatan", "Sawit Batulicin", -240f, 260f, 120f),
        CinematicSpot("spot_mountain", "Puncak Gunung Meratus", "Pegunungan Barat", -460f, -340f, 210f),
        CinematicSpot("spot_port", "Pelabuhan & Lautan Batulicin", "Pesisir Timur", 420f, 120f, 290f)
    )

    val WORLD_POIS: List<WorldPoi> = listOf(
        WorldPoi("poi_home", "Rumah Kita (Garasi)", "HOME", -120f, -80f),
        WorldPoi("poi_warung_panci", "Warung Mbak Sari", "WARUNG", -75f, -45f),
        WorldPoi("poi_warung_kota", "Warung Soto Banjar", "WARUNG", 180f, -70f),
        WorldPoi("poi_warung_sawit", "Warung Kebun Sawit", "WARUNG", -210f, 210f),
        WorldPoi("poi_bengkel", "Bengkel Modif Enslope", "BENGKEL", 70f, -90f),
        WorldPoi("poi_samsat", "Samsat & Polres Batulicin", "SAMSAT", 210f, -150f),
        WorldPoi("poi_drag", "Trek Drag Aspal 400m", "DRAG", 140f, -140f),
        WorldPoi("poi_liar", "Start Balap Liar Malam", "BALAP_LIAR", 260f, 120f),
        WorldPoi("poi_offroad", "Gerbang Offroad Gunung", "OFFROAD", -310f, -210f),
        WorldPoi("poi_sawit", "Perkebunan Sawit", "SAWIT", -240f, 260f),
        WorldPoi("poi_port", "Pelabuhan Batulicin", "PORT", 420f, 80f)
    )

    // 1 Starter (Mia) + 10 Main Quest Bikes + 25 Side Quest Bikes = 36 Motorcycles
    val BIKES: List<BikeSpec> = listOf(
        BikeSpec(
            id = "mia_starter",
            name = "Mia 110 Standard",
            category = "Skutik Starter",
            topSpeedKmh = 92f,
            accel = 1.0f,
            handling = 1.15f,
            offroadGrip = 0.65f,
            primaryColorHex = 0xFFF4F4F5L,
            accentColorHex = 0xFF3B82F6L,
            frameStyle = BikeFrameStyle.SCOOTER,
            unlockLabel = "Motor Pertama (Garasi Rumah)"
        ),
        // --- 10 MAIN QUEST BIKES ---
        BikeSpec("mq_bike_01", "Beat Street 115", "Skutik Kota", 104f, 1.12f, 1.2f, 0.72f, 0xFF22C55EL, 0xFF18181BL, BikeFrameStyle.SCOOTER, "Main Misi #1"),
        BikeSpec("mq_bike_02", "Vario Drag 125", "Skutik Drag", 116f, 1.24f, 1.18f, 0.65f, 0xFFEF4444L, 0xFFFACC15L, BikeFrameStyle.SCOOTER, "Main Misi #2"),
        BikeSpec("mq_bike_03", "KLX Trail 150", "Offroad Gunung", 118f, 1.28f, 1.1f, 1.45f, 0xFF16A34AL, 0xFFFFFFFFL, BikeFrameStyle.TRAIL_OFFROAD, "Main Misi #3"),
        BikeSpec("mq_bike_04", "Satria FU Drag", "Ayago Drag", 134f, 1.42f, 1.12f, 0.6f, 0xFF0EA5E9L, 0xFFFFFFFFL, BikeFrameStyle.UNDERBONE_DRAG, "Main Misi #4"),
        BikeSpec("mq_bike_05", "Sonic 150R Spec", "Ayago Street", 142f, 1.50f, 1.2f, 0.62f, 0xFFF97316L, 0xFF0F172AL, BikeFrameStyle.UNDERBONE_DRAG, "Main Misi #5"),
        BikeSpec("mq_bike_06", "MX King 155 Bore-Up", "Bebek Drag", 154f, 1.62f, 1.22f, 0.68f, 0xFF6366F1L, 0xFF00E5FFL, BikeFrameStyle.UNDERBONE_DRAG, "Main Misi #6"),
        BikeSpec("mq_bike_07", "CRF 250 Rally", "Offroad Pro", 150f, 1.58f, 1.25f, 1.65f, 0xFFDC2626L, 0xFF1E293BL, BikeFrameStyle.TRAIL_OFFROAD, "Main Misi #7"),
        BikeSpec("mq_bike_08", "Ninja 150 RR Drag", "2-Tak Legenda", 174f, 1.82f, 1.15f, 0.55f, 0xFF10B981L, 0xFFFACC15L, BikeFrameStyle.SPORT_MAXI, "Main Misi #8"),
        BikeSpec("mq_bike_09", "R15M Turbo Spec", "Sport 155", 188f, 1.92f, 1.28f, 0.6f, 0xFF1D4ED8L, 0xFFE2E8F0L, BikeFrameStyle.SPORT_MAXI, "Main Misi #9"),
        BikeSpec("aerox_155_alpha", "Aerox 155 Alpha Sultan", "Maxi Drag Termahal", 215f, 2.25f, 1.40f, 0.85f, 0xFFFFB300L, 0xFF0B0F17L, BikeFrameStyle.SPORT_MAXI, "Main Misi #10 (Termahal!)")
    ) + (1..25).map { idx ->
        val styles = listOf(
            BikeFrameStyle.SCOOTER,
            BikeFrameStyle.UNDERBONE_DRAG,
            BikeFrameStyle.TRAIL_OFFROAD,
            BikeFrameStyle.SPORT_MAXI
        )
        val style = styles[(idx - 1) % styles.size]
        val palette = listOf(
            0xFFEC4899L, 0xFF06B6D4L, 0xFFF59E0BL, 0xFF8B5CF6L, 0xFF14B8A6L,
            0xFFF43F5EL, 0xFF3B82F6L, 0xFF84CC16L, 0xFFEAB308L, 0xFFFB7185L
        )
        val names = listOf(
            "Scoopy Panci Retro", "Astrea Grand Drag", "WR 155 Sawit", "Supra X 125 Racing", "NMax Batulicin",
            "F1ZR 2-Tak Balap", "RX-King Meratus", "Vixion Streetfighter", "CB150R Pelabuhan", "Jupiter Z1 Drag",
            "FizR Kuning Borneo", "PCX 160 Sultan", "CBR150R Repsol", "GSX-R150 Aspal", "KLX BF Extreme",
            "Aerox Cyber City", "Ninja R Rangka Coak", "Mio Soul GT Drag", "XMax 250 Touring", "R25 Batulicin Spec",
            "CRF150L Supermoto", "Satria Hiu 2T", "Vario 160 Bore-Up", "ZX-25R Sultan", "Aerox Panthera Edition"
        )
        val name = names[idx - 1]
        val baseSpeed = 100f + idx * 3.8f
        BikeSpec(
            id = "sq_bike_%02d".format(idx),
            name = name,
            category = when (style) {
                BikeFrameStyle.SCOOTER -> "Skutik Custom"
                BikeFrameStyle.UNDERBONE_DRAG -> "Drag Spesial"
                BikeFrameStyle.TRAIL_OFFROAD -> "Offroad Sawit"
                BikeFrameStyle.SPORT_MAXI -> "Sport Custom"
            },
            topSpeedKmh = baseSpeed,
            accel = 1.05f + idx * 0.038f,
            handling = 1.05f + (idx % 5) * 0.05f,
            offroadGrip = if (style == BikeFrameStyle.TRAIL_OFFROAD) 1.55f else 0.7f,
            primaryColorHex = palette[(idx - 1) % palette.size],
            accentColorHex = 0xFFFFFFFFL,
            frameStyle = style,
            unlockLabel = "Side Misi #$idx"
        )
    }

    val MAIN_QUESTS: List<QuestSpec> = listOf(
        QuestSpec("mq_01", true, 1, "Pemanasan Pulau Panci", "Geber motor Mia dari Rumah Kita ke Jembatan Pulau Panci.", QuestKind.DRAG_ASPAL, -40f, -30f, 30f, -10f, 25_000L, "mq_bike_01"),
        QuestSpec("mq_02", true, 2, "Urus Surat Samsat", "Datang ke Samsat Batulicin agar aman dari tilang polisi patroli.", QuestKind.SAMSAT_LEGAL, 210f, -150f, 210f, -150f, 35_000L, "mq_bike_02"),
        QuestSpec("mq_03", true, 3, "Jalur Lumpur Sawit", "Terjang trek tanah perkebunan sawit Batulicin sampai pos selatan.", QuestKind.OFFROAD_GUNUNG, -210f, 150f, -270f, 320f, 45_000L, "mq_bike_03"),
        QuestSpec("mq_04", true, 4, "Duel Balap Liar Jembatan", "Kalahkan pembalap liar di trek cepat dekat Jembatan Pulau Panci!", QuestKind.BALAP_LIAR, 20f, -10f, 190f, -10f, 60_000L, "mq_bike_04"),
        QuestSpec("mq_05", true, 5, "Bersihkan Preman Warung", "Berkelahi dan kalahkan 3 preman yang mengganggu Warung Batulicin.", QuestKind.BRAWL_FIGHT, 180f, -70f, 180f, -70f, 70_000L, "mq_bike_05", targetCount = 3),
        QuestSpec("mq_06", true, 6, "Drag Aspal 400M Resmi", "Catat waktu terbaik di Trek Drag Aspal Batulicin!", QuestKind.DRAG_ASPAL, 140f, -140f, 140f, 160f, 85_000L, "mq_bike_06"),
        QuestSpec("mq_07", true, 7, "Ekspedisi Gunung Meratus", "Taklukkan tanjakan ekstrem menuju puncak Gunung Meratus.", QuestKind.OFFROAD_GUNUNG, -310f, -210f, -460f, -340f, 100_000L, "mq_bike_07"),
        QuestSpec("mq_08", true, 8, "Lolos Patroli Malam", "Selesaikan balap liar pelabuhan tanpa tertangkap tilang!", QuestKind.BALAP_LIAR, 260f, 120f, 410f, 80f, 120_000L, "mq_bike_08"),
        QuestSpec("mq_09", true, 9, "Semifinal Raja Batulicin", "Adu drag jarak panjang melintasi jalan utama kota Batulicin.", QuestKind.DRAG_ASPAL, 80f, -200f, 80f, 220f, 150_000L, "mq_bike_09"),
        QuestSpec("mq_10", true, 10, "Legenda Drag Drive City", "Final akbar menuju Pelabuhan Batulicin untuk meraih Aerox 155 Alpha!", QuestKind.DRAG_ASPAL, -120f, -80f, 420f, 120f, 250_000L, "aerox_155_alpha")
    )

    val SIDE_QUESTS: List<QuestSpec> = (1..25).map { idx ->
        val kind = when (idx % 5) {
            0 -> QuestKind.BRAWL_FIGHT
            1 -> QuestKind.DRAG_ASPAL
            2 -> QuestKind.BALAP_LIAR
            3 -> QuestKind.OFFROAD_GUNUNG
            else -> QuestKind.DELIVERY_WARUNG
        }
        val title = when (kind) {
            QuestKind.DRAG_ASPAL -> "Drag Aspal Harian #$idx"
            QuestKind.BALAP_LIAR -> "Balap Liar Gang #$idx"
            QuestKind.OFFROAD_GUNUNG -> "Jelajah Sawit & Gunung #$idx"
            QuestKind.BRAWL_FIGHT -> "Tantangan Duel Jalanan #$idx"
            QuestKind.DELIVERY_WARUNG -> "Antar Paket Warung #$idx"
            QuestKind.SAMSAT_LEGAL -> "Cek Surat Kendaraan #$idx"
        }
        val desc = when (kind) {
            QuestKind.DRAG_ASPAL -> "Pacu motor secepat mungkin di lintasan aspal Batulicin."
            QuestKind.BALAP_LIAR -> "Menangkan taruhan balap liar! Hati-hati polisi patroli."
            QuestKind.OFFROAD_GUNUNG -> "Lewati jalur tanah perkebunan sawit dan lereng gunung."
            QuestKind.BRAWL_FIGHT -> "Kalahkan preman jalanan di sekitar titik target dengan kombo pukulan."
            QuestKind.DELIVERY_WARUNG -> "Antar pesanan makanan hangat ke warga Pulau Panci."
            QuestKind.SAMSAT_LEGAL -> "Periksa kelengkapan surat motor di Samsat."
        }
        val angle = idx * 0.48f
        val startX = when (kind) {
            QuestKind.OFFROAD_GUNUNG -> -240f - (idx % 4) * 35f
            QuestKind.DELIVERY_WARUNG -> -75f
            QuestKind.BRAWL_FIGHT -> 140f + (idx % 3) * 40f
            else -> 100f + (idx % 4) * 35f
        }
        val startZ = when (kind) {
            QuestKind.OFFROAD_GUNUNG -> 180f - (idx % 5) * 90f
            QuestKind.DELIVERY_WARUNG -> -45f
            else -> -100f + (idx % 5) * 55f
        }
        val goalX = (startX + kotlin.math.cos(angle) * 140f).coerceIn(-450f, 410f)
        val goalZ = (startZ + kotlin.math.sin(angle) * 140f).coerceIn(-360f, 360f)

        QuestSpec(
            id = "sq_%02d".format(idx),
            isMain = false,
            number = idx,
            title = title,
            description = desc,
            kind = kind,
            targetX = startX,
            targetZ = startZ,
            goalX = if (kind == QuestKind.BRAWL_FIGHT) startX else goalX,
            goalZ = if (kind == QuestKind.BRAWL_FIGHT) startZ else goalZ,
            rewardMoney = 18_000L + idx * 2_200L,
            rewardBikeId = "sq_bike_%02d".format(idx),
            targetCount = if (kind == QuestKind.BRAWL_FIGHT) 2 else 1
        )
    }

    fun getBike(id: String): BikeSpec = BIKES.firstOrNull { it.id == id } ?: BIKES.first()
}
