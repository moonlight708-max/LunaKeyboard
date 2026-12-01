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

    fun enableHighRefreshRate(window: Window?, context: Context) {
        if (window == null) return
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
                val bestMode = display.supportedModes
                    .filter {
                        it.physicalWidth == currentMode.physicalWidth &&
                            it.physicalHeight == currentMode.physicalHeight
                    }
                    .maxByOrNull { it.refreshRate }

                if (bestMode != null && bestMode.refreshRate > currentMode.refreshRate) {
                    val attrs = window.attributes
                    if (attrs.preferredDisplayModeId != bestMode.modeId) {
                        attrs.preferredDisplayModeId = bestMode.modeId
                        window.attributes = attrs
                    }
                }
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.VANILLA_ICE_CREAM) {
                window.setFrameRateBoostOnTouchEnabled(true)
                window.decorView.requestedFrameRate = 120f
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

    fun configureKeyboardWindow(window: Window?, isDarkTheme: Boolean, context: Context) {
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
            enableHighRefreshRate(window, context)
        }
    }
}
