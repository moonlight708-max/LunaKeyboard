package com.example.ui.companion

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.R
import com.example.profile.AvatarPreset
import com.example.profile.BannerPreset
import com.example.profile.ProfileAuthHelper
import com.example.profile.ProfileImageSlot
import com.example.profile.ProfileMediaStorage
import com.example.profile.ProfileRepository
import com.example.profile.ProfileUiState
import com.example.profile.ProfileValidation
import com.example.profile.ProfileViewModel
import com.example.profile.UserProfile
import com.example.profile.authStateFlow
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

@Composable
fun ProfileTabGate(
    appVersion: String,
    onOpenStudio: () -> Unit,
) {
    val context = LocalContext.current
    val firebaseReady = remember(context) {
        runCatching {
            val hasDefaultApp = FirebaseApp.getApps(context).isNotEmpty() ||
                FirebaseApp.initializeApp(context) != null
            val clientId = runCatching { context.getString(R.string.default_web_client_id) }.getOrNull()
            hasDefaultApp && !clientId.isNullOrBlank()
        }.getOrDefault(false)
    }

    if (!firebaseReady) {
        LocalProfileGate(
            appVersion = appVersion,
            onOpenStudio = onOpenStudio,
        )
        return
    }

    FirebaseProfileGate(
        appVersion = appVersion,
        onOpenStudio = onOpenStudio,
    )
}

@Composable
private fun FirebaseProfileGate(
    appVersion: String,
    onOpenStudio: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val auth = remember { Firebase.auth }
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)

    LaunchedEffect(Unit) {
        ProfileAuthHelper.attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            scope = scope,
        )
    }

    val user = currentUser
    if (user == null) {
        ProfileSignInView(
            credentialManager = credentialManager,
        )
    } else {
        key(user.uid) {
            val viewModel: ProfileViewModel = viewModel(
                key = user.uid,
                factory = viewModelFactory {
                    initializer {
                        val app = checkNotNull(this[APPLICATION_KEY]) {
                            "APPLICATION_KEY missing from CreationExtras"
                        }
                        val databaseId = app.getString(R.string.firestore_database_id)
                        val db = FirebaseFirestore.getInstance(databaseId)
                        ProfileViewModel(
                            repository = ProfileRepository(db),
                            currentUserId = user.uid,
                            userEmail = user.email,
                            isEmailVerified = user.isEmailVerified,
                            suggestedDisplayName = user.displayName,
                            appVersion = appVersion,
                            initialLocalAvatarPath = ProfileMediaStorage.resolveLocalPath(
                                context = app,
                                uid = user.uid,
                                slot = ProfileImageSlot.AVATAR,
                            ),
                            initialLocalBannerPath = ProfileMediaStorage.resolveLocalPath(
                                context = app,
                                uid = user.uid,
                                slot = ProfileImageSlot.BANNER,
                            ),
                        )
                    }
                },
            )
            ProfileAuthenticatedScreen(
                viewModel = viewModel,
                credentialManager = credentialManager,
                onOpenStudio = onOpenStudio,
            )
        }
    }
}

