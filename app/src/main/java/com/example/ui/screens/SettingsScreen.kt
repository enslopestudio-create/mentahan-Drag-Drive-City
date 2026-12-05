package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.model.GameSettings
import com.example.data.model.GraphicsPreset
import com.example.data.model.RenderApiMode
import com.example.ui.theme.AsphaltDark
import com.example.ui.theme.CarbonBorder
import com.example.ui.theme.CarbonPanel
import com.example.ui.theme.NitroCyan
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TurboAmber

@Composable
fun SettingsScreen(
    settings: GameSettings,
    onApplyPreset: (GraphicsPreset) -> Unit,
    onSetRenderApi: (RenderApiMode) -> Unit,
    onUpdateSettings: ((GameSettings) -> GameSettings) -> Unit,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AsphaltDark)
            .safeDrawingPadding()
            .padding(horizontal = 24.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("settings_back_button")
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali", tint = TurboAmber)
            }
            Spacer(Modifier.width(8.dp))
            Text(
                text = "PENGATURAN GRAFIS, LOD & AUDIO",
                style = MaterialTheme.typography.headlineMedium,
                color = TurboAmber
            )
        }

        Spacer(Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Graphics Column
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(20.dp))
                    .background(CarbonPanel)
                    .border(1.dp, CarbonBorder, RoundedCornerShape(20.dp))
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Grafis & Performa (LOD Android Kentang)", style = MaterialTheme.typography.titleMedium, color = NitroCyan)

                Text("Backend Shader API", style = MaterialTheme.typography.labelLarge, color = TextSecondary)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    RenderApiMode.entries.forEach { api ->
                        FilterChip(
                            selected = settings.renderApi == api,
                            onClick = { onSetRenderApi(api) },
                            label = { Text(api.label) }
                        )
                    }
                }

                Text("Preset Kualitas Grafis", style = MaterialTheme.typography.labelLarge, color = TextSecondary)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    GraphicsPreset.entries.forEach { preset ->
                        FilterChip(
                            selected = settings.preset == preset,
                            onClick = { onApplyPreset(preset) },
                            label = { Text(preset.label) },
                            modifier = Modifier.testTag("preset_${preset.name.lowercase()}")
                        )
                    }
                }

                Text("Jarak Detail LOD: ${(settings.lodDistanceMultiplier * 100).toInt()}%", style = MaterialTheme.typography.bodyMedium)
                Slider(
                    value = settings.lodDistanceMultiplier,
                    onValueChange = { v -> onUpdateSettings { it.copy(lodDistanceMultiplier = v) } },
                    valueRange = 0.4f..2.2f
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Partikel Cuaca (Hujan)", style = MaterialTheme.typography.bodyMedium)
                    Switch(
                        checked = settings.weatherParticles,
                        onCheckedChange = { c -> onUpdateSettings { it.copy(weatherParticles = c) } }
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Bayangan & Detail Tinggi", style = MaterialTheme.typography.bodyMedium)
                    Switch(
                        checked = settings.shadowsEnabled,
                        onCheckedChange = { c -> onUpdateSettings { it.copy(shadowsEnabled = c) } }
                    )
                }
            }

            // Audio & Controls Column
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(20.dp))
                    .background(CarbonPanel)
                    .border(1.dp, CarbonBorder, RoundedCornerShape(20.dp))
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Sound & Kontrol Analog", style = MaterialTheme.typography.titleMedium, color = NitroCyan)

                VolumeSlider("Master Volume", settings.masterVolume) { v ->
                    onUpdateSettings { it.copy(masterVolume = v) }
                }
                VolumeSlider("Suara Knalpot & Mesin", settings.engineVolume) { v ->
                    onUpdateSettings { it.copy(engineVolume = v) }
                }
                VolumeSlider("Efek SFX (NOS / Pukulan / Sirine)", settings.sfxVolume) { v ->
                    onUpdateSettings { it.copy(sfxVolume = v) }
                }
                VolumeSlider("Suara Alam & Hujan", settings.ambientVolume) { v ->
                    onUpdateSettings { it.copy(ambientVolume = v) }
                }
                VolumeSlider("Sensitivitas Analog", settings.analogSensitivity, 0.5f..2.0f) { v ->
                    onUpdateSettings { it.copy(analogSensitivity = v) }
                }
            }
        }
    }
}

@Composable
private fun VolumeSlider(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float> = 0f..1f,
    onChange: (Float) -> Unit
) {
    Column {
        Text("$label: ${(value * 100).toInt()}%", style = MaterialTheme.typography.bodyMedium)
        Slider(value = value, onValueChange = onChange, valueRange = range)
    }
}
