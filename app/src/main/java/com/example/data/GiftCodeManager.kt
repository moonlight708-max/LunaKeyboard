package com.example.data

import androidx.compose.runtime.Immutable
import java.util.Locale

@Immutable
data class GiftRewardBundle(
    val code: String,
    val title: String,
    val description: String,
    val badgeLabel: String,
    val themeMode: LunaThemeMode? = null,
    val tapEffect: KeyTapEffect? = null,
    val keyShapeStyle: KeyShapeStyle? = null,
    val soundProfile: KeySoundProfile? = null,
    val enableKeySound: Boolean = false,
)

sealed interface GiftRedemptionOutcome {
    data class Success(val reward: GiftRewardBundle) : GiftRedemptionOutcome
    data class AlreadyRedeemed(val code: String) : GiftRedemptionOutcome
    data class Invalid(val message: String) : GiftRedemptionOutcome
}

object GiftCodeManager {

    private val privateRewards: Map<String, GiftRewardBundle> = listOf(
        GiftRewardBundle(
            code = "MERRYCHRISTMAS2026",
            title = "Winter Christmas Edition",
            description = "Permanently unlocked the Winter Christmas snowfall theme & Snow Sparkle key effect in Studio!",
            badgeLabel = "Holiday 2026",
            themeMode = LunaThemeMode.CHRISTMAS_EVE,
            tapEffect = KeyTapEffect.SNOW_SPARKLE,
            keyShapeStyle = KeyShapeStyle.FLOATING_GLASS,
            soundProfile = KeySoundProfile.CRYSTAL,
            enableKeySound = true,
        ),
        GiftRewardBundle(
            code = "LUNA200",
            title = "Luna v2.0 Launch Bundle",
            description = "Applied Starlight Prism theme, Spark Burst tap FX & Launch Pioneer badge.",
            badgeLabel = "v2.0 Pioneer",
            themeMode = LunaThemeMode.STARLIGHT_PRISM,
            tapEffect = KeyTapEffect.SPARK_BURST,
            keyShapeStyle = KeyShapeStyle.FLOATING_GLASS,
        ),
        GiftRewardBundle(
            code = "MOONLIGHT",
            title = "MoonLight Creator Gift",
            description = "Applied Midnight Galaxy theme, Neon Rim FX & Kalimba chime sound.",
            badgeLabel = "MoonLight VIP",
            themeMode = LunaThemeMode.MIDNIGHT_GALAXY,
            tapEffect = KeyTapEffect.NEON_BORDER,
            soundProfile = KeySoundProfile.KALIMBA,
            enableKeySound = true,
        ),
        GiftRewardBundle(
            code = "SYMPHONIA",
            title = "Acoustic Studio Pack",
            description = "Equipped Kalimba harmonic key audio & Frost Glacier aesthetic.",
            badgeLabel = "Sound Master",
            themeMode = LunaThemeMode.FROST_GLACIER,
            tapEffect = KeyTapEffect.RIPPLE_RING,
            soundProfile = KeySoundProfile.KALIMBA,
            enableKeySound = true,
        ),
        GiftRewardBundle(
            code = "NEONVIBE",
            title = "Sunset Synth Pack",
            description = "Applied Sunset Vapor theme, 8-Bit Synth clicks & Pill keycaps.",
            badgeLabel = "Synth Wave",
            themeMode = LunaThemeMode.SUNSET_VAPOR,
            tapEffect = KeyTapEffect.RIPPLE_RING,
            keyShapeStyle = KeyShapeStyle.PILL,
            soundProfile = KeySoundProfile.RETRO_8BIT,
            enableKeySound = true,
        ),
    ).associateBy { it.code }

    private val creatorEventCodeRegex = Regex("^(LUNA|MOON|GIFT)-[A-Z0-9]{4,12}(-[A-Z0-9]{2,8})?$")

    fun normalizeCode(raw: String): String =
        raw.trim().uppercase(Locale.US).replace(" ", "")

    fun evaluateRedemption(
        rawCode: String,
        alreadyRedeemed: Set<String>,
    ): GiftRedemptionOutcome {
        val code = normalizeCode(rawCode)
        if (code.isEmpty()) {
            return GiftRedemptionOutcome.Invalid("Enter a gift code to redeem.")
        }
        if (code in alreadyRedeemed) {
            return GiftRedemptionOutcome.AlreadyRedeemed(code)
        }

        val known = privateRewards[code]
        if (known != null) {
            return GiftRedemptionOutcome.Success(known)
        }

        if (creatorEventCodeRegex.matches(code)) {
            val hash = kotlin.math.abs(code.hashCode())
            val themes = listOf(
                LunaThemeMode.STARLIGHT_PRISM,
                LunaThemeMode.FROST_GLACIER,
                LunaThemeMode.SUNSET_VAPOR,
                LunaThemeMode.MIDNIGHT_GALAXY,
            )
            val effects = listOf(
                KeyTapEffect.SPARK_BURST,
                KeyTapEffect.RIPPLE_RING,
                KeyTapEffect.NEON_BORDER,
            )
            val sounds = listOf(
                KeySoundProfile.KALIMBA,
                KeySoundProfile.CRYSTAL,
                KeySoundProfile.TYPEWRITER,
                KeySoundProfile.RETRO_8BIT,
            )
            return GiftRedemptionOutcome.Success(
                GiftRewardBundle(
                    code = code,
                    title = "Creator Event Reward",
                    description = "Special giveaway code activated! Equipped exclusive theme, tap FX & title.",
                    badgeLabel = "Gift Holder",
                    themeMode = themes[hash % themes.size],
                    tapEffect = effects[(hash / 4) % effects.size],
                    soundProfile = sounds[(hash / 12) % sounds.size],
                    enableKeySound = true,
                )
            )
        }

        return GiftRedemptionOutcome.Invalid("Invalid gift code. Please check the code and try again.")
    }

    fun unlockedThemesForCodes(redeemedCodes: Set<String>): Set<LunaThemeMode> =
        redeemedCodes.mapNotNull { privateRewards[it]?.themeMode }
            .filter { it.isGiftExclusive }
            .toSet()

    fun unlockedEffectsForCodes(redeemedCodes: Set<String>): Set<KeyTapEffect> =
        redeemedCodes.mapNotNull { privateRewards[it]?.tapEffect }
            .filter { it.isGiftExclusive }
            .toSet()
}