@Composable
private fun ProfileSignInView(
    credentialManager: CredentialManager,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val colorScheme = MaterialTheme.colorScheme
    var isLoading by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(26.dp))
                .background(
                    Brush.linearGradient(
                        listOf(
                            Color(0xFF140B29),
                            Color(0xFF2E1065),
                            Color(0xFF0F172A),
                        )
                    )
                )
                .border(
                    width = 1.dp,
                    color = colorScheme.primary.copy(alpha = 0.42f),
                    shape = RoundedCornerShape(26.dp),
                )
                .padding(24.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = Color(0xFFFDE68A).copy(alpha = 0.16f),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Shield,
                            contentDescription = null,
                            tint = Color(0xFFFDE68A),
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = "Hồ sơ Luna Cloud • Bảo toàn qua các bản cập nhật",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color(0xFFFDE68A),
                        )
                    }
                }

                Text(
                    text = "Tài khoản & Hồ sơ cá nhân",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                )
                Text(
                    text = "Đăng nhập bằng Google để tạo hồ sơ cá nhân, tùy chỉnh ảnh đại diện, tên hiển thị và ảnh bìa (banner). Tài khoản quản trị viên MoonLight (${ProfileValidation.BOOTSTRAPPED_ADMIN_EMAIL}) sẽ tự động được cấp thẻ Quản trị viên.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.84f),
                )

                if (errorMsg != null) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = colorScheme.errorContainer,
                    ) {
                        Text(
                            text = errorMsg.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = colorScheme.onErrorContainer,
                            modifier = Modifier.padding(12.dp),
                        )
                    }
                }

                Button(
                    onClick = {
                        isLoading = true
                        errorMsg = null
                        ProfileAuthHelper.signInWithGoogle(
                            context = context,
                            credentialManager = credentialManager,
                            scope = scope,
                            onSuccess = { isLoading = false },
                            onCancelled = { isLoading = false },
                            onError = { msg ->
                                isLoading = false
                                errorMsg = msg
                            },
                        )
                    },
                    enabled = !isLoading,
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("google_signin_button"),
                    shape = RoundedCornerShape(16.dp),
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = colorScheme.onPrimary,
                            strokeWidth = 2.dp,
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text("Đang kết nối Google…")
                    } else {
                        Icon(
                            imageVector = Icons.Filled.Person,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Đăng nhập bằng Google / Tạo hồ sơ")
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileAuthenticatedScreen(
    viewModel: ProfileViewModel,
    credentialManager: CredentialManager,
    onOpenStudio: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val isSaving by viewModel.isSaving.collectAsStateWithLifecycle()
    val feedback by viewModel.feedbackMessage.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        if (feedback != null) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.secondaryContainer,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = feedback.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.weight(1f),
                    )
                    TextButton(onClick = viewModel::clearFeedback) {
                        Text("Đóng")
                    }
                }
            }
        }

        when (val state = uiState) {
            ProfileUiState.Loading -> {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.5.dp)
                        Text(
                            text = "Đang khôi phục hồ sơ Luna của bạn…",
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                }
            }

            ProfileUiState.NeedsCreation -> {
                val isAdmin = viewModel.isAdminEligible
                ProfileEditorCard(
                    title = if (isAdmin) {
                        "Khởi tạo hồ sơ Quản trị viên MoonLight"
                    } else {
                        "Tạo hồ sơ Luna Keyboard"
                    },
                    subtitle = "Chỉ tạo một lần duy nhất. Khi bạn cập nhật lên phiên bản mới, hồ sơ và ảnh sẽ tự động được giữ lại.",
                    confirmLabel = "Tạo hồ sơ",
                    initialUsername = if (isAdmin) ProfileValidation.DEFAULT_ADMIN_USERNAME else {
                        ProfileValidation.normalizeUsername(
                            viewModel.suggestedDisplayName.orEmpty().ifBlank { "luna_user" }
                        ).take(20)
                    },
                    initialDisplayName = if (isAdmin) ProfileValidation.DEFAULT_ADMIN_DISPLAY_NAME else {
                        viewModel.suggestedDisplayName.orEmpty().ifBlank { "Luna User" }
                    },
                    initialBio = if (isAdmin) "Quản trị viên chính thức của Luna Keyboard" else "",
                    initialCustomTag = if (isAdmin) ProfileValidation.DEFAULT_ADMIN_TAG else "",
                    initialAvatarPreset = AvatarPreset.CRESCENT,
                    initialBannerPreset = if (isAdmin) BannerPreset.GOLDEN_ECLIPSE else BannerPreset.LUNAR_AURORA,
                    canEditAdminTag = isAdmin,
                    isAdminBadge = isAdmin,
                    isSaving = isSaving,
                    onPickAvatar = { uri -> viewModel.pickAvatarPhoto(context, uri, null) },
                    onPickBanner = { uri -> viewModel.pickBannerPhoto(context, uri, null) },
                    onSubmit = { username, displayName, bio, customTag, avatarPreset, bannerPreset ->
                        viewModel.createProfile(
                            username = username,
                            displayName = displayName,
                            bio = bio,
                            customTag = customTag,
                            avatarPreset = avatarPreset,
                            bannerPreset = bannerPreset,
                        )
                    },
                )
            }

            is ProfileUiState.Ready -> {
                var isEditing by rememberSaveable { mutableStateOf(false) }

                ProfileShowcaseCard(
                    profile = state.profile,
                    localAvatarPath = state.localAvatarPath,
                    localBannerPath = state.localBannerPath,
                    isSaving = isSaving,
                    isEditing = isEditing,
                    onToggleEdit = { isEditing = !isEditing },
                    onPickAvatar = { uri -> viewModel.pickAvatarPhoto(context, uri, state.profile) },
                    onPickBanner = { uri -> viewModel.pickBannerPhoto(context, uri, state.profile) },
                    onOpenStudio = onOpenStudio,
                )

                AnimatedVisibility(visible = isEditing) {
                    ProfileEditorCard(
                        title = "Chỉnh sửa hồ sơ",
                        subtitle = "Thay đổi tên hiển thị, @username, tiểu sử, ảnh đại diện hoặc banner.",
                        confirmLabel = "Lưu thay đổi",
                        initialUsername = state.profile.username,
                        initialDisplayName = state.profile.displayName,
                        initialBio = state.profile.bio,
                        initialCustomTag = state.profile.customTag,
                        initialAvatarPreset = AvatarPreset.fromKey(state.profile.avatarPreset),
                        initialBannerPreset = BannerPreset.fromKey(state.profile.bannerPreset),
                        canEditAdminTag = state.profile.isAdminAccount || viewModel.isAdminEligible,
                        isAdminBadge = state.profile.isAdminAccount,
                        isSaving = isSaving,
                        onPickAvatar = { uri -> viewModel.pickAvatarPhoto(context, uri, state.profile) },
                        onPickBanner = { uri -> viewModel.pickBannerPhoto(context, uri, state.profile) },
                        onCancel = { isEditing = false },
                        onSubmit = { username, displayName, bio, customTag, avatarPreset, bannerPreset ->
                            viewModel.updateProfile(
                                currentProfile = state.profile,
                                username = username,
                                displayName = displayName,
                                bio = bio,
                                customTag = customTag,
                                avatarPreset = avatarPreset,
                                bannerPreset = bannerPreset,
                            )
                            isEditing = false
                        },
                    )
                }
            }

            is ProfileUiState.Error -> {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer,
                    ),
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = "Không thể đồng bộ hồ sơ",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                        )
                        Text(
                            text = state.message,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                        )
                    }
                }
            }
        }

        OutlinedButton(
            onClick = {
                ProfileAuthHelper.signOutWithCleanup(
                    credentialManager = credentialManager,
                    scope = scope,
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .minimumInteractiveComponentSize()
                .testTag("profile_signout_button"),
            shape = RoundedCornerShape(16.dp),
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.Logout,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text("Đăng xuất khỏi tài khoản Google")
        }
    }
}

