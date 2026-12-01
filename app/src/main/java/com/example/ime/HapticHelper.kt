package com.example.ime

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.view.HapticFeedbackConstants
import android.view.View

class HapticHelper(context: Context) {

    private val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
        manager?.defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
    }

    fun triggerKeyTap(view: View?, enabled: Boolean, strengthMs: Int) {
        if (!enabled) return
        val vib = vibrator
        if (vib != null && vib.hasVibrator()) {
            val duration = strengthMs.coerceIn(8, 40).toLong()
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val amplitude = ((duration / 40f) * 140f).toInt().coerceIn(30, 180)
                vib.vibrate(VibrationEffect.createOneShot(duration, amplitude))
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
