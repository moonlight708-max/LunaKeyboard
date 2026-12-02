package com.example.ui.companion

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.profile.AvatarPreset
import com.example.profile.BannerPreset
import com.example.profile.LocalAccountSnapshot
import com.example.profile.LocalProfileRepository
import com.example.profile.ProfileImageSlot
import com.example.profile.ProfileMediaStorage
import com.example.profile.ProfileValidation
import kotlinx.coroutines.launch

@Composable
internal fun LocalProfileGate(
    appVersion: String,
    onOpenStudio: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val repo = remember(context) { LocalProfileRepository(context.applicationContext) }
    val snapshot by repo.snapshotFlow.collectAsStateWithLifecycle(initialValue = LocalAccountSnapshot())

    var isSaving by remember { mutableStateOf(false) }
    var feedback by remember { mutableStateOf<String?>(null) }

    val activeProfile = snapshot.activeProfile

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
                    TextButton(onClick = { feedback = null }) {
                        Text("Đóng")
                    }
                }
            }
        }

        if (activeProfile == null) {
            LocalAccountAuthCard(
                snapshot = snapshot,
                isSaving = isSaving,
                onSignIn = { username, password ->
                    scope.launch {
                        isSaving = true
                        feedback = null
                        val res = repo.signIn(username, password)
                        isSaving = false
                        res.onFailure { err ->
                            feedback = err.localizedMessage ?: "Đăng nhập thất bại."
                        }
                    }
                },
                onCreateAccount = { username, password, displayName, bio, isAdmin, customTag, avatar, banner ->
                    scope.launch {
                        isSaving = true
                        feedback = null
                        val res = repo.createAccount(
                            username = username,
                            password = password,
                            displayName = displayName,
                            bio = bio,
                            isAdmin = isAdmin,
                            customTag = customTag,
                            avatarPreset = avatar,
                            bannerPreset = banner,
                            appVersion = appVersion,
                        )
                        isSaving = false
                        feedback = res.fold(
                            onSuccess = { "Đã tạo tài khoản và lưu bền vững qua các bản cập nhật." },
                            onFailure = { err -> err.localizedMessage ?: "Không thể tạo tài khoản." },
                        )
                    }
                },
            )
        } else {
            var isEditing by rememberSaveable(activeProfile.userId) { mutableStateOf(false) }
            val localAvatarPath = remember(activeProfile.userId, activeProfile.localAvatarVersion) {
                ProfileMediaStorage.resolveLocalPath(context, activeProfile.userId, ProfileImageSlot.AVATAR)
            }
            val localBannerPath = remember(activeProfile.userId, activeProfile.localBannerVersion) {
                ProfileMediaStorage.resolveLocalPath(context, activeProfile.userId, ProfileImageSlot.BANNER)
            }

            ProfileShowcaseCard(
                profile = activeProfile,
                localAvatarPath = localAvatarPath,
                localBannerPath = localBannerPath,
                isSaving = isSaving,
                isEditing = isEditing,
                onToggleEdit = { isEditing = !isEditing },
                onPickAvatar = { uri ->
                    scope.launch {
                        isSaving = true
                        val res = repo.savePickedImage(activeProfile, ProfileImageSlot.AVATAR, uri)
                        isSaving = false
                        feedback = res.fold(
                            onSuccess = { "Đã đổi ảnh đại diện." },
                            onFailure = { err -> err.localizedMessage ?: "Không thể lưu ảnh đại diện." },
                        )
                    }
                },
                onPickBanner = { uri ->
                    scope.launch {
                        isSaving = true
                        val res = repo.savePickedImage(activeProfile, ProfileImageSlot.BANNER, uri)
                        isSaving = false
                        feedback = res.fold(
                            onSuccess = { "Đã đổi banner hồ sơ." },
                            onFailure = { err -> err.localizedMessage ?: "Không thể lưu banner." },
                        )
                    }
                },
                onOpenStudio = onOpenStudio,
            )

            AnimatedVisibility(visible = isEditing) {
                ProfileEditorCard(
                    title = "Chỉnh sửa hồ sơ",
                    subtitle = "Thay đổi tên hiển thị, @username, tiểu sử, ảnh đại diện hoặc banner.",
                    confirmLabel = "Lưu thay đổi",
                    initialUsername = activeProfile.username,
                    initialDisplayName = activeProfile.displayName,
                    initialBio = activeProfile.bio,
                    initialCustomTag = activeProfile.customTag,
                    initialAvatarPreset = AvatarPreset.fromKey(activeProfile.avatarPreset),
                    initialBannerPreset = BannerPreset.fromKey(activeProfile.bannerPreset),
                    canEditAdminTag = activeProfile.isAdminAccount,
                    isAdminBadge = activeProfile.isAdminAccount,
                    isSaving = isSaving,
                    onPickAvatar = { uri ->
                        scope.launch {
                            isSaving = true
                            repo.savePickedImage(activeProfile, ProfileImageSlot.AVATAR, uri)
                            isSaving = false
                        }
                    },
                    onPickBanner = { uri ->
                        scope.launch {
                            isSaving = true
                            repo.savePickedImage(activeProfile, ProfileImageSlot.BANNER, uri)
                            isSaving = false
                        }
                    },
                    onCancel = { isEditing = false },
                    onSubmit = { username, displayName, bio, customTag, avatarPreset, bannerPreset ->
                        scope.launch {
                            isSaving = true
                            val res = repo.updateActiveProfile(
                                userId = activeProfile.userId,
                                username = username,
                                displayName = displayName,
                                bio = bio,
                                customTag = customTag,
                                avatarPreset = avatarPreset,
                                bannerPreset = bannerPreset,
                            )
                            isSaving = false
                            feedback = res.fold(
                                onSuccess = {
                                    isEditing = false
                                    "Đã cập nhật hồ sơ."
                                },
                                onFailure = { err -> err.localizedMessage ?: "Không thể cập nhật hồ sơ." },
                            )
                        }
                    },
                )
            }

            OutlinedButton(
                onClick = {
                    scope.launch {
                        repo.signOut()
                        feedback = null
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .testTag("local_profile_signout_button"),
                shape = RoundedCornerShape(16.dp),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Logout,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Đăng xuất / Đổi tài khoản")
            }
        }
    }
}

