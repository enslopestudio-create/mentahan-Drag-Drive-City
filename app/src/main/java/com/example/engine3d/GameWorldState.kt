package com.example.engine3d

import com.example.data.model.CinematicSpot
import com.example.data.model.GameCatalog
import com.example.data.model.QuestKind
import com.example.data.model.QuestSpec
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

data class WorldBuilding(
    val x: Float,
    val z: Float,
    val w: Float,
    val h: Float,
    val d: Float,
    val kind: BuildingKind,
    val colorR: Float = 1f,
    val colorG: Float = 1f,
    val colorB: Float = 1f
)

enum class BuildingKind {
    HOME_WITH_GARAGE,
    WARUNG,
    BENGKEL,
    SAMSAT,
    CITY_TOWER,
    HOUSE,
    DRAG_GANTRY
}

data class RoadSegment(
    val id: String,
    val centerX: Float,
    val centerZ: Float,
    val length: Float,
    val width: Float,
    val isEastWest: Boolean,
    val isDragStrip: Boolean = false
)

data class StreetLamp(
    val x: Float,
    val z: Float,
    val armDirX: Float,
    val armDirZ: Float
)

enum class PropKind {
    WARUNG_TENT,
    TRAFFIC_LIGHT,
    BILLBOARD,
    PARKED_BIKE,
    HARBOR_BOAT
}

data class RoadsideProp(
    val x: Float,
    val z: Float,
    val kind: PropKind,
    val heading: Float = 0f,
    val colorR: Float = 1f,
    val colorG: Float = 0.6f,
    val colorB: Float = 0.1f
)

data class NpcPerson(
    val id: Int,
    var x: Float,
    var z: Float,
    var homeX: Float,
    var homeZ: Float,
    var heading: Float,
    val isThug: Boolean,
    var hp: Int = 3,
    var knockedTimer: Float = 0f,
    val name: String,
    val walkSpeed: Float = 0f,
    val patrolAxisX: Boolean = true,
    val patrolRange: Float = 0f,
    var walkDir: Float = 1f,
    val shirtR: Float = 0.2f,
    val shirtG: Float = 0.72f,
    val shirtB: Float = 0.45f
)

enum class VehicleKind {
    SEDAN,
    PICKUP,
    ANGKOT,
    POLICE,
    NPC_BIKE
}

data class TrafficVehicle(
    val id: Int,
    var x: Float,
    var z: Float,
    var heading: Float,
    val speed: Float,
    val isPolice: Boolean,
    val colorR: Float,
    val colorG: Float,
    val colorB: Float,
    val pathAxisX: Boolean,
    val minCoord: Float,
    val maxCoord: Float,
    val kind: VehicleKind = if (isPolice) VehicleKind.POLICE else VehicleKind.SEDAN
)

data class ProjectedTag(
    val label: String,
    val isAdmin: Boolean,
    val screenX: Float,
    val screenY: Float
)

data class HudTelemetry(
    val speedKmh: Float = 0f,
    val nosCharge: Float = 100f,
    val isRiding: Boolean = true,
    val posX: Float = -120f,
    val posZ: Float = -80f,
    val headingRad: Float = 0f,
    val nearbyPoiKind: String? = null,
    val nearbyPoiName: String? = null,
    val nearbyNpcName: String? = null,
    val policeAlert: Boolean = false,
    val questDistanceM: Int? = null,
    val questStageLabel: String = "",
    val brawlKills: Int = 0,
    val lodRenderedCount: Int = 0,
    val fpsEstimate: Int = 60,
    val nearbyTrafficCount: Int = 0,
    val inCityZone: Boolean = true,
    val playerTags: List<ProjectedTag> = emptyList()
)

class GameWorldSimulation {
    companion object {
        // Shared Asphalt Road Network used for 3D rendering, physics grip, minimap, and full map!
        val ROAD_SEGMENTS: List<RoadSegment> = listOf(
            // --- MAIN EAST-WEST HIGHWAY: Pulau Panci -> Jembatan -> Batulicin -> Pelabuhan ---
            RoadSegment("poros_utama", centerX = 72.5f, centerZ = -10f, length = 725f, width = 18f, isEastWest = true),

            // --- PULAU PANCI ASPHALT GRID (Connected to Rumah Kita, Warung, Houses, Sawit, Gunung) ---
            RoadSegment("panci_rumah_ns", centerX = -125f, centerZ = -35f, length = 230f, width = 14f, isEastWest = false),
            RoadSegment("panci_rumah_ew", centerX = -96f, centerZ = -80f, length = 168f, width = 14f, isEastWest = true),
            RoadSegment("panci_warung_ns", centerX = -75f, centerZ = -37.5f, length = 205f, width = 14f, isEastWest = false),
            RoadSegment("panci_selatan_ew", centerX = -96f, centerZ = 45f, length = 168f, width = 14f, isEastWest = true),
            RoadSegment("panci_gunung_ew", centerX = -158.5f, centerZ = -140f, length = 293f, width = 14f, isEastWest = true),
            RoadSegment("panci_barat_ns", centerX = -290f, centerZ = -117.5f, length = 215f, width = 14f, isEastWest = false),
            RoadSegment("panci_sawit_ns", centerX = -205f, centerZ = 115f, length = 250f, width = 14f, isEastWest = false),
            RoadSegment("panci_sawit_ew", centerX = -202.5f, centerZ = 210f, length = 125f, width = 14f, isEastWest = true),

            // --- BATULICIN CITY ASPHALT NETWORK (North-South Avenues) ---
            RoadSegment("batu_bengkel_ns", centerX = 65f, centerZ = 0f, length = 460f, width = 16f, isEastWest = false),
            RoadSegment("batu_drag_400m", centerX = 140f, centerZ = 10f, length = 420f, width = 22f, isEastWest = false, isDragStrip = true),
            RoadSegment("batu_samsat_ns", centerX = 205f, centerZ = 0f, length = 460f, width = 16f, isEastWest = false),
            RoadSegment("batu_protokol_ns", centerX = 280f, centerZ = 0f, length = 460f, width = 16f, isEastWest = false),
            RoadSegment("batu_niaga_ns", centerX = 355f, centerZ = 0f, length = 460f, width = 16f, isEastWest = false),
            RoadSegment("batu_pesisir_ns", centerX = 415f, centerZ = 0f, length = 460f, width = 16f, isEastWest = false),

            // --- BATULICIN CITY ASPHALT NETWORK (East-West Streets) ---
            RoadSegment("batu_ring_utara_ew", centerX = 240f, centerZ = -220f, length = 370f, width = 16f, isEastWest = true),
            RoadSegment("batu_samsat_ew", centerX = 240f, centerZ = -150f, length = 370f, width = 16f, isEastWest = true),
            RoadSegment("batu_soto_ew", centerX = 240f, centerZ = -80f, length = 370f, width = 16f, isEastWest = true),
            RoadSegment("batu_kota_sel_ew", centerX = 240f, centerZ = 60f, length = 370f, width = 16f, isEastWest = true),
            RoadSegment("batu_pelabuhan_ew", centerX = 240f, centerZ = 135f, length = 370f, width = 16f, isEastWest = true),
            RoadSegment("batu_ring_sel_ew", centerX = 240f, centerZ = 215f, length = 370f, width = 16f, isEastWest = true)
        )
    }

