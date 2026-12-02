package com.example.profile

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class ProfileRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth,
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireSignedInUid(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("Please sign in with Google before accessing your profile.")
    }

    fun observeProfile(userId: String): Flow<UserProfile?> {
        return db.collection(COLLECTION_USERS)
            .document(userId)
            .snapshots()
            .map { snapshot ->
                if (snapshot.exists()) {
                    snapshot.toObject(
                        UserProfile::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                    )
                } else {
                    null
                }
            }
    }

    suspend fun isUserAdminInRegistry(userId: String): Boolean {
        return try {
            db.collection(COLLECTION_ADMINS).document(userId).get().await().exists()
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            false
        }
    }

    suspend fun createProfile(
        userId: String,
        username: String,
        displayName: String,
        bio: String,
        isAdmin: Boolean,
        customTag: String,
        avatarPreset: AvatarPreset,
        bannerPreset: BannerPreset,
        localAvatarVersion: Long,
        localBannerVersion: Long,
        appVersion: String,
    ): Result<Unit> {
        val docPath = "$COLLECTION_USERS/$userId"
        return try {
            val signedInUid = requireSignedInUid()
            check(signedInUid == userId) { "Signed-in account changed." }

            val normalizedUser = ProfileValidation.normalizeUsername(username)
            val cleanName = displayName.trim()
            val cleanBio = bio.trim()
            val cleanTag = if (isAdmin) {
                customTag.trim().ifBlank { ProfileValidation.DEFAULT_ADMIN_TAG }
            } else {
                ""
            }

            ProfileValidation.validateFields(normalizedUser, cleanName, cleanBio, cleanTag)?.let { msg ->
                throw IllegalArgumentException(msg)
            }

            val payload = mapOf(
                "userId" to signedInUid,
                "username" to normalizedUser,
                "displayName" to cleanName,
                "bio" to cleanBio,
                "role" to if (isAdmin) UserProfile.ROLE_ADMIN else UserProfile.ROLE_MEMBER,
                "customTag" to cleanTag,
                "avatarPreset" to avatarPreset.key,
                "bannerPreset" to bannerPreset.key,
                "localAvatarVersion" to localAvatarVersion.coerceAtLeast(0L),
                "localBannerVersion" to localBannerVersion.coerceAtLeast(0L),
                "appVersionCreated" to appVersion.trim().take(20).ifBlank { "1.6.0" },
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )

            db.collection(COLLECTION_USERS).document(signedInUid).set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateProfile(
        userId: String,
        username: String,
        displayName: String,
        bio: String,
        canEditAdminTag: Boolean,
        customTag: String,
        avatarPreset: AvatarPreset,
        bannerPreset: BannerPreset,
        localAvatarVersion: Long,
        localBannerVersion: Long,
    ): Result<Unit> {
        val docPath = "$COLLECTION_USERS/$userId"
        return try {
            val signedInUid = requireSignedInUid()
            check(signedInUid == userId) { "Signed-in account changed." }

            val normalizedUser = ProfileValidation.normalizeUsername(username)
            val cleanName = displayName.trim()
            val cleanBio = bio.trim()
            val cleanTag = if (canEditAdminTag) {
                customTag.trim().ifBlank { ProfileValidation.DEFAULT_ADMIN_TAG }
            } else {
                ""
            }

            ProfileValidation.validateFields(normalizedUser, cleanName, cleanBio, cleanTag)?.let { msg ->
                throw IllegalArgumentException(msg)
            }

            val updates = buildMap<String, Any> {
                put("username", normalizedUser)
                put("displayName", cleanName)
                put("bio", cleanBio)
                if (canEditAdminTag) {
                    put("customTag", cleanTag)
                }
                put("avatarPreset", avatarPreset.key)
                put("bannerPreset", bannerPreset.key)
                put("localAvatarVersion", localAvatarVersion.coerceAtLeast(0L))
                put("localBannerVersion", localBannerVersion.coerceAtLeast(0L))
                put("updatedAt", FieldValue.serverTimestamp())
            }

            db.collection(COLLECTION_USERS).document(signedInUid).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    companion object {
        const val COLLECTION_USERS = "users"
        const val COLLECTION_ADMINS = "admins"
    }
}
