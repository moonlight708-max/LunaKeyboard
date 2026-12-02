package com.example.profile

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ProfileViewModel(
    private val repository: ProfileRepository,
    val currentUserId: String,
    val userEmail: String?,
    val isEmailVerified: Boolean,
    val suggestedDisplayName: String?,
    val appVersion: String,
    initialLocalAvatarPath: String?,
    initialLocalBannerPath: String?,
) : ViewModel() {

    private val _localAvatarPath = MutableStateFlow(initialLocalAvatarPath)
    private val _localBannerPath = MutableStateFlow(initialLocalBannerPath)

    private val _isSaving = MutableStateFlow(false)
    val isSaving: StateFlow<Boolean> = _isSaving.asStateFlow()

    private val _feedbackMessage = MutableStateFlow<String?>(null)
    val feedbackMessage: StateFlow<String?> = _feedbackMessage.asStateFlow()

    private val _registryAdmin = MutableStateFlow(false)
    val isAdminEligible: Boolean
        get() = ProfileValidation.isVerifiedBootstrappedAdmin(userEmail, isEmailVerified) ||
            _registryAdmin.value

    val uiState: StateFlow<ProfileUiState> = combine(
        repository.observeProfile(currentUserId),
        _localAvatarPath,
        _localBannerPath,
    ) { profile, avatarPath, bannerPath ->
        if (profile == null) {
            ProfileUiState.NeedsCreation
        } else {
            ProfileUiState.Ready(
                profile = profile,
                localAvatarPath = avatarPath,
                localBannerPath = bannerPath,
            )
        }
    }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing profile", rootError)
            emit(ProfileUiState.Error(rootError.localizedMessage ?: "Không thể tải hồ sơ"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = ProfileUiState.Loading,
        )

    init {
        viewModelScope.launch {
            _registryAdmin.value = repository.isUserAdminInRegistry(currentUserId)
        }
    }

    fun clearFeedback() {
        _feedbackMessage.value = null
    }

    fun createProfile(
        username: String,
        displayName: String,
        bio: String,
        customTag: String,
        avatarPreset: AvatarPreset,
        bannerPreset: BannerPreset,
    ) {
        viewModelScope.launch {
            _isSaving.value = true
            _feedbackMessage.value = null
            val hasAvatarFile = !_localAvatarPath.value.isNullOrBlank()
            val hasBannerFile = !_localBannerPath.value.isNullOrBlank()
            val result = repository.createProfile(
                userId = currentUserId,
                username = username,
                displayName = displayName,
                bio = bio,
                isAdmin = isAdminEligible,
                customTag = customTag,
                avatarPreset = if (hasAvatarFile && avatarPreset == AvatarPreset.CUSTOM) AvatarPreset.CUSTOM else avatarPreset,
                bannerPreset = if (hasBannerFile && bannerPreset == BannerPreset.CUSTOM) BannerPreset.CUSTOM else bannerPreset,
                localAvatarVersion = if (hasAvatarFile) 1L else 0L,
                localBannerVersion = if (hasBannerFile) 1L else 0L,
                appVersion = appVersion,
            )
            _isSaving.value = false
            _feedbackMessage.value = result.fold(
                onSuccess = { "Đã tạo hồ sơ thành công và lưu bền vững qua các bản cập nhật." },
                onFailure = { err -> err.localizedMessage ?: "Không thể tạo hồ sơ." },
            )
        }
    }

    fun updateProfile(
        currentProfile: UserProfile,
        username: String,
        displayName: String,
        bio: String,
        customTag: String,
        avatarPreset: AvatarPreset,
        bannerPreset: BannerPreset,
    ) {
        viewModelScope.launch {
            _isSaving.value = true
            _feedbackMessage.value = null
            val canEditAdminTag = currentProfile.isAdminAccount || isAdminEligible
            val result = repository.updateProfile(
                userId = currentUserId,
                username = username,
                displayName = displayName,
                bio = bio,
                canEditAdminTag = canEditAdminTag,
                customTag = customTag,
                avatarPreset = avatarPreset,
                bannerPreset = bannerPreset,
                localAvatarVersion = currentProfile.localAvatarVersion,
                localBannerVersion = currentProfile.localBannerVersion,
            )
            _isSaving.value = false
            _feedbackMessage.value = result.fold(
                onSuccess = { "Đã cập nhật hồ sơ." },
                onFailure = { err -> err.localizedMessage ?: "Không thể cập nhật hồ sơ." },
            )
        }
    }

    fun pickAvatarPhoto(context: Context, uri: Uri, currentProfile: UserProfile?) {
        viewModelScope.launch {
            _isSaving.value = true
            _feedbackMessage.value = null
            val saved = ProfileMediaStorage.saveProfileImage(
                context = context.applicationContext,
                uid = currentUserId,
                slot = ProfileImageSlot.AVATAR,
                uri = uri,
            )
            saved.onSuccess { path ->
                _localAvatarPath.value = path
                if (currentProfile != null) {
                    val result = repository.updateProfile(
                        userId = currentUserId,
                        username = currentProfile.username,
                        displayName = currentProfile.displayName,
                        bio = currentProfile.bio,
                        canEditAdminTag = currentProfile.isAdminAccount || isAdminEligible,
                        customTag = currentProfile.customTag,
                        avatarPreset = AvatarPreset.CUSTOM,
                        bannerPreset = BannerPreset.fromKey(currentProfile.bannerPreset),
                        localAvatarVersion = currentProfile.localAvatarVersion + 1L,
                        localBannerVersion = currentProfile.localBannerVersion,
                    )
                    _feedbackMessage.value = result.fold(
                        onSuccess = { "Đã đổi ảnh đại diện." },
                        onFailure = { err -> err.localizedMessage ?: "Không thể đồng bộ ảnh đại diện." },
                    )
                } else {
                    _feedbackMessage.value = "Đã chọn ảnh đại diện mới."
                }
            }.onFailure { err ->
                _feedbackMessage.value = err.localizedMessage ?: "Không thể lưu ảnh đại diện."
            }
            _isSaving.value = false
        }
    }

    fun pickBannerPhoto(context: Context, uri: Uri, currentProfile: UserProfile?) {
        viewModelScope.launch {
            _isSaving.value = true
            _feedbackMessage.value = null
            val saved = ProfileMediaStorage.saveProfileImage(
                context = context.applicationContext,
                uid = currentUserId,
                slot = ProfileImageSlot.BANNER,
                uri = uri,
            )
            saved.onSuccess { path ->
                _localBannerPath.value = path
                if (currentProfile != null) {
                    val result = repository.updateProfile(
                        userId = currentUserId,
                        username = currentProfile.username,
                        displayName = currentProfile.displayName,
                        bio = currentProfile.bio,
                        canEditAdminTag = currentProfile.isAdminAccount || isAdminEligible,
                        customTag = currentProfile.customTag,
                        avatarPreset = AvatarPreset.fromKey(currentProfile.avatarPreset),
                        bannerPreset = BannerPreset.CUSTOM,
                        localAvatarVersion = currentProfile.localAvatarVersion,
                        localBannerVersion = currentProfile.localBannerVersion + 1L,
                    )
                    _feedbackMessage.value = result.fold(
                        onSuccess = { "Đã đổi ảnh bìa hồ sơ." },
                        onFailure = { err -> err.localizedMessage ?: "Không thể đồng bộ ảnh bìa." },
                    )
                } else {
                    _feedbackMessage.value = "Đã chọn ảnh bìa mới."
                }
            }.onFailure { err ->
                _feedbackMessage.value = err.localizedMessage ?: "Không thể lưu ảnh bìa."
            }
            _isSaving.value = false
        }
    }

    private companion object {
        const val TAG = "ProfileVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