    // Player spawns at Rumah Kita with Mia parked in the Bagasi/Garasi!
    @Volatile var playerX = -114f
    @Volatile var playerY = 0f
    @Volatile var playerZ = -80f
    @Volatile var playerHeading = 0f
    @Volatile var speedMs = 0f
    @Volatile var verticalVel = 0f
    @Volatile var isGrounded = true
    @Volatile var isRiding = false // Spawns beside Mia in garage!
    @Volatile var wheelieAngle = 0f
    @Volatile var nosCharge = 100f
    @Volatile var isNosActive = false
    @Volatile var punchAnimTimer = 0f
    @Volatile var walkCycle = 0f

    // Spawned bike parked in Rumah Kita Bagasi initially
    @Volatile var bikeX = -120f
    @Volatile var bikeY = 0f
    @Volatile var bikeZ = -80f
    @Volatile var bikeHeading = 0f

    // Controls
    @Volatile var joyX = 0f
    @Volatile var joyY = 0f
    @Volatile var gasPressed = false
    @Volatile var brakePressed = false
    @Volatile var nosPressed = false

    // Cinematic camera state
    @Volatile var cinematicMode = false
    @Volatile var cinematicOrbitDeg = 35f
    @Volatile var cinematicZoom = 6.5f
    @Volatile var cinematicPoseIndex = 0

    // Stats / modifiers pushed from ViewModel
    @Volatile var bikeTopSpeedKmh = 92f
    @Volatile var bikeAccel = 1f
    @Volatile var bikeHandling = 1.15f
    @Volatile var bikeOffroadGrip = 0.65f
    @Volatile var hasSimAllDocs = false
    @Volatile var godMode = false
    @Volatile var bodyScale = 1f

    // Active Quest tracking
    @Volatile var activeQuest: QuestSpec? = null
    @Volatile var questStage = 0 // 0 = reach start, 1 = reach goal
    @Volatile var brawlKills = 0
    private var tilangCooldown = 0f

    // Callbacks
    var onQuestCompleted: ((QuestSpec) -> Unit)? = null
    var onPoliceTilang: ((Long) -> Unit)? = null
    var onPlayerDamaged: ((Long) -> Unit)? = null
    var onPunchHit: (() -> Unit)? = null

    val roadSegments: List<RoadSegment> = ROAD_SEGMENTS
    val buildings: List<WorldBuilding>
    val palmTrees: List<Pair<Float, Float>>
    val mountainPeaks: List<Triple<Float, Float, Float>>
    val streetLamps: List<StreetLamp>
    val props: List<RoadsideProp>
    val npcs: MutableList<NpcPerson>
    val vehicles: MutableList<TrafficVehicle>

