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
import kotlin.math.sin

class KeySoundHelper {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val sampleRate = 22050
    private val pcmCache = mutableMapOf<Pair<KeySoundProfile, Boolean>, ShortArray>()

    fun playKeyTap(
        enabled: Boolean,
        volume: Float,
        profile: KeySoundProfile,
        isSpecialKey: Boolean = false,
    ) {
        if (!enabled) return
        val safeVol = volume.coerceIn(0f, 1f)
        if (safeVol <= 0.01f) return

        scope.launch {
            runCatching {
                val samples = getOrCreateSamples(profile, isSpecialKey)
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

    private fun getOrCreateSamples(profile: KeySoundProfile, isSpecialKey: Boolean): ShortArray {
        val key = profile to isSpecialKey
        synchronized(pcmCache) {
            pcmCache[key]?.let { return it }
            val generated = synthesizeTone(profile, isSpecialKey)
            pcmCache[key] = generated
            return generated
        }
    }

    private fun synthesizeTone(profile: KeySoundProfile, isSpecialKey: Boolean): ShortArray {
        val durationMs = when (profile) {
            KeySoundProfile.SOFT_POP -> 18
            KeySoundProfile.MECHANICAL -> 22
            KeySoundProfile.CRYSTAL -> 28
            KeySoundProfile.WATERDROP -> 30
        }
        val count = (sampleRate * durationMs) / 1000
        val out = ShortArray(count)

        val baseFreq = when (profile) {
            KeySoundProfile.SOFT_POP -> if (isSpecialKey) 440.0 else 580.0
            KeySoundProfile.MECHANICAL -> if (isSpecialKey) 260.0 else 360.0
            KeySoundProfile.CRYSTAL -> if (isSpecialKey) 920.0 else 1240.0
            KeySoundProfile.WATERDROP -> if (isSpecialKey) 540.0 else 720.0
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
            }
            out[i] = (sample.coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }
}
