package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import com.example.model.AmbientChannel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin
import kotlin.math.tanh
import kotlin.random.Random

data class AmbientMixerState(
    val rainEnabled: Boolean = false,
    val rainVolume: Float = 0.55f,
    val windEnabled: Boolean = false,
    val windVolume: Float = 0.45f,
    val droneEnabled: Boolean = false,
    val droneVolume: Float = 0.40f
) {
    val anyActive: Boolean
        get() = (rainEnabled && rainVolume > 0.01f) ||
            (windEnabled && windVolume > 0.01f) ||
            (droneEnabled && droneVolume > 0.01f)

    val activeCount: Int
        get() = listOf(
            rainEnabled && rainVolume > 0.01f,
            windEnabled && windVolume > 0.01f,
            droneEnabled && droneVolume > 0.01f
        ).count { it }
}

class AmbientSoundEngine {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var synthJob: Job? = null

    private val _state = MutableStateFlow(AmbientMixerState())
    val state: StateFlow<AmbientMixerState> = _state.asStateFlow()

    private val _energy = MutableStateFlow(0f)
    val energy: StateFlow<Float> = _energy.asStateFlow()

    @Volatile
    private var currentSnapshot = AmbientMixerState()

    fun toggleChannel(channel: AmbientChannel) {
        val current = _state.value
        val updated = when (channel) {
            AmbientChannel.RAIN -> current.copy(rainEnabled = !current.rainEnabled)
            AmbientChannel.WIND -> current.copy(windEnabled = !current.windEnabled)
            AmbientChannel.DRONE -> current.copy(droneEnabled = !current.droneEnabled)
        }
        applyState(updated)
    }

    fun setChannelVolume(channel: AmbientChannel, volume: Float) {
        val clamped = volume.coerceIn(0f, 1f)
        val current = _state.value
        val updated = when (channel) {
            AmbientChannel.RAIN -> current.copy(
                rainVolume = clamped,
                rainEnabled = if (clamped > 0.02f) true else current.rainEnabled
            )
            AmbientChannel.WIND -> current.copy(
                windVolume = clamped,
                windEnabled = if (clamped > 0.02f) true else current.windEnabled
            )
            AmbientChannel.DRONE -> current.copy(
                droneVolume = clamped,
                droneEnabled = if (clamped > 0.02f) true else current.droneEnabled
            )
        }
        applyState(updated)
    }

    fun pauseAll() {
        val current = _state.value
        applyState(
            current.copy(
                rainEnabled = false,
                windEnabled = false,
                droneEnabled = false
            )
        )
    }

    private fun applyState(updated: AmbientMixerState) {
        currentSnapshot = updated
        _state.value = updated
        if (updated.anyActive) {
            ensureRunning()
        } else {
            stopSynthesizer()
        }
    }