    init {
        val bList = mutableListOf<WorldBuilding>()
        // Rumah Kita (Home + Garage bay) facing Jalan Rumah Kita
        bList += WorldBuilding(-120f, -80f, 12f, 5.5f, 10f, BuildingKind.HOME_WITH_GARAGE, 0.96f, 0.92f, 0.85f)
        // Warungs along asphalt streets
        bList += WorldBuilding(-75f, -45f, 8f, 4.2f, 7f, BuildingKind.WARUNG)
        bList += WorldBuilding(180f, -66f, 9f, 4.5f, 8f, BuildingKind.WARUNG)
        bList += WorldBuilding(-210f, 224f, 8f, 4.2f, 7f, BuildingKind.WARUNG)
        bList += WorldBuilding(300f, 76f, 8.5f, 4.4f, 7.5f, BuildingKind.WARUNG)
        // Bengkel & Samsat
        bList += WorldBuilding(82f, -94f, 13f, 6f, 11f, BuildingKind.BENGKEL, 0.25f, 0.65f, 0.95f)
        bList += WorldBuilding(224f, -166f, 16f, 8.5f, 14f, BuildingKind.SAMSAT, 0.2f, 0.35f, 0.78f)
        // Drag strip gantries
        bList += WorldBuilding(140f, -140f, 16f, 7f, 2f, BuildingKind.DRAG_GANTRY)
        bList += WorldBuilding(140f, 160f, 16f, 7f, 2f, BuildingKind.DRAG_GANTRY)

        // Pulau Panci neighborhood houses along asphalt roads
        val panciSpots = listOf(
            -145f to -40f, -145f to 10f, -102f to 25f, -56f to -110f,
            -108f to -124f, -56f to 28f, -145f to -115f, -92f to 62f,
            -162f to -64f, -48f to -58f
        )
        for ((hx, hz) in panciSpots) {
            bList += WorldBuilding(hx, hz, 9f, 5f, 8f, BuildingKind.HOUSE, 0.92f, 0.88f, 0.82f)
        }

        // Batulicin downtown buildings & houses placed cleanly inside city blocks between asphalt streets!
        val blockCentersX = listOf(102f, 174f, 242f, 318f, 385f)
        val blockCentersZ = listOf(-185f, -115f, -45f, 25f, 98f, 175f)
        for ((cIdx, bx) in blockCentersX.withIndex()) {
            for ((rIdx, bz) in blockCentersZ.withIndex()) {
                // Keep Drag Strip & Samsat/Bengkel clear
                if (abs(bx - 140f) < 26f) continue
                if (abs(bx - 82f) < 16f && abs(bz + 94f) < 20f) continue
                if (abs(bx - 224f) < 20f && abs(bz + 166f) < 24f) continue
                val isTower = (rIdx + cIdx) % 2 == 0
                bList += WorldBuilding(
                    x = bx,
                    z = bz,
                    w = if (isTower) 17f else 12f,
                    h = if (isTower) (18f + ((cIdx + rIdx) % 4) * 6.5f) else 6.8f,
                    d = if (isTower) 17f else 11f,
                    kind = if (isTower) BuildingKind.CITY_TOWER else BuildingKind.HOUSE,
                    colorR = 0.84f + (cIdx % 3) * 0.05f,
                    colorG = 0.88f,
                    colorB = 0.94f
                )
            }
        }
        buildings = bList

        // Kebun Sawit (Oil Palm Plantation rows) + urban roadside palms
        val palms = mutableListOf<Pair<Float, Float>>()
        for (px in -340..-225 step 24) {
            for (pz in 120..360 step 24) {
                palms += px.toFloat() to pz.toFloat()
            }
        }
        for (px in -160..-40 step 36) {
            palms += px.toFloat() to -162f
        }
        // Tropical boulevard palms along coastal Pelabuhan & main city blocks
        for (pz in -190..190 step 48) {
            palms += 432f to pz.toFloat()
        }
        palmTrees = palms

        // Gunung Meratus mountain cones on West & North boundary
        val peaks = mutableListOf<Triple<Float, Float, Float>>()
        for (i in 0 until 18) {
            val mx = -480f - (i % 3) * 70f
            val mz = -450f + i * 52f
            val mh = 55f + (i % 4) * 24f
            peaks += Triple(mx, mz, mh)
        }
        for (i in 0 until 14) {
            val mx = -420f + i * 62f
            val mz = -460f - (i % 2) * 55f
            val mh = 48f + (i % 3) * 20f
            peaks += Triple(mx, mz, mh)
        }
        mountainPeaks = peaks

        // Street Lamps lining main asphalt boulevards (Batulicin + Pulau Panci + Bridge)
        val lamps = mutableListOf<StreetLamp>()
        for (lx in -160..400 step 45) {
            lamps += StreetLamp(lx.toFloat(), -20.5f, 0f, 1f)
            lamps += StreetLamp(lx.toFloat(), 0.5f, 0f, -1f)
        }
        for (lz in -180..180 step 55) {
            lamps += StreetLamp(195f, lz.toFloat(), 1f, 0f)
            lamps += StreetLamp(290f, lz.toFloat(), -1f, 0f)
        }
        for (lz in -130..50 step 45) {
            lamps += StreetLamp(-134f, lz.toFloat(), 1f, 0f)
        }
        streetLamps = lamps

        // Roadside Props: Warung tents, Traffic lights, Billboards, Parked bikes, Harbor boats!
        props = listOf(
            // Traffic lights at key Batulicin & Pulau Panci intersections
            RoadsideProp(75f, -20f, PropKind.TRAFFIC_LIGHT),
            RoadsideProp(195f, -20f, PropKind.TRAFFIC_LIGHT),
            RoadsideProp(290f, -20f, PropKind.TRAFFIC_LIGHT),
            RoadsideProp(290f, 50f, PropKind.TRAFFIC_LIGHT),
            RoadsideProp(195f, 70f, PropKind.TRAFFIC_LIGHT),
            RoadsideProp(-65f, -20f, PropKind.TRAFFIC_LIGHT),
            // Roadside Warung Tents / Kaki Lima
            RoadsideProp(-68f, -34f, PropKind.WARUNG_TENT, 0f, 0.1f, 0.72f, 0.42f),
            RoadsideProp(182f, -54f, PropKind.WARUNG_TENT, 0f, 0.95f, 0.58f, 0.12f),
            RoadsideProp(292f, 72f, PropKind.WARUNG_TENT, 0f, 0.15f, 0.55f, 0.95f),
            RoadsideProp(346f, 2f, PropKind.WARUNG_TENT, 0f, 0.92f, 0.25f, 0.25f),
            RoadsideProp(-196f, 200f, PropKind.WARUNG_TENT, 0f, 0.1f, 0.72f, 0.42f),
            // Billboards
            RoadsideProp(52f, -24f, PropKind.BILLBOARD, 0f, 0.1f, 0.82f, 0.95f),
            RoadsideProp(156f, -24f, PropKind.BILLBOARD, 0f, 1f, 0.65f, 0.08f),
            RoadsideProp(320f, -24f, PropKind.BILLBOARD, 0f, 0.95f, 0.22f, 0.35f),
            // Parked motorbikes near shops so streets feel inhabited
            RoadsideProp(-82f, -46f, PropKind.PARKED_BIKE, 0.4f, 0.95f, 0.25f, 0.2f),
            RoadsideProp(74f, -86f, PropKind.PARKED_BIKE, -0.5f, 0.1f, 0.75f, 1f),
            RoadsideProp(186f, -72f, PropKind.PARKED_BIKE, 1.1f, 0.95f, 0.78f, 0.1f),
            RoadsideProp(216f, -156f, PropKind.PARKED_BIKE, 0.2f, 0.2f, 0.85f, 0.45f),
            RoadsideProp(364f, -22f, PropKind.PARKED_BIKE, 2.2f, 0.85f, 0.25f, 0.9f),
            // Boats at Pelabuhan Batulicin coast
            RoadsideProp(476f, 35f, PropKind.HARBOR_BOAT, 0.2f, 0.9f, 0.92f, 0.95f),
            RoadsideProp(488f, 95f, PropKind.HARBOR_BOAT, -0.3f, 0.95f, 0.55f, 0.15f),
            RoadsideProp(472f, 155f, PropKind.HARBOR_BOAT, 0.15f, 0.2f, 0.55f, 0.88f)
        )

        // Lively NPCs (POI shopkeepers + walking citizens along sidewalks + thugs for Berkelahi!)
        npcs = mutableListOf(
            // Core POI NPCs
            NpcPerson(1, -78f, -38f, -78f, -38f, 0f, false, 3, 0f, "Mbak Sari (Warung)"),
            NpcPerson(2, 175f, -62f, 175f, -62f, 1.5f, false, 3, 0f, "Bang Udin (Soto)"),
            NpcPerson(3, 74f, -86f, 74f, -86f, 0f, false, 3, 0f, "Montir Akhmad"),
            NpcPerson(4, 214f, -152f, 214f, -152f, 3.1f, false, 3, 0f, "Petugas Samsat"),
            NpcPerson(5, 178f, -55f, 178f, -55f, 0.4f, true, 3, 0f, "Preman Pasar 1", walkSpeed = 1.6f, patrolAxisX = true, patrolRange = 10f),
            NpcPerson(6, 188f, -58f, 188f, -58f, 2.2f, true, 3, 0f, "Preman Pasar 2", walkSpeed = 1.5f, patrolAxisX = false, patrolRange = 9f),
            NpcPerson(7, 172f, -48f, 172f, -48f, 1.0f, true, 3, 0f, "Preman Pasar 3", walkSpeed = 1.7f, patrolAxisX = true, patrolRange = 8f),
            NpcPerson(8, 130f, -22f, 130f, -22f, 0f, true, 3, 0f, "Joki Liar Batulicin", walkSpeed = 1.8f, patrolAxisX = false, patrolRange = 12f),
            NpcPerson(9, -30f, -20f, -30f, -20f, 1.5f, false, 3, 0f, "Warga Pulau Panci", walkSpeed = 2.0f, patrolAxisX = true, patrolRange = 24f),
            NpcPerson(10, 265f, 115f, 265f, 115f, 0f, true, 3, 0f, "Preman Pelabuhan", walkSpeed = 1.8f, patrolAxisX = true, patrolRange = 14f),

            // Bustling Sidewalk Citizens across Pulau Panci & Batulicin!
            NpcPerson(11, -134f, -72f, -134f, -72f, 0f, false, 3, 0f, "Pak RT Pulau Panci", walkSpeed = 1.8f, patrolAxisX = false, patrolRange = 22f, shirtR = 0.25f, shirtG = 0.55f, shirtB = 0.92f),
            NpcPerson(12, -104f, -70f, -104f, -70f, 1.5f, false, 3, 0f, "Bu Ani (Tetangga)", walkSpeed = 1.9f, patrolAxisX = true, patrolRange = 20f, shirtR = 0.92f, shirtG = 0.35f, shirtB = 0.65f),
            NpcPerson(13, -84f, -22f, -84f, -22f, 0f, false, 3, 0f, "Penonton Jembatan", walkSpeed = 2.1f, patrolAxisX = true, patrolRange = 26f, shirtR = 0.95f, shirtG = 0.72f, shirtB = 0.15f),
            NpcPerson(14, 15f, -20f, 15f, -20f, 1.5f, false, 3, 0f, "Pemancing Sungai", walkSpeed = 1.4f, patrolAxisX = true, patrolRange = 14f, shirtR = 0.15f, shirtG = 0.75f, shirtB = 0.85f),
            NpcPerson(15, 56f, -22f, 56f, -22f, 0f, false, 3, 0f, "Warga Batulicin", walkSpeed = 2.2f, patrolAxisX = false, patrolRange = 28f, shirtR = 0.9f, shirtG = 0.45f, shirtB = 0.2f),
            NpcPerson(16, 125f, -22f, 125f, -22f, 0f, false, 3, 0f, "Penonton Drag 1", walkSpeed = 2.0f, patrolAxisX = false, patrolRange = 30f, shirtR = 0.1f, shirtG = 0.85f, shirtB = 0.55f),
            NpcPerson(17, 154f, -22f, 154f, -22f, 3.1f, false, 3, 0f, "Penonton Drag 2", walkSpeed = 2.1f, patrolAxisX = false, patrolRange = 32f, shirtR = 0.95f, shirtG = 0.25f, shirtB = 0.45f),
            NpcPerson(18, 154f, 40f, 154f, 40f, 0f, false, 3, 0f, "Mekanik Paddock", walkSpeed = 1.7f, patrolAxisX = false, patrolRange = 20f, shirtR = 0.2f, shirtG = 0.6f, shirtB = 0.95f),
            NpcPerson(19, 196f, -22f, 196f, -22f, 1.5f, false, 3, 0f, "Mahasiswa Batulicin", walkSpeed = 2.4f, patrolAxisX = true, patrolRange = 35f, shirtR = 0.75f, shirtG = 0.35f, shirtB = 0.95f),
            NpcPerson(20, 215f, 10f, 215f, 10f, 0f, false, 3, 0f, "Kurir Paket", walkSpeed = 2.6f, patrolAxisX = false, patrolRange = 34f, shirtR = 0.98f, shirtG = 0.52f, shirtB = 0.12f),
            NpcPerson(21, 270f, -22f, 270f, -22f, 0f, false, 3, 0f, "Pedagang Pasar Baru", walkSpeed = 1.9f, patrolAxisX = true, patrolRange = 28f, shirtR = 0.22f, shirtG = 0.78f, shirtB = 0.42f),
            NpcPerson(22, 290f, 68f, 290f, 68f, 1.5f, false, 3, 0f, "Pengunjung Warung", walkSpeed = 1.8f, patrolAxisX = true, patrolRange = 22f, shirtR = 0.95f, shirtG = 0.85f, shirtB = 0.22f),
            NpcPerson(23, 345f, -22f, 345f, -22f, 0f, false, 3, 0f, "Pekerja Niaga", walkSpeed = 2.2f, patrolAxisX = false, patrolRange = 30f, shirtR = 0.28f, shirtG = 0.62f, shirtB = 0.88f),
            NpcPerson(24, 405f, 45f, 405f, 45f, 0f, false, 3, 0f, "Buruh Pelabuhan", walkSpeed = 2.1f, patrolAxisX = false, patrolRange = 36f, shirtR = 0.95f, shirtG = 0.55f, shirtB = 0.15f),
            NpcPerson(25, 405f, 95f, 405f, 95f, 1.5f, false, 3, 0f, "Nahkoda Kapal", walkSpeed = 1.7f, patrolAxisX = false, patrolRange = 25f, shirtR = 0.92f, shirtG = 0.94f, shirtB = 0.98f),
            NpcPerson(26, -196f, 198f, -196f, 198f, 0f, false, 3, 0f, "Petani Sawit", walkSpeed = 1.8f, patrolAxisX = false, patrolRange = 24f, shirtR = 0.3f, shirtG = 0.72f, shirtB = 0.35f),
            NpcPerson(27, 270f, -158f, 270f, -158f, 0f, false, 3, 0f, "Warga Samsat", walkSpeed = 2.0f, patrolAxisX = true, patrolRange = 26f, shirtR = 0.85f, shirtG = 0.4f, shirtB = 0.75f),
            NpcPerson(28, 345f, 126f, 345f, 126f, 1.5f, false, 3, 0f, "Penonton Balap Liar", walkSpeed = 2.1f, patrolAxisX = true, patrolRange = 28f, shirtR = 0.15f, shirtG = 0.88f, shirtB = 0.82f),
            NpcPerson(29, -118f, 38f, -118f, 38f, 0f, false, 3, 0f, "Anak Komplek Panci", walkSpeed = 2.3f, patrolAxisX = true, patrolRange = 24f, shirtR = 0.96f, shirtG = 0.35f, shirtB = 0.25f),
            NpcPerson(30, 196f, 206f, 196f, 206f, 1.5f, false, 3, 0f, "Pemuda Ring Selatan", walkSpeed = 2.2f, patrolAxisX = true, patrolRange = 30f, shirtR = 0.35f, shirtG = 0.82f, shirtB = 0.95f)
        )

        // Bustling Traffic Vehicles (Cars, Pickups, Angkot, NPC Motorcycles, Police Patrols)
        // Left-hand traffic offsets on the 2-lane asphalt roads!
        vehicles = mutableListOf(
            // Jalan Raya Poros Utama (z = -10, lane offsets -4.2 / +4.2)
            TrafficVehicle(1, -90f, -14.2f, PI.toFloat() * 0.5f, 15f, false, 0.92f, 0.22f, 0.22f, true, -260f, 410f, VehicleKind.SEDAN),
            TrafficVehicle(2, 110f, -5.8f, -PI.toFloat() * 0.5f, 14f, false, 0.15f, 0.65f, 0.95f, true, -240f, 410f, VehicleKind.ANGKOT),
            TrafficVehicle(3, 250f, -14.2f, PI.toFloat() * 0.5f, 16f, false, 0.96f, 0.88f, 0.2f, true, -140f, 415f, VehicleKind.PICKUP),
            TrafficVehicle(4, 340f, -5.8f, -PI.toFloat() * 0.5f, 17f, false, 0.94f, 0.95f, 0.98f, true, 55f, 415f, VehicleKind.NPC_BIKE),
            TrafficVehicle(5, -20f, -14.2f, PI.toFloat() * 0.5f, 15.5f, false, 0.15f, 0.85f, 0.55f, true, -260f, 380f, VehicleKind.NPC_BIKE),

            // Pulau Panci Streets (Rumah Kita, Warung, Sawit)
            TrafficVehicle(6, -128.5f, -40f, 0f, 12.5f, false, 0.22f, 0.62f, 0.95f, false, -140f, 60f, VehicleKind.ANGKOT),
            TrafficVehicle(7, -71.5f, 20f, PI.toFloat(), 13f, false, 0.95f, 0.52f, 0.15f, false, -135f, 55f, VehicleKind.NPC_BIKE),
            TrafficVehicle(8, -110f, -83.5f, PI.toFloat() * 0.5f, 12f, false, 0.88f, 0.88f, 0.92f, true, -170f, -20f, VehicleKind.SEDAN),
            TrafficVehicle(9, -208.5f, 80f, 0f, 13.5f, false, 0.2f, 0.58f, 0.35f, false, -5f, 225f, VehicleKind.PICKUP),
            TrafficVehicle(10, -286.5f, -90f, PI.toFloat(), 14f, false, 0.95f, 0.25f, 0.3f, false, -210f, -15f, VehicleKind.NPC_BIKE),

            // Batulicin North-South Avenues
            TrafficVehicle(11, 61.5f, -50f, 0f, 14.5f, false, 0.95f, 0.78f, 0.15f, false, -215f, 215f, VehicleKind.ANGKOT),
            TrafficVehicle(12, 201.5f, -110f, 0f, 15.5f, false, 0.92f, 0.25f, 0.28f, false, -215f, 215f, VehicleKind.SEDAN),
            TrafficVehicle(13, 208.5f, 95f, PI.toFloat(), 16.5f, false, 0.1f, 0.85f, 0.95f, false, -215f, 215f, VehicleKind.NPC_BIKE),
            TrafficVehicle(14, 276.5f, 35f, 0f, 15f, false, 0.94f, 0.94f, 0.96f, false, -215f, 215f, VehicleKind.SEDAN),
            TrafficVehicle(15, 283.5f, -140f, PI.toFloat(), 14.5f, false, 0.18f, 0.62f, 0.95f, false, -215f, 215f, VehicleKind.ANGKOT),
            TrafficVehicle(16, 351.5f, 70f, 0f, 16f, false, 0.28f, 0.78f, 0.42f, false, -215f, 215f, VehicleKind.PICKUP),
            TrafficVehicle(17, 411.5f, -40f, 0f, 15f, false, 0.95f, 0.45f, 0.15f, false, -215f, 215f, VehicleKind.NPC_BIKE),

            // Batulicin East-West Cross Streets
            TrafficVehicle(18, 160f, -83.8f, PI.toFloat() * 0.5f, 14f, false, 0.92f, 0.85f, 0.22f, true, 65f, 415f, VehicleKind.ANGKOT),
            TrafficVehicle(19, 260f, 56.2f, -PI.toFloat() * 0.5f, 15f, false, 0.22f, 0.55f, 0.9f, true, 65f, 415f, VehicleKind.SEDAN),
            TrafficVehicle(20, 310f, 131.2f, PI.toFloat() * 0.5f, 17f, false, 0.95f, 0.18f, 0.38f, true, 65f, 415f, VehicleKind.NPC_BIKE),
            TrafficVehicle(21, 190f, -153.8f, -PI.toFloat() * 0.5f, 14.5f, false, 0.85f, 0.88f, 0.92f, true, 65f, 415f, VehicleKind.PICKUP),

            // Police Patrols!
            TrafficVehicle(101, 140f, 10f, 0f, 17f, true, 0.1f, 0.2f, 0.5f, false, -200f, 215f, VehicleKind.POLICE),
            TrafficVehicle(102, 220f, -10f, -PI.toFloat() * 0.5f, 16f, true, 0.1f, 0.2f, 0.5f, true, -80f, 405f, VehicleKind.POLICE),
            TrafficVehicle(103, 270f, 135f, PI.toFloat() * 0.5f, 15.5f, true, 0.1f, 0.2f, 0.5f, true, 65f, 415f, VehicleKind.POLICE)
        )
    }

