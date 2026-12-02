package com.example.ui.companion

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.profile.AvatarPreset
import com.example.profile.BannerPreset
import com.example.profile.ProfileMediaStorage

@Composable
fun ProfileBannerCanvas(
    bannerPreset: BannerPreset,
    localBannerPath: String?,
    localBannerVersion: Long,
    modifier: Modifier = Modifier,
) {
    val bannerBitmap by produceState<ImageBitmap?>(
        initialValue = null,
        key1 = localBannerPath,
        key2 = localBannerVersion,
        key3 = bannerPreset,
    ) {
        value = if (bannerPreset == BannerPreset.CUSTOM && !localBannerPath.isNullOrBlank()) {
            ProfileMediaStorage.loadImageBitmap(localBannerPath)
        } else {
            null
        }
    }

    Box(modifier = modifier) {
        val loaded = bannerBitmap
        if (loaded != null) {
            Image(
                bitmap = loaded,
                contentDescription = stringResource(R.string.cd_profile_banner),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.14f),
                                Color.Black.copy(alpha = 0.45f),
                            )
                        )
                    )
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                bannerPreset.startColor,
                                bannerPreset.midColor,
                                bannerPreset.endColor,
                            )
                        )
                    )
            )
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                drawCircle(
                    color = bannerPreset.accentColor.copy(alpha = 0.22f),
                    radius = h * 0.65f,
                    center = Offset(w * 0.84f, h * 0.26f),
                )
                drawCircle(
                    color = bannerPreset.accentColor.copy(alpha = 0.12f),
                    radius = h * 0.9f,
                    center = Offset(w * 0.18f, h * 0.92f),
                )
                val starCoords = listOf(
                    0.12f to 0.22f,
                    0.26f to 0.36f,
                    0.44f to 0.16f,
                    0.62f to 0.28f,
                    0.75f to 0.14f,
                    0.90f to 0.52f,
                    0.34f to 0.68f,
                )
                starCoords.forEachIndexed { idx, (sx, sy) ->
                    drawCircle(
                        color = Color.White.copy(alpha = if (idx % 2 == 0) 0.68f else 0.38f),
                        radius = if (idx % 3 == 0) 3.2f else 2f,
                        center = Offset(w * sx, h * sy),
                    )
                }
            }
        }
    }
}

@Composable
fun ProfileAvatarCircle(
    avatarPreset: AvatarPreset,
    localAvatarPath: String?,
    localAvatarVersion: Long,
    isAdmin: Boolean,
    size: Dp = 84.dp,
    modifier: Modifier = Modifier,
) {
    val avatarBitmap by produceState<ImageBitmap?>(
        initialValue = null,
        key1 = localAvatarPath,
        key2 = localAvatarVersion,
        key3 = avatarPreset,
    ) {
        value = if (avatarPreset == AvatarPreset.CUSTOM && !localAvatarPath.isNullOrBlank()) {
            ProfileMediaStorage.loadImageBitmap(localAvatarPath)
        } else {
            null
        }
    }

    val ringBrush = if (isAdmin) {
        Brush.linearGradient(listOf(Color(0xFFFDE68A), Color(0xFFF59E0B), Color(0xFFA855F7)))
    } else {
        Brush.linearGradient(listOf(avatarPreset.primaryColor, avatarPreset.secondaryColor))
    }

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surface)
            .border(width = 3.dp, brush = ringBrush, shape = CircleShape)
            .paddingInner(),
        contentAlignment = Alignment.Center,
    ) {
        val loaded = avatarBitmap
        if (loaded != null) {
            Image(
                bitmap = loaded,
                contentDescription = stringResource(R.string.cd_profile_avatar),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape),
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                avatarPreset.primaryColor,
                                avatarPreset.secondaryColor.copy(alpha = 0.72f),
                                Color(0xFF140C28),
                            )
                        )
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = avatarPreset.glyph,
                    fontSize = (size.value * 0.42f).sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                )
            }
        }
    }
}

private fun Modifier.paddingInner(): Modifier = this
