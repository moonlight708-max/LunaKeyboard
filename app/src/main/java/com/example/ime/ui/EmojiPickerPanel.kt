package com.example.ime.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ime.model.EmojiCatalog
import com.example.ui.theme.LocalLunaHintFontFamily
import com.example.ui.theme.LocalLunaKeyFontFamily
import com.example.ui.theme.LocalLunaKeyboardColors
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun EmojiPickerPanel(
    recentEmojis: List<String>,
    heightScale: Float = 1.0f,
    onEmojiSelected: (String) -> Unit,
    onBackspace: (Boolean) -> Unit,
    onReturnToAbc: () -> Unit,
    onTapFeedback: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalLunaKeyboardColors.current
    val hintFont = LocalLunaHintFontFamily.current
    val scope = rememberCoroutineScope()
    val rimBorder = colors.keyBorderAccent.takeIf { it != Color.Transparent } ?: colors.divider.copy(alpha = 0.65f)
    var selectedTabIndex by remember { mutableIntStateOf(1) }
    var activeFilterKeyword by remember { mutableStateOf("") }

    val categoriesList = EmojiCatalog.categories

    val tabs = remember(categoriesList) {
        listOf("Recent" to "🕒") + categoriesList.map { it.label to it.icon }
    }

    val activeEmojis = remember(selectedTabIndex, activeFilterKeyword, recentEmojis, categoriesList) {
        if (activeFilterKeyword.isNotEmpty()) {
            EmojiCatalog.searchEmojis(activeFilterKeyword)
        } else if (selectedTabIndex == 0) {
            recentEmojis
        } else {
            categoriesList.getOrNull(selectedTabIndex - 1)?.emojis.orEmpty()
        }
    }

    val quickKeywordTags = remember {
        listOf("love", "laugh", "fire", "moon", "star", "party", "cool", "music", "coffee", "ok")
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(colors.deckBackground)
            .padding(top = 4.dp),
    ) {
        // Quick Mood / Keyword Filter Chips (Emoji Search without stealing host focus!)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 8.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Filled.Search,
                contentDescription = "Quick emoji filter",
                tint = colors.keyHintText,
                modifier = Modifier.size(14.dp),
            )
            if (activeFilterKeyword.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    lerp(colors.accentKeyBackground, Color.White, 0.14f),
                                    colors.accentKeyBackground,
                                )
                            )
                        )
                        .border(0.75.dp, Color.White.copy(alpha = 0.28f), RoundedCornerShape(50))
                        .clickable {
                            onTapFeedback()
                            activeFilterKeyword = ""
                        }
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                        .testTag("emoji_filter_clear"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Text(
                        text = "#$activeFilterKeyword",
                        color = colors.accentKeyText,
                        fontFamily = hintFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                    )
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "Clear filter",
                        tint = colors.accentKeyText,
                        modifier = Modifier.size(12.dp),
                    )
                }
            }
            quickKeywordTags.forEach { tag ->
                val isSelected = activeFilterKeyword == tag
                if (!isSelected) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(colors.modifierKeyBackground)
                            .border(0.75.dp, rimBorder, RoundedCornerShape(50))
                            .clickable {
                                onTapFeedback()
                                activeFilterKeyword = tag
                            }
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                            .testTag("emoji_tag_$tag"),
                    ) {
                        Text(
                            text = tag,
                            color = colors.modifierKeyText,
                            fontFamily = hintFont,
                            fontSize = 11.sp,
                        )
                    }
                }
            }
        }

        // Category Tab Strip
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            itemsIndexed(tabs) { index, (label, iconGlyph) ->
                val isSelected = activeFilterKeyword.isEmpty() && index == selectedTabIndex
                Box(
                    modifier = Modifier
                        .height(34.dp)
                        .clip(RoundedCornerShape(50))
                        .then(
                            if (isSelected) {
                                Modifier
                                    .background(
                                        Brush.linearGradient(
                                            colors = listOf(
                                                lerp(colors.accentKeyBackground, Color.White, 0.14f),
                                                colors.accentKeyBackground,
                                            )
                                        )
                                    )
                                    .border(0.75.dp, Color.White.copy(alpha = 0.28f), RoundedCornerShape(50))
                            } else {
                                Modifier
                                    .background(colors.modifierKeyBackground)
                                    .border(0.75.dp, rimBorder, RoundedCornerShape(50))
                            }
                        )
                        .clickable {
                            onTapFeedback()
                            activeFilterKeyword = ""
                            selectedTabIndex = index
                        }
                        .padding(horizontal = 13.dp)
                        .testTag("emoji_tab_$index"),
                    contentAlignment = Alignment.Center,
                ) {
                    if (index == 0) {
                        Icon(
                            imageVector = Icons.Filled.Schedule,
                            contentDescription = label,
                            tint = if (isSelected) colors.accentKeyText else colors.modifierKeyText,
                            modifier = Modifier.size(18.dp),
                        )
                    } else {
                        Text(
                            text = iconGlyph,
                            fontSize = 17.sp,
                        )
                    }
                }
            }
        }

        // Scrollable Emoji Grid
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 46.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(166.dp * heightScale.coerceIn(0.80f, 1.25f))
                .padding(horizontal = 6.dp),
            contentPadding = PaddingValues(vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            items(
                items = activeEmojis,
                span = { emoji ->
                    GridItemSpan(
                        when {
                            emoji.length >= 8 -> 3
                            emoji.length > 3 -> 2
                            else -> 1
                        }
                    )
                },
            ) { emoji ->
                Box(
                    modifier = Modifier
                        .height(42.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable {
                            onTapFeedback()
                            onEmojiSelected(emoji)
                        }
                        .testTag("emoji_item_$emoji"),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = emoji,
                        color = colors.keyText,
                        fontSize = when {
                            emoji.length >= 8 -> 12.sp
                            emoji.length > 3 -> 14.sp
                            else -> 23.sp
                        },
                        maxLines = 1,
                    )
                }
            }
        }

        // Bottom Bar: ABC + Backspace
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .height(44.dp)
                    .clip(RoundedCornerShape(50))
                    .background(colors.modifierKeyBackground)
                    .border(0.75.dp, rimBorder, RoundedCornerShape(50))
                    .clickable {
                        onTapFeedback()
                        onReturnToAbc()
                    }
                    .padding(horizontal = 22.dp)
                    .testTag("emoji_abc_button"),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "ABC",
                    color = colors.modifierKeyText,
                    fontFamily = LocalLunaKeyFontFamily.current,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                )
            }

            val currentOnBackspace by rememberUpdatedState(onBackspace)
            val currentTapFeedback by rememberUpdatedState(onTapFeedback)
            var backspacePressed by remember { mutableStateOf(false) }

            Box(
                modifier = Modifier
                    .height(44.dp)
                    .clip(RoundedCornerShape(50))
                    .background(
                        if (backspacePressed) colors.modifierKeyPressedBackground else colors.modifierKeyBackground
                    )
                    .border(0.75.dp, rimBorder, RoundedCornerShape(50))
                    .pointerInput(Unit) {
                        awaitEachGesture {
                            awaitFirstDown(requireUnconsumed = false)
                            backspacePressed = true
                            currentTapFeedback()
                            currentOnBackspace(false)
                            val repeatJob = scope.launch {
                                delay(380L)
                                while (true) {
                                    currentOnBackspace(true)
                                    delay(55L)
                                }
                            }
                            waitForUpOrCancellation()
                            repeatJob.cancel()
                            backspacePressed = false
                        }
                    }
                    .padding(horizontal = 22.dp)
                    .testTag("emoji_backspace_button"),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Backspace,
                    contentDescription = stringResource(R.string.cd_backspace),
                    tint = colors.modifierKeyText,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}