    fun terrainHeightAt(x: Float, z: Float): Float {
        // River channel between Pulau Panci (x < -12) and Batulicin (x > 42)
        if (x in -12f..42f && abs(z + 10f) > 10f) {
            return -1.4f
        }
        // Ocean boundary East & South
        if (x > 455f || z > 385f) {
            return -1.8f
        }
        // Gunung Meratus West/North
        var h = 0f
        if (x < -280f) {
            val d = (-280f - x)
            h += (d * 0.16f) + sin(z * 0.03f) * 3.5f
        }
        if (z < -240f) {
            val d = (-240f - z)
            h += (d * 0.14f) + cos(x * 0.03f) * 3.0f
        }
        return h.coerceAtLeast(0f)
    }

    fun isOffroadSurface(x: Float, z: Float): Boolean {
        for (road in roadSegments) {
            val halfX = if (road.isEastWest) road.length * 0.5f else road.width * 0.5f
            val halfZ = if (road.isEastWest) road.width * 0.5f else road.length * 0.5f
            if (abs(x - road.centerX) <= halfX && abs(z - road.centerZ) <= halfZ) {
                return false
            }
        }
        return true
    }

    fun enterCinematicSpot(spot: CinematicSpot) {
        cinematicMode = true
        isRiding = true
        playerX = spot.x
        playerZ = spot.z
        playerY = terrainHeightAt(spot.x, spot.z)
        bikeX = spot.x
        bikeZ = spot.z
        bikeY = playerY
        playerHeading = Math.toRadians(spot.cameraHeadingDeg.toDouble()).toFloat()
        bikeHeading = playerHeading
        speedMs = 0f
    }