@Composable
internal fun ProfileShowcaseCard(
    profile: UserProfile,
    localAvatarPath: String?,
    localBannerPath: String?,
    isSaving: Boolean,
    isEditing: Boolean,
    onToggleEdit: () -> Unit,
    onPickAvatar: (android.net.Uri) -> Unit,
    onPickBanner: (android.net.Uri) -> Unit,
    onOpenStudio: () -> Unit,
) {
    val colorScheme = MaterialTheme.colorScheme
    val avatarPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri -> if (uri != null) onPickAvatar(uri) }

    val bannerPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri -> if (uri != null) onPickBanner(uri) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(modifier = Modifier.fillMaxWidth()) {
                ProfileBannerCanvas(
                    bannerPreset = BannerPreset.fromKey(profile.bannerPreset),
                    localBannerPath = localBannerPath,
                    localBannerVersion = profile.localBannerVersion,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(168.dp),
                )

                FilledTonalButton(
                    onClick = {
                        bannerPicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    enabled = !isSaving,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp)
                        .minimumInteractiveComponentSize()
                        .testTag("change_banner_button"),
                    shape = RoundedCornerShape(999.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Image,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Đổi banner", style = MaterialTheme.typography.labelMedium)
                }

                Box(
                    modifier = Modifier
                        .padding(start = 20.dp)
                        .align(Alignment.BottomStart)
                        .offset(y = 40.dp)
                        .clickable(enabled = !isSaving) {
                            avatarPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        }
                        .testTag("change_avatar_button"),
                ) {
                    ProfileAvatarCircle(
                        avatarPreset = AvatarPreset.fromKey(profile.avatarPreset),
                        localAvatarPath = localAvatarPath,
                        localAvatarVersion = profile.localAvatarVersion,
                        isAdmin = profile.isAdminAccount,
                        size = 86.dp,
                    )
                    Surface(
                        shape = CircleShape,
                        color = colorScheme.primary,
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .size(28.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.Edit,
                                contentDescription = "Đổi ảnh đại diện",
                                tint = colorScheme.onPrimary,
                                modifier = Modifier.size(15.dp),
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(48.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = profile.displayName,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                    )
                    if (profile.isAdminAccount) {
                        Icon(
                            imageVector = Icons.Filled.Verified,
                            contentDescription = "Admin đã xác minh",
                            tint = Color(0xFFF59E0B),
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }

                Text(
                    text = "@${profile.username}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colorScheme.onSurfaceVariant,
                )

                // Role & Admin Tags
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (profile.isAdminAccount) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = Color(0xFFF59E0B).copy(alpha = 0.18f),
                            modifier = Modifier.testTag("admin_role_tag"),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.AdminPanelSettings,
                                    contentDescription = null,
                                    tint = Color(0xFFFBBF24),
                                    modifier = Modifier.size(16.dp),
                                )
                                Text(
                                    text = "ADMIN • ${profile.customTag.ifBlank { ProfileValidation.DEFAULT_ADMIN_TAG }}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFFBBF24),
                                )
                            }
                        }
                    } else {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = colorScheme.primaryContainer,
                        ) {
                            Text(
                                text = "Thành viên Luna",
                                style = MaterialTheme.typography.labelMedium,
                                color = colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = Color(0xFF22C55E).copy(alpha = 0.14f),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = null,
                                tint = Color(0xFF22C55E),
                                modifier = Modifier.size(14.dp),
                            )
                            Text(
                                text = "Đã lưu từ v${profile.appVersionCreated.ifBlank { "1.6.0" }}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF22C55E),
                            )
                        }
                    }
                }

                if (profile.bio.isNotBlank()) {
                    Text(
                        text = profile.bio,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colorScheme.onSurface.copy(alpha = 0.88f),
                    )
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Button(
                        onClick = onToggleEdit,
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("edit_profile_button"),
                        shape = RoundedCornerShape(14.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Edit,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (isEditing) "Đóng chỉnh sửa" else "Đổi tên & hồ sơ")
                    }

                    FilledTonalButton(
                        onClick = onOpenStudio,
                        modifier = Modifier.minimumInteractiveComponentSize(),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.filledTonalButtonColors(),
                    ) {
                        Text("Studio")
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
internal fun ProfileEditorCard(
    title: String,
    subtitle: String,
    confirmLabel: String,
    initialUsername: String,
    initialDisplayName: String,
    initialBio: String,
    initialCustomTag: String,
    initialAvatarPreset: AvatarPreset,
    initialBannerPreset: BannerPreset,
    canEditAdminTag: Boolean,
    isAdminBadge: Boolean,
    isSaving: Boolean,
    onPickAvatar: (android.net.Uri) -> Unit,
    onPickBanner: (android.net.Uri) -> Unit,
    onCancel: (() -> Unit)? = null,
    onSubmit: (
        username: String,
        displayName: String,
        bio: String,
        customTag: String,
        avatarPreset: AvatarPreset,
        bannerPreset: BannerPreset,
    ) -> Unit,
) {
    var username by rememberSaveable(initialUsername) { mutableStateOf(initialUsername) }
    var displayName by rememberSaveable(initialDisplayName) { mutableStateOf(initialDisplayName) }
    var bio by rememberSaveable(initialBio) { mutableStateOf(initialBio) }
    var customTag by rememberSaveable(initialCustomTag) { mutableStateOf(initialCustomTag) }
    var selectedAvatar by remember(initialAvatarPreset) { mutableStateOf(initialAvatarPreset) }
    var selectedBanner by remember(initialBannerPreset) { mutableStateOf(initialBannerPreset) }

    val avatarPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            selectedAvatar = AvatarPreset.CUSTOM
            onPickAvatar(uri)
        }
    }

    val bannerPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            selectedBanner = BannerPreset.CUSTOM
            onPickBanner(uri)
        }
    }

    val validationError = ProfileValidation.validateFields(username, displayName, bio, customTag)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f),
                )
                if (isAdminBadge) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = Color(0xFFF59E0B).copy(alpha = 0.18f),
                    ) {
                        Text(
                            text = "Quản trị viên",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFFBBF24),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                }
            }

            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            OutlinedTextField(
                value = displayName,
                onValueChange = { displayName = it.take(40) },
                label = { Text("Tên hiển thị") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("profile_display_name_input"),
                shape = RoundedCornerShape(14.dp),
            )

            OutlinedTextField(
                value = username,
                onValueChange = { username = it.take(24) },
                label = { Text("Tên đăng nhập (@username)") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("profile_username_input"),
                shape = RoundedCornerShape(14.dp),
            )

            if (canEditAdminTag) {
                OutlinedTextField(
                    value = customTag,
                    onValueChange = { customTag = it.take(24) },
                    label = { Text("Thẻ Quản trị viên (Admin Tag)") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("profile_admin_tag_input"),
                    shape = RoundedCornerShape(14.dp),
                )
            }

            OutlinedTextField(
                value = bio,
                onValueChange = { bio = it.take(180) },
                label = { Text("Tiểu sử ngắn") },
                maxLines = 3,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("profile_bio_input"),
                shape = RoundedCornerShape(14.dp),
            )

            Text(
                text = "Ảnh đại diện (Avatar)",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
            )
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FilledTonalButton(
                    onClick = {
                        avatarPicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    modifier = Modifier.minimumInteractiveComponentSize(),
                ) {
                    Text("Chọn ảnh từ máy")
                }
                AvatarPreset.entries.filter { it != AvatarPreset.CUSTOM }.forEach { preset ->
                    val selected = selectedAvatar == preset
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clickable { selectedAvatar = preset },
                    ) {
                        Text(
                            text = "${preset.glyph} ${preset.label}",
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        )
                    }
                }
            }

            Text(
                text = "Ảnh bìa (Banner)",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
            )
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FilledTonalButton(
                    onClick = {
                        bannerPicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    modifier = Modifier.minimumInteractiveComponentSize(),
                ) {
                    Text("Chọn banner từ máy")
                }
                BannerPreset.entries.filter { it != BannerPreset.CUSTOM }.forEach { preset ->
                    val selected = selectedBanner == preset
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clickable { selectedBanner = preset },
                    ) {
                        Text(
                            text = preset.label,
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        )
                    }
                }
            }

            if (validationError != null) {
                Text(
                    text = validationError,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (onCancel != null) {
                    OutlinedButton(
                        onClick = onCancel,
                        enabled = !isSaving,
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize(),
                        shape = RoundedCornerShape(14.dp),
                    ) {
                        Text("Hủy")
                    }
                }
                Button(
                    onClick = {
                        onSubmit(
                            username,
                            displayName,
                            bio,
                            customTag,
                            selectedAvatar,
                            selectedBanner,
                        )
                    },
                    enabled = !isSaving && validationError == null,
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("profile_submit_button"),
                    shape = RoundedCornerShape(14.dp),
                ) {
                    if (isSaving) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            color = MaterialTheme.colorScheme.onPrimary,
                            strokeWidth = 2.dp,
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                    Text(confirmLabel)
                }
            }
        }
    }
}
