package com.example.ui.screens

import android.view.KeyEvent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.DirectionsBike
import androidx.compose.material.icons.filled.Fastfood
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Redeem
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SportsMma
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.data.model.BikeMod
import com.example.data.model.CinematicSpot
import com.example.data.model.EngineType
import com.example.data.model.ExhaustType
import com.example.data.model.FoodItem
import com.example.data.model.GameCatalog
import com.example.data.model.GameSettings
import com.example.data.model.PaintType
import com.example.data.model.PlayerProfile
import com.example.data.model.PublicPlayer
import com.example.data.model.QuestSpec
import com.example.data.model.RimType
import com.example.data.model.TireType
import com.example.data.model.WeatherType
import com.example.data.model.WorldConfig
import com.example.engine3d.Game3DViewport
import com.example.engine3d.GameGLSurfaceView
import com.example.engine3d.GameRenderer
import com.example.engine3d.GameWorldSimulation
import com.example.engine3d.HudTelemetry
import com.example.ui.GameMode
import com.example.ui.components.FullMapDialog
import com.example.ui.components.GarageAndModDialog
import com.example.ui.components.MobiladorAdminDialog
import com.example.ui.components.QuestLogDialog
import com.example.ui.components.RedeemCodeDialog
import com.example.ui.components.SamsatLegalDialog
import com.example.ui.components.WarungShopDialog
import com.example.ui.formatRupiah
import com.example.ui.theme.AdminGold
import com.example.ui.theme.AsphaltDark
import com.example.ui.theme.CarbonBorder
import com.example.ui.theme.CarbonPanel
import com.example.ui.theme.NitroCyan
import com.example.ui.theme.PalmEmerald
import com.example.ui.theme.SirenCrimson
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TurboAmber
import kotlinx.coroutines.delay
import kotlin.math.hypot
import kotlin.math.roundToInt