    fun exitCinematicMode() {
        cinematicMode = false
    }

    fun spawnCurrentBikeBesidePlayer() {
        val offsetX = cos(playerHeading + 1.57f) * 2.4f
        val offsetZ = sin(playerHeading + 1.57f) * 2.4f
        bikeX = playerX + offsetX
        bikeZ = playerZ + offsetZ
        bikeY = terrainHeightAt(bikeX, bikeZ)
        bikeHeading = playerHeading
        isRiding = true
        playerX = bikeX
        playerZ = bikeZ
        playerY = bikeY
        speedMs = 0f
    }

    fun toggleMount(): Boolean {
        if (isRiding) {
            isRiding = false
            speedMs = 0f
            wheelieAngle = 0f
            bikeX = playerX
            bikeZ = playerZ
            bikeY = playerY
            bikeHeading = playerHeading
            playerX += cos(playerHeading + 1.57f) * 1.8f
            playerZ += sin(playerHeading + 1.57f) * 1.8f
            return false
        } else {
            val dist = hypot(playerX - bikeX, playerZ - bikeZ)
            if (dist < 6f) {
                isRiding = true
                playerX = bikeX
                playerZ = bikeZ
                playerY = bikeY
                playerHeading = bikeHeading
                return true
            }
            return false
        }
    }

