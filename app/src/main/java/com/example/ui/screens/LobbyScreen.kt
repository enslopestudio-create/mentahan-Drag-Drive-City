package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Redeem
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.BikeMod
import com.example.data.model.CinematicSpot
import com.example.data.model.EngineType
import com.example.data.model.ExhaustType
import com.example.data.model.GameCatalog
import com.example.data.model.PaintType
import com.example.data.model.PlayerProfile
import com.example.data.model.RimType
import com.example.data.model.TireType
import com.example.data.model.WeatherType
import com.example.data.model.WorldConfig
import com.example.ui.components.GarageAndModDialog
import com.example.ui.components.MobiladorAdminDialog
import com.example.ui.components.RedeemCodeDialog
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

@Composable
fun LobbyScreen(
    profile: PlayerProfile,
    bikeMods: Map<String, BikeMod>,
    worldConfig: WorldConfig?,
    localUpdateTitle: String,
    localUpdateTargetMillis: Long,
    isSuperAdmin: Boolean,
    godModeEnabled: Boolean,
    bodyScale: Float,
    weather: WeatherType,
    onStartStory: () -> Unit,
    onStartMultiplayer: () -> Unit,
    onStartCinematic: (CinematicSpot) -> Unit,
    onOpenSettings: () -> Unit,
    onOpenCredits: () -> Unit,
    onRedeemCode: (String) -> Unit,
    onSpawnBike: (String) -> Unit,
    onApplyMod: (String, ExhaustType, RimType, PaintType, EngineType, Boolean, TireType, Long) -> Unit,
    onSubmitAdminCode: (String) -> Boolean,
    onToggleGodMode: (Boolean) -> Unit,
    onBodyScaleChange: (Float) -> Unit,
    onGrantMoney: (String, Long) -> Unit,
    onSetUpdateCountdown: (String, Float) -> Unit,
    onSetWeather: (WeatherType) -> Unit,
    onSignOut: () -> Unit
) {
    var showRedeem by remember { mutableStateOf(false) }
    var showGarage by remember { mutableStateOf(false) }
    var showCinematicPicker by remember { mutableStateOf(false) }
    var showAdminDialog by remember { mutableStateOf(false) }
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(Unit) {
        while (true) {
            nowMillis = System.currentTimeMillis()
            delay(1000L)
        }
    }

    val targetEpoch = worldConfig?.targetEpochMillis?.takeIf { it > 0L } ?: localUpdateTargetMillis
    val updateTitle = worldConfig?.updateTitle?.takeIf { it.isNotBlank() } ?: localUpdateTitle
    val remainingSec = ((targetEpoch - nowMillis) / 1000L).coerceAtLeast(0L)
    val hrs = remainingSec / 3600L
    val mins = (remainingSec % 3600L) / 60L
    val secs = remainingSec % 60L

    val activeBike = GameCatalog.getBike(profile.selectedBikeId)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(AsphaltDark, Color(0xFF101828))))
            .safeDrawingPadding()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Left Profile & Update Countdown Card
            Column(
                modifier = Modifier
                    .weight(0.95f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(22.dp))
                    .background(CarbonPanel)
                    .border(1.dp, CarbonBorder, RoundedCornerShape(22.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource(R.drawable.ic_launcher_art),
                            contentDescription = "Drag Drive City",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(56.dp)
                                .clip(RoundedCornerShape(14.dp))
                        )
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text("DRAG DRIVE CITY", style = MaterialTheme.typography.titleLarge, color = TurboAmber)
                            Text("Pulau Panci & Batulicin", style = MaterialTheme.typography.bodyMedium, color = NitroCyan)
                        }
                    }

                    // Player Identity
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(AsphaltDark)
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (isSuperAdmin) {
                                Text(
                                    "[ADMIN] ",
                                    color = AdminGold,
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }
                            Text(profile.username, style = MaterialTheme.typography.titleMedium, color = Color.White)
                        }
                        Text(profile.email, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                        Text("Uang: Rp ${formatRupiah(profile.money)}", style = MaterialTheme.typography.titleMedium, color = PalmEmerald)
                        Text("Motor Aktif: ${activeBike.name}", style = MaterialTheme.typography.bodyMedium, color = TurboAmber)
                        Text(
                            "Surat: SIM ${if (profile.hasSim) "✓" else "✗"} • STNK ${if (profile.hasStnk) "✓" else "✗"} • Pajak ${if (profile.hasPajak) "✓" else "✗"}",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (profile.hasSim && profile.hasStnk && profile.hasPajak) PalmEmerald else SirenCrimson
                        )
                        Text(
                            "Misi Utama: ${profile.completedMainQuests.size}/10 • Side Misi: ${profile.completedSideQuests.size}/25",
                            style = MaterialTheme.typography.labelSmall,
                            color = NitroCyan
                        )
                    }

                    // Live Update Countdown Banner
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(AsphaltDark.copy(alpha = 0.9f))
                            .border(1.dp, NitroCyan.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.Timer, contentDescription = null, tint = NitroCyan, modifier = Modifier.size(22.dp))
                        Spacer(Modifier.width(8.dp))
                        Column {
                            Text(updateTitle, style = MaterialTheme.typography.labelLarge, color = Color.White)
                            Text(
                                "Countdown: %02d:%02d:%02d".format(hrs, mins, secs),
                                style = MaterialTheme.typography.bodyMedium,
                                color = NitroCyan
                            )
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { showAdminDialog = true },
                        modifier = Modifier.weight(1f).testTag("lobby_admin_button")
                    ) {
                        Icon(Icons.Filled.Security, contentDescription = null, tint = AdminGold, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(if (isSuperAdmin) "Admin" else "K7ADMIN12", color = AdminGold)
                    }
                    OutlinedButton(
                        onClick = onSignOut,
                        modifier = Modifier.weight(1f).testTag("sign_out_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, tint = SirenCrimson, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Keluar", color = SirenCrimson)
                    }
                }
            }

            // Right Action Grid
            Column(
                modifier = Modifier
                    .weight(1.25f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    LobbyTileButton(
                        title = "STORY MODE",
                        subtitle = "Jelajah Pulau Panci & Batulicin • 10 Main + 25 Side Misi",
                        icon = Icons.Filled.PlayArrow,
                        accent = TurboAmber,
                        onClick = onStartStory,
                        modifier = Modifier.weight(1f).fillMaxHeight().testTag("start_story_button")
                    )
                    LobbyTileButton(
                        title = "MULTIPLAYER",
                        subtitle = "Balap & Nongkrong Live Server Firebase",
                        icon = Icons.Filled.Groups,
                        accent = NitroCyan,
                        onClick = onStartMultiplayer,
                        modifier = Modifier.weight(1f).fillMaxHeight().testTag("start_multiplayer_button")
                    )
                }

                Row(
                    modifier = Modifier.weight(0.9f).fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    LobbyTileButton(
                        title = "CINEMATIC MODE",
                        subtitle = "Pilih Lokasi Map & Foto Gaya 3D",
                        icon = Icons.Filled.CameraAlt,
                        accent = PalmEmerald,
                        onClick = { showCinematicPicker = true },
                        modifier = Modifier.weight(1f).fillMaxHeight().testTag("cinematic_mode_button")
                    )
                    LobbyTileButton(
                        title = "GARASI & MODIF",
                        subtitle = "Spawn ${profile.ownedBikes.size} Motor & Modif Detail",
                        icon = Icons.Filled.Build,
                        accent = Color(0xFFA855F7),
                        onClick = { showGarage = true },
                        modifier = Modifier.weight(1f).fillMaxHeight().testTag("lobby_garage_button")
                    )
                }

                Row(
                    modifier = Modifier.height(64.dp).fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = { showRedeem = true },
                        colors = ButtonDefaults.buttonColors(containerColor = CarbonPanel),
                        modifier = Modifier.weight(1f).fillMaxHeight().testTag("lobby_redeem_button")
                    ) {
                        Icon(Icons.Filled.Redeem, contentDescription = null, tint = TurboAmber)
                        Spacer(Modifier.width(6.dp))
                        Text("Redeem Code", color = Color.White)
                    }
                    Button(
                        onClick = onOpenSettings,
                        colors = ButtonDefaults.buttonColors(containerColor = CarbonPanel),
                        modifier = Modifier.weight(1f).fillMaxHeight().testTag("lobby_settings_button")
                    ) {
                        Icon(Icons.Filled.Settings, contentDescription = null, tint = NitroCyan)
                        Spacer(Modifier.width(6.dp))
                        Text("Settings", color = Color.White)
                    }
                    Button(
                        onClick = onOpenCredits,
                        colors = ButtonDefaults.buttonColors(containerColor = CarbonPanel),
                        modifier = Modifier.weight(1f).fillMaxHeight().testTag("lobby_credits_button")
                    ) {
                        Icon(Icons.Filled.Info, contentDescription = null, tint = PalmEmerald)
                        Spacer(Modifier.width(6.dp))
                        Text("Credits", color = Color.White)
                    }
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
            onSpawnBike = onSpawnBike,
            onApplyMod = onApplyMod,
            onDismiss = { showGarage = false }
        )
    }

    if (showCinematicPicker) {
        CinematicSpotPickerDialog(
            onSelectSpot = { spot ->
                showCinematicPicker = false
                onStartCinematic(spot)
            },
            onDismiss = { showCinematicPicker = false }
        )
    }

    if (showAdminDialog) {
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
            onDismiss = { showAdminDialog = false }
        )
    }
}

