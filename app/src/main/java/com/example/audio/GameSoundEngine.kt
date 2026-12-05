package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import com.example.data.model.ExhaustType
import com.example.data.model.GameSettings
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

class GameSoundEngine {
    private val sampleRate = 22050
    private var audioTrack: AudioTrack? = null
    private var engineJob: Job? = null

    @Volatile private var settings = GameSettings()
    @Volatile private var engineRunning = false
    @Volatile private var speedKmh = 0f
    @Volatile private var nosActive = false
    @Volatile private var sirenActive = false
    @Volatile private var rainActive = false
    @Volatile private var exhaustType = ExhaustType.STOCK
    @Volatile private var nearbyTrafficCount = 0
    @Volatile private var inCityZone = true

    // One-shot SFX triggers
    @Volatile private var punchTimer = 0f
    @Volatile private var jumpTimer = 0f
    @Volatile private var cashTimer = 0f
    @Volatile private var hornTimer = 0f
    @Volatile private var distantHornTimer = 0f

    fun updateSettings(newSettings: GameSettings) {
        settings = newSettings
    }

    fun updateTelemetry(
        isRiding: Boolean,
        currentSpeedKmh: Float,
        isNos: Boolean,
        isSiren: Boolean,
        isRain: Boolean,
        exhaust: ExhaustType,
        nearbyTraffic: Int = 0,
        inCity: Boolean = true
    ) {
        engineRunning = isRiding
        speedKmh = currentSpeedKmh
        nosActive = isNos
        sirenActive = isSiren
        rainActive = isRain
        exhaustType = exhaust
        nearbyTrafficCount = nearbyTraffic
        inCityZone = inCity
    }

    fun playPunchSfx() {
        punchTimer = 0.16f
    }

    fun playJumpSfx() {
        jumpTimer = 0.22f
    }

    fun playCashSfx() {
        cashTimer = 0.35f
    }

    fun playHornSfx() {
        hornTimer = 0.34f
    }

    fun start(scope: CoroutineScope) {
        if (engineJob != null) return
        val minBuf = AudioTrack.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        ).coerceAtLeast(2048)

        val track = try {
            AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(minBuf)
                .setTransferMode(AudioTrack.MODE_STREAM)
                .build()
        } catch (_: Exception) {
            null
        } ?: return

        audioTrack = track
        track.play()

