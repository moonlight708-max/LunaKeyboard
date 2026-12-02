package com.example.profile

import androidx.annotation.Keep
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.Exclude
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class AvatarPreset(
    val key: String,
    val label: String,
    val glyph: String,
    val primaryColor: Color,
    val secondaryColor: Color,
) {
    CRESCENT("CRESCENT", "Trăng Khuyết", "☾", Color(0xFF7C3AED), Color(0xFFFDE68A)),
    AURORA("AURORA", "Cực Quang", "✦", Color(0xFF0EA5E9), Color(0xFFA855F7)),
    NEBULA("NEBULA", "Tinh Vân", "❂", Color(0xFF6366F1), Color(0xFFEC4899)),
    SAKURA("SAKURA", "Anh Đào", "✿", Color(0xFFF43F5E), Color(0xFFFBBF24)),
    CUSTOM("CUSTOM", "Ảnh cá nhân", "★", Color(0xFF8B5CF6), Color(0xFF38BDF8));

    companion object {
        fun fromKey(raw: String): AvatarPreset =
            entries.firstOrNull { it.key == raw } ?: CRESCENT
    }
}

enum class BannerPreset(
    val key: String,
    val label: String,
    val startColor: Color,
    val midColor: Color,
    val endColor: Color,
    val accentColor: Color,
) {
    LUNAR_AURORA(
        key = "LUNAR_AURORA",
        label = "Nguyệt Cực Quang",
        startColor = Color(0xFF0F172A),
        midColor = Color(0xFF312E81),
        endColor = Color(0xFF0E7490),
        accentColor = Color(0xFF38BDF8),
    ),
    GOLDEN_ECLIPSE(
        key = "GOLDEN_ECLIPSE",
        label = "Nhật Thực Vàng",
        startColor = Color(0xFF140C1C),
        midColor = Color(0xFF4C1D95),
        endColor = Color(0xFF92400E),
        accentColor = Color(0xFFFDE68A),
    ),
    STARLIGHT(
        key = "STARLIGHT",
        label = "Dải Ngân Hà",
        startColor = Color(0xFF09091A),
        midColor = Color(0xFF1E1B4B),
        endColor = Color(0xFF581C87),
        accentColor = Color(0xFFC084FC),
    ),
    SAKURA_NIGHT(
        key = "SAKURA_NIGHT",
        label = "Đêm Anh Đào",
        startColor = Color(0xFF1E112A),
        midColor = Color(0xFF831843),
        endColor = Color(0xFF4C1D95),
        accentColor = Color(0xFFF9A8D4),
    ),
    CUSTOM(
        key = "CUSTOM",
        label = "Ảnh bìa riêng",
        startColor = Color(0xFF0F172A),
        midColor = Color(0xFF1E1B4B),
        endColor = Color(0xFF312E81),
        accentColor = Color(0xFFA78BFA),
    );

    companion object {
        fun fromKey(raw: String): BannerPreset =
            entries.firstOrNull { it.key == raw } ?: LUNAR_AURORA
    }
}

@Keep
@IgnoreExtraProperties
@Immutable
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val username: String = "",
    val displayName: String = "",
    val bio: String = "",
    val role: String = ROLE_MEMBER,
    val customTag: String = "",
    val avatarPreset: String = AvatarPreset.CRESCENT.key,
    val bannerPreset: String = BannerPreset.LUNAR_AURORA.key,
    val localAvatarVersion: Long = 0L,
    val localBannerVersion: Long = 0L,
    val appVersionCreated: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    @get:Exclude
    val isAdminAccount: Boolean
        get() = role == ROLE_ADMIN

    companion object {
        const val ROLE_MEMBER = "MEMBER"
        const val ROLE_ADMIN = "ADMIN"
    }
}

sealed interface ProfileUiState {
    data object Loading : ProfileUiState
    data object NeedsCreation : ProfileUiState
    data class Ready(
        val profile: UserProfile,
        val localAvatarPath: String? = null,
        val localBannerPath: String? = null,
    ) : ProfileUiState
    data class Error(val message: String) : ProfileUiState
}

object ProfileValidation {
    const val BOOTSTRAPPED_ADMIN_EMAIL = "moonxz0q@gmail.com"
    const val DEFAULT_ADMIN_USERNAME = "MoonLight"
    const val DEFAULT_ADMIN_DISPLAY_NAME = "MoonLight"
    const val DEFAULT_ADMIN_TAG = "Quản trị viên"

    private val USERNAME_REGEX = Regex("^[a-zA-Z0-9_.\\-]+$")

    fun isVerifiedBootstrappedAdmin(email: String?, isEmailVerified: Boolean): Boolean {
        return isEmailVerified && email?.equals(BOOTSTRAPPED_ADMIN_EMAIL, ignoreCase = true) == true
    }

    fun normalizeUsername(raw: String): String = raw.trim().replace(" ", "_")

    fun validateFields(
        username: String,
        displayName: String,
        bio: String,
        customTag: String,
    ): String? {
        val cleanUser = username.trim()
        val cleanName = displayName.trim()
        val cleanBio = bio.trim()
        val cleanTag = customTag.trim()

        if (cleanUser.length !in 3..24) {
            return "Tên đăng nhập phải từ 3 đến 24 ký tự."
        }
        if (!USERNAME_REGEX.matches(cleanUser)) {
            return "Tên đăng nhập chỉ gồm chữ cái không dấu, số, '_', '.' hoặc '-'."
        }
        if (cleanName.isEmpty() || cleanName.length > 40) {
            return "Tên hiển thị phải từ 1 đến 40 ký tự."
        }
        if (cleanBio.length > 180) {
            return "Tiểu sử tối đa 180 ký tự."
        }
        if (cleanTag.length > 24) {
            return "Thẻ (tag) tối đa 24 ký tự."
        }
        return null
    }
}
