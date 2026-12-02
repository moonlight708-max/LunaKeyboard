package com.example.profile

import android.content.Context
import android.net.Uri
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.UUID
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

private val Context.localProfileDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "luna_local_profiles"
)

object LocalPasswordHasher {
    private const val ITERATIONS = 12_000
    private const val KEY_LENGTH_BITS = 256
    private const val SALT_BYTES = 16

    fun createSaltAndHash(password: String): Pair<String, String> {
        val salt = ByteArray(SALT_BYTES)
        SecureRandom().nextBytes(salt)
        val hash = pbkdf2(password, salt)
        return toHex(salt) to toHex(hash)
    }

    fun verify(password: String, saltHex: String, expectedHashHex: String): Boolean {
        return runCatching {
            val salt = fromHex(saltHex)
            val expected = fromHex(expectedHashHex)
            val actual = pbkdf2(password, salt)
            MessageDigest.isEqual(actual, expected)
        }.getOrDefault(false)
    }

    private fun toHex(bytes: ByteArray): String =
        bytes.joinToString(separator = "") { "%02x".format(it) }

    private fun fromHex(hex: String): ByteArray {
        require(hex.length % 2 == 0) { "Invalid hex length" }
        return ByteArray(hex.length / 2) { i ->
            hex.substring(i * 2, i * 2 + 2).toInt(16).toByte()
        }
    }

    private fun pbkdf2(password: String, salt: ByteArray): ByteArray {
        val spec = PBEKeySpec(password.toCharArray(), salt, ITERATIONS, KEY_LENGTH_BITS)
        val factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
        return factory.generateSecret(spec).encoded
    }
}

data class LocalAccountSnapshot(
    val activeProfile: UserProfile? = null,
    val hasAnyAdminAccount: Boolean = false,
    val savedUsernames: List<String> = emptyList(),
)

private data class StoredLocalAccount(
    val profile: UserProfile,
    val saltBase64: String,
    val hashBase64: String,
)

class LocalProfileRepository(private val context: Context) {

    private object Keys {
        val ACCOUNTS_JSON = stringPreferencesKey("accounts_json")
        val ACTIVE_USER_ID = stringPreferencesKey("active_user_id")
    }

    val snapshotFlow: Flow<LocalAccountSnapshot> = context.localProfileDataStore.data.map { prefs ->
        val accounts = decodeAccounts(prefs[Keys.ACCOUNTS_JSON])
        val activeId = prefs[Keys.ACTIVE_USER_ID].orEmpty()
        val active = accounts.firstOrNull { it.profile.userId == activeId }?.profile
        LocalAccountSnapshot(
            activeProfile = active,
            hasAnyAdminAccount = accounts.any { it.profile.isAdminAccount },
            savedUsernames = accounts.map { it.profile.username },
        )
    }

    suspend fun createAccount(
        username: String,
        password: String,
        displayName: String,
        bio: String,
        isAdmin: Boolean,
        customTag: String,
        avatarPreset: AvatarPreset,
        bannerPreset: BannerPreset,
        appVersion: String,
    ): Result<UserProfile> = withContext(Dispatchers.IO) {
        runCatching {
            val normalizedUser = ProfileValidation.normalizeUsername(username)
            val cleanName = displayName.trim()
            val cleanBio = bio.trim()
            val cleanTag = if (isAdmin) {
                customTag.trim().ifBlank { ProfileValidation.DEFAULT_ADMIN_TAG }
            } else {
                ""
            }

            ProfileValidation.validateFields(normalizedUser, cleanName, cleanBio, cleanTag)?.let {
                throw IllegalArgumentException(it)
            }
            if (password.length < 6) {
                throw IllegalArgumentException("Mật khẩu phải có ít nhất 6 ký tự.")
            }

            val prefs = context.localProfileDataStore.data.first()
            val existing = decodeAccounts(prefs[Keys.ACCOUNTS_JSON])
            if (existing.any { it.profile.username.equals(normalizedUser, ignoreCase = true) }) {
                throw IllegalArgumentException("Tên đăng nhập @$normalizedUser đã tồn tại.")
            }
            if (isAdmin && existing.any { it.profile.isAdminAccount }) {
                throw IllegalArgumentException("Tài khoản Quản trị viên đã được tạo trước đó, hãy đăng nhập.")
            }

            val uid = "local_${UUID.randomUUID().toString().replace("-", "").take(16)}"
            val (saltB64, hashB64) = LocalPasswordHasher.createSaltAndHash(password)
            val newProfile = UserProfile(
                id = uid,
                userId = uid,
                username = normalizedUser,
                displayName = cleanName,
                bio = cleanBio,
                role = if (isAdmin) UserProfile.ROLE_ADMIN else UserProfile.ROLE_MEMBER,
                customTag = cleanTag,
                avatarPreset = avatarPreset.key,
                bannerPreset = bannerPreset.key,
                localAvatarVersion = 0L,
                localBannerVersion = 0L,
                appVersionCreated = appVersion.trim().take(20).ifBlank { "1.6.0" },
            )
            val updated = existing + StoredLocalAccount(newProfile, saltB64, hashB64)
            context.localProfileDataStore.edit { mutable ->
                mutable[Keys.ACCOUNTS_JSON] = encodeAccounts(updated)
                mutable[Keys.ACTIVE_USER_ID] = uid
            }
            newProfile
        }
    }

