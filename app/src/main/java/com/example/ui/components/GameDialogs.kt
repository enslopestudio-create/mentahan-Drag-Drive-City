package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DirectionsBike
import androidx.compose.material.icons.filled.Fastfood
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Redeem
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.BikeMod
import com.example.data.model.EngineType
import com.example.data.model.ExhaustType
import com.example.data.model.FoodItem
import com.example.data.model.GameCatalog
import com.example.data.model.PaintType
import com.example.data.model.PlayerProfile
import com.example.data.model.PublicPlayer
import com.example.data.model.QuestSpec
import com.example.data.model.RimType
import com.example.data.model.TireType
import com.example.data.model.WeatherType
import com.example.engine3d.GameWorldSimulation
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

@Composable
fun RedeemCodeDialog(
    redeemedCodes: List<String>,
    onRedeem: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var code by remember { mutableStateOf("") }
    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(CarbonPanel)
                .border(1.dp, TurboAmber, RoundedCornerShape(20.dp))
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Filled.Redeem, contentDescription = null, tint = TurboAmber)
                Spacer(Modifier.width(8.dp))
                Text("Redeem Code Hadiah", style = MaterialTheme.typography.titleLarge, color = TurboAmber, modifier = Modifier.weight(1f))
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Filled.Close, contentDescription = "Tutup")
                }
            }
            Text("Masukkan kode resmi untuk mendapatkan uang tunai:", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
            OutlinedTextField(
                value = code,
                onValueChange = { code = it },
                label = { Text("Kode Redeem (misal: Citywalkbek26)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("redeem_code_input")
            )
            if (redeemedCodes.isNotEmpty()) {
                Text("Sudah diklaim: ${redeemedCodes.joinToString(", ")}", style = MaterialTheme.typography.labelSmall, color = PalmEmerald)
            }
            Button(
                onClick = { onRedeem(code) },
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("redeem_submit_button")
            ) {
                Text("Klaim Sekarang", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun GarageAndModDialog(
    profile: PlayerProfile,
    modsMap: Map<String, BikeMod>,
    onSpawnBike: (String) -> Unit,
    onApplyMod: (String, ExhaustType, RimType, PaintType, EngineType, Boolean, TireType, Long) -> Unit,
    onDismiss: () -> Unit
) {
    var tab by remember { mutableIntStateOf(0) }
    val selectedSpec = GameCatalog.getBike(profile.selectedBikeId)
    val currentMod = modsMap[profile.selectedBikeId] ?: BikeMod(bikeId = profile.selectedBikeId)

    var exhaust by remember(currentMod) { mutableStateOf(currentMod.exhaustEnum()) }
    var rim by remember(currentMod) { mutableStateOf(currentMod.rimEnum()) }
    var paint by remember(currentMod) { mutableStateOf(currentMod.paintEnum()) }
    var engine by remember(currentMod) { mutableStateOf(currentMod.engineEnum()) }
    var nos by remember(currentMod) { mutableStateOf(currentMod.nosInstalled) }
    var tire by remember(currentMod) { mutableStateOf(currentMod.tireEnum()) }

    val totalCost = remember(exhaust, rim, paint, engine, nos, tire, currentMod) {
        var c = 0L
        if (exhaust != currentMod.exhaustEnum()) c += exhaust.price
        if (rim != currentMod.rimEnum()) c += rim.price
        if (paint != currentMod.paintEnum()) c += paint.price
        if (engine != currentMod.engineEnum()) c += engine.price
        if (nos && !currentMod.nosInstalled) c += 45_000L
        if (tire != currentMod.tireEnum()) c += tire.price
        c
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.88f)
                .fillMaxHeight(0.88f)
                .clip(RoundedCornerShape(22.dp))
                .background(CarbonPanel)
                .border(1.dp, CarbonBorder, RoundedCornerShape(22.dp))
                .padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Filled.DirectionsBike, contentDescription = null, tint = TurboAmber)
                Spacer(Modifier.width(8.dp))
                Text(
                    "GARASI & BENGKEL MODIF (${profile.ownedBikes.size}/${GameCatalog.BIKES.size} Motor)",
                    style = MaterialTheme.typography.titleLarge,
                    color = TurboAmber,
                    modifier = Modifier.weight(1f)
                )
                Text("Rp ${formatRupiah(profile.money)}", style = MaterialTheme.typography.titleMedium, color = PalmEmerald)
                IconButton(onClick = onDismiss) { Icon(Icons.Filled.Close, contentDescription = "Tutup") }
            }

            TabRow(selectedTabIndex = tab) {
                Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text("Spawn & Koleksi Motor") })
                Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text("Modif Detail: ${selectedSpec.name}") })
            }

            Spacer(Modifier.height(10.dp))

            if (tab == 0) {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(GameCatalog.BIKES) { bike ->
                        val owned = profile.ownedBikes.contains(bike.id)
                        val active = profile.selectedBikeId == bike.id
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (active) AsphaltDark else AsphaltDark.copy(alpha = 0.6f))
                                .border(1.dp, if (active) TurboAmber else CarbonBorder, RoundedCornerShape(14.dp))
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(bike.name, style = MaterialTheme.typography.titleMedium, color = if (owned) Color.White else TextSecondary)
                                Text(
                                    "${bike.category} • Top ${bike.topSpeedKmh.toInt()} km/h • ${bike.unlockLabel}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (owned) NitroCyan else TextSecondary
                                )
                            }
                            if (owned) {
                                Button(
                                    onClick = {
                                        onSpawnBike(bike.id)
                                        onDismiss()
                                    },
                                    modifier = Modifier.testTag("spawn_bike_${bike.id}")
                                ) {
                                    Text(if (active) "Spawn Sekarang" else "Pilih & Spawn")
                                }
                            } else {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.Lock, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Terkunci", style = MaterialTheme.typography.labelLarge, color = TextSecondary)
                                }
                            }
                        }
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Knalpot (Terlihat di Motor 3D + Tambah Speed)", style = MaterialTheme.typography.labelLarge, color = NitroCyan)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ExhaustType.entries.forEach { e ->
                            FilterChip(selected = exhaust == e, onClick = { exhaust = e }, label = { Text("${e.label} (${formatRupiah(e.price)})") })
                        }
                    }

                    Text("Velg & Jari-Jari (Berubah Warna 3D)", style = MaterialTheme.typography.labelLarge, color = NitroCyan)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        RimType.entries.forEach { r ->
                            FilterChip(selected = rim == r, onClick = { rim = r }, label = { Text("${r.label}") })
                        }
                    }

                    Text("Cat Body Motor", style = MaterialTheme.typography.labelLarge, color = NitroCyan)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PaintType.entries.forEach { p ->
                            FilterChip(selected = paint == p, onClick = { paint = p }, label = { Text(p.label) })
                        }
                    }

                    Text("Upgrade Mesin", style = MaterialTheme.typography.labelLarge, color = NitroCyan)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        EngineType.entries.forEach { eng ->
                            FilterChip(selected = engine == eng, onClick = { engine = eng }, label = { Text("${eng.label} (${formatRupiah(eng.price)})") })
                        }
                    }

                    Text("Jenis Ban (Drag Aspal vs Offroad Gunung)", style = MaterialTheme.typography.labelLarge, color = NitroCyan)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TireType.entries.forEach { t ->
                            FilterChip(selected = tire == t, onClick = { tire = t }, label = { Text(t.label) })
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Tabung NOS Biru + Api Nitro (Rp 45.000)", style = MaterialTheme.typography.titleMedium)
                            Text("Terpasang nyata di bodi belakang motor!", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                        }
                        Switch(checked = nos, onCheckedChange = { nos = it })
                    }
                }

                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = {
                        onApplyMod(profile.selectedBikeId, exhaust, rim, paint, engine, nos, tire, totalCost)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = TurboAmber),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("apply_bike_mod_button")
                ) {
                    Icon(Icons.Filled.Build, contentDescription = null, tint = AsphaltDark)
                    Spacer(Modifier.width(8.dp))
                    Text("Pasang Modifikasi (Total: Rp ${formatRupiah(totalCost)})", color = AsphaltDark, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun QuestLogDialog(
    profile: PlayerProfile,
    activeQuest: QuestSpec?,
    onStartQuest: (QuestSpec) -> Unit,
    onCancelQuest: () -> Unit,
    onDismiss: () -> Unit
) {
    var tab by remember { mutableIntStateOf(0) }
    val list = if (tab == 0) GameCatalog.MAIN_QUESTS else GameCatalog.SIDE_QUESTS

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.86f)
                .fillMaxHeight(0.86f)
                .clip(RoundedCornerShape(22.dp))
                .background(CarbonPanel)
                .border(1.dp, CarbonBorder, RoundedCornerShape(22.dp))
                .padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Text(
                    "DAFTAR MISI — MAIN (${profile.completedMainQuests.size}/10) • SIDE (${profile.completedSideQuests.size}/25)",
                    style = MaterialTheme.typography.titleLarge,
                    color = TurboAmber,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onDismiss) { Icon(Icons.Filled.Close, contentDescription = "Tutup") }
            }

            TabRow(selectedTabIndex = tab) {
                Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text("10 Main Misi (Aerox Finale)") })
                Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text("25 Side Misi (Motor Spesial)") })
            }

            Spacer(Modifier.height(8.dp))
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(list) { quest ->
                    val done = if (quest.isMain) profile.completedMainQuests.contains(quest.id)
                    else profile.completedSideQuests.contains(quest.id)
                    val isRunning = activeQuest?.id == quest.id
                    val bikeName = GameCatalog.getBike(quest.rewardBikeId).name
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(AsphaltDark.copy(alpha = 0.8f))
                            .border(1.dp, if (isRunning) NitroCyan else if (done) PalmEmerald else CarbonBorder, RoundedCornerShape(14.dp))
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "${if (quest.isMain) "MAIN" else "SIDE"} #${quest.number}: ${quest.title}",
                                style = MaterialTheme.typography.titleMedium,
                                color = if (done) PalmEmerald else Color.White
                            )
                            Text(quest.description, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                            Text(
                                "Hadiah: Rp ${formatRupiah(quest.rewardMoney)} + Motor $bikeName",
                                style = MaterialTheme.typography.labelLarge,
                                color = TurboAmber
                            )
                        }
                        if (isRunning) {
                            OutlinedButton(onClick = onCancelQuest) {
                                Text("Batalkan", color = SirenCrimson)
                            }
                        } else {
                            Button(
                                onClick = {
                                    onStartQuest(quest)
                                    onDismiss()
                                }
                            ) {
                                Text(if (done) "Ulangi" else "Mulai")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun WarungShopDialog(
    profile: PlayerProfile,
    onBuyFood: (FoodItem) -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(CarbonPanel)
                .border(1.dp, PalmEmerald, RoundedCornerShape(20.dp))
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Filled.Fastfood, contentDescription = null, tint = PalmEmerald)
                Spacer(Modifier.width(8.dp))
                Text("Warung Makan Kalimantan", style = MaterialTheme.typography.titleLarge, color = PalmEmerald, modifier = Modifier.weight(1f))
                IconButton(onClick = onDismiss) { Icon(Icons.Filled.Close, contentDescription = "Tutup") }
            }
            Text("Darah: ${profile.hp} HP • Uang: Rp ${formatRupiah(profile.money)}", style = MaterialTheme.typography.bodyMedium, color = NitroCyan)

            GameCatalog.FOODS.forEach { food ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(AsphaltDark)
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(food.name, style = MaterialTheme.typography.titleMedium)
                        Text("+${food.healHp} Darah${if (food.refillNos) " + Full NOS" else ""}", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                    }
                    Button(onClick = { onBuyFood(food) }) {
                        Text("Rp ${formatRupiah(food.price)}")
                    }
                }
            }
        }
    }
}

