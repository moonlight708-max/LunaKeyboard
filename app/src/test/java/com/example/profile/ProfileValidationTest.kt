package com.example.profile

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ProfileValidationTest {

    @Test
    fun `verified bootstrapped admin email grants admin eligibility`() {
        assertTrue(
            ProfileValidation.isVerifiedBootstrappedAdmin(
                email = "moonxz0q@gmail.com",
                isEmailVerified = true,
            )
        )
        assertTrue(
            ProfileValidation.isVerifiedBootstrappedAdmin(
                email = "MoonXZ0Q@gmail.com",
                isEmailVerified = true,
            )
        )
        assertFalse(
            ProfileValidation.isVerifiedBootstrappedAdmin(
                email = "moonxz0q@gmail.com",
                isEmailVerified = false,
            )
        )
        assertFalse(
            ProfileValidation.isVerifiedBootstrappedAdmin(
                email = "someone@gmail.com",
                isEmailVerified = true,
            )
        )
    }

    @Test
    fun `validation enforces username and field bounds matching firestore rules`() {
        assertNull(
            ProfileValidation.validateFields(
                username = ProfileValidation.DEFAULT_ADMIN_USERNAME,
                displayName = ProfileValidation.DEFAULT_ADMIN_DISPLAY_NAME,
                bio = "Quản trị viên Luna Keyboard",
                customTag = ProfileValidation.DEFAULT_ADMIN_TAG,
            )
        )
        assertNotNull(
            ProfileValidation.validateFields(
                username = "ab",
                displayName = "Luna",
                bio = "",
                customTag = "",
            )
        )
        assertNotNull(
            ProfileValidation.validateFields(
                username = "bad user!",
                displayName = "Luna",
                bio = "",
                customTag = "",
            )
        )
        assertNotNull(
            ProfileValidation.validateFields(
                username = "MoonLight",
                displayName = "   ",
                bio = "",
                customTag = "",
            )
        )
    }

    @Test
    fun `preset lookups fall back safely on schema drift`() {
        assertEquals(AvatarPreset.CRESCENT, AvatarPreset.fromKey("UNKNOWN_PRESET"))
        assertEquals(BannerPreset.LUNAR_AURORA, BannerPreset.fromKey("UNKNOWN_BANNER"))
        assertEquals(AvatarPreset.CUSTOM, AvatarPreset.fromKey("CUSTOM"))
        assertEquals(BannerPreset.GOLDEN_ECLIPSE, BannerPreset.fromKey("GOLDEN_ECLIPSE"))
    }

    @Test
    fun `user profile detects admin role cleanly`() {
        val admin = UserProfile(role = UserProfile.ROLE_ADMIN, username = "MoonLight")
        val member = UserProfile(role = UserProfile.ROLE_MEMBER, username = "luna_user")
        assertTrue(admin.isAdminAccount)
        assertFalse(member.isAdminAccount)
    }
}