    suspend fun signIn(username: String, password: String): Result<UserProfile> = withContext(Dispatchers.IO) {
        runCatching {
            val cleanUser = ProfileValidation.normalizeUsername(username)
            if (cleanUser.isBlank() || password.isEmpty()) {
                throw IllegalArgumentException("Vui lòng nhập đầy đủ tên đăng nhập và mật khẩu.")
            }
            val prefs = context.localProfileDataStore.data.first()
            val accounts = decodeAccounts(prefs[Keys.ACCOUNTS_JSON])
            val found = accounts.firstOrNull {
                it.profile.username.equals(cleanUser, ignoreCase = true)
            } ?: throw IllegalArgumentException("Không tìm thấy tài khoản @$cleanUser.")

            if (!LocalPasswordHasher.verify(password, found.saltBase64, found.hashBase64)) {
                throw IllegalArgumentException("Mật khẩu không chính xác.")
            }

            context.localProfileDataStore.edit { mutable ->
                mutable[Keys.ACTIVE_USER_ID] = found.profile.userId
            }
            found.profile
        }
    }

    suspend fun updateActiveProfile(
        userId: String,
        username: String,
        displayName: String,
        bio: String,
        customTag: String,
        avatarPreset: AvatarPreset,
        bannerPreset: BannerPreset,
        localAvatarVersion: Long? = null,
        localBannerVersion: Long? = null,
    ): Result<UserProfile> = withContext(Dispatchers.IO) {
        runCatching {
            val normalizedUser = ProfileValidation.normalizeUsername(username)
            val cleanName = displayName.trim()
            val cleanBio = bio.trim()
            val prefs = context.localProfileDataStore.data.first()
            val accounts = decodeAccounts(prefs[Keys.ACCOUNTS_JSON]).toMutableList()
            val index = accounts.indexOfFirst { it.profile.userId == userId }
            if (index < 0) throw IllegalStateException("Không tìm thấy hồ sơ hiện tại.")

            val current = accounts[index]
            val cleanTag = if (current.profile.isAdminAccount) {
                customTag.trim().ifBlank { ProfileValidation.DEFAULT_ADMIN_TAG }
            } else {
                ""
            }
            ProfileValidation.validateFields(normalizedUser, cleanName, cleanBio, cleanTag)?.let {
                throw IllegalArgumentException(it)
            }
            if (accounts.any {
                    it.profile.userId != userId &&
                        it.profile.username.equals(normalizedUser, ignoreCase = true)
                }
            ) {
                throw IllegalArgumentException("Tên đăng nhập @$normalizedUser đã được sử dụng.")
            }

            val updatedProfile = current.profile.copy(
                username = normalizedUser,
                displayName = cleanName,
                bio = cleanBio,
                customTag = cleanTag,
                avatarPreset = avatarPreset.key,
                bannerPreset = bannerPreset.key,
                localAvatarVersion = localAvatarVersion ?: current.profile.localAvatarVersion,
                localBannerVersion = localBannerVersion ?: current.profile.localBannerVersion,
            )
            accounts[index] = current.copy(profile = updatedProfile)
            context.localProfileDataStore.edit { mutable ->
                mutable[Keys.ACCOUNTS_JSON] = encodeAccounts(accounts)
            }
            updatedProfile
        }
    }