@Composable
fun SamsatLegalDialog(
    profile: PlayerProfile,
    onBuyDoc: (String, Long) -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(CarbonPanel)
                .border(1.dp, NitroCyan, RoundedCornerShape(20.dp))
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Filled.Verified, contentDescription = null, tint = NitroCyan)
                Spacer(Modifier.width(8.dp))
                Text("Samsat & Polres Batulicin", style = MaterialTheme.typography.titleLarge, color = NitroCyan, modifier = Modifier.weight(1f))
                IconButton(onClick = onDismiss) { Icon(Icons.Filled.Close, contentDescription = "Tutup") }
            }
            Text(
                "Lengkapi SIM, STNK, dan Pajak Motor agar tidak kena tilang Rp 25.000 saat bertemu patroli polisi!",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )

            DocRow("SIM C Resmi", 15_000L, profile.hasSim) { onBuyDoc("SIM", 15_000L) }
            DocRow("STNK Motor", 20_000L, profile.hasStnk) { onBuyDoc("STNK", 20_000L) }
            DocRow("Pajak Motor Tahunan", 10_000L, profile.hasPajak) { onBuyDoc("PAJAK", 10_000L) }
        }
    }
}

@Composable
private fun DocRow(title: String, cost: Long, active: Boolean, onBuy: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(AsphaltDark)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
        if (active) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = PalmEmerald)
                Spacer(Modifier.width(4.dp))
                Text("LUNAS", color = PalmEmerald, fontWeight = FontWeight.Bold)
            }
        } else {
            Button(onClick = onBuy) {
                Text("Bayar Rp ${formatRupiah(cost)}")
            }
        }
    }
}

