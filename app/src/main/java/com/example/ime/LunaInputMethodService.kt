package com.example.ime

import android.content.ClipData
import android.content.ClipDescription
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.inputmethodservice.InputMethodService
import android.net.Uri
import android.os.Build
import android.os.PersistableBundle
import android.view.KeyEvent
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputConnection
import android.view.inputmethod.InputMethodManager
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.core.content.FileProvider
import androidx.core.view.inputmethod.EditorInfoCompat
import androidx.core.view.inputmethod.InputConnectionCompat
import androidx.core.view.inputmethod.InputContentInfoCompat
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.lifecycle.setViewTreeViewModelStoreOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.example.BuildConfig
import com.example.MainActivity
import com.example.data.KeyboardPreferences
import com.example.data.LunaSettingsRepository
import com.example.dictionary.EnglishDictionary
import com.example.ime.gif.AnimeGifItem
import com.example.ime.gif.AnimeGifRepository
import com.example.ime.gif.DownloadedGifMedia
import com.example.ime.gif.GifMediaMimeSupport
import com.example.ime.ui.LunaKeyboardView
import com.example.ui.theme.DisplayRefreshHelper
import com.example.ui.theme.LunaTheme
import com.example.ui.theme.effectiveThemeTargetFps
import com.example.ui.theme.isLunaThemeDark
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