    private fun ensureRunning() {
        if (synthJob?.isActive == true) return
        synthJob = scope.launch {
            val sampleRate = 22050
            val minBuf = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            ).coerceAtLeast(2048)
            val chunkSize = 1024
            val buffer = ShortArray(chunkSize)

            val track = runCatching {
                AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(minBuf * 2)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()
            }.getOrNull()

            if (track == null) {
                return@launch
            }

            runCatching { track.play() }

            // Pink noise filter state for Rain
            var b0 = 0.0
            var b1 = 0.0
            var b2 = 0.0
            var rainDropEnv = 0.0
            var rainDropPhase = 0.0
            var rainDropFreq = 900.0

            // State-variable bandpass state for Eerie Wind
            var windLow = 0.0
            var windBand = 0.0

            // Oscillator phases for Dark Drone
            var phase1 = 0.0
            var phase2 = 0.0
            var phase3 = 0.0
            var lfoWind1 = 0.0
            var lfoWind2 = 0.0
            var lfoDrone = 0.0

            val twoPi = 2.0 * PI
            val rng = Random(System.currentTimeMillis())

            try {
                while (isActive && currentSnapshot.anyActive) {
                    val snap = currentSnapshot
                    var peak = 0.0

                    for (i in 0 until chunkSize) {
                        var mix = 0.0
                        val white = rng.nextDouble(-1.0, 1.0)

                        // 1. Night Rain (filtered pink noise + delicate droplet pings)
                        if (snap.rainEnabled && snap.rainVolume > 0.01f) {
                            b0 = 0.997 * b0 + white * 0.055
                            b1 = 0.985 * b1 + white * 0.095
                            b2 = 0.930 * b2 + white * 0.145
                            var rainSample = (b0 + b1 + b2 + white * 0.07) * 0.65

                            if (rng.nextDouble() < 0.0018) {
                                rainDropEnv = 0.25 + rng.nextDouble() * 0.35
                                rainDropFreq = 750.0 + rng.nextDouble() * 1400.0
                                rainDropPhase = 0.0
                            }
                            if (rainDropEnv > 0.002) {
                                rainDropPhase += twoPi * rainDropFreq / sampleRate
                                rainSample += sin(rainDropPhase) * rainDropEnv
                                rainDropEnv *= 0.992
                            }
                            mix += rainSample * snap.rainVolume * 0.72
                        }

                        // 2. Eerie Wind (modulated resonant bandpass noise)
                        if (snap.windEnabled && snap.windVolume > 0.01f) {
                            lfoWind1 += twoPi * 0.085 / sampleRate
                            lfoWind2 += twoPi * 0.19 / sampleRate
                            if (lfoWind1 > twoPi) lfoWind1 -= twoPi
                            if (lfoWind2 > twoPi) lfoWind2 -= twoPi

                            val centerHz = 360.0 + 190.0 * sin(lfoWind1) + 95.0 * sin(lfoWind2)
                            val f = (2.0 * sin(PI * centerHz / sampleRate)).coerceIn(0.01, 0.7)
                            val q = 0.14
                            val high = white - windLow - q * windBand
                            windBand += f * high
                            windLow += f * windBand

                            val gustGain = 0.55 + 0.45 * (0.5 + 0.5 * sin(lfoWind1 * 0.7))
                            mix += windBand * gustGain * snap.windVolume * 0.48
                        }

                        // 3. Dark Drone (nocturnal sub-harmonics with slow breathing)
                        if (snap.droneEnabled && snap.droneVolume > 0.01f) {
                            phase1 += twoPi * 55.0 / sampleRate
                            phase2 += twoPi * 55.65 / sampleRate
                            phase3 += twoPi * 82.41 / sampleRate
                            lfoDrone += twoPi * 0.07 / sampleRate
                            if (phase1 > twoPi) phase1 -= twoPi
                            if (phase2 > twoPi) phase2 -= twoPi
                            if (phase3 > twoPi) phase3 -= twoPi
                            if (lfoDrone > twoPi) lfoDrone -= twoPi

                            val breath = 0.65 + 0.35 * sin(lfoDrone)
                            val droneSample = (
                                sin(phase1) * 0.48 +
                                    sin(phase2) * 0.34 +
                                    sin(phase3) * 0.18
                                ) * breath
                            mix += droneSample * snap.droneVolume * 0.42
                        }

                        val shaped = tanh(mix * 1.15)
                        val absVal = abs(shaped)
                        if (absVal > peak) peak = absVal
                        buffer[i] = (shaped * Short.MAX_VALUE * 0.85).toInt()
                            .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                            .toShort()
                    }

                    _energy.value = peak.toFloat().coerceIn(0f, 1f)
                    val written = runCatching {
                        track.write(buffer, 0, chunkSize)
                    }.getOrDefault(-1)
                    if (written < 0) break
                }
            } finally {
                _energy.value = 0f
                runCatching {
                    track.pause()
                    track.flush()
                    track.release()
                }
            }
        }
    }

    private fun stopSynthesizer() {
        synthJob?.cancel()
        synthJob = null
        _energy.value = 0f
    }

    fun release() {
        stopSynthesizer()
        scope.cancel()
    }
}