@Composable
fun FullMapDialog(
    playerX: Float,
    playerZ: Float,
    activeQuest: QuestSpec?,
    onlinePlayers: List<PublicPlayer>,
    onTeleport: ((Float, Float) -> Unit)? = null,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.88f)
                .fillMaxHeight(0.88f)
                .clip(RoundedCornerShape(22.dp))
                .background(CarbonPanel)
                .border(1.dp, NitroCyan, RoundedCornerShape(22.dp))
                .padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Text(
                    "PETA PULAU PANCI & BATULICIN (KALIMANTAN SELATAN) — LUAS 2.4 x 2.4 KM",
                    style = MaterialTheme.typography.titleMedium,
                    color = TurboAmber,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onDismiss) { Icon(Icons.Filled.Close, contentDescription = "Tutup") }
            }

            Row(modifier = Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                // Canvas Map
                Box(
                    modifier = Modifier
                        .weight(1.4f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFF0E4D7A))
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        fun toMap(wx: Float, wz: Float): Offset {
                            val nx = ((wx + 550f) / 1100f).coerceIn(0f, 1f)
                            val nz = ((wz + 500f) / 950f).coerceIn(0f, 1f)
                            return Offset(nx * size.width, nz * size.height)
                        }

                        // Gunung Meratus West/North
                        val p0 = toMap(-520f, -480f)
                        val p1 = toMap(-260f, 380f)
                        drawRect(Color(0xFF3E5F39), topLeft = p0, size = Size(p1.x - p0.x, p1.y - p0.y))

                        // Pulau Panci
                        val pp0 = toMap(-270f, -190f)
                        val pp1 = toMap(-12f, 150f)
                        drawRect(Color(0xFF348C45), topLeft = pp0, size = Size(pp1.x - pp0.x, pp1.y - pp0.y))

                        // Kebun Sawit
                        val kw0 = toMap(-350f, 110f)
                        val kw1 = toMap(-130f, 370f)
                        drawRect(Color(0xFF1F6E38), topLeft = kw0, size = Size(kw1.x - kw0.x, kw1.y - kw0.y))

                        // Batulicin Mainland
                        val bl0 = toMap(40f, -380f)
                        val bl1 = toMap(455f, 385f)
                        drawRect(Color(0xFF42914C), topLeft = bl0, size = Size(bl1.x - bl0.x, bl1.y - bl0.y))

                        // Seluruh Jaringan Jalan Aspal Pulau Panci & Batulicin
                        GameWorldSimulation.ROAD_SEGMENTS.forEach { road ->
                            val x1 = if (road.isEastWest) road.centerX - road.length * 0.5f else road.centerX
                            val z1 = if (road.isEastWest) road.centerZ else road.centerZ - road.length * 0.5f
                            val x2 = if (road.isEastWest) road.centerX + road.length * 0.5f else road.centerX
                            val z2 = if (road.isEastWest) road.centerZ else road.centerZ + road.length * 0.5f
                            drawLine(
                                color = if (road.isDragStrip) Color(0xFF00E5FF) else Color(0xFF334155),
                                start = toMap(x1, z1),
                                end = toMap(x2, z2),
                                strokeWidth = if (road.isDragStrip) 9f else if (road.width >= 16f) 7f else 5f
                            )
                        }

                        // POIs
                        GameCatalog.WORLD_POIS.forEach { poi ->
                            val pos = toMap(poi.x, poi.z)
                            val col = when (poi.kind) {
                                "WARUNG" -> Color(0xFF10B981)
                                "SAMSAT" -> Color(0xFF3B82F6)
                                "BENGKEL" -> Color(0xFFFF9500)
                                "DRAG", "BALAP_LIAR" -> Color(0xFFEF4444)
                                else -> Color.Yellow
                            }
                            drawCircle(col, radius = 8f, center = pos)
                        }

                        // Active Quest
                        activeQuest?.let { aq ->
                            drawCircle(Color.Cyan, radius = 12f, center = toMap(aq.goalX, aq.goalZ))
                        }

                        // Remote Online Players
                        onlinePlayers.forEach { op ->
                            drawCircle(Color.Magenta, radius = 7f, center = toMap(op.posX.toFloat(), op.posZ.toFloat()))
                        }

                        // Local Player
                        drawCircle(Color.White, radius = 11f, center = toMap(playerX, playerZ))
                        drawCircle(Color(0xFFFF9500), radius = 7f, center = toMap(playerX, playerZ))
                    }
                }

                // Landmark Legend + Quick Teleport (if admin)
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    item {
                        Text("Lokasi Utama (Ketuk jika Admin untuk Teleport)", style = MaterialTheme.typography.labelLarge, color = NitroCyan)
                    }
                    items(GameCatalog.WORLD_POIS) { poi ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(AsphaltDark)
                                .clickable(enabled = onTeleport != null) {
                                    onTeleport?.invoke(poi.x, poi.z)
                                    onDismiss()
                                }
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(poi.name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                                Text("${poi.kind} • (${poi.x.toInt()}, ${poi.z.toInt()})", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MobiladorAdminDialog(
    isSuperAdmin: Boolean,
    godModeEnabled: Boolean,
    bodyScale: Float,
    currentWeather: WeatherType,
    onSubmitCode: (String) -> Boolean,
    onToggleGodMode: (Boolean) -> Unit,
    onBodyScaleChange: (Float) -> Unit,
    onGrantMoney: (String, Long) -> Unit,
    onSetUpdateCountdown: (String, Float) -> Unit,
    onSetWeather: (WeatherType) -> Unit,
    onDismiss: () -> Unit
) {
    var codeInput by remember { mutableStateOf("") }
    var targetUser by remember { mutableStateOf("") }
    var moneyAmount by remember { mutableStateOf("100000") }
    var updateTitle by remember { mutableStateOf("Update Batulicin v2.1") }
    var updateHours by remember { mutableFloatStateOf(2f) }

    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(CarbonPanel)
                .border(1.5.dp, AdminGold, RoundedCornerShape(22.dp))
                .padding(18.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Filled.Security, contentDescription = null, tint = AdminGold)
                Spacer(Modifier.width(8.dp))
                Text(
                    if (isSuperAdmin) "[ADMIN] SUPERADMIN PANEL" else "MOBILADOR & ADMIN COMMAND",
                    style = MaterialTheme.typography.titleLarge,
                    color = AdminGold,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onDismiss) { Icon(Icons.Filled.Close, contentDescription = "Tutup") }
            }

            if (!isSuperAdmin) {
                Text("Masukkan kode Mobilador (K7ADMIN12) untuk mengaktifkan Mode Superadmin:", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                OutlinedTextField(
                    value = codeInput,
                    onValueChange = { codeInput = it },
                    label = { Text("Kode Superadmin (K7ADMIN12)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("admin_code_input")
                )
                Button(
                    onClick = { onSubmitCode(codeInput) },
                    colors = ButtonDefaults.buttonColors(containerColor = AdminGold),
                    modifier = Modifier.fillMaxWidth().testTag("admin_code_submit")
                ) {
                    Text("Aktifkan Superadmin", color = AsphaltDark, fontWeight = FontWeight.Bold)
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("God Mode (Kebal Tilang & Darah)", style = MaterialTheme.typography.titleMedium)
                    Switch(checked = godModeEnabled, onCheckedChange = onToggleGodMode)
                }

                Text("Ukuran Badan God Mode: ${"%.1f".format(bodyScale)}x", style = MaterialTheme.typography.bodyMedium, color = AdminGold)
                Slider(value = bodyScale, onValueChange = onBodyScaleChange, valueRange = 1.0f..4.0f)

                Text("Tambah Uang via Username (Firestore)", style = MaterialTheme.typography.labelLarge, color = NitroCyan)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = targetUser,
                        onValueChange = { targetUser = it },
                        label = { Text("Username") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = moneyAmount,
                        onValueChange = { moneyAmount = it.filter { c -> c.isDigit() } },
                        label = { Text("Rp") },
                        singleLine = true,
                        modifier = Modifier.weight(0.8f)
                    )
                }
                Button(
                    onClick = {
                        val amt = moneyAmount.toLongOrNull() ?: 50000L
                        onGrantMoney(targetUser, amt)
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Kirim Uang ke Username")
                }

                Text("Atur Jam Hitung Mundur Update Game", style = MaterialTheme.typography.labelLarge, color = NitroCyan)
                OutlinedTextField(
                    value = updateTitle,
                    onValueChange = { updateTitle = it },
                    label = { Text("Nama Update") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Countdown: ${updateHours.toInt()} Jam dari sekarang", style = MaterialTheme.typography.bodyMedium)
                Slider(value = updateHours, onValueChange = { updateHours = it }, valueRange = 1f..24f)
                Button(
                    onClick = { onSetUpdateCountdown(updateTitle, updateHours) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Simpan Jadwal Update")
                }

                Text("Atur Cuaca Dunia", style = MaterialTheme.typography.labelLarge, color = NitroCyan)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    WeatherType.entries.forEach { w ->
                        FilterChip(selected = currentWeather == w, onClick = { onSetWeather(w) }, label = { Text(w.label) })
                    }
                }
            }
        }
    }
}