        engineJob = scope.launch(Dispatchers.Default) {
            val chunkSamples = 512
            val buffer = ShortArray(chunkSamples)
            var enginePhase = 0.0
            var sirenPhase = 0.0
            var lfoPhase = 0.0
            var cashPhase = 0.0
            var grooveTime = 0.0
            var trafficHumPhase = 0.0
            var stepClock = 0.0
            var nextDistantHornSec = 5.5

            // Warm Indonesian street pentatonic notes (C4, D4, E4, G4, A4, C5)
            val pentatonicHz = doubleArrayOf(261.63, 293.66, 329.63, 392.00, 440.00, 523.25)

            while (isActive) {
                val cfg = settings
                val master = cfg.masterVolume.coerceIn(0f, 1f)
                val engVol = cfg.engineVolume.coerceIn(0f, 1f)
                val sfxVol = cfg.sfxVolume.coerceIn(0f, 1f)
                val ambVol = cfg.ambientVolume.coerceIn(0f, 1f)

                if (master <= 0.01f) {
                    buffer.fill(0)
                    track.write(buffer, 0, buffer.size)
                    delay(15)
                    continue
                }

                val dt = 1.0 / sampleRate
                val baseHz = when (exhaustType) {
                    ExhaustType.STOCK -> 38.0 + speedKmh * 0.95
                    ExhaustType.RACING -> 46.0 + speedKmh * 1.15
                    ExhaustType.TITANIUM -> 54.0 + speedKmh * 1.35
                }

                for (i in 0 until chunkSamples) {
                    var sample = 0.0
                    grooveTime += dt

                    // 1. Motorcycle engine synth
                    if (engineRunning) {
                        enginePhase += 2.0 * PI * baseHz * dt
                        val harmonic = sin(enginePhase) * 0.55 +
                            sin(enginePhase * 2.0) * (if (exhaustType == ExhaustType.STOCK) 0.2 else 0.38) +
                            sin(enginePhase * 3.0) * 0.14
                        val brap = if (exhaustType != ExhaustType.STOCK) {
                            (sin(enginePhase * 0.5) * 0.15)
                        } else 0.0
                        sample += (harmonic + brap) * 0.35 * engVol
                    } else if (speedKmh > 1.5f) {
                        // Subtle footsteps when walking around town
                        stepClock += dt * 3.2
                        val frac = stepClock - stepClock.toInt()
                        if (frac < 0.12) {
                            val env = 1.0 - (frac / 0.12)
                            sample += sin(2.0 * PI * 110.0 * frac) * 0.12 * env * sfxVol
                        }
                    }

                    // 2. Warm City / Tropical Background Life (keeps town from feeling empty/quiet!)
                    if (ambVol > 0.01f) {
                        // Soft rhythmic lo-fi city groove (warm bass + gentle plucked melody)
                        val beatPos = (grooveTime * 2.0) % 8.0
                        val noteIdx = (beatPos.toInt() * 2 + 1) % pentatonicHz.size
                        val subFrac = beatPos - beatPos.toInt()
                        val pluckEnv = (1.0 - subFrac).coerceAtLeast(0.0).let { it * it }
                        val melody = sin(2.0 * PI * pentatonicHz[noteIdx] * grooveTime) * 0.045 * pluckEnv
                        val bassHz = if (beatPos < 4.0) 130.81 else 146.83
                        val bass = sin(2.0 * PI * bassHz * grooveTime) * 0.038
                        sample += (melody + bass) * ambVol

                        // Urban traffic & street atmosphere hum
                        val trafficFactor = if (inCityZone) (0.35 + nearbyTrafficCount.coerceAtMost(5) * 0.14) else 0.15
                        trafficHumPhase += 2.0 * PI * (68.0 + nearbyTrafficCount * 5.0) * dt
                        val cityHum = sin(trafficHumPhase) * 0.035 +
                            (Random.nextDouble() * 2.0 - 1.0) * 0.018
                        sample += cityHum * trafficFactor * ambVol

                        // Occasional distant friendly traffic horn ("tin-tin") when vehicles are nearby
                        if (inCityZone && nearbyTrafficCount > 0) {
                            nextDistantHornSec -= dt
                            if (nextDistantHornSec <= 0.0) {
                                distantHornTimer = 0.28f
                                nextDistantHornSec = 6.5 + Random.nextDouble() * 7.5
                            }
                        }
                    }

                    // 3. Distant NPC traffic horn
                    if (distantHornTimer > 0f) {
                        distantHornTimer = (distantHornTimer - dt.toFloat()).coerceAtLeast(0f)
                        val isDoubleTap = distantHornTimer < 0.11f || distantHornTimer > 0.17f
                        if (isDoubleTap) {
                            val h = sin(2.0 * PI * 415.0 * distantHornTimer) * 0.5 +
                                sin(2.0 * PI * 523.0 * distantHornTimer) * 0.5
                            sample += h * 0.065 * ambVol
                        }
                    }

                    // 4. Player Klakson ("TIN-TIN!")
                    if (hornTimer > 0f) {
                        hornTimer = (hornTimer - dt.toFloat()).coerceAtLeast(0f)
                        val gap = hornTimer in 0.14f..0.19f
                        if (!gap) {
                            val h = sin(2.0 * PI * 440.0 * hornTimer) * 0.55 +
                                sin(2.0 * PI * 554.37 * hornTimer) * 0.45
                            sample += h * 0.28 * sfxVol
                        }
                    }

                    // 5. NOS whoosh
                    if (nosActive && engineRunning) {
                        val noise = (Random.nextDouble() * 2.0 - 1.0)
                        sample += noise * 0.25 * sfxVol
                    }

                    // 6. Rain / wind ambient
                    if (rainActive && ambVol > 0.01f) {
                        val rainNoise = (Random.nextDouble() * 2.0 - 1.0) * 0.12 * ambVol
                        sample += rainNoise
                    }

                    // 7. Police siren
                    if (sirenActive && sfxVol > 0.01f) {
                        lfoPhase += 2.0 * PI * 2.2 * dt
                        val sirenFreq = 720.0 + sin(lfoPhase) * 240.0
                        sirenPhase += 2.0 * PI * sirenFreq * dt
                        sample += sin(sirenPhase) * 0.22 * sfxVol
                    }

                    // 8. Punch hit SFX
                    if (punchTimer > 0f) {
                        punchTimer = (punchTimer - dt.toFloat()).coerceAtLeast(0f)
                        val env = (punchTimer / 0.16f).toDouble()
                        val thump = sin(2.0 * PI * (95.0 + env * 80.0) * punchTimer) * 0.45 +
                            (Random.nextDouble() * 2.0 - 1.0) * 0.25
                        sample += thump * env * sfxVol
                    }

                    // 9. Jump SFX
                    if (jumpTimer > 0f) {
                        jumpTimer = (jumpTimer - dt.toFloat()).coerceAtLeast(0f)
                        val env = (jumpTimer / 0.22f).toDouble()
                        val whoop = sin(2.0 * PI * (180.0 + (1.0 - env) * 260.0) * jumpTimer)
                        sample += whoop * 0.32 * env * sfxVol
                    }

                    // 10. Cash / Quest reward chime
                    if (cashTimer > 0f) {
                        cashTimer = (cashTimer - dt.toFloat()).coerceAtLeast(0f)
                        val env = (cashTimer / 0.35f).toDouble()
                        val freq = if (cashTimer > 0.18f) 880.0 else 1318.5
                        cashPhase += 2.0 * PI * freq * dt
                        sample += sin(cashPhase) * 0.3 * env * sfxVol
                    }

                    val scaled = (sample * master * 26000.0).toInt().coerceIn(-32767, 32767)
                    buffer[i] = scaled.toShort()
                }
                track.write(buffer, 0, buffer.size)
            }
        }
    }

    fun stop() {
        engineJob?.cancel()
        engineJob = null
        try {
            audioTrack?.stop()
            audioTrack?.release()
        } catch (_: Exception) {
        }
        audioTrack = null
    }
}
