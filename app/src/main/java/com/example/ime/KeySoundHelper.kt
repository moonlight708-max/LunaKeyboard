package com.example.ime

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import com.example.data.KeySoundProfile
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sign
import kotlin.math.sin

class KeySoundHelper {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val sampleRate = 22050
    private val pcmCache = mutableMapOf<String, ShortArray>()
    private var kalimbaNoteStep = 0

    // Pentatonic frequencies for pleasant non-clashing Kalimba notes
    private val kalimbaScaleHz = doubleArrayOf(523.25, 587.33, 659.25, 783.99, 880.00, 1046.50)

    fun playKeyTap(
        enabled: Boolean,
        volume: Float,
        profile: KeySoundProfile,
        isSpecialKey: Boolean = false,
    ) {
        if (!enabled) return
        val safeVol = volume.coerceIn(0f, 1f)
        if (safeVol <= 0.01f) return

        val noteIdx = if (profile == KeySoundProfile.KALIMBA && !isSpecialKey) {
            val idx = kalimbaNoteStep % kalimbaScaleHz.size
            kalimbaNoteStep = (kalimbaNoteStep + 1) % kalimbaScaleHz.size
            idx
        } else {
            0
        }

        scope.launch {
            runCatching {
                val samples = getOrCreateSamples(profile, isSpecialKey, noteIdx)
                val bufferBytes = samples.size * 2
                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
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
                    .setBufferSizeInBytes(bufferBytes)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()

                track.write(samples, 0, samples.size)
                track.setVolume(safeVol)
                track.setNotificationMarkerPosition(samples.size)
                track.setPlaybackPositionUpdateListener(object : AudioTrack.OnPlaybackPositionUpdateListener {
                    override fun onMarkerReached(t: AudioTrack) {
                        runCatching {
                            t.stop()
                            t.release()
                        }
                    }

                    override fun onPeriodicNotification(t: AudioTrack) = Unit
                })
                track.play()
            }
        }
    }

    fun release() {
        scope.cancel()
        synchronized(pcmCache) {
            pcmCache.clear()
        }
    }

    private fun getOrCreateSamples(
        profile: KeySoundProfile,
        isSpecialKey: Boolean,
        noteIdx: Int,
    ): ShortArray {
        val key = "${profile.name}_${isSpecialKey}_$noteIdx"
        synchronized(pcmCache) {
            pcmCache[key]?.let { return it }
            val generated = synthesizeTone(profile, isSpecialKey, noteIdx)
            pcmCache[key] = generated
            return generated
        }
    }

