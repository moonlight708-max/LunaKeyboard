package com.example

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.inputmethod.InputMethodManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.companion.LunaCompanionScreen
import com.example.ui.companion.LunaCompanionViewModel
import com.example.ui.theme.LunaTheme

class MainActivity : ComponentActivity() {

    private val viewModel: LunaCompanionViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val preferences by viewModel.preferences.collectAsStateWithLifecycle()
            val imeStatus by viewModel.imeStatus.collectAsStateWithLifecycle()
            val sandboxText by viewModel.sandboxText.collectAsStateWithLifecycle()

            val lifecycleOwner = LocalLifecycleOwner.current
            DisposableEffect(lifecycleOwner) {
                val observer = LifecycleEventObserver { _, event ->
                    if (event == Lifecycle.Event.ON_RESUME) {
                        viewModel.refreshImeStatus()
                    }
                }
                lifecycleOwner.lifecycle.addObserver(observer)
                onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
            }

            LunaTheme(themeMode = preferences.themeMode) {
                LunaCompanionScreen(
                    preferences = preferences,
                    imeStatus = imeStatus,
                    sandboxText = sandboxText,
                    onOpenImeSettings = {
                        startActivity(
                            Intent(Settings.ACTION_INPUT_METHOD_SETTINGS).apply {
                                addFlags(Intent.FLAG_ACTIVITY_NO_HISTORY)
                            }
                        )
                    },
                    onShowImePicker = {
                        val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
                        imm?.showInputMethodPicker()
                    },
                    onSandboxTextChange = viewModel::updateSandboxText,
                    onClearSandbox = viewModel::clearSandboxText,
                    onThemeModeChange = viewModel::setThemeMode,
                    onShowNumberRowChange = viewModel::setShowNumberRow,
                    onAutoCorrectChange = viewModel::setAutoCorrectEnabled,
                    onAutoCapChange = viewModel::setAutoCapEnabled,
                    onDoubleSpacePeriodChange = viewModel::setDoubleSpacePeriod,
                    onKeyPopupChange = viewModel::setKeyPopupEnabled,
                    onHapticEnabledChange = viewModel::setHapticEnabled,
                    onHapticStrengthChange = viewModel::setHapticStrengthMs,
                )
            }
        }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            viewModel.refreshImeStatus()
        }
    }
}
