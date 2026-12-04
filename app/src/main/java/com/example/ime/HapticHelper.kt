package com.example.ime

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.view.HapticFeedbackConstants
import android.view.View
import com.example.data.HapticProfile

class HapticHelper(context: Context) {

    private val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
        manager?.defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
    }

    fun triggerKeyTap(
        view: View?,
        enabled: Boolean,
        strengthMs: Int,
        profile: HapticProfile = HapticProfile.CRISP_TAP,
    ) {
        if (!enabled) return
        val vib = vibrator
        if (vib != null && vib.hasVibrator()) {
            val duration = strengthMs.coerceIn(8, 40).toLong()
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val baseAmp = ((duration / 40f) * 145f).toInt().coerceIn(36, 200)
                val effect = when (profile) {
                    HapticProfile.CRISP_TAP -> {
                        VibrationEffect.createOneShot(duration, baseAmp)
                    }
                    HapticProfile.SOFT_THUD -> {
                        val softDuration = (duration + 6L).coerceAtMost(45L)
                        val softAmp = (baseAmp * 0.65f).toInt().coerceIn(24, 140)
                        VibrationEffect.createOneShot(softDuration, softAmp)
                    }
                    HapticProfile.MECHANICAL_CLICK -> {
                        val snapMs = (duration * 0.45f).toLong().coerceIn(5L, 16L)
                        val settleMs = (duration * 0.55f).toLong().coerceIn(6L, 20L)
                        VibrationEffect.createWaveform(
                            longArrayOf(0L, snapMs, 8L, settleMs),
                            intArrayOf(0, (baseAmp + 45).coerceAtMost(255), 0, (baseAmp * 0.45f).toInt().coerceIn(20, 120)),
                            -1,
                        )
                    }
                    HapticProfile.DOUBLE_TICK -> {
                        val tickMs = (duration * 0.4f).toLong().coerceIn(5L, 14L)
                        VibrationEffect.createWaveform(
                            longArrayOf(0L, tickMs, 14L, tickMs),
                            intArrayOf(0, baseAmp, 0, (baseAmp * 0.85f).toInt().coerceIn(25, 220)),
                            -1,
                        )
                    }
                }
                vib.vibrate(effect)
                return
            } else {
                @Suppress("DEPRECATION")
                vib.vibrate(duration)
                return
            }
        }
        view?.performHapticFeedback(
            HapticFeedbackConstants.KEYBOARD_TAP,
            HapticFeedbackConstants.FLAG_IGNORE_GLOBAL_SETTING,
        )
    }

    fun triggerLongPress(view: View?, enabled: Boolean) {
        if (!enabled) return
        val vib = vibrator
        if (vib != null && vib.hasVibrator() && Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vib.vibrate(VibrationEffect.createOneShot(24L, 140))
            return
        }
        view?.performHapticFeedback(
            HapticFeedbackConstants.LONG_PRESS,
            HapticFeedbackConstants.FLAG_IGNORE_GLOBAL_SETTING,
        )
    }
}