@Composable
private fun LobbyTileButton(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        colors = ButtonDefaults.buttonColors(containerColor = CarbonPanel),
        modifier = modifier.border(1.5.dp, accent.copy(alpha = 0.7f), RoundedCornerShape(20.dp))
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(8.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(34.dp))
            Spacer(Modifier.height(6.dp))
            Text(title, style = MaterialTheme.typography.titleLarge, color = accent)
            Spacer(Modifier.height(2.dp))
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
        }
    }
}

@Composable
private fun CinematicSpotPickerDialog(
    onSelectSpot: (CinematicSpot) -> Unit,
    onDismiss: () -> Unit
) {
    androidx.compose.ui.window.Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(CarbonPanel)
                .border(1.dp, PalmEmerald, RoundedCornerShape(20.dp))
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("Pilih Lokasi Map Cinematic Mode", style = MaterialTheme.typography.titleLarge, color = PalmEmerald)
            Text("Pilih spot terbaik di Pulau Panci & Batulicin untuk memoto gaya!", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
            GameCatalog.CINEMATIC_SPOTS.forEach { spot ->
                Button(
                    onClick = { onSelectSpot(spot) },
                    colors = ButtonDefaults.buttonColors(containerColor = AsphaltDark),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(spot.name, color = Color.White, fontWeight = FontWeight.Bold)
                        Text(spot.district, color = NitroCyan, style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
            OutlinedButton(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) {
                Text("Batal")
            }
        }
    }
}