    suspend fun savePickedImage(
        profile: UserProfile,
        slot: ProfileImageSlot,
        uri: Uri,
    ): Result<UserProfile> {
        val saved = ProfileMediaStorage.saveProfileImage(
            context = context.applicationContext,
            uid = profile.userId,
            slot = slot,
            uri = uri,
        )
        return saved.fold(
            onSuccess = {
                updateActiveProfile(
                    userId = profile.userId,
                    username = profile.username,
                    displayName = profile.displayName,
                    bio = profile.bio,
                    customTag = profile.customTag,
                    avatarPreset = if (slot == ProfileImageSlot.AVATAR) {
                        AvatarPreset.CUSTOM
                    } else {
                        AvatarPreset.fromKey(profile.avatarPreset)
                    },
                    bannerPreset = if (slot == ProfileImageSlot.BANNER) {
                        BannerPreset.CUSTOM
                    } else {
                        BannerPreset.fromKey(profile.bannerPreset)
                    },
                    localAvatarVersion = if (slot == ProfileImageSlot.AVATAR) {
                        profile.localAvatarVersion + 1L
                    } else {
                        profile.localAvatarVersion
                    },
                    localBannerVersion = if (slot == ProfileImageSlot.BANNER) {
                        profile.localBannerVersion + 1L
                    } else {
                        profile.localBannerVersion
                    },
                )
            },
            onFailure = { Result.failure(it) },
        )
    }

    suspend fun signOut() {
        context.localProfileDataStore.edit { mutable ->
            mutable.remove(Keys.ACTIVE_USER_ID)
        }
    }

    private fun decodeAccounts(json: String?): List<StoredLocalAccount> {
        if (json.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(json)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val uid = obj.optString("userId")
                    val username = obj.optString("username")
                    if (uid.isBlank() || username.isBlank()) continue
                    val profile = UserProfile(
                        id = uid,
                        userId = uid,
                        username = username,
                        displayName = obj.optString("displayName", username),
                        bio = obj.optString("bio", ""),
                        role = obj.optString("role", UserProfile.ROLE_MEMBER),
                        customTag = obj.optString("customTag", ""),
                        avatarPreset = obj.optString("avatarPreset", AvatarPreset.CRESCENT.key),
                        bannerPreset = obj.optString("bannerPreset", BannerPreset.LUNAR_AURORA.key),
                        localAvatarVersion = obj.optLong("localAvatarVersion", 0L),
                        localBannerVersion = obj.optLong("localBannerVersion", 0L),
                        appVersionCreated = obj.optString("appVersionCreated", "1.6.0"),
                    )
                    val salt = obj.optString("salt", "")
                    val hash = obj.optString("hash", "")
                    if (salt.isNotBlank() && hash.isNotBlank()) {
                        add(StoredLocalAccount(profile, salt, hash))
                    }
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun encodeAccounts(accounts: List<StoredLocalAccount>): String {
        val arr = JSONArray()
        accounts.forEach { acc ->
            val p = acc.profile
            arr.put(
                JSONObject().apply {
                    put("userId", p.userId)
                    put("username", p.username)
                    put("displayName", p.displayName)
                    put("bio", p.bio)
                    put("role", p.role)
                    put("customTag", p.customTag)
                    put("avatarPreset", p.avatarPreset)
                    put("bannerPreset", p.bannerPreset)
                    put("localAvatarVersion", p.localAvatarVersion)
                    put("localBannerVersion", p.localBannerVersion)
                    put("appVersionCreated", p.appVersionCreated)
                    put("salt", acc.saltBase64)
                    put("hash", acc.hashBase64)
                }
            )
        }
        return arr.toString()
    }
}