    private fun synthesizeTone(
        profile: KeySoundProfile,
        isSpecialKey: Boolean,
        noteIdx: Int,
    ): ShortArray {
        val durationMs = when (profile) {
            KeySoundProfile.SOFT_POP -> 18
            KeySoundProfile.MECHANICAL -> 22
            KeySoundProfile.CRYSTAL -> 28
            KeySoundProfile.WATERDROP -> 30
            KeySoundProfile.TYPEWRITER -> if (isSpecialKey) 44 else 24
            KeySoundProfile.BUBBLE_POP -> 26
            KeySoundProfile.KALIMBA -> 48
            KeySoundProfile.RETRO_8BIT -> 22
            KeySoundProfile.WOODBLOCK -> 26
            KeySoundProfile.LOFI_CLICK -> 20
        }
        val count = (sampleRate * durationMs) / 1000
        val out = ShortArray(count)

        val baseFreq = when (profile) {
            KeySoundProfile.SOFT_POP -> if (isSpecialKey) 440.0 else 580.0
            KeySoundProfile.MECHANICAL -> if (isSpecialKey) 260.0 else 360.0
            KeySoundProfile.CRYSTAL -> if (isSpecialKey) 920.0 else 1240.0
            KeySoundProfile.WATERDROP -> if (isSpecialKey) 540.0 else 720.0
            KeySoundProfile.TYPEWRITER -> if (isSpecialKey) 1320.0 else 480.0
            KeySoundProfile.BUBBLE_POP -> if (isSpecialKey) 380.0 else 490.0
            KeySoundProfile.KALIMBA -> if (isSpecialKey) 392.0 else kalimbaScaleHz[noteIdx % kalimbaScaleHz.size]
            KeySoundProfile.RETRO_8BIT -> if (isSpecialKey) 520.0 else 840.0
            KeySoundProfile.WOODBLOCK -> if (isSpecialKey) 660.0 else 860.0
            KeySoundProfile.LOFI_CLICK -> if (isSpecialKey) 195.0 else 255.0
        }

        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            val progress = i.toDouble() / count
            val sample = when (profile) {
                KeySoundProfile.SOFT_POP -> {
                    val env = exp(-progress * 8.5)
                    sin(2.0 * PI * baseFreq * (1.0 - 0.35 * progress) * t) * env * 0.55
                }
                KeySoundProfile.MECHANICAL -> {
                    val env = exp(-progress * 11.0)
                    val thock = sin(2.0 * PI * baseFreq * t)
                    val snap = sin(2.0 * PI * (baseFreq * 4.3) * t) * exp(-progress * 26.0)
                    (thock * 0.45 + snap * 0.55) * env * 0.65
                }
                KeySoundProfile.CRYSTAL -> {
                    val env = exp(-progress * 6.5)
                    val chime = sin(2.0 * PI * baseFreq * t) + 0.45 * sin(2.0 * PI * baseFreq * 1.5 * t)
                    chime * env * 0.40
                }
                KeySoundProfile.WATERDROP -> {
                    val env = exp(-progress * 6.0)
                    val sweepFreq = baseFreq * (1.0 + 0.85 * progress)
                    sin(2.0 * PI * sweepFreq * t) * env * 0.50
                }
                KeySoundProfile.TYPEWRITER -> {
                    if (isSpecialKey) {
                        // Crisp metallic carriage return ding
                        val env = exp(-progress * 5.2)
                        val ding = sin(2.0 * PI * baseFreq * t) + 0.35 * sin(2.0 * PI * (baseFreq * 2.02) * t)
                        ding * env * 0.42
                    } else {
                        val env = exp(-progress * 14.0)
                        val strike = sin(2.0 * PI * baseFreq * t) * 0.35
                        val clack = sin(2.0 * PI * (baseFreq * 5.2) * t) * exp(-progress * 28.0) * 0.65
                        (strike + clack) * env * 0.70
                    }
                }
                KeySoundProfile.BUBBLE_POP -> {
                    val env = exp(-progress * 7.5)
                    val popFreq = baseFreq * (0.75 + 1.45 * progress)
                    sin(2.0 * PI * popFreq * t) * env * 0.55
                }
                KeySoundProfile.KALIMBA -> {
                    val env = exp(-progress * 5.0)
                    val fundamental = sin(2.0 * PI * baseFreq * t)
                    val warmHarmonic = 0.30 * sin(2.0 * PI * (baseFreq * 2.0) * t) * exp(-progress * 9.0)
                    (fundamental + warmHarmonic) * env * 0.46
                }
                KeySoundProfile.RETRO_8BIT -> {
                    val env = exp(-progress * 9.0)
                    val freq = if (isSpecialKey) baseFreq * (1.0 - 0.3 * progress) else baseFreq
                    val square = sign(sin(2.0 * PI * freq * t))
                    square * env * 0.28
                }
                KeySoundProfile.WOODBLOCK -> {
                    val env = exp(-progress * 9.5)
                    val body = sin(2.0 * PI * baseFreq * t) * 0.72
                    val overtone = sin(2.0 * PI * (baseFreq * 2.42) * t) * exp(-progress * 16.0) * 0.35
                    (body + overtone) * env * 0.62
                }
                KeySoundProfile.LOFI_CLICK -> {
                    val env = exp(-progress * 10.5)
                    val mutedThud = sin(2.0 * PI * baseFreq * (1.0 - 0.45 * progress) * t)
                    val velvetClick = sin(2.0 * PI * (baseFreq * 2.8) * t) * exp(-progress * 22.0) * 0.38
                    (mutedThud * 0.68 + velvetClick) * env * 0.66
                }
            }
            out[i] = (sample.coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }
}