@Composable
private fun LocalAccountAuthCard(
    snapshot: LocalAccountSnapshot,
    isSaving: Boolean,
    onSignIn: (username: String, password: String) -> Unit,
    onCreateAccount: (
        username: String,
        password: String,
        displayName: String,
        bio: String,
        isAdmin: Boolean,
        customTag: String,
        avatar: AvatarPreset,
        banner: BannerPreset,
    ) -> Unit,
) {
    val hasAccounts = snapshot.savedUsernames.isNotEmpty()
    var isRegisterMode by rememberSaveable(hasAccounts) { mutableStateOf(!hasAccounts) }
    var asAdmin by rememberSaveable(snapshot.hasAnyAdminAccount) { mutableStateOf(!snapshot.hasAnyAdminAccount) }

    var username by rememberSaveable(asAdmin, isRegisterMode) {
        mutableStateOf(
            if (isRegisterMode && asAdmin) ProfileValidation.DEFAULT_ADMIN_USERNAME
            else snapshot.savedUsernames.firstOrNull().orEmpty()
        )
    }
    var displayName by rememberSaveable(asAdmin) {
        mutableStateOf(if (asAdmin) ProfileValidation.DEFAULT_ADMIN_DISPLAY_NAME else "")
    }
    var password by rememberSaveable { mutableStateOf("") }
    var bio by rememberSaveable(asAdmin) {
        mutableStateOf(if (asAdmin) "Quản trị viên chính thức của Luna Keyboard" else "")
    }
    var customTag by rememberSaveable(asAdmin) {
        mutableStateOf(if (asAdmin) ProfileValidation.DEFAULT_ADMIN_TAG else "")
    }
    var selectedAvatar by remember { mutableStateOf(AvatarPreset.CRESCENT) }
    var selectedBanner by remember {
        mutableStateOf(if (asAdmin) BannerPreset.GOLDEN_ECLIPSE else BannerPreset.LUNAR_AURORA)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(Color(0xFF140B29), Color(0xFF2E1065), Color(0xFF0F172A))
                        )
                    )
                    .border(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.36f),
                        shape = RoundedCornerShape(18.dp),
                    )
                    .padding(16.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = if (isRegisterMode) "Tạo tài khoản Luna" else "Đăng nhập hồ sơ Luna",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                    )
                    Text(
                        text = "Hồ sơ, ảnh đại diện và banner được lưu bảo toàn qua mọi bản cập nhật ứng dụng.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.82f),
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FilterChip(
                    selected = isRegisterMode,
                    onClick = { isRegisterMode = true },
                    label = { Text("Tạo tài khoản") },
                    leadingIcon = {
                        Icon(Icons.Filled.PersonAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                    },
                    modifier = Modifier.weight(1f),
                )
                FilterChip(
                    selected = !isRegisterMode,
                    onClick = { isRegisterMode = false },
                    label = { Text("Đăng nhập") },
                    leadingIcon = {
                        Icon(Icons.Filled.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
                    },
                    modifier = Modifier.weight(1f),
                )
            }

            if (isRegisterMode && !snapshot.hasAnyAdminAccount) {
                FilterChip(
                    selected = asAdmin,
                    onClick = {
                        asAdmin = !asAdmin
                        if (asAdmin) {
                            username = ProfileValidation.DEFAULT_ADMIN_USERNAME
                            displayName = ProfileValidation.DEFAULT_ADMIN_DISPLAY_NAME
                            customTag = ProfileValidation.DEFAULT_ADMIN_TAG
                            selectedBanner = BannerPreset.GOLDEN_ECLIPSE
                        } else {
                            if (username == ProfileValidation.DEFAULT_ADMIN_USERNAME) username = ""
                            if (displayName == ProfileValidation.DEFAULT_ADMIN_DISPLAY_NAME) displayName = ""
                            customTag = ""
                            selectedBanner = BannerPreset.LUNAR_AURORA
                        }
                    },
                    label = { Text("Khởi tạo tài khoản Quản trị viên MoonLight") },
                    leadingIcon = {
                        Icon(
                            Icons.Filled.AdminPanelSettings,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                    },
                )
            }

            if (!isRegisterMode && snapshot.savedUsernames.isNotEmpty()) {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    snapshot.savedUsernames.forEach { savedName ->
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = if (username.equals(savedName, ignoreCase = true)) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant
                            },
                            modifier = Modifier.clickable { username = savedName },
                        ) {
                            Text(
                                text = "@$savedName",
                                style = MaterialTheme.typography.labelMedium,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            )
                        }
                    }
                }
            }

            OutlinedTextField(
                value = username,
                onValueChange = { username = it.take(24) },
                label = { Text("Tên đăng nhập") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("local_username_input"),
                shape = RoundedCornerShape(14.dp),
            )

            OutlinedTextField(
                value = password,
                onValueChange = { password = it.take(64) },
                label = { Text("Mật khẩu (tối thiểu 6 ký tự)") },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("local_password_input"),
                shape = RoundedCornerShape(14.dp),
            )

            if (isRegisterMode) {
                OutlinedTextField(
                    value = displayName,
                    onValueChange = { displayName = it.take(40) },
                    label = { Text("Tên hiển thị") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                )

                if (asAdmin && !snapshot.hasAnyAdminAccount) {
                    OutlinedTextField(
                        value = customTag,
                        onValueChange = { customTag = it.take(24) },
                        label = { Text("Thẻ Quản trị viên (Admin Tag)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                    )
                }

                OutlinedTextField(
                    value = bio,
                    onValueChange = { bio = it.take(180) },
                    label = { Text("Tiểu sử ngắn") },
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                )
            }

            Button(
                onClick = {
                    if (isRegisterMode) {
                        onCreateAccount(
                            username,
                            password,
                            displayName.ifBlank { username },
                            bio,
                            asAdmin && !snapshot.hasAnyAdminAccount,
                            customTag,
                            selectedAvatar,
                            selectedBanner,
                        )
                    } else {
                        onSignIn(username, password)
                    }
                },
                enabled = !isSaving && username.isNotBlank() && password.isNotEmpty(),
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .testTag("local_auth_submit_button"),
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
                Text(if (isRegisterMode) "Tạo hồ sơ" else "Đăng nhập")
            }
        }
    }
}
