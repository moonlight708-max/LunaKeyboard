package com.example.ime

import android.content.ClipDescription
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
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
import com.example.ui.theme.DisplayRefreshHelper
import com.example.ui.theme.LunaTheme
import com.example.ui.theme.isLunaThemeDark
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

    private var clipboardManager: ClipboardManager? = null
    private var lastObservedClipboardText: String? = null
    private val clipChangedListener = ClipboardManager.OnPrimaryClipChangedListener {
        syncSystemClipboard()
    }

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

        clipboardManager = getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        runCatching {
            clipboardManager?.addPrimaryClipChangedListener(clipChangedListener)
        }

        serviceScope.launch(Dispatchers.IO) {
            dictionary.loadFromResources(applicationContext)
        }

        serviceScope.launch {
            settingsRepository.preferencesFlow.collect { prefs ->
                preferencesFlow.value = prefs
                controller.updatePreferences(prefs)
                if (lastObservedClipboardText == null && prefs.clipboardHistory.isNotEmpty()) {
                    lastObservedClipboardText = prefs.clipboardHistory.first()
                }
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
                        onQuickPastePressed = controller::onQuickPastePressed,
                        onDismissQuickPaste = controller::onDismissQuickPaste,
                        onClipboardItemSelected = controller::onClipboardItemSelected,
                        onDeleteClipboardClip = { clip ->
                            controller.onClipboardClipRemoved(clip)
                            serviceScope.launch {
                                settingsRepository.removeClipboardClip(clip)
                            }
                        },
                        onClearClipboardHistory = {
                            controller.onClipboardCleared()
                            serviceScope.launch {
                                settingsRepository.clearClipboardHistory()
                            }
                        },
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
        configureImeWindow()
        val showGlobe = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            runCatching { shouldOfferSwitchingToNextInputMethod() }.getOrDefault(false)
        } else {
            val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
            runCatching { (imm?.enabledInputMethodList?.size ?: 0) > 1 }.getOrDefault(false)
        }
        controller.onStartInput(editorInfo, showGlobeKey = showGlobe)
        syncSystemClipboard()
    }

    override fun onWindowShown() {
        super.onWindowShown()
        lifecycleOwner.onStartResume()
        configureImeWindow()
        syncSystemClipboard()
    }

    private fun configureImeWindow() {
        val nightMask = resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK
        val systemDark = nightMask == Configuration.UI_MODE_NIGHT_YES
        val isDark = isLunaThemeDark(preferencesFlow.value.themeMode, systemDark)
        DisplayRefreshHelper.configureKeyboardWindow(window?.window, isDarkTheme = isDark, context = this)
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
        runCatching {
            clipboardManager?.removePrimaryClipChangedListener(clipChangedListener)
        }
        lifecycleOwner.onDestroy()
        serviceScope.cancel()
        rootComposeView = null
        super.onDestroy()
    }

    private fun syncSystemClipboard() {
        val manager = clipboardManager ?: return
        runCatching {
            if (!manager.hasPrimaryClip()) return
            val clip = manager.primaryClip ?: return
            if (clip.itemCount == 0) return

            // Respect sensitive password clipboard flag on Android 13+
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                val isSensitive = clip.description.extras?.getBoolean(
                    ClipDescription.EXTRA_IS_SENSITIVE,
                    false,
                ) == true
                if (isSensitive) return
            }

            val text = clip.getItemAt(0)?.coerceToText(applicationContext)?.toString()
            if (!text.isNullOrBlank() && text != lastObservedClipboardText) {
                lastObservedClipboardText = text
                controller.onClipboardCopied(text)
                serviceScope.launch {
                    settingsRepository.addClipboardClip(text)
                }
            }
        }
    }
}