    fun triggerJump() {
        if (isGrounded) {
            verticalVel = if (isRiding) 8.5f else 7.2f
            isGrounded = false
            if (isRiding) wheelieAngle = 0.28f
        }
    }

    fun triggerPunch() {
        if (isRiding) return
        punchAnimTimer = 0.28f
        var hitAny = false
        for (npc in npcs) {
            if (npc.knockedTimer <= 0f) {
                val dist = hypot(npc.x - playerX, npc.z - playerZ)
                if (dist < 4.5f) {
                    hitAny = true
                    npc.hp -= if (godMode) 3 else 1
                    val dx = (npc.x - playerX) / dist.coerceAtLeast(0.1f)
                    val dz = (npc.z - playerZ) / dist.coerceAtLeast(0.1f)
                    npc.x += dx * 2.0f
                    npc.z += dz * 2.0f
                    if (npc.hp <= 0) {
                        npc.knockedTimer = 15f
                        npc.hp = 3
                        val q = activeQuest
                        if (q != null && q.kind == QuestKind.BRAWL_FIGHT && npc.isThug) {
                            brawlKills++
                            if (brawlKills >= q.targetCount) {
                                activeQuest = null
                                brawlKills = 0
                                onQuestCompleted?.invoke(q)
                            }
                        }
                    }
                }
            }
        }
        if (hitAny) onPunchHit?.invoke()
    }

