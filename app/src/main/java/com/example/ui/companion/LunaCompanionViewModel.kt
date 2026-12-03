package com.example.ui.companion

import android.app.Application
import android.content.Context
import android.net.Uri
import android.provider.Settings
import android.view.inputmethod.InputMethodManager
import androidx.compose.runtime.Immutable
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.GiftRedemptionOutcome
import com.example.data.KeyShapeStyle
import com.example.data.KeySoundProfile
import com.example.data.KeyTapEffect
import com.example.data.KeyboardMediaStorage
import com.example.data.KeyboardPreferences
import com.example.data.LunaFontStyle
import com.example.data.LunaSettingsRepository
import com.example.data.LunaThemeMode
import com.example.data.OneHandedMode
import com.example.dictionary.EnglishDictionary
import com.example.dictionary.SuggestionResult
import com.example.ime.HapticHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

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

    private val _selectedTab = MutableStateFlow(CompanionTab.HOME)
    val selectedTab: StateFlow<CompanionTab> = _selectedTab.asStateFlow()

    private val _imeStatus = MutableStateFlow(ImeActivationStatus())
    val imeStatus: StateFlow<ImeActivationStatus> = _imeStatus.asStateFlow()

    private val _sandboxText = MutableStateFlow("")
    val sandboxText: StateFlow<String> = _sandboxText.asStateFlow()

    private val _dictionaryLoaded = MutableStateFlow(false)
    val dictionaryLoaded: StateFlow<Boolean> = _dictionaryLoaded.asStateFlow()

    private val _giftFeedback = MutableStateFlow<GiftFeedbackUi?>(null)
    val giftFeedback: StateFlow<GiftFeedbackUi?> = _giftFeedback.asStateFlow()

    init {
        refreshImeStatus()
        viewModelScope.launch(Dispatchers.IO) {
            previewDictionary.loadFromResources(application.applicationContext)
            _dictionaryLoaded.value = true
        }
        viewModelScope.launch {
            preferences.collect { prefs ->
                previewDictionary.syncCustomWords(prefs.customWords)
            }
        }
    }

    fun selectTab(tab: CompanionTab) {
        _selectedTab.value = tab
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
        return previewDictionary.suggest(word, maxResults = 3)
    }

    fun testHapticTap() {
        val prefs = preferences.value
        hapticHelper.triggerKeyTap(view = null, enabled = true, strengthMs = prefs.hapticStrengthMs)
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

    fun setAnimationTargetFps(targetFps: Int) = viewModelScope.launch {
        repository.setAnimationTargetFps(targetFps)
    }

    fun setCustomBackgroundFromUri(uri: Uri, onError: (String) -> Unit = {}) = viewModelScope.launch {
        val context = getApplication<Application>().applicationContext
        val result = KeyboardMediaStorage.savePickedMedia(context, uri)
        result.onSuccess { saved ->
            repository.setCustomBackground(saved.filePath, saved.type)
        }.onFailure { err ->
            onError(err.localizedMessage ?: "Could not load selected photo or video")
        }
    }

    fun clearCustomBackground() = viewModelScope.launch {
        val context = getApplication<Application>().applicationContext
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

    fun toggleClipboardPin(clip: String) = viewModelScope.launch {
        repository.toggleClipboardPin(clip)
    }

    fun redeemGiftCode(rawCode: String) = viewModelScope.launch {
        when (val outcome = repository.redeemGiftCode(rawCode)) {
            is GiftRedemptionOutcome.Success -> {
                _giftFeedback.value = GiftFeedbackUi(
                    message = "${outcome.reward.title}: ${outcome.reward.description}",
                    isSuccess = true,
                )
            }
            is GiftRedemptionOutcome.AlreadyRedeemed -> {
                _giftFeedback.value = GiftFeedbackUi(
                    message = "Code ${outcome.code} was already claimed on this device.",
                    isSuccess = false,
                )
            }
            is GiftRedemptionOutcome.Invalid -> {
                _giftFeedback.value = GiftFeedbackUi(
                    message = outcome.message,
                    isSuccess = false,
                )
            }
        }
    }

    fun importBackupJson(rawJson: String, onResult: (Boolean) -> Unit) = viewModelScope.launch {
        val result = repository.importBackupJson(rawJson)
        onResult(result.isSuccess)
    }

    fun resetVisualDefaults() = viewModelScope.launch {
        repository.resetToDefaults()
    }

    fun applyBundledWallpaper(wallpaper: BundledVideoWallpaper) = viewModelScope.launch {
        val context = getApplication<Application>().applicationContext
        val rawUri = Uri.parse("android.resource://${context.packageName}/${wallpaper.rawResId}")
        setCustomBackgroundFromUri(rawUri)
    }
}
