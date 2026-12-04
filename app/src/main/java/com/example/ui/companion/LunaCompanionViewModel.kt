package com.example.ui.companion

import android.app.Application
import android.content.Context
import android.net.Uri
import android.provider.Settings
import android.view.inputmethod.InputMethodManager
import androidx.compose.runtime.Immutable
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AutoCorrectSensitivity
import com.example.data.CustomBackgroundType
import com.example.data.CustomVideoFitMode
import com.example.data.HapticProfile
import com.example.data.KeyShapeStyle
import com.example.data.KeySoundProfile
import com.example.data.KeyTapEffect
import com.example.data.KeyboardMediaStorage
import com.example.data.KeyboardPreferences
import com.example.data.LunaFontStyle
import com.example.data.LunaSettingsRepository
import com.example.data.LunaThemeMode
import com.example.data.OneHandedMode
import com.example.data.VaultVideoItem
import com.example.data.VaultVideoMetadata
import com.example.data.VideoOrientation
import com.example.data.WallpaperVaultCatalog
import com.example.data.WallpaperVaultRepository
import com.example.dictionary.EnglishDictionary
import com.example.dictionary.SuggestionResult
import com.example.ime.HapticHelper
import com.example.ime.ui.GifPanelCacheCleaner
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit

enum class CompanionTab {
    HOME,
    STUDIO,
    WALLPAPER,
    TYPING,
}

@Immutable
data class ImeActivationStatus(
    val isEnabled: Boolean = false,
    val isSelectedAsDefault: Boolean = false,
)

class LunaCompanionViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = LunaSettingsRepository(application.applicationContext)
    private val hapticHelper = HapticHelper(application.applicationContext)
    val previewDictionary = EnglishDictionary()

    val preferences: StateFlow<KeyboardPreferences> = repository.preferencesFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = KeyboardPreferences(),
    )

    private val _vaultVideos = MutableStateFlow(WallpaperVaultCatalog.builtInVideos)
    val vaultVideos: StateFlow<List<VaultVideoItem>> = _vaultVideos.asStateFlow()

    private val _vaultMetadata = MutableStateFlow<Map<String, VaultVideoMetadata>>(emptyMap())
    val vaultMetadata: StateFlow<Map<String, VaultVideoMetadata>> = _vaultMetadata.asStateFlow()

    private val _vaultThumbnails = MutableStateFlow<Map<String, String>>(emptyMap())
    val vaultThumbnails: StateFlow<Map<String, String>> = _vaultThumbnails.asStateFlow()

    private val _previewingVaultVideo = MutableStateFlow<VaultVideoItem?>(null)
    val previewingVaultVideo: StateFlow<VaultVideoItem?> = _previewingVaultVideo.asStateFlow()

    private val _vaultDownloadProgress = MutableStateFlow<Map<String, Int>>(emptyMap())
    val vaultDownloadProgress: StateFlow<Map<String, Int>> = _vaultDownloadProgress.asStateFlow()

    private val _vaultErrors = MutableStateFlow<Map<String, String>>(emptyMap())
    val vaultErrors: StateFlow<Map<String, String>> = _vaultErrors.asStateFlow()

    private val _isProbingVaultOrientations = MutableStateFlow(false)
    val isProbingVaultOrientations: StateFlow<Boolean> = _isProbingVaultOrientations.asStateFlow()

    private val _selectedTab = MutableStateFlow(CompanionTab.HOME)
    val selectedTab: StateFlow<CompanionTab> = _selectedTab.asStateFlow()

    private val _imeStatus = MutableStateFlow(ImeActivationStatus())
    val imeStatus: StateFlow<ImeActivationStatus> = _imeStatus.asStateFlow()

    private val _sandboxText = MutableStateFlow("")
    val sandboxText: StateFlow<String> = _sandboxText.asStateFlow()

    private val _dictionaryLoaded = MutableStateFlow(false)
    val dictionaryLoaded: StateFlow<Boolean> = _dictionaryLoaded.asStateFlow()

    private val _learnedWords = MutableStateFlow<List<String>>(emptyList())
    val learnedWords: StateFlow<List<String>> = _learnedWords.asStateFlow()

    private val inFlightDownloads = mutableMapOf<String, Deferred<Result<VaultVideoMetadata>>>()
    private val userDeletedVaultIds = mutableSetOf<String>()
    private val backgroundPrecacheSemaphore = Semaphore(1)
    private val remoteProbeSemaphore = Semaphore(2)
    private var precacheStarted = false

    init {
        refreshImeStatus()
        viewModelScope.launch(Dispatchers.IO) {
            previewDictionary.loadFromResources(application.applicationContext)
            _dictionaryLoaded.value = true
            refreshLearnedWords()
        }
        viewModelScope.launch {
            preferences.collect { prefs ->
                previewDictionary.syncCustomWords(prefs.customWords)
                refreshLearnedWords()
            }
        }
        viewModelScope.launch {
            val items = WallpaperVaultCatalog.builtInVideos
            val cached = WallpaperVaultRepository.loadCachedMetadata(
                context = application.applicationContext,
                items = items,
            )
            val cachedThumbs = WallpaperVaultRepository.loadCachedThumbnails(
                context = application.applicationContext,
                items = items,
            )
            _vaultMetadata.update { existing -> existing + cached }
            _vaultThumbnails.update { existing -> existing + cachedThumbs }
            probeRemoteOrientationsIfNeeded(force = false)
            startBackgroundPrecacheIfNeeded()
        }
    }

    fun selectTab(tab: CompanionTab) {
        _selectedTab.value = tab
        if (tab == CompanionTab.WALLPAPER) {
            probeRemoteOrientationsIfNeeded()
            startBackgroundPrecacheIfNeeded()
        }
    }

    private fun startBackgroundPrecacheIfNeeded() {
        if (precacheStarted) return
        precacheStarted = true
        val context = getApplication<Application>().applicationContext
        val maxAutoBytes = 65L * 1024L * 1024L
        vaultVideos.value.forEach { item ->
            if (userDeletedVaultIds.contains(item.id)) return@forEach
            if (_vaultMetadata.value[item.id]?.isCached == true) return@forEach
            viewModelScope.launch {
                backgroundPrecacheSemaphore.withPermit {
                    if (userDeletedVaultIds.contains(item.id)) return@withPermit
                    if (_vaultMetadata.value[item.id]?.isCached == true) return@withPermit
                    val deferred = getOrStartDownload(
                        item = item,
                        maxAutoBytes = maxAutoBytes,
                        showProgress = false,
                    )
                    val res = deferred.await()
                    res.onSuccess { meta ->
                        _vaultMetadata.update { it + (item.id to meta) }
                        val thumbFile = WallpaperVaultRepository.thumbFileFor(context, item.id)
                        if (thumbFile.exists()) {
                            _vaultThumbnails.update { it + (item.id to thumbFile.absolutePath) }
                        }
                    }
                }
            }
        }
    }

    private fun getOrStartDownload(
        item: VaultVideoItem,
        maxAutoBytes: Long = 120L * 1024L * 1024L,
        showProgress: Boolean,
    ): Deferred<Result<VaultVideoMetadata>> {
        val context = getApplication<Application>().applicationContext
        inFlightDownloads[item.id]?.let { existing ->
            if (existing.isActive) return existing
        }
        val deferred = viewModelScope.async {
            try {
                if (showProgress) {
                    _vaultErrors.update { it - item.id }
                    _vaultDownloadProgress.update { it + (item.id to 1) }
                }
                WallpaperVaultRepository.downloadAndCacheVideo(
                    context = context,
                    item = item,
                    maxAutoBytes = maxAutoBytes,
                    onProgress = { pct ->
                        if (showProgress) {
                            _vaultDownloadProgress.update { it + (item.id to pct) }
                        }
                    },
                )
            } finally {
                if (showProgress) {
                    _vaultDownloadProgress.update { it - item.id }
                }
                inFlightDownloads.remove(item.id)
            }
        }
        inFlightDownloads[item.id] = deferred
        return deferred
    }

    fun previewVaultVideoOnKeyboard(item: VaultVideoItem?) {
        _previewingVaultVideo.value = item
        if (item != null) {
            val meta = _vaultMetadata.value[item.id]
            val orientation = meta?.orientation ?: VideoOrientation.UNKNOWN
            if (orientation != VideoOrientation.UNKNOWN) {
                val framing = WallpaperVaultCatalog.recommendedFraming(orientation)
                viewModelScope.launch {
                    repository.applyBackgroundFraming(
                        scale = framing.scale,
                        offsetX = framing.offsetX,
                        offsetY = framing.offsetY,
                        fitMode = framing.fitMode,
                    )
                }
            }
        }
    }

    fun probeRemoteOrientationsIfNeeded(force: Boolean = false) {
        if (_isProbingVaultOrientations.value) return
        val items = vaultVideos.value
        val needsProbe = items.filter { item ->
            val current = _vaultMetadata.value[item.id]
            val hasThumb = _vaultThumbnails.value.containsKey(item.id)
            force || current == null || !hasThumb || current.orientation == VideoOrientation.UNKNOWN
        }
        if (needsProbe.isEmpty()) return

        val context = getApplication<Application>().applicationContext
        viewModelScope.launch {
            _isProbingVaultOrientations.value = true
            try {
                coroutineScope {
                    needsProbe.map { item ->
                        async {
                            remoteProbeSemaphore.withPermit {
                                val (meta, thumbPath) = WallpaperVaultRepository.probeAndExtractThumbnail(context, item)
                                if (meta != null) {
                                    _vaultMetadata.update { map ->
                                        val prev = map[item.id]
                                        val merged = if (prev?.isCached == true && !meta.isCached) {
                                            prev.copy(
                                                width = meta.width.takeIf { it > 0 } ?: prev.width,
                                                height = meta.height.takeIf { it > 0 } ?: prev.height,
                                                durationMs = meta.durationMs.takeIf { it > 0L } ?: prev.durationMs,
                                                orientation = if (meta.orientation != VideoOrientation.UNKNOWN) meta.orientation else prev.orientation,
                                            )
                                        } else {
                                            meta
                                        }
                                        map + (item.id to merged)
                                    }
                                }
                                if (!thumbPath.isNullOrBlank()) {
                                    _vaultThumbnails.update { it + (item.id to thumbPath) }
                                }
                            }
                        }
                    }.awaitAll()
                }
            } finally {
                _isProbingVaultOrientations.value = false
            }
        }
    }

    fun downloadAndApplyVaultVideo(item: VaultVideoItem) {
        if (_vaultDownloadProgress.value.containsKey(item.id)) return
        userDeletedVaultIds.remove(item.id)
        val context = getApplication<Application>().applicationContext

        val existing = _vaultMetadata.value[item.id]
        val cachedFile = WallpaperVaultRepository.vaultFileFor(context, item.id)
        if (existing?.isCached == true && cachedFile.exists()) {
            viewModelScope.launch {
                _previewingVaultVideo.value = null
                applyVaultFileWithRecommendedFraming(cachedFile.absolutePath, existing.orientation)
            }
            return
        }

        viewModelScope.launch {
            _vaultErrors.update { it - item.id }
            _vaultDownloadProgress.update { it + (item.id to 1) }

            val deferred = getOrStartDownload(item = item, showProgress = true)
            val result = deferred.await()

            _vaultDownloadProgress.update { it - item.id }
            result.onSuccess { meta ->
                _vaultMetadata.update { it + (item.id to meta) }
                val thumbFile = WallpaperVaultRepository.thumbFileFor(context, item.id)
                if (thumbFile.exists()) {
                    _vaultThumbnails.update { it + (item.id to thumbFile.absolutePath) }
                }
                val path = meta.localPath
                if (!path.isNullOrBlank()) {
                    _previewingVaultVideo.value = null
                    applyVaultFileWithRecommendedFraming(path, meta.orientation)
                }
            }.onFailure { err ->
                _vaultErrors.update {
                    it + (item.id to (err.localizedMessage ?: "Download failed"))
                }
            }
        }
    }

    fun downloadAllVaultVideos() {
        val items = vaultVideos.value
        val context = getApplication<Application>().applicationContext
        items.forEach { item ->
            userDeletedVaultIds.remove(item.id)
            val meta = _vaultMetadata.value[item.id]
            if (meta?.isCached != true && !_vaultDownloadProgress.value.containsKey(item.id)) {
                viewModelScope.launch {
                    val res = getOrStartDownload(item = item, showProgress = true).await()
                    res.onSuccess { downloadedMeta ->
                        _vaultMetadata.update { it + (item.id to downloadedMeta) }
                        val thumbFile = WallpaperVaultRepository.thumbFileFor(context, item.id)
                        if (thumbFile.exists()) {
                            _vaultThumbnails.update { it + (item.id to thumbFile.absolutePath) }
                        }
                    }.onFailure { err ->
                        _vaultErrors.update {
                            it + (item.id to (err.localizedMessage ?: "Download failed"))
                        }
                    }
                }
            }
        }
    }

    fun deleteCachedVaultVideo(item: VaultVideoItem) {
        val context = getApplication<Application>().applicationContext
        val targetPath = WallpaperVaultRepository.vaultFileFor(context, item.id).absolutePath
        userDeletedVaultIds.add(item.id)
        viewModelScope.launch {
            if (preferences.value.customBackgroundPath == targetPath) {
                repository.clearCustomBackground()
            }
            if (_previewingVaultVideo.value?.id == item.id) {
                _previewingVaultVideo.value = null
            }
            WallpaperVaultRepository.deleteCachedVideo(context, item.id)
            _vaultMetadata.update { map ->
                val prev = map[item.id]
                if (prev != null) {
                    map + (item.id to prev.copy(localPath = null, fileSizeBytes = 0L))
                } else {
                    map
                }
            }
        }
    }

    private suspend fun applyVaultFileWithRecommendedFraming(
        filePath: String,
        orientation: VideoOrientation,
    ) {
        val framing = WallpaperVaultCatalog.recommendedFraming(orientation)
        repository.setCustomBackground(filePath, CustomBackgroundType.VIDEO)
        repository.applyBackgroundFraming(
            scale = framing.scale,
            offsetX = framing.offsetX,
            offsetY = framing.offsetY,
            fitMode = framing.fitMode,
        )
    }

    fun refreshImeStatus() {
        val context = getApplication<Application>().applicationContext
        val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
        val pkg = context.packageName

        val isEnabled = runCatching {
            imm?.enabledInputMethodList?.any { it.packageName == pkg } ?: false
        }.getOrDefault(false)

        val defaultIme = runCatching {
            Settings.Secure.getString(context.contentResolver, Settings.Secure.DEFAULT_INPUT_METHOD)
        }.getOrNull()
        val isSelected = defaultIme?.startsWith("$pkg/") == true

        _imeStatus.value = ImeActivationStatus(
            isEnabled = isEnabled,
            isSelectedAsDefault = isSelected,
        )
    }

    fun updateSandboxText(text: String) {
        _sandboxText.value = text
    }

    fun clearSandboxText() {
        _sandboxText.value = ""
    }

    fun inspectEnglishWord(word: String): SuggestionResult {
        return previewDictionary.suggest(
            rawInput = word,
            maxResults = 3,
            sensitivity = preferences.value.autoCorrectSensitivity,
        )
    }

    fun refreshLearnedWords() {
        val customLower = preferences.value.customWords.mapTo(HashSet()) { it.lowercase() }
        _learnedWords.value = previewDictionary.getLearnedWords()
            .filterNot { it.lowercase() in customLower }
    }

    fun clearLearnedWords() {
        previewDictionary.clearLearnedWords()
        previewDictionary.syncCustomWords(preferences.value.customWords)
        refreshLearnedWords()
    }

    fun cleanTempCache(onComplete: (Long) -> Unit = {}) = viewModelScope.launch {
        val context = getApplication<Application>().applicationContext
        val clearedBytes = withContext(Dispatchers.IO) {
            KeyboardMediaStorage.clearTempMediaCache(context)
        }
        GifPanelCacheCleaner.clear()
        onComplete(clearedBytes)
    }

    fun testHapticTap() {
        val prefs = preferences.value
        hapticHelper.triggerKeyTap(
            view = null,
            enabled = true,
            strengthMs = prefs.hapticStrengthMs,
            profile = prefs.hapticProfile,
        )
    }

    fun setThemeMode(mode: LunaThemeMode) = viewModelScope.launch {
        repository.setThemeMode(mode)
    }

    fun setFontStyle(style: LunaFontStyle) = viewModelScope.launch {
        repository.setFontStyle(style)
    }

    fun setKeyTapEffect(effect: KeyTapEffect) = viewModelScope.launch {
        repository.setKeyTapEffect(effect)
    }

    fun setKeyShapeStyle(shape: KeyShapeStyle) = viewModelScope.launch {
        repository.setKeyShapeStyle(shape)
    }

    fun setKeyBorderGlowEnabled(enabled: Boolean) = viewModelScope.launch {
        repository.setKeyBorderGlowEnabled(enabled)
    }

    fun setAnimationTargetFps(targetFps: Int) = viewModelScope.launch {
        repository.setAnimationTargetFps(targetFps)
    }

    fun setCustomBackgroundFromUri(uri: Uri, onError: (String) -> Unit = {}) = viewModelScope.launch {
        val context = getApplication<Application>().applicationContext
        val result = KeyboardMediaStorage.savePickedMedia(context, uri)
        result.onSuccess { saved ->
            repository.setCustomBackground(saved.filePath, saved.type)
            if (saved.type == CustomBackgroundType.VIDEO) {
                val meta = WallpaperVaultRepository.probeLocalFile(java.io.File(saved.filePath))
                val framing = WallpaperVaultCatalog.recommendedFraming(meta.orientation)
                repository.applyBackgroundFraming(framing.scale, framing.offsetX, framing.offsetY, framing.fitMode)
            }
        }.onFailure { err ->
            onError(err.localizedMessage ?: "Could not load selected photo or video")
        }
    }

    fun clearCustomBackground() = viewModelScope.launch {
        val context = getApplication<Application>().applicationContext
        _previewingVaultVideo.value = null
        repository.clearCustomBackground()
        KeyboardMediaStorage.clearAllMedia(context)
    }

    fun setCustomBackgroundDim(dim: Float) = viewModelScope.launch {
        repository.setCustomBackgroundDim(dim)
    }

    fun setCustomKeyAlpha(alpha: Float) = viewModelScope.launch {
        repository.setCustomKeyAlpha(alpha)
    }

    fun setCustomTextAlpha(alpha: Float) = viewModelScope.launch {
        repository.setCustomTextAlpha(alpha)
    }

    fun setCustomBackgroundScale(scale: Float) = viewModelScope.launch {
        repository.setCustomBackgroundScale(scale)
    }

    fun setCustomBackgroundOffsetX(offsetX: Float) = viewModelScope.launch {
        repository.setCustomBackgroundOffsetX(offsetX)
    }

    fun setCustomBackgroundOffsetY(offsetY: Float) = viewModelScope.launch {
        repository.setCustomBackgroundOffsetY(offsetY)
    }

    fun setCustomVideoFitMode(fitMode: CustomVideoFitMode) = viewModelScope.launch {
        repository.setCustomVideoFitMode(fitMode)
    }

    fun applyBackgroundFraming(
        scale: Float,
        offsetX: Float,
        offsetY: Float,
        fitMode: CustomVideoFitMode,
    ) = viewModelScope.launch {
        repository.applyBackgroundFraming(scale, offsetX, offsetY, fitMode)
    }

    fun setCustomVideoAudioEnabled(enabled: Boolean) = viewModelScope.launch {
        repository.setCustomVideoAudioEnabled(enabled)
    }

    fun setCustomVideoVolume(volume: Float) = viewModelScope.launch {
        repository.setCustomVideoVolume(volume)
    }

    fun setKeySoundEnabled(enabled: Boolean) = viewModelScope.launch {
        repository.setKeySoundEnabled(enabled)
    }

    fun setKeySoundVolume(volume: Float) = viewModelScope.launch {
        repository.setKeySoundVolume(volume)
    }

    fun setKeySoundProfile(profile: KeySoundProfile) = viewModelScope.launch {
        repository.setKeySoundProfile(profile)
    }

    fun setKeyboardHeightScale(scale: Float) = viewModelScope.launch {
        repository.setKeyboardHeightScale(scale)
    }

    fun setKeyboardBottomPaddingDp(paddingDp: Int) = viewModelScope.launch {
        repository.setKeyboardBottomPaddingDp(paddingDp)
    }

    fun setOneHandedMode(mode: OneHandedMode) = viewModelScope.launch {
        repository.setOneHandedMode(mode)
    }

    fun setTextShortcut(trigger: String, phrase: String) = viewModelScope.launch {
        repository.setTextShortcut(trigger, phrase)
    }

    fun removeTextShortcut(trigger: String) = viewModelScope.launch {
        repository.removeTextShortcut(trigger)
    }

    fun setShowNumberRow(enabled: Boolean) = viewModelScope.launch {
        repository.setShowNumberRow(enabled)
    }

    fun setShowKeyHints(enabled: Boolean) = viewModelScope.launch {
        repository.setShowKeyHints(enabled)
    }

    fun setSwipeUpForHintEnabled(enabled: Boolean) = viewModelScope.launch {
        repository.setSwipeUpForHintEnabled(enabled)
    }

    fun setQuickEmojiBarEnabled(enabled: Boolean) = viewModelScope.launch {
        repository.setQuickEmojiBarEnabled(enabled)
    }

    fun setLongPressDelayMs(delayMs: Int) = viewModelScope.launch {
        repository.setLongPressDelayMs(delayMs)
    }

    fun setHapticEnabled(enabled: Boolean) = viewModelScope.launch {
        repository.setHapticEnabled(enabled)
    }

    fun setHapticStrengthMs(strengthMs: Int) = viewModelScope.launch {
        repository.setHapticStrengthMs(strengthMs)
    }

    fun setHapticProfile(profile: HapticProfile) = viewModelScope.launch {
        repository.setHapticProfile(profile)
    }

    fun setKeyPopupEnabled(enabled: Boolean) = viewModelScope.launch {
        repository.setKeyPopupEnabled(enabled)
    }

    fun setAutoCorrectEnabled(enabled: Boolean) = viewModelScope.launch {
        repository.setAutoCorrectEnabled(enabled)
    }

    fun setAutoCapEnabled(enabled: Boolean) = viewModelScope.launch {
        repository.setAutoCapEnabled(enabled)
    }

    fun setDoubleSpacePeriod(enabled: Boolean) = viewModelScope.launch {
        repository.setDoubleSpacePeriod(enabled)
    }

    fun setAutoSpaceAfterPunctuation(enabled: Boolean) = viewModelScope.launch {
        repository.setAutoSpaceAfterPunctuation(enabled)
    }

    fun setSwipeBackspaceDeletesWord(enabled: Boolean) = viewModelScope.launch {
        repository.setSwipeBackspaceDeletesWord(enabled)
    }

    fun setSpacebarCursorSensitivity(sensitivity: Float) = viewModelScope.launch {
        repository.setSpacebarCursorSensitivity(sensitivity)
    }

    fun setIncognitoMode(enabled: Boolean) = viewModelScope.launch {
        repository.setIncognitoMode(enabled)
    }

    fun setAutoFullscreen(enabled: Boolean) = viewModelScope.launch {
        repository.setAutoFullscreen(enabled)
    }

    fun addCustomWord(word: String) = viewModelScope.launch {
        repository.addCustomWord(word)
    }

    fun removeCustomWord(word: String) = viewModelScope.launch {
        repository.removeCustomWord(word)
    }

    fun resetWordsTyped() = viewModelScope.launch {
        repository.resetWordsTyped()
    }

    fun setUltraLowLagMode(enabled: Boolean) = viewModelScope.launch {
        repository.setUltraLowLagMode(enabled)
    }

    fun setToolbarQuickUndoEnabled(enabled: Boolean) = viewModelScope.launch {
        repository.setToolbarQuickUndoEnabled(enabled)
    }

    fun setSpacebarShowWpm(enabled: Boolean) = viewModelScope.launch {
        repository.setSpacebarShowWpm(enabled)
    }

    fun setCustomVideoPlaybackSpeed(speed: Float) = viewModelScope.launch {
        repository.setCustomVideoPlaybackSpeed(speed)
    }

    fun setCustomVideoVignette(vignette: Float) = viewModelScope.launch {
        repository.setCustomVideoVignette(vignette)
    }

    fun setAutoCorrectSensitivity(sensitivity: AutoCorrectSensitivity) = viewModelScope.launch {
        repository.setAutoCorrectSensitivity(sensitivity)
    }

    fun setCustomSignature(signature: String) = viewModelScope.launch {
        repository.setCustomSignature(signature)
    }

    fun toggleEmojiFavorite(emoji: String) = viewModelScope.launch {
        repository.toggleEmojiFavorite(emoji)
    }

    fun toggleFavoriteGif(url: String) = viewModelScope.launch {
        repository.toggleFavoriteGif(url)
    }

    fun toggleClipboardPin(clip: String) = viewModelScope.launch {
        repository.toggleClipboardPin(clip)
    }

    fun importBackupJson(rawJson: String, onResult: (Boolean) -> Unit) = viewModelScope.launch {
        val result = repository.importBackupJson(rawJson)
        onResult(result.isSuccess)
    }

    fun resetVisualDefaults() = viewModelScope.launch {
        repository.resetToDefaults()
    }
}