    fun step(dtRaw: Float) {
        val dt = dtRaw.coerceIn(0.001f, 0.05f)
        if (tilangCooldown > 0f) tilangCooldown -= dt
        if (punchAnimTimer > 0f) punchAnimTimer = (punchAnimTimer - dt).coerceAtLeast(0f)

        // Update NPCs (chasing thugs + lively walking citizens along sidewalks!)
        for (npc in npcs) {
            if (npc.knockedTimer > 0f) {
                npc.knockedTimer = (npc.knockedTimer - dt).coerceAtLeast(0f)
                continue
            }
            var engaged = false
            if (npc.isThug) {
                val d = hypot(playerX - npc.x, playerZ - npc.z)
                if (d in 2.2f..14f && !isRiding) {
                    val ang = kotlin.math.atan2(playerZ - npc.z, playerX - npc.x)
                    npc.heading = ang
                    npc.x += cos(ang) * 2.2f * dt
                    npc.z += sin(ang) * 2.2f * dt
                    engaged = true
                } else if (d < 2.2f && !godMode && !isRiding && (Math.random() < 0.015)) {
                    onPlayerDamaged?.invoke(-4L)
                    engaged = true
                }
            }
            if (!engaged && npc.walkSpeed > 0f && npc.patrolRange > 0.5f) {
                if (npc.patrolAxisX) {
                    npc.x += npc.walkDir * npc.walkSpeed * dt
                    npc.heading = if (npc.walkDir > 0f) PI.toFloat() * 0.5f else -PI.toFloat() * 0.5f
                    if (npc.x > npc.homeX + npc.patrolRange) npc.walkDir = -1f
                    if (npc.x < npc.homeX - npc.patrolRange) npc.walkDir = 1f
                } else {
                    npc.z += npc.walkDir * npc.walkSpeed * dt
                    npc.heading = if (npc.walkDir > 0f) 0f else PI.toFloat()
                    if (npc.z > npc.homeZ + npc.patrolRange) npc.walkDir = -1f
                    if (npc.z < npc.homeZ - npc.patrolRange) npc.walkDir = 1f
                }
            }
        }

        // Update traffic & police along their axis & heading
        for (v in vehicles) {
            if (v.pathAxisX) {
                val dir = if (sin(v.heading) >= 0f) 1f else -1f
                v.x += dir * v.speed * dt
                if (v.x > v.maxCoord) v.heading = -PI.toFloat() * 0.5f
                if (v.x < v.minCoord) v.heading = PI.toFloat() * 0.5f
            } else {
                val dir = if (cos(v.heading) >= 0f) 1f else -1f
                v.z += dir * v.speed * dt
                if (v.z > v.maxCoord) v.heading = PI.toFloat()
                if (v.z < v.minCoord) v.heading = 0f
            }
        }

        if (cinematicMode) {
            cinematicOrbitDeg = (cinematicOrbitDeg + 10f * dt) % 360f
            return
        }

        // Player & Bike Physics
        val offroad = isOffroadSurface(playerX, playerZ)
        if (isRiding) {
            val maxMs = (bikeTopSpeedKmh / 3.6f) * (if (offroad) bikeOffroadGrip.coerceIn(0.45f, 1.1f) else 1.0f)
            val accelRate = 18f * bikeAccel
            isNosActive = nosPressed && nosCharge > 2f && (gasPressed || joyY < -0.2f)
            if (isNosActive) {
                nosCharge = (nosCharge - 26f * dt).coerceAtLeast(0f)
            } else {
                nosCharge = (nosCharge + 8f * dt).coerceAtMost(100f)
            }

            val throttle = when {
                gasPressed -> 1f
                brakePressed -> -0.7f
                joyY < -0.15f -> -joyY
                joyY > 0.25f -> -joyY * 0.6f
                else -> 0f
            }
            val nosMult = if (isNosActive) 1.48f else 1.0f
            if (throttle > 0f) {
                speedMs = (speedMs + throttle * accelRate * nosMult * dt).coerceAtMost(maxMs * nosMult)
            } else if (throttle < 0f) {
                speedMs = (speedMs + throttle * 24f * dt).coerceAtLeast(-8f)
            } else {
                speedMs *= (1f - 1.6f * dt).coerceAtLeast(0f)
                if (abs(speedMs) < 0.2f) speedMs = 0f
            }

            val steerFactor = (abs(speedMs) / 6f).coerceIn(0.35f, 1.0f)
            playerHeading += joyX * 2.2f * bikeHandling * steerFactor * dt
            wheelieAngle = if (isNosActive && speedMs > 8f) 0.22f else (wheelieAngle * 0.9f)

            val nx = playerX + sin(playerHeading) * speedMs * dt
            val nz = playerZ + cos(playerHeading) * speedMs * dt
            if (!collidesWorldBoundary(nx, nz)) {
                playerX = nx
                playerZ = nz
            } else {
                speedMs *= -0.2f
            }
            bikeX = playerX
            bikeZ = playerZ
            bikeHeading = playerHeading
        } else {
            // On-foot movement
            val moveX = joyX
            val moveY = -joyY
            val mag = hypot(moveX, moveY)
            if (mag > 0.1f) {
                val targetAngle = kotlin.math.atan2(moveX, moveY)
                playerHeading = targetAngle
                val walkSpeed = if (godMode) 15f else 7.2f
                speedMs = walkSpeed * mag.coerceAtMost(1f)
                walkCycle += dt * 10f
                val nx = playerX + sin(playerHeading) * speedMs * dt
                val nz = playerZ + cos(playerHeading) * speedMs * dt
                if (!collidesWorldBoundary(nx, nz)) {
                    playerX = nx
                    playerZ = nz
                }
            } else {
                speedMs = 0f
            }
        }

        // Gravity & Ground
        val groundY = terrainHeightAt(playerX, playerZ).coerceAtLeast(0f)
        if (!isGrounded || playerY > groundY) {
            verticalVel -= 22f * dt
            playerY += verticalVel * dt
            if (playerY <= groundY) {
                playerY = groundY
                verticalVel = 0f
                isGrounded = true
            }
        } else {
            playerY = groundY
        }
        if (isRiding) bikeY = playerY

        // Police Patrol Tilang Check!
        val currentKmh = abs(speedMs) * 3.6f
        val isBalapLiar = activeQuest?.kind == QuestKind.BALAP_LIAR
        if (!hasSimAllDocs && !godMode && isRiding && tilangCooldown <= 0f && (currentKmh > 65f || isBalapLiar)) {
            for (v in vehicles) {
                if (v.isPolice && hypot(v.x - playerX, v.z - playerZ) < 22f) {
                    tilangCooldown = 14f
                    speedMs = 0f
                    onPoliceTilang?.invoke(25_000L)
                    break
                }
            }
        }

        // Active Quest Checkpoint Check
        val q = activeQuest
        if (q != null && q.kind != QuestKind.BRAWL_FIGHT) {
            if (questStage == 0) {
                val dStart = hypot(playerX - q.targetX, playerZ - q.targetZ)
                if (dStart < 14f) {
                    if (q.kind == QuestKind.SAMSAT_LEGAL) {
                        if (hasSimAllDocs) {
                            activeQuest = null
                            onQuestCompleted?.invoke(q)
                        }
                    } else if (q.targetX == q.goalX && q.targetZ == q.goalZ) {
                        activeQuest = null
                        onQuestCompleted?.invoke(q)
                    } else {
                        questStage = 1
                    }
                }
            } else {
                val dGoal = hypot(playerX - q.goalX, playerZ - q.goalZ)
                if (dGoal < 16f) {
                    activeQuest = null
                    questStage = 0
                    onQuestCompleted?.invoke(q)
                }
            }
        }
    }

    private fun collidesWorldBoundary(x: Float, z: Float): Boolean {
        if (x > 450f || z > 380f || x < -510f || z < -470f) return true
        if (x in -10f..40f && (z < -22f || z > 2f)) return true
        return false
    }

    fun getNearbyPoi(): Pair<String, String>? {
        for (poi in GameCatalog.WORLD_POIS) {
            if (hypot(playerX - poi.x, playerZ - poi.z) < 16f) {
                return poi.kind to poi.name
            }
        }
        return null
    }
}
