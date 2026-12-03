package com.example.ime.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.ui.theme.LocalLunaKeyFontFamily
import com.example.ui.theme.LocalLunaKeyboardColors
import kotlin.math.roundToInt

@Immutable
data class ActiveKeyPopup(
    val label: String,
    val keyBoundsInRoot: Rect,
)

@Immutable
data class LongPressPopupState(
    val options: List<String>,
    val selectedIndex: Int,
    val keyBoundsInRoot: Rect,
)

@Composable
fun KeyPreviewPopupOverlay(
    popup: ActiveKeyPopup?,
    rootWidthPx: Int,
) {
    if (popup == null) return
    val colors = LocalLunaKeyboardColors.current
    val density = LocalDensity.current

    val popupWidthPx = with(density) { 54.dp.toPx() }
    val popupHeightPx = with(density) { 58.dp.toPx() }
    val gapPx = with(density) { 8.dp.toPx() }
    val liftTravelPx = with(density) { 10.dp.toPx() }

    val rawX = popup.keyBoundsInRoot.center.x - popupWidthPx / 2f
    val clampedX = rawX.coerceIn(4f, (rootWidthPx - popupWidthPx - 4f).coerceAtLeast(4f))
    val offsetY = (popup.keyBoundsInRoot.top - popupHeightPx - gapPx).coerceAtLeast(2f)

    val popProgress = remember(popup.label, popup.keyBoundsInRoot) { Animatable(0.76f) }
    LaunchedEffect(popup.label, popup.keyBoundsInRoot) {
        popProgress.snapTo(0.76f)
        popProgress.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = 0.56f,
                stiffness = 950f,
            ),
        )
    }

    Box(
        modifier = Modifier
            .zIndex(25f)
            .offset { IntOffset(clampedX.roundToInt(), offsetY.roundToInt()) }
            .graphicsLayer {
                val p = popProgress.value
                scaleX = p
                scaleY = p
                translationY = (1f - p) * liftTravelPx
                transformOrigin = androidx.compose.ui.graphics.TransformOrigin(0.5f, 1f)
            }
            .widthIn(min = 54.dp)
            .height(58.dp)
            .shadow(12.dp, RoundedCornerShape(22.dp))
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        lerp(colors.popupBackground, Color.White, 0.06f),
                        colors.popupBackground,
                    )
                ),
                shape = RoundedCornerShape(22.dp),
            )
            .border(1.dp, colors.popupBorder, RoundedCornerShape(22.dp)),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = popup.label,
            color = colors.popupText,
            fontFamily = LocalLunaKeyFontFamily.current,
            fontWeight = FontWeight.SemiBold,
            fontSize = 26.sp,
        )
    }
}

@Composable
fun LongPressPopupOverlay(
    popup: LongPressPopupState?,
    rootWidthPx: Int,
) {
    if (popup == null || popup.options.isEmpty()) return
    val colors = LocalLunaKeyboardColors.current
    val density = LocalDensity.current

    val cellWidthDp = 40.dp
    val totalWidthPx = with(density) { (cellWidthDp * popup.options.size + 12.dp).toPx() }
    val popupHeightPx = with(density) { 52.dp.toPx() }
    val gapPx = with(density) { 8.dp.toPx() }

    val rawX = popup.keyBoundsInRoot.center.x - totalWidthPx / 2f
    val clampedX = rawX.coerceIn(6f, (rootWidthPx - totalWidthPx - 6f).coerceAtLeast(6f))
    val offsetY = (popup.keyBoundsInRoot.top - popupHeightPx - gapPx).coerceAtLeast(2f)

    val appearScale = remember(popup.keyBoundsInRoot) { Animatable(0.82f) }
    LaunchedEffect(popup.keyBoundsInRoot) {
        appearScale.snapTo(0.82f)
        appearScale.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = 0.60f,
                stiffness = 850f,
            ),
        )
    }

    Row(
        modifier = Modifier
            .zIndex(30f)
            .offset { IntOffset(clampedX.roundToInt(), offsetY.roundToInt()) }
            .graphicsLayer {
                val s = appearScale.value
                scaleX = s
                scaleY = s
                transformOrigin = androidx.compose.ui.graphics.TransformOrigin(0.5f, 1f)
            }
            .height(52.dp)
            .shadow(14.dp, RoundedCornerShape(50))
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        lerp(colors.popupBackground, Color.White, 0.05f),
                        colors.popupBackground,
                    )
                ),
                shape = RoundedCornerShape(50),
            )
            .border(1.dp, colors.popupBorder, RoundedCornerShape(50))
            .padding(horizontal = 6.dp, vertical = 5.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        popup.options.forEachIndexed { index, charOption ->
            val selected = index == popup.selectedIndex
            val itemScale by animateFloatAsState(
                targetValue = if (selected) 1.06f else 1f,
                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = 900f),
                label = "lp_item_scale",
            )
            val pillColor by animateColorAsState(
                targetValue = if (selected) colors.accentKeyBackground else Color.Transparent,
                animationSpec = spring(stiffness = Spring.StiffnessHigh),
                label = "lp_pill_color",
            )
            Box(
                modifier = Modifier
                    .graphicsLayer {
                        scaleX = itemScale
                        scaleY = itemScale
                    }
                    .widthIn(min = 38.dp)
                    .height(42.dp)
                    .background(
                        color = pillColor,
                        shape = RoundedCornerShape(50),
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = charOption,
                    color = if (selected) colors.accentKeyText else colors.popupText,
                    fontFamily = LocalLunaKeyFontFamily.current,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 19.sp,
                )
            }
        }
    }
}
