package com.example.ime.ui

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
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

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun EmojiPickerPanel(
    recentEmojis: List<String>,
    pinnedFavorites: Set<String> = emptySet(),
    heightScale: Float = 1.0f,
    onEmojiSelected: (String) -> Unit,
    onToggleFavoriteEmoji: (String) -> Unit = {},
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

    val selectedChipBrush = remember(colors.accentKeyBackground) {
        Brush.linearGradient(
            colors = listOf(
                lerp(colors.accentKeyBackground, Color.White, 0.14f),
                colors.accentKeyBackground,
            )
        )
    }

    val categoriesList = EmojiCatalog.categories

    val tabs = remember(categoriesList) {
        listOf("Recent" to "🕒") + categoriesList.map { it.label to it.icon } + ("Favorites" to "⭐")
    }
    val favTabIndex = tabs.lastIndex

    val activeEmojis = remember(
        selectedTabIndex,
        activeFilterKeyword,
        recentEmojis,
        pinnedFavorites,
        categoriesList,
    ) {
        when {
            activeFilterKeyword.isNotEmpty() -> EmojiCatalog.searchEmojis(activeFilterKeyword)
            selectedTabIndex == 0 -> recentEmojis
            selectedTabIndex == favTabIndex -> pinnedFavorites.toList()
            else -> categoriesList.getOrNull(selectedTabIndex - 1)?.emojis.orEmpty()
        }
    }

    val quickKeywordTags = remember {
        listOf("love", "laugh", "fire", "moon", "star", "party", "cool", "music", "coffee", "ok")
    }
    val comboReactions = remember {
        listOf("🔥💯", "❤️✨", "😂👏", "🥳🎉", "😭🙏", "🌙✨", "⚡🚀")
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(colors.deckBackground)
            .padding(top = 4.dp),
    ) {
        // Quick Mood Filter Chips + Instant Combo Reactions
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
                        .background(selectedChipBrush)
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
            comboReactions.forEachIndexed { idx, combo ->
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(colors.suggestionPillBackground)
                        .border(0.75.dp, colors.accentKeyBackground.copy(alpha = 0.35f), RoundedCornerShape(50))
                        .clickable {
                            onTapFeedback()
                            onEmojiSelected(combo)
                        }
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                        .testTag("emoji_combo_$idx"),
                ) {
                    Text(
                        text = combo,
                        fontSize = 12.sp,
                        maxLines = 1,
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

        // Pinned Favorites Quick Bar (when starred emojis exist)
        if (pinnedFavorites.isNotEmpty() && selectedTabIndex != favTabIndex && activeFilterKeyword.isEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 8.dp, vertical = 2.dp)
                    .testTag("emoji_pinned_favorites_strip"),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Filled.Star,
                    contentDescription = "Pinned favorites",
                    tint = Color(0xFFF5B041),
                    modifier = Modifier.size(13.dp),
                )
                pinnedFavorites.forEach { fav ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(colors.accentKeyBackground.copy(alpha = 0.16f))
                            .border(0.75.dp, Color(0xFFF5B041).copy(alpha = 0.45f), RoundedCornerShape(50))
                            .combinedClickable(
                                onClick = {
                                    onTapFeedback()
                                    onEmojiSelected(fav)
                                },
                                onLongClick = {
                                    onTapFeedback()
                                    onToggleFavoriteEmoji(fav)
                                },
                            )
                            .padding(horizontal = 8.dp, vertical = 2.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(text = fav, fontSize = 15.sp, maxLines = 1)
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
                                    .background(selectedChipBrush)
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
                    } else if (index == favTabIndex) {
                        Icon(
                            imageVector = Icons.Filled.Star,
                            contentDescription = label,
                            tint = if (isSelected) colors.accentKeyText else Color(0xFFF5B041),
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

        // Scrollable Emoji Grid (Long-press any emoji to star/unstar)
        val gridHeight = if (pinnedFavorites.isNotEmpty() && selectedTabIndex != favTabIndex && activeFilterKeyword.isEmpty()) {
            142.dp * heightScale.coerceIn(0.80f, 1.25f)
        } else {
            166.dp * heightScale.coerceIn(0.80f, 1.25f)
        }

        if (activeEmojis.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(gridHeight)
                    .padding(horizontal = 24.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = if (selectedTabIndex == favTabIndex) {
                        "Long-press any emoji to star it into Favorites."
                    } else {
                        "No emojis found."
                    },
                    color = colors.keyHintText,
                    fontFamily = hintFont,
                    fontSize = 12.5.sp,
                )
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 46.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(gridHeight)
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
                    val isFav = emoji in pinnedFavorites
                    Box(
                        modifier = Modifier
                            .height(42.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .combinedClickable(
                                onClick = {
                                    onTapFeedback()
                                    onEmojiSelected(emoji)
                                },
                                onLongClick = {
                                    onTapFeedback()
                                    onToggleFavoriteEmoji(emoji)
                                },
                            )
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
                        if (isFav) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(3.dp)
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFF5B041)),
                            )
                        }
                    }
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