class LunaInputMethodService : InputMethodService() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val lifecycleOwner = ComposeImeLifecycleOwner()

    private lateinit var settingsRepository: LunaSettingsRepository
    private lateinit var dictionary: EnglishDictionary
    private lateinit var hapticHelper: HapticHelper
    private lateinit var keySoundHelper: KeySoundHelper
    private lateinit var controller: KeyboardController

    private var clipboardManager: ClipboardManager? = null
    private var lastObservedClipboardText: String? = null
    private val clipChangedListener = ClipboardManager.OnPrimaryClipChangedListener {
        syncSystemClipboard()
    }

    private val preferencesFlow = MutableStateFlow(KeyboardPreferences())
    private var rootComposeView: ComposeView? = null
    private var clearGifStatusJob: Job? = null
    private var pendingWordCountDelta: Int = 0

    private fun flushPendingWordCount(force: Boolean = false) {
        val amount = pendingWordCountDelta
        if (amount <= 0) return
        if (!force && amount < 5) return
        pendingWordCountDelta = 0
        serviceScope.launch {
            settingsRepository.incrementWordsTyped(amount)
        }
    }

    override fun onCreate() {
        super.onCreate()
        lifecycleOwner.onCreate()

        settingsRepository = LunaSettingsRepository(applicationContext)
        dictionary = EnglishDictionary()
        hapticHelper = HapticHelper(applicationContext)
        keySoundHelper = KeySoundHelper()

        val imeConnection = AndroidImeConnection(
            inputConnectionProvider = { currentInputConnection },
            sendEnterFallback = { sendDownUpKeyEvents(KeyEvent.KEYCODE_ENTER) },
            sendDpadMove = { steps ->
                val code = if (steps < 0) KeyEvent.KEYCODE_DPAD_LEFT else KeyEvent.KEYCODE_DPAD_RIGHT
                repeat(kotlin.math.abs(steps)) {
                    sendDownUpKeyEvents(code)
                }
            },
            sendEditKeyEvent = { keyCode ->
                sendDownUpKeyEvents(keyCode)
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
            onWordCommitted = { delta ->
                pendingWordCountDelta += delta
                flushPendingWordCount(force = false)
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
                val previousFps = effectiveThemeTargetFps(
                    preferencesFlow.value.themeMode,
                    preferencesFlow.value.animationTargetFps,
                )
                val nextFps = effectiveThemeTargetFps(prefs.themeMode, prefs.animationTargetFps)
                preferencesFlow.value = prefs
                controller.updatePreferences(prefs)
                if (nextFps != previousFps) {
                    configureImeWindow()
                }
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

                LunaTheme(
                    themeMode = prefs.themeMode,
                    fontStyle = prefs.fontStyle,
                ) {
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
                        onGifSelected = ::handleGifSelected,
                        onSendGifFallbackLink = ::handleSendGifFallbackLink,
                        onQuickPastePressed = controller::onQuickPastePressed,
                        onDismissQuickPaste = controller::onDismissQuickPaste,
                        onClipboardItemSelected = controller::onClipboardItemSelected,
                        onTogglePinClipboardClip = { clip ->
                            serviceScope.launch {
                                settingsRepository.toggleClipboardPin(clip)
                            }
                        },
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
                        onTextEditAction = controller::onTextEditAction,
                        onDeleteWord = controller::onDeleteWord,
                        onUndoPressed = controller::onUndoPressed,
                        onRedoPressed = controller::onRedoPressed,
                        onCommitCalculatedResult = controller::onCommitCalculatedResult,
                        onToggleFavoriteEmoji = { emoji ->
                            serviceScope.launch {
                                settingsRepository.toggleEmojiFavorite(emoji)
                            }
                        },
                        onToggleFavoriteGif = { gif ->
                            serviceScope.launch {
                                settingsRepository.toggleFavoriteGif(gif.url)
                            }
                        },
                        onToggleUltraLowLag = {
                            serviceScope.launch {
                                settingsRepository.setUltraLowLagMode(!prefs.ultraLowLagMode)
                            }
                        },
                        onToggleVideoAudio = {
                            serviceScope.launch {
                                settingsRepository.setCustomVideoAudioEnabled(!prefs.customVideoAudioEnabled)
                            }
                        },
                        onToggleIncognito = {
                            serviceScope.launch {
                                settingsRepository.setIncognitoMode(!prefs.incognitoMode)
                            }
                        },
                        onGlobePressed = controller::onGlobePressed,
                        onSettingsPressed = controller::onSettingsPressed,
                        onOneHandedModeChange = { mode ->
                            serviceScope.launch {
                                settingsRepository.setOneHandedMode(mode)
                            }
                        },
                        onTapHaptic = {
                            hapticHelper.triggerKeyTap(
                                view = rootComposeView,
                                enabled = prefs.hapticEnabled,
                                strengthMs = prefs.hapticStrengthMs,
                                profile = prefs.hapticProfile,
                            )
                            keySoundHelper.playKeyTap(
                                enabled = prefs.keySoundEnabled,
                                volume = prefs.keySoundVolume,
                                profile = prefs.keySoundProfile,
                                isSpecialKey = false,
                            )
                        },
                        onLongPressHaptic = {
                            hapticHelper.triggerLongPress(
                                view = rootComposeView,
                                enabled = prefs.hapticEnabled,
                            )
                            keySoundHelper.playKeyTap(
                                enabled = prefs.keySoundEnabled,
                                volume = prefs.keySoundVolume,
                                profile = prefs.keySoundProfile,
                                isSpecialKey = true,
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
        val prefs = preferencesFlow.value
        val isDark = isLunaThemeDark(prefs.themeMode, systemDark)
        val effectiveFps = effectiveThemeTargetFps(prefs.themeMode, prefs.animationTargetFps)
        DisplayRefreshHelper.configureKeyboardWindow(
            window = window?.window,
            isDarkTheme = isDark,
            context = this,
            targetFps = effectiveFps,
        )
    }

    override fun onWindowHidden() {
        flushPendingWordCount(force = true)
        lifecycleOwner.onPauseStop()
        super.onWindowHidden()
    }

    override fun onFinishInputView(finishingInput: Boolean) {
        flushPendingWordCount(force = true)
        controller.onFinishInput()
        super.onFinishInputView(finishingInput)
    }

    override fun onDestroy() {
        flushPendingWordCount(force = true)
        runCatching {
            clipboardManager?.removePrimaryClipChangedListener(clipChangedListener)
        }
        keySoundHelper.release()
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

            // Skip Luna's own FileProvider GIF share URIs from polluting text clipboard history
            val firstItem = clip.getItemAt(0)
            val isLunaGifClip = clip.description.extras?.getBoolean("luna_internal_gif_clip", false) == true ||
                firstItem?.uri?.authority == "${BuildConfig.APPLICATION_ID}.fileprovider"
            if (isLunaGifClip) return

            val text = firstItem?.coerceToText(applicationContext)?.toString()
            if (!text.isNullOrBlank() && text != lastObservedClipboardText && !preferencesFlow.value.incognitoMode) {
                lastObservedClipboardText = text
                controller.onClipboardCopied(text)
                serviceScope.launch {
                    settingsRepository.addClipboardClip(text)
                }
            }
        }
    }

    private fun handleGifSelected(gif: AnimeGifItem) {
        val ic = currentInputConnection
        val editorInfo = currentInputEditorInfo
        if (ic == null || editorInfo == null) {
            controller.onSetGifStatus("Open a chat field to send GIFs")
            scheduleClearGifStatus()
            return
        }

        val cachedMedia = AnimeGifRepository.getCachedGifMedia(applicationContext, gif.url)
        if (cachedMedia != null) {
            commitDownloadedGifMedia(
                gif = gif,
                media = cachedMedia,
                ic = ic,
                editorInfo = editorInfo,
            )
            return
        }

        controller.onSetGifStatus("Sending ${gif.title}…")
        serviceScope.launch {
            val mediaResult = AnimeGifRepository.downloadGifMediaToShareCache(applicationContext, gif.url)
            val freshIc = currentInputConnection ?: ic
            val freshEditorInfo = currentInputEditorInfo ?: editorInfo
            mediaResult.onSuccess { media ->
                commitDownloadedGifMedia(
                    gif = gif,
                    media = media,
                    ic = freshIc,
                    editorInfo = freshEditorInfo,
                )
            }.onFailure {
                controller.onSetGifStatus(
                    message = "Could not download GIF",
                    fallbackLinkItem = gif,
                )
                scheduleClearGifStatus(4500L)
            }
        }
    }

    private fun commitDownloadedGifMedia(
        gif: AnimeGifItem,
        media: DownloadedGifMedia,
        ic: InputConnection,
        editorInfo: EditorInfo,
    ) {
        controller.flushComposingWordForMedia()
        runCatching { ic.finishComposingText() }

        val authority = "${BuildConfig.APPLICATION_ID}.fileprovider"
        val uri = runCatching {
            FileProvider.getUriForFile(applicationContext, authority, media.file)
        }.getOrNull()

        if (uri == null) {
            controller.onSetGifStatus(
                message = "Unable to share GIF file",
                fallbackLinkItem = gif,
            )
            scheduleClearGifStatus(4500L)
            return
        }

        val targetPackage = editorInfo.packageName
        if (!targetPackage.isNullOrBlank()) {
            runCatching {
                applicationContext.grantUriPermission(
                    targetPackage,
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION,
                )
            }
        }

        val acceptedMimes = EditorInfoCompat.getContentMimeTypes(editorInfo)
        val commitMime = GifMediaMimeSupport.resolveCommitMimeType(acceptedMimes, media.mimeType)

        if (commitMime != null) {
            val contentInfo = InputContentInfoCompat(
                uri,
                ClipDescription(gif.title.ifBlank { "Anime GIF" }, arrayOf(commitMime)),
                null,
            )
            val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N_MR1) {
                InputConnectionCompat.INPUT_CONTENT_GRANT_READ_URI_PERMISSION
            } else {
                0
            }
            val committed = runCatching {
                InputConnectionCompat.commitContent(
                    ic,
                    editorInfo,
                    contentInfo,
                    flags,
                    null,
                )
            }.getOrDefault(false)

            if (committed) {
                controller.onGifUsed(
                    gif = gif,
                    statusMessage = "Sent anime GIF!",
                    fallbackLinkItem = null,
                )
                scheduleClearGifStatus(2400L)
                return
            }
        }

        val copiedToClipboard = copyGifUriToClipboard(gif, uri, media.mimeType, targetPackage)
        if (copiedToClipboard) {
            controller.onGifUsed(
                gif = gif,
                statusMessage = "GIF copied — tap Paste in chat",
                fallbackLinkItem = gif,
            )
        } else {
            controller.onGifUsed(
                gif = gif,
                statusMessage = "App doesn't accept GIF files",
                fallbackLinkItem = gif,
            )
        }
        scheduleClearGifStatus(4500L)
    }

    private fun copyGifUriToClipboard(
        gif: AnimeGifItem,
        uri: Uri,
        mimeType: String,
        targetPackage: String?,
    ): Boolean {
        val manager = clipboardManager ?: return false
        return runCatching {
            if (!targetPackage.isNullOrBlank()) {
                runCatching {
                    applicationContext.grantUriPermission(
                        targetPackage,
                        uri,
                        Intent.FLAG_GRANT_READ_URI_PERMISSION,
                    )
                }
            }
            runCatching {
                applicationContext.grantUriPermission(
                    "com.android.systemui",
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION,
                )
            }
            val clip = ClipData.newUri(contentResolver, gif.title.ifBlank { "Anime GIF" }, uri).apply {
                description.extras = PersistableBundle().apply {
                    putBoolean("luna_internal_gif_clip", true)
                    putString("luna_gif_mime", mimeType)
                }
            }
            manager.setPrimaryClip(clip)
            true
        }.getOrDefault(false)
    }

    private fun handleSendGifFallbackLink(gif: AnimeGifItem) {
        controller.onSendGifFallbackLink(gif)
        scheduleClearGifStatus(2400L)
    }

    private fun scheduleClearGifStatus(delayMs: Long = 2600L) {
        clearGifStatusJob?.cancel()
        clearGifStatusJob = serviceScope.launch {
            delay(delayMs)
            controller.onSetGifStatus(null, null)
        }
    }
}