@Composable
fun GamePlayScreen(
    mode: GameMode,
    initialCinematicSpot: CinematicSpot?,
    profile: PlayerProfile,
    bikeMods: Map<String, BikeMod>,
    settings: GameSettings,
    weather: WeatherType,
    worldConfig: WorldConfig?,
    localUpdateTitle: String,
    localUpdateTargetMillis: Long,
    activeQuest: QuestSpec?,
    onlinePlayers: List<PublicPlayer>,
    isSuperAdmin: Boolean,
    godModeEnabled: Boolean,
    bodyScale: Float,
    onUpdateSoundTelemetry: (Boolean, Float, Boolean, Boolean, Boolean, ExhaustType, Int, Boolean) -> Unit,
    onPlayJumpSfx: () -> Unit,
    onPlayPunchSfx: () -> Unit,
    onPlayHornSfx: () -> Unit = {},
    onSyncMultiplayer: (Float, Float, Float, Float, Float) -> Unit,
    onQuestCompleted: (QuestSpec) -> Unit,
    onPoliceTilang: (Long) -> Unit,
    onPlayerDamaged: (Long) -> Unit,
    onStartQuest: (QuestSpec) -> Unit,
    onCancelQuest: () -> Unit,
    onSpawnBike: (String) -> Unit,
    onApplyMod: (String, ExhaustType, RimType, PaintType, EngineType, Boolean, TireType, Long) -> Unit,
    onBuyFood: (FoodItem, () -> Unit) -> Unit,
    onBuyDoc: (String, Long) -> Unit,
    onRedeemCode: (String) -> Unit,
    onCycleWeather: () -> Unit,
    onSetWeather: (WeatherType) -> Unit,
    onSubmitAdminCode: (String) -> Boolean,
    onToggleGodMode: (Boolean) -> Unit,
    onBodyScaleChange: (Float) -> Unit,
    onGrantMoney: (String, Long) -> Unit,
    onSetUpdateCountdown: (String, Float) -> Unit,
    onOpenSettings: () -> Unit,
    onShowToast: (String) -> Unit,
    onBackToLobby: () -> Unit
) {
    val context = LocalContext.current
    var telemetry by remember { mutableStateOf(HudTelemetry()) }
    val sim = remember { GameWorldSimulation() }

    val renderer = remember {
        GameRenderer(sim) { hud ->
            telemetry = hud
        }
    }
    val glView = remember { GameGLSurfaceView(context, renderer) }

    // Wire simulation callbacks
    DisposableEffect(Unit) {
        sim.onQuestCompleted = { q -> onQuestCompleted(q) }
        sim.onPoliceTilang = { fine -> onPoliceTilang(fine) }
        sim.onPlayerDamaged = { delta -> onPlayerDamaged(delta) }
        sim.onPunchHit = { onPlayPunchSfx() }
        onDispose { }
    }

    // Apply initial cinematic mode if launched in Cinematic Mode
    LaunchedEffect(mode, initialCinematicSpot) {
        if (mode == GameMode.CINEMATIC && initialCinematicSpot != null) {
            sim.enterCinematicSpot(initialCinematicSpot)
        } else {
            sim.exitCinematicMode()
        }
    }

    // Sync state into renderer & simulation
    val bikeSpec = GameCatalog.getBike(profile.selectedBikeId)
    val bikeMod = bikeMods[profile.selectedBikeId] ?: BikeMod(bikeId = profile.selectedBikeId)
    LaunchedEffect(profile, bikeMod, settings, weather, isSuperAdmin, godModeEnabled, bodyScale, activeQuest, onlinePlayers) {
        renderer.settings = settings
        renderer.weather = weather
        renderer.currentBikeSpec = bikeSpec
        renderer.currentBikeMod = bikeMod
        renderer.remotePlayers = if (mode == GameMode.MULTIPLAYER) onlinePlayers else emptyList()
        renderer.localUsername = profile.username
        renderer.localIsAdmin = isSuperAdmin

        sim.bikeTopSpeedKmh = bikeSpec.topSpeedKmh + bikeMod.exhaustEnum().speedBonus + bikeMod.engineEnum().speedBonus
        sim.bikeAccel = bikeSpec.accel + bikeMod.engineEnum().accelBonus
        sim.bikeHandling = bikeSpec.handling + bikeMod.rimEnum().handlingBonus
        sim.bikeOffroadGrip = (bikeSpec.offroadGrip + bikeMod.tireEnum().offroadBonus).coerceIn(0.45f, 1.8f)
        sim.hasSimAllDocs = profile.hasSim && profile.hasStnk && profile.hasPajak
        sim.godMode = godModeEnabled
        sim.bodyScale = bodyScale
        sim.activeQuest = activeQuest
    }

    // Update sound engine & multiplayer sync periodically
    LaunchedEffect(telemetry, weather, bikeMod) {
        onUpdateSoundTelemetry(
            telemetry.isRiding,
            telemetry.speedKmh,
            sim.isNosActive,
            telemetry.policeAlert && telemetry.speedKmh > 60f,
            weather == WeatherType.HUJAN,
            bikeMod.exhaustEnum(),
            telemetry.nearbyTrafficCount,
            telemetry.inCityZone
        )
    }

    LaunchedEffect(mode) {
        if (mode == GameMode.MULTIPLAYER) {
            while (true) {
                onSyncMultiplayer(sim.playerX, sim.playerY, sim.playerZ, sim.playerHeading, telemetry.speedKmh)
                delay(450L)
            }
        }
    }

    // Countdown tick
    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            nowMs = System.currentTimeMillis()
            delay(1000L)
        }
    }
    val targetEpoch = worldConfig?.targetEpochMillis?.takeIf { it > 0L } ?: localUpdateTargetMillis
    val remSec = ((targetEpoch - nowMs) / 1000L).coerceAtLeast(0L)

    // Dialog states
    var showPause by remember { mutableStateOf(false) }
    var showRedeem by remember { mutableStateOf(false) }
    var showGarage by remember { mutableStateOf(false) }
    var showQuests by remember { mutableStateOf(false) }
    var showWarung by remember { mutableStateOf(false) }
    var showSamsat by remember { mutableStateOf(false) }
    var showFullMap by remember { mutableStateOf(false) }
    var showAdmin by remember { mutableStateOf(false) }
    var hideCinematicHud by remember { mutableStateOf(false) }

    // Mobilador keyboard buffer for K7ADMIN12
    var keyBuffer by remember { mutableStateOf("") }

    BackHandler {
        if (showPause) showPause = false else showPause = true
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .onPreviewKeyEvent { ev ->
                val code = ev.nativeKeyEvent.keyCode
                val isDown = ev.type == KeyEventType.KeyDown
                val isUp = ev.type == KeyEventType.KeyUp

                if (isDown && ev.nativeKeyEvent.unicodeChar != 0) {
                    val ch = ev.nativeKeyEvent.unicodeChar.toChar().uppercaseChar()
                    if (ch.isLetterOrDigit()) {
                        keyBuffer = (keyBuffer + ch).takeLast(12)
                        if (keyBuffer.endsWith("K7ADMIN12")) {
                            onSubmitAdminCode("K7ADMIN12")
                            keyBuffer = ""
                        }
                    }
                }

                when (code) {
                    KeyEvent.KEYCODE_W, KeyEvent.KEYCODE_DPAD_UP -> {
                        if (isDown) { sim.gasPressed = true; sim.joyY = -1f }
                        if (isUp) { sim.gasPressed = false; sim.joyY = 0f }
                        true
                    }
                    KeyEvent.KEYCODE_S, KeyEvent.KEYCODE_DPAD_DOWN -> {
                        if (isDown) { sim.brakePressed = true; sim.joyY = 1f }
                        if (isUp) { sim.brakePressed = false; sim.joyY = 0f }
                        true
                    }
                    KeyEvent.KEYCODE_A, KeyEvent.KEYCODE_DPAD_LEFT -> {
                        if (isDown) sim.joyX = -1f
                        if (isUp) sim.joyX = 0f
                        true
                    }
                    KeyEvent.KEYCODE_D, KeyEvent.KEYCODE_DPAD_RIGHT -> {
                        if (isDown) sim.joyX = 1f
                        if (isUp) sim.joyX = 0f
                        true
                    }
                    KeyEvent.KEYCODE_SPACE -> {
                        if (isDown) {
                            sim.triggerJump()
                            onPlayJumpSfx()
                        }
                        true
                    }
                    KeyEvent.KEYCODE_SHIFT_LEFT, KeyEvent.KEYCODE_SHIFT_RIGHT -> {
                        sim.nosPressed = isDown
                        true
                    }
                    KeyEvent.KEYCODE_F -> {
                        if (isDown) sim.triggerPunch()
                        true
                    }
                    KeyEvent.KEYCODE_E -> {
                        if (isDown) sim.toggleMount()
                        true
                    }
                    KeyEvent.KEYCODE_M -> {
                        if (isDown) showFullMap = true
                        true
                    }
                    KeyEvent.KEYCODE_H -> {
                        if (isDown) onPlayHornSfx()
                        true
                    }
                    else -> false
                }
            }
    ) {
        // 3D OpenGL ES Surface
        Game3DViewport(
            surfaceView = glView,
            modifier = Modifier.fillMaxSize()
        )

        // Projected 3D Player Nameplates
        if (!hideCinematicHud) {
            telemetry.playerTags.forEach { tag ->
                Box(
                    modifier = Modifier
                        .offset { IntOffset(tag.screenX.roundToInt() - 48, tag.screenY.roundToInt() - 28) }
                        .clip(RoundedCornerShape(8.dp))
                        .background(AsphaltDark.copy(alpha = 0.72f))
                        .border(1.dp, if (tag.isAdmin) AdminGold else NitroCyan, RoundedCornerShape(8.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = tag.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (tag.isAdmin) AdminGold else Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // CINEMATIC MODE OVERLAY
        if (mode == GameMode.CINEMATIC) {
            if (hideCinematicHud) {
                IconButton(
                    onClick = { hideCinematicHud = false },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .safeDrawingPadding()
                        .padding(12.dp)
                ) {
                    Icon(Icons.Filled.Visibility, contentDescription = "Tampilkan UI", tint = Color.White)
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .safeDrawingPadding()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    // Top spot picker
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            GameCatalog.CINEMATIC_SPOTS.forEach { spot ->
                                FilterChip(
                                    selected = false,
                                    onClick = { sim.enterCinematicSpot(spot) },
                                    label = { Text(spot.district) }
                                )
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            IconButton(onClick = { hideCinematicHud = true }) {
                                Icon(Icons.Filled.VisibilityOff, contentDescription = "Sembunyikan HUD", tint = Color.White)
                            }
                            Button(onClick = onBackToLobby) {
                                Text("Kembali Lobby")
                            }
                        }
                    }

                    // Bottom Camera & Pose Controls + Photo Shutter
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(AsphaltDark.copy(alpha = 0.82f))
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Zoom Kamera", style = MaterialTheme.typography.labelSmall, color = NitroCyan)
                            Slider(
                                value = sim.cinematicZoom,
                                onValueChange = { sim.cinematicZoom = it },
                                valueRange = 3.5f..14f
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("Pose Standar", "Gaya Juara", "Santai").forEachIndexed { idx, label ->
                                FilterChip(
                                    selected = sim.cinematicPoseIndex == idx,
                                    onClick = { sim.cinematicPoseIndex = idx },
                                    label = { Text(label) }
                                )
                            }
                        }
                        Button(
                            onClick = {
                                glView.capturePhotoToGallery { _, msg ->
                                    onShowToast(msg)
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = TurboAmber),
                            modifier = Modifier.height(50.dp).testTag("cinematic_capture_button")
                        ) {
                            Icon(Icons.Filled.CameraAlt, contentDescription = null, tint = AsphaltDark)
                            Spacer(Modifier.width(6.dp))
                            Text("Foto Gaya!", color = AsphaltDark, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
            return@Box
        }

        // STANDARD GAMEPLAY HUD (Story & Multiplayer)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(10.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // TOP HUD ROW
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                // Top Left: Mini-map + Status Bars
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    // Mini-Map (clickable -> Full Map)
                    Box(
                        modifier = Modifier
                            .size(96.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0xFF0E4D7A).copy(alpha = 0.88f))
                            .border(2.dp, NitroCyan, RoundedCornerShape(14.dp))
                            .clickable { showFullMap = true }
                            .testTag("minimap_button")
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val cx = ((telemetry.posX + 550f) / 1100f).coerceIn(0f, 1f) * size.width
                            val cz = ((telemetry.posZ + 500f) / 950f).coerceIn(0f, 1f) * size.height
                            // Batulicin & Pulau Panci sketch
                            drawRect(Color(0xFF2D7A43), topLeft = Offset(size.width * 0.25f, size.height * 0.3f), size = androidx.compose.ui.geometry.Size(size.width * 0.2f, size.height * 0.3f))
                            drawRect(Color(0xFF398C4E), topLeft = Offset(size.width * 0.52f, size.height * 0.1f), size = androidx.compose.ui.geometry.Size(size.width * 0.38f, size.height * 0.72f))
                            // Full Asphalt Road Network on Mini-Map
                            GameWorldSimulation.ROAD_SEGMENTS.forEach { road ->
                                val x1 = if (road.isEastWest) road.centerX - road.length * 0.5f else road.centerX
                                val z1 = if (road.isEastWest) road.centerZ else road.centerZ - road.length * 0.5f
                                val x2 = if (road.isEastWest) road.centerX + road.length * 0.5f else road.centerX
                                val z2 = if (road.isEastWest) road.centerZ else road.centerZ + road.length * 0.5f
                                val p1 = Offset(((x1 + 550f) / 1100f).coerceIn(0f, 1f) * size.width, ((z1 + 500f) / 950f).coerceIn(0f, 1f) * size.height)
                                val p2 = Offset(((x2 + 550f) / 1100f).coerceIn(0f, 1f) * size.width, ((z2 + 500f) / 950f).coerceIn(0f, 1f) * size.height)
                                drawLine(
                                    color = if (road.isDragStrip) Color(0xFF00E5FF) else Color(0xFFCBD5E1),
                                    start = p1,
                                    end = p2,
                                    strokeWidth = if (road.width >= 18f) 3.5f else 2f
                                )
                            }
                            activeQuest?.let { aq ->
                                val qx = ((aq.goalX + 550f) / 1100f).coerceIn(0f, 1f) * size.width
                                val qz = ((aq.goalZ + 500f) / 950f).coerceIn(0f, 1f) * size.height
                                drawCircle(Color.Cyan, radius = 6f, center = Offset(qx, qz))
                            }
                            drawCircle(Color.Yellow, radius = 6f, center = Offset(cx, cz))
                        }
                        Text(
                            "MAP",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            modifier = Modifier.align(Alignment.BottomCenter).padding(2.dp)
                        )
                    }

                    // Player Stats Panel
                    Column(
                        modifier = Modifier
                            .width(210.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(AsphaltDark.copy(alpha = 0.8f))
                            .border(1.dp, CarbonBorder, RoundedCornerShape(14.dp))
                            .padding(8.dp),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Text("DARAH ${profile.hp} HP", style = MaterialTheme.typography.labelSmall, color = PalmEmerald)
                            Text("Rp ${formatRupiah(profile.money)}", style = MaterialTheme.typography.labelLarge, color = TurboAmber)
                        }
                        LinearProgressIndicator(
                            progress = { (profile.hp / 100f).coerceIn(0f, 1f) },
                            color = PalmEmerald,
                            trackColor = CarbonPanel,
                            modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(4.dp))
                        )
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Text("NOS ${telemetry.nosCharge.toInt()}%", style = MaterialTheme.typography.labelSmall, color = NitroCyan)
                            Text("${telemetry.fpsEstimate} FPS • LOD ${telemetry.lodRenderedCount}", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                        }
                        LinearProgressIndicator(
                            progress = { (telemetry.nosCharge / 100f).coerceIn(0f, 1f) },
                            color = NitroCyan,
                            trackColor = CarbonPanel,
                            modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(4.dp))
                        )
                        Text(
                            "${weather.label} • Update %02d:%02d:%02d".format(remSec / 3600L, (remSec % 3600L) / 60L, remSec % 60L),
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                    }
                }

                // Top Center: Quest & Police Alert Banner
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    if (activeQuest != null) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(AsphaltDark.copy(alpha = 0.85f))
                                .border(1.dp, NitroCyan, RoundedCornerShape(12.dp))
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                "${activeQuest.title} — ${telemetry.questStageLabel}",
                                style = MaterialTheme.typography.labelLarge,
                                color = NitroCyan
                            )
                        }
                    }
                    if (telemetry.policeAlert) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(SirenCrimson.copy(alpha = 0.9f))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text("PATROLI POLISI DEKAT! Awas Tilang (Belum Lengkap Surat)", style = MaterialTheme.typography.labelSmall, color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                // Top Right: Action Toolbar
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    HudChipButton(Icons.Filled.DirectionsBike, "Spawn", TurboAmber, "hud_spawn_bike") { showGarage = true }
                    HudChipButton(Icons.Filled.Assignment, "Misi", NitroCyan, "hud_quests") { showQuests = true }
                    HudChipButton(Icons.Filled.Cloud, "Cuaca", Color.White, "hud_weather") { onCycleWeather() }
                    HudChipButton(Icons.Filled.Security, if (isSuperAdmin) "ADMIN" else "K7", AdminGold, "hud_admin") { showAdmin = true }
                    HudChipButton(Icons.Filled.Menu, "Menu", Color.White, "hud_pause") { showPause = true }
                }
            }

            // BOTTOM CONTROLS ROW
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                // Bottom Left: Virtual Analog + Speedometer
                Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    VirtualAnalogStick(
                        sensitivity = settings.analogSensitivity,
                        onVector = { x, y ->
                            sim.joyX = x
                            sim.joyY = y
                        }
                    )
                    Column(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(AsphaltDark.copy(alpha = 0.78f))
                            .border(1.dp, CarbonBorder, RoundedCornerShape(14.dp))
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Text(
                            "${telemetry.speedKmh.toInt()} KM/H",
                            style = MaterialTheme.typography.headlineMedium,
                            color = if (sim.isNosActive) NitroCyan else TurboAmber
                        )
                        Text(
                            if (telemetry.isRiding) bikeSpec.name else "Jalan Kaki (Berkelahi)",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                    }
                }

                // Bottom Right: Context Interact + Action Buttons (Jump, NOS, Punch, Mount, Brake, Gas)
                Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    // Context Button (Warung / Bengkel / Samsat / Rumah)
                    val nearKind = telemetry.nearbyPoiKind
                    if (nearKind == "WARUNG" || nearKind == "BENGKEL" || nearKind == "SAMSAT" || nearKind == "HOME") {
                        Button(
                            onClick = {
                                when (nearKind) {
                                    "WARUNG" -> showWarung = true
                                    "BENGKEL", "HOME" -> showGarage = true
                                    "SAMSAT" -> showSamsat = true
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = PalmEmerald),
                            modifier = Modifier.testTag("context_interact_button")
                        ) {
                            Icon(Icons.Filled.Fastfood, contentDescription = null, tint = AsphaltDark, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Masuk ${telemetry.nearbyPoiName ?: nearKind}", color = AsphaltDark, fontWeight = FontWeight.Bold)
                        }
                    } else if (telemetry.nearbyNpcName != null) {
                        Text("Dekat: ${telemetry.nearbyNpcName} (Tekan Pukul untuk Berkelahi)", style = MaterialTheme.typography.labelSmall, color = TurboAmber)
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Bottom) {
                        // Mount / Dismount
                        ActionPadButton(
                            label = if (telemetry.isRiding) "Turun" else "Naik",
                            color = CarbonPanel,
                            onPressChange = {},
                            onClick = { sim.toggleMount() },
                            modifier = Modifier.testTag("mount_button")
                        )

                        // Jump ("Pair buat jumping")
                        ActionPadButton(
                            label = "Lompat",
                            color = PalmEmerald,
                            onPressChange = {},
                            onClick = {
                                sim.triggerJump()
                                onPlayJumpSfx()
                            },
                            modifier = Modifier.testTag("jump_button")
                        )

                        if (telemetry.isRiding) {
                            // Klakson (TIN)
                            ActionPadButton(
                                label = "TIN",
                                color = Color(0xFFE2E8F0),
                                sizeDp = 50,
                                onPressChange = {},
                                onClick = { onPlayHornSfx() },
                                modifier = Modifier.testTag("horn_button")
                            )
                            // NOS Boost
                            ActionPadButton(
                                label = "NOS",
                                color = NitroCyan,
                                onPressChange = { pressed -> sim.nosPressed = pressed },
                                onClick = {},
                                modifier = Modifier.testTag("nos_button")
                            )
                            // Brake
                            ActionPadButton(
                                label = "REM",
                                color = SirenCrimson,
                                onPressChange = { pressed -> sim.brakePressed = pressed },
                                onClick = {},
                                modifier = Modifier.testTag("brake_button")
                            )
                            // Gas
                            ActionPadButton(
                                label = "GAS",
                                color = TurboAmber,
                                sizeDp = 74,
                                onPressChange = { pressed -> sim.gasPressed = pressed },
                                onClick = {},
                                modifier = Modifier.testTag("gas_button")
                            )
                        } else {
                            // Fight / Berkelahi Punch
                            Button(
                                onClick = { sim.triggerPunch() },
                                shape = CircleShape,
                                colors = ButtonDefaults.buttonColors(containerColor = SirenCrimson),
                                modifier = Modifier.size(72.dp).testTag("punch_button")
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(Icons.Filled.SportsMma, contentDescription = "Berkelahi", tint = Color.White)
                                    Text("Pukul", style = MaterialTheme.typography.labelSmall, color = Color.White)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // DIALOGS
    if (showPause) {
        Dialog(onDismissRequest = { showPause = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(CarbonPanel)
                    .border(1.dp, TurboAmber, RoundedCornerShape(22.dp))
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("MENU JEDA (RESUME)", style = MaterialTheme.typography.headlineMedium, color = TurboAmber)
                Button(onClick = { showPause = false }, modifier = Modifier.fillMaxWidth().height(48.dp)) {
                    Text("Lanjutkan Main", fontWeight = FontWeight.Bold)
                }
                Button(
                    onClick = { showPause = false; showRedeem = true },
                    colors = ButtonDefaults.buttonColors(containerColor = AsphaltDark),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("pause_redeem_button")
                ) {
                    Icon(Icons.Filled.Redeem, contentDescription = null, tint = TurboAmber)
                    Spacer(Modifier.width(8.dp))
                    Text("Redeem Code", color = Color.White)
                }
                Button(
                    onClick = { showPause = false; onOpenSettings() },
                    colors = ButtonDefaults.buttonColors(containerColor = AsphaltDark),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Icon(Icons.Filled.Settings, contentDescription = null, tint = NitroCyan)
                    Spacer(Modifier.width(8.dp))
                    Text("Pengaturan Grafis & Audio", color = Color.White)
                }
                OutlinedButton(
                    onClick = { showPause = false; onBackToLobby() },
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Text("Kembali ke Lobby", color = SirenCrimson)
                }
            }
        }
    }

    if (showRedeem) {
        RedeemCodeDialog(
            redeemedCodes = profile.redeemedCodes,
            onRedeem = onRedeemCode,
            onDismiss = { showRedeem = false }
        )
    }

    if (showGarage) {
        GarageAndModDialog(
            profile = profile,
            modsMap = bikeMods,
            onSpawnBike = { bikeId ->
                onSpawnBike(bikeId)
                sim.spawnCurrentBikeBesidePlayer()
            },
            onApplyMod = onApplyMod,
            onDismiss = { showGarage = false }
        )
    }

    if (showQuests) {
        QuestLogDialog(
            profile = profile,
            activeQuest = activeQuest,
            onStartQuest = { q ->
                sim.questStage = 0
                sim.brawlKills = 0
                onStartQuest(q)
            },
            onCancelQuest = onCancelQuest,
            onDismiss = { showQuests = false }
        )
    }

    if (showWarung) {
        WarungShopDialog(
            profile = profile,
            onBuyFood = { food ->
                onBuyFood(food) { sim.nosCharge = 100f }
            },
            onDismiss = { showWarung = false }
        )
    }

    if (showSamsat) {
        SamsatLegalDialog(
            profile = profile,
            onBuyDoc = onBuyDoc,
            onDismiss = { showSamsat = false }
        )
    }

    if (showFullMap) {
        FullMapDialog(
            playerX = telemetry.posX,
            playerZ = telemetry.posZ,
            activeQuest = activeQuest,
            onlinePlayers = if (mode == GameMode.MULTIPLAYER) onlinePlayers else emptyList(),
            onTeleport = if (isSuperAdmin) { tx, tz ->
                sim.playerX = tx
                sim.playerZ = tz
                sim.playerY = sim.terrainHeightAt(tx, tz)
                sim.bikeX = tx
                sim.bikeZ = tz
                sim.bikeY = sim.playerY
            } else null,
            onDismiss = { showFullMap = false }
        )
    }

    if (showAdmin) {
        MobiladorAdminDialog(
            isSuperAdmin = isSuperAdmin,
            godModeEnabled = godModeEnabled,
            bodyScale = bodyScale,
            currentWeather = weather,
            onSubmitCode = onSubmitAdminCode,
            onToggleGodMode = onToggleGodMode,
            onBodyScaleChange = onBodyScaleChange,
            onGrantMoney = onGrantMoney,
            onSetUpdateCountdown = onSetUpdateCountdown,
            onSetWeather = onSetWeather,
            onDismiss = { showAdmin = false }
        )
    }
}

@Composable
private fun HudChipButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    tint: Color,
    tag: String,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(AsphaltDark.copy(alpha = 0.82f))
            .border(1.dp, CarbonBorder, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp)
            .testTag(tag)
    ) {
        Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(20.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = Color.White)
    }
}

@Composable
private fun ActionPadButton(
    label: String,
    color: Color,
    sizeDp: Int = 60,
    onPressChange: (Boolean) -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(sizeDp.dp)
            .clip(CircleShape)
            .background(color.copy(alpha = 0.88f))
            .border(2.dp, Color.White.copy(alpha = 0.45f), CircleShape)
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        onPressChange(true)
                        onClick()
                        tryAwaitRelease()
                        onPressChange(false)
                    }
                )
            }
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = if (color == CarbonPanel || color == SirenCrimson) Color.White else AsphaltDark,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun VirtualAnalogStick(
    sensitivity: Float,
    onVector: (Float, Float) -> Unit
) {
    val radiusPx = with(LocalDensity.current) { 52.dp.toPx() }
    var knobX by remember { mutableFloatStateOf(0f) }
    var knobY by remember { mutableFloatStateOf(0f) }

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(124.dp)
            .clip(CircleShape)
            .background(AsphaltDark.copy(alpha = 0.65f))
            .border(2.dp, NitroCyan.copy(alpha = 0.6f), CircleShape)
            .pointerInput(sensitivity) {
                detectDragGestures(
                    onDragEnd = {
                        knobX = 0f
                        knobY = 0f
                        onVector(0f, 0f)
                    },
                    onDragCancel = {
                        knobX = 0f
                        knobY = 0f
                        onVector(0f, 0f)
                    }
                ) { change, dragAmount ->
                    change.consume()
                    val nx = knobX + dragAmount.x
                    val ny = knobY + dragAmount.y
                    val dist = hypot(nx, ny)
                    if (dist > radiusPx) {
                        knobX = nx / dist * radiusPx
                        knobY = ny / dist * radiusPx
                    } else {
                        knobX = nx
                        knobY = ny
                    }
                    onVector(
                        ((knobX / radiusPx) * sensitivity).coerceIn(-1f, 1f),
                        ((knobY / radiusPx) * sensitivity).coerceIn(-1f, 1f)
                    )
                }
            }
    ) {
        Box(
            modifier = Modifier
                .offset { IntOffset(knobX.roundToInt(), knobY.roundToInt()) }
                .size(46.dp)
                .clip(CircleShape)
                .background(TurboAmber.copy(alpha = 0.9f))
                .border(2.dp, Color.White, CircleShape)
        )
    }
}
