package com.example.ime.ui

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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.ui.theme.LocalLunaKeyboardColors
import com.example.ui.theme.PlusJakartaSansFamily
import kotlin.math.roundToInt

data class ActiveKeyPopup(
    val label: String,
    val keyBoundsInRoot: Rect,
)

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

    val rawX = popup.keyBoundsInRoot.center.x - popupWidthPx / 2f
    val clampedX = rawX.coerceIn(4f, (rootWidthPx - popupWidthPx - 4f).coerceAtLeast(4f))
    val offsetY = (popup.keyBoundsInRoot.top - popupHeightPx - gapPx).coerceAtLeast(2f)

    Box(
        modifier = Modifier
            .zIndex(25f)
            .offset { IntOffset(clampedX.roundToInt(), offsetY.roundToInt()) }
            .widthIn(min = 54.dp)
            .height(58.dp)
            .shadow(10.dp, RoundedCornerShape(14.dp))
            .background(colors.popupBackground, RoundedCornerShape(14.dp))
            .border(1.dp, colors.popupBorder, RoundedCornerShape(14.dp)),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = popup.label,
            color = colors.popupText,
            fontFamily = PlusJakartaSansFamily,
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

    Row(
        modifier = Modifier
            .zIndex(30f)
            .offset { IntOffset(clampedX.roundToInt(), offsetY.roundToInt()) }
            .height(52.dp)
            .shadow(12.dp, RoundedCornerShape(14.dp))
            .background(colors.popupBackground, RoundedCornerShape(14.dp))
            .border(1.dp, colors.popupBorder, RoundedCornerShape(14.dp))
            .padding(horizontal = 6.dp, vertical = 5.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        popup.options.forEachIndexed { index, charOption ->
            val selected = index == popup.selectedIndex
            Box(
                modifier = Modifier
                    .widthIn(min = 38.dp)
                    .height(42.dp)
                    .background(
                        color = if (selected) colors.accentKeyBackground else colors.popupBackground,
                        shape = RoundedCornerShape(10.dp),
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = charOption,
                    color = if (selected) colors.accentKeyText else colors.popupText,
                    fontFamily = PlusJakartaSansFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 19.sp,
                )
            }
        }
    }
}
