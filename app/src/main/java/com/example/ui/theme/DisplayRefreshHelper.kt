package com.example.ui.theme

import android.content.Context
import android.graphics.Color
import android.os.Build
import android.view.Display
import android.view.Window
import android.view.WindowManager
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat

object DisplayRefreshHelper {

    fun enableHighRefreshRate(window: Window?, context: Context, targetFps: Int = 90) {
        if (window == null) return
        val desiredHz = when {
            targetFps >= 120 -> 120f
            targetFps >= 90 -> 90f
            else -> 60f
        }
        runCatching {
            val display: Display? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                runCatching { context.display }.getOrNull()
                    ?: @Suppress("DEPRECATION") window.windowManager.defaultDisplay
            } else {
                @Suppress("DEPRECATION")
                window.windowManager.defaultDisplay
            }

            if (display != null) {
                val currentMode = display.mode
                val sameResolutionModes = display.supportedModes.filter {
                    it.physicalWidth == currentMode.physicalWidth &&
                        it.physicalHeight == currentMode.physicalHeight
                }
                val preferredMode = when {
                    desiredHz >= 120f -> {
                        sameResolutionModes
                            .filter { it.refreshRate >= 118f }
                            .minByOrNull { kotlin.math.abs(it.refreshRate - 120f) }
                            ?: sameResolutionModes.maxByOrNull { it.refreshRate }
                    }
                    desiredHz >= 90f -> {
                        sameResolutionModes
                            .filter { it.refreshRate >= 89f }
                            .minByOrNull { kotlin.math.abs(it.refreshRate - 90f) }
                            ?: sameResolutionModes.maxByOrNull { it.refreshRate }
                    }
                    else -> {
                        sameResolutionModes.minByOrNull { kotlin.math.abs(it.refreshRate - 60f) }
                    }
                }

                if (preferredMode != null && kotlin.math.abs(preferredMode.refreshRate - currentMode.refreshRate) > 1f) {
                    val attrs = window.attributes
                    if (attrs.preferredDisplayModeId != preferredMode.modeId) {
                        attrs.preferredDisplayModeId = preferredMode.modeId
                        window.attributes = attrs
                    }
                }
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.VANILLA_ICE_CREAM) {
                window.setFrameRateBoostOnTouchEnabled(desiredHz >= 90f)
                window.decorView.requestedFrameRate = desiredHz
            }
        }
    }

    fun applyImmersiveFullscreen(window: Window?, enabled: Boolean, isDarkContent: Boolean) {
        if (window == null) return
        runCatching {
            WindowCompat.setDecorFitsSystemWindows(window, false)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                val attrs = window.attributes
                attrs.layoutInDisplayCutoutMode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS
                } else {
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
                }
                window.attributes = attrs
            }

            @Suppress("DEPRECATION")
            window.navigationBarColor = Color.TRANSPARENT
            @Suppress("DEPRECATION")
            window.statusBarColor = Color.TRANSPARENT
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                window.isNavigationBarContrastEnforced = false
                window.isStatusBarContrastEnforced = false
            }

            val controller = WindowCompat.getInsetsController(window, window.decorView)
            controller.isAppearanceLightStatusBars = !isDarkContent
            controller.isAppearanceLightNavigationBars = !isDarkContent
            controller.systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE

            if (enabled) {
                controller.hide(WindowInsetsCompat.Type.systemBars())
            } else {
                controller.show(WindowInsetsCompat.Type.systemBars())
            }
        }
    }

    fun configureKeyboardWindow(
        window: Window?,
        isDarkTheme: Boolean,
        context: Context,
        targetFps: Int = 90,
    ) {
        if (window == null) return
        runCatching {
            WindowCompat.setDecorFitsSystemWindows(window, false)
            @Suppress("DEPRECATION")
            window.navigationBarColor = Color.TRANSPARENT
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                window.isNavigationBarContrastEnforced = false
            }
            val controller = WindowCompat.getInsetsController(window, window.decorView)
            controller.isAppearanceLightNavigationBars = !isDarkTheme
            enableHighRefreshRate(window, context, targetFps)
        }
    }
}
