package com.example.ime

import android.content.Context
import android.content.Intent
import android.inputmethodservice.InputMethodService
import android.os.Build
import android.view.KeyEvent
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.lifecycle.setViewTreeViewModelStoreOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.example.MainActivity
import com.example.data.KeyboardPreferences
import com.example.data.LunaSettingsRepository
import com.example.dictionary.EnglishDictionary
import com.example.ime.ui.LunaKeyboardView
import com.example.ui.theme.LunaTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

class LunaInputMethodService : InputMethodService() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val lifecycleOwner = ComposeImeLifecycleOwner()

    private lateinit var settingsRepository: LunaSettingsRepository
    private lateinit var dictionary: EnglishDictionary
    private lateinit var hapticHelper: HapticHelper
    private lateinit var controller: KeyboardController

    private val preferencesFlow = MutableStateFlow(KeyboardPreferences())
    private var rootComposeView: ComposeView? = null

    override fun onCreate() {
        super.onCreate()
        lifecycleOwner.onCreate()

        settingsRepository = LunaSettingsRepository(applicationContext)
        dictionary = EnglishDictionary()
        hapticHelper = HapticHelper(applicationContext)

        val imeConnection = AndroidImeConnection(
            inputConnectionProvider = { currentInputConnection },
            sendEnterFallback = { sendDownUpKeyEvents(KeyEvent.KEYCODE_ENTER) },
            sendDpadMove = { steps ->
                val code = if (steps < 0) KeyEvent.KEYCODE_DPAD_LEFT else KeyEvent.KEYCODE_DPAD_RIGHT
                repeat(kotlin.math.abs(steps)) {
                    sendDownUpKeyEvents(code)
                }
            },
        )

        controller = KeyboardController(
            dictionary = dictionary,
            imeConnection = imeConnection,
            onSwitchIme = {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    switchToNextInputMethod(false)
                } else {
                    val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
                    val token = window?.window?.attributes?.token
                    @Suppress("DEPRECATION")
                    if (token != null) {
                        imm?.switchToNextInputMethod(token, false)
                    } else {
                        imm?.showInputMethodPicker()
                    }
                }
            },
            onOpenSettings = {
                val intent = Intent(this, MainActivity::class.java).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                }
                startActivity(intent)
            },
        )

        serviceScope.launch(Dispatchers.IO) {
            dictionary.loadFromResources(applicationContext)
        }

        serviceScope.launch {
            settingsRepository.preferencesFlow.collect { prefs ->
                preferencesFlow.value = prefs
                controller.updatePreferences(prefs)
            }
        }
    }

    override fun onEvaluateFullscreenMode(): Boolean = false

    override fun onCreateInputView(): View {
        val decorView = window?.window?.decorView
        decorView?.setViewTreeLifecycleOwner(lifecycleOwner)
        decorView?.setViewTreeViewModelStoreOwner(lifecycleOwner)
        decorView?.setViewTreeSavedStateRegistryOwner(lifecycleOwner)

        val composeView = ComposeView(this).apply {
            setViewTreeLifecycleOwner(lifecycleOwner)
            setViewTreeViewModelStoreOwner(lifecycleOwner)
            setViewTreeSavedStateRegistryOwner(lifecycleOwner)
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)

            setContent {
                val uiState by controller.uiState.collectAsState()
                val prefs by preferencesFlow.collectAsState()

                LunaTheme(themeMode = prefs.themeMode) {
                    LunaKeyboardView(
                        uiState = uiState,
                        preferences = prefs,
                        onCharTyped = controller::onCharTyped,
                        onSpacePressed = controller::onSpacePressed,
                        onBackspacePressed = controller::onBackspacePressed,
                        onShiftPressed = controller::onShiftPressed,
                        onEnterPressed = controller::onEnterPressed,
                        onSuggestionSelected = controller::onSuggestionSelected,
                        onPageSelected = controller::onPageSelected,
                        onEmojiSelected = controller::onEmojiSelected,
                        onMoveCursor = controller::onMoveCursor,
                        onGlobePressed = controller::onGlobePressed,
                        onSettingsPressed = controller::onSettingsPressed,
                        onTapHaptic = {
                            hapticHelper.triggerKeyTap(
                                view = rootComposeView,
                                enabled = prefs.hapticEnabled,
                                strengthMs = prefs.hapticStrengthMs,
                            )
                        },
                        onLongPressHaptic = {
                            hapticHelper.triggerLongPress(
                                view = rootComposeView,
                                enabled = prefs.hapticEnabled,
                            )
                        },
                    )
                }
            }
        }
        rootComposeView = composeView
        return composeView
    }

    override fun onStartInputView(editorInfo: EditorInfo?, restarting: Boolean) {
        super.onStartInputView(editorInfo, restarting)
        lifecycleOwner.onStartResume()
        val showGlobe = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            runCatching { shouldOfferSwitchingToNextInputMethod() }.getOrDefault(false)
        } else {
            val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
            runCatching { (imm?.enabledInputMethodList?.size ?: 0) > 1 }.getOrDefault(false)
        }
        controller.onStartInput(editorInfo, showGlobeKey = showGlobe)
    }

    override fun onWindowShown() {
        super.onWindowShown()
        lifecycleOwner.onStartResume()
    }

    override fun onWindowHidden() {
        lifecycleOwner.onPauseStop()
        super.onWindowHidden()
    }

    override fun onFinishInputView(finishingInput: Boolean) {
        controller.onFinishInput()
        super.onFinishInputView(finishingInput)
    }

    override fun onDestroy() {
        lifecycleOwner.onDestroy()
        serviceScope.cancel()
        rootComposeView = null
        super.onDestroy()
    }
}
