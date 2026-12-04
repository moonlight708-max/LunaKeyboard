package com.example.ime.ui

import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.graphics.Movie
import android.graphics.drawable.AnimatedImageDrawable
import android.graphics.drawable.Drawable
import android.os.Build
import android.util.LruCache
import android.widget.ImageView
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.GifBox
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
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
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.R
import com.example.ime.gif.AnimeGifCatalog
import com.example.ime.gif.AnimeGifItem
import com.example.ime.gif.AnimeGifRepository
import com.example.ui.theme.LocalLunaHintFontFamily
import com.example.ui.theme.LocalLunaKeyFontFamily
import com.example.ui.theme.LocalLunaKeyboardColors
import com.example.ui.theme.rememberFrameClockSeconds
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext

object GifPanelCacheCleaner {
    fun clear() {
        GifThumbMemoryCache.clear()
    }
}

@Composable
fun GifPickerPanel(
    recentGifs: List<AnimeGifItem>,
    favoriteGifUrls: Set<String> = emptySet(),
    statusMessage: String?,
    fallbackLinkItem: AnimeGifItem? = null,
    heightScale: Float = 1.0f,
    targetFps: Int = 90,
    onGifSelected: (AnimeGifItem) -> Unit,
    onToggleFavoriteGif: (AnimeGifItem) -> Unit = {},
    onSendFallbackLink: (AnimeGifItem) -> Unit = {},
    onBackspace: (Boolean) -> Unit,
    onReturnToAbc: () -> Unit,
    onTapFeedback: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalLunaKeyboardColors.current
    val keyFont = LocalLunaKeyFontFamily.current
    val hintFont = LocalLunaHintFontFamily.current
    val scope = rememberCoroutineScope()
    val rimBorder = colors.keyBorderAccent.takeIf { it != Color.Transparent } ?: colors.divider.copy(alpha = 0.65f)

    // Tab 0 = Recent, Tab 1..N = AnimeGifCatalog.categories, Last = Saved Favorites
    var selectedTabIndex by remember { mutableIntStateOf(1) }
    var selectedSubTag by remember { mutableStateOf<String?>(null) }
    var refreshNonce by remember { mutableIntStateOf(0) }
    var loadMoreNonce by remember { mutableIntStateOf(0) }
    var items by remember { mutableStateOf<List<AnimeGifItem>>(emptyList()) }
    var isLoading by remember { mutableStateOf(false) }
    var isLoadingMore by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val selectedTabBrush = remember(colors.accentKeyBackground) {
        Brush.linearGradient(
            colors = listOf(
                lerp(colors.accentKeyBackground, Color.White, 0.14f),
                colors.accentKeyBackground,
            )
        )
    }
    val cellOverlayGradient = remember {
        Brush.verticalGradient(
            colors = listOf(Color.Transparent, Color(0xCC070912))
        )
    }

    val tabs = remember {
        listOf("Recent" to "🕒") +
            AnimeGifCatalog.categories.map { it.label to it.icon } +
            ("Saved" to "💖")
    }
    val favTabIndex = tabs.lastIndex
    val activeCategory = remember(selectedTabIndex) {
        if (selectedTabIndex == 0 || selectedTabIndex == favTabIndex) {
            null
        } else {
            AnimeGifCatalog.categories.getOrNull(selectedTabIndex - 1)
        }
    }

    LaunchedEffect(selectedTabIndex, selectedSubTag, refreshNonce, recentGifs, favoriteGifUrls) {
        when {
            selectedTabIndex == 0 -> {
                isLoading = false
                isLoadingMore = false
                errorMessage = null
                items = recentGifs
            }
            selectedTabIndex == favTabIndex -> {
                isLoading = false
                isLoadingMore = false
                errorMessage = null
                val recentMap = recentGifs.associateBy { it.url }
                items = favoriteGifUrls.map { url ->
                    recentMap[url] ?: AnimeGifItem(url = url, title = "Saved Anime GIF", tag = "saved")
                }
            }
            activeCategory != null -> {
                isLoading = true
                errorMessage = null
                val result = AnimeGifRepository.fetchCategoryGifs(
                    category = activeCategory,
                    selectedTag = selectedSubTag,
                    forceRefresh = refreshNonce > 0,
                )
                items = result.items
                errorMessage = result.errorMessage
                isLoading = false
            }
        }
    }

    LaunchedEffect(loadMoreNonce) {
        if (loadMoreNonce > 0 && activeCategory != null && !isLoadingMore) {
            isLoadingMore = true
            val result = AnimeGifRepository.fetchCategoryGifs(
                category = activeCategory,
                selectedTag = selectedSubTag,
                forceRefresh = false,
                append = true,
            )
            if (result.items.isNotEmpty()) {
                items = result.items
                errorMessage = null
            }
            isLoadingMore = false
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(colors.deckBackground)
            .padding(top = 4.dp),
    ) {
        // Primary Anime Category Strip
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            itemsIndexed(tabs) { index, (label, iconGlyph) ->
                val isSelected = index == selectedTabIndex
                Box(
                    modifier = Modifier
                        .height(34.dp)
                        .clip(RoundedCornerShape(50))
                        .then(
                            if (isSelected) {
                                Modifier
                                    .background(selectedTabBrush)
                                    .border(0.75.dp, Color.White.copy(alpha = 0.28f), RoundedCornerShape(50))
                            } else {
                                Modifier
                                    .background(colors.modifierKeyBackground)
                                    .border(0.75.dp, rimBorder, RoundedCornerShape(50))
                            }
                        )
                        .clickable {
                            onTapFeedback()
                            selectedTabIndex = index
                            selectedSubTag = null
                        }
                        .padding(horizontal = 12.dp)
                        .testTag("gif_tab_$index"),
                    contentAlignment = Alignment.Center,
                ) {
                    if (index == 0) {
                        Icon(
                            imageVector = Icons.Filled.Schedule,
                            contentDescription = label,
                            tint = if (isSelected) colors.accentKeyText else colors.modifierKeyText,
                            modifier = Modifier.size(17.dp),
                        )
                    } else {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(text = iconGlyph, fontSize = 13.sp)
                            Text(
                                text = label,
                                color = if (isSelected) colors.accentKeyText else colors.modifierKeyText,
                                fontFamily = keyFont,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 12.sp,
                            )
                        }
                    }
                }
            }
        }

        // Sub-tag reaction pills (hug, kiss, cuddle, blush, dance, sleep, cry...)
        if (activeCategory != null) {
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                item {
                    GifSubTagChip(
                        label = "All (${items.size})",
                        selected = selectedSubTag == null,
                        onClick = {
                            onTapFeedback()
                            selectedSubTag = null
                        },
                    )
                }
                items(activeCategory.tags) { tag ->
                    GifSubTagChip(
                        label = AnimeGifCatalog.tagDisplayName(tag),
                        selected = selectedSubTag == tag,
                        onClick = {
                            onTapFeedback()
                            selectedSubTag = tag
                        },
                    )
                }
            }
        }

        // Responsive Multi-Column Animated Anime GIF Grid
        val gridHeight = 176.dp * heightScale.coerceIn(0.80f, 1.25f)
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(gridHeight)
                .padding(horizontal = 8.dp, vertical = 4.dp),
            contentAlignment = Alignment.Center,
        ) {
            val columnCount = when {
                maxWidth >= 560.dp -> 4
                maxWidth >= 330.dp -> 3
                else -> 2
            }
            val cellHeight = when {
                columnCount >= 4 -> 88.dp
                columnCount == 3 -> 90.dp
                else -> 98.dp
            }

            when {
                isLoading && items.isEmpty() -> {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        CircularProgressIndicator(
                            color = colors.accentKeyBackground,
                            strokeWidth = 2.5.dp,
                            modifier = Modifier.size(26.dp),
                        )
                        Text(
                            text = "Loading real anime GIFs…",
                            color = colors.keyHintText,
                            fontFamily = hintFont,
                            fontSize = 12.sp,
                        )
                    }
                }
                errorMessage != null && items.isEmpty() -> {
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CloudOff,
                            contentDescription = null,
                            tint = colors.keyHintText,
                            modifier = Modifier.size(26.dp),
                        )
                        Text(
                            text = errorMessage ?: "Unable to connect",
                            color = colors.keyHintText,
                            fontFamily = hintFont,
                            fontSize = 11.5.sp,
                            textAlign = TextAlign.Center,
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(colors.accentKeyBackground)
                                .border(0.75.dp, Color.White.copy(alpha = 0.28f), RoundedCornerShape(50))
                                .clickable {
                                    onTapFeedback()
                                    refreshNonce++
                                }
                                .padding(horizontal = 16.dp, vertical = 7.dp)
                                .testTag("gif_retry_button"),
                        ) {
                            Text(
                                text = "Retry",
                                color = colors.accentKeyText,
                                fontFamily = keyFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                            )
                        }
                    }
                }
                items.isEmpty() -> {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = if (selectedTabIndex == favTabIndex) Icons.Filled.Favorite else Icons.Filled.GifBox,
                            contentDescription = null,
                            tint = colors.keyHintText,
                            modifier = Modifier.size(26.dp),
                        )
                        Text(
                            text = if (selectedTabIndex == favTabIndex) {
                                "No saved Anime GIFs yet"
                            } else {
                                "No recent Anime GIFs yet"
                            },
                            color = colors.keyText,
                            fontFamily = keyFont,
                            fontWeight = FontWeight.Medium,
                            fontSize = 13.sp,
                        )
                        Text(
                            text = if (selectedTabIndex == favTabIndex) {
                                "Tap the heart icon on any GIF to save it here."
                            } else {
                                "Tap any Trending or Love anime GIF to save it here."
                            },
                            color = colors.keyHintText,
                            fontFamily = hintFont,
                            fontSize = 11.sp,
                        )
                    }
                }
                else -> {
                    val sharedMovieClock = if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) {
                        rememberFrameClockSeconds(active = true, targetFps = minOf(targetFps, 24))
                    } else {
                        remember { mutableFloatStateOf(0f) }
                    }
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(columnCount),
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(vertical = 2.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        items(
                            items = items,
                            key = { it.url },
                            contentType = { "anime_gif_cell" },
                        ) { gifItem ->
                            val isSaved = gifItem.url in favoriteGifUrls
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(cellHeight)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(colors.keyBackground)
                                    .border(0.75.dp, rimBorder, RoundedCornerShape(16.dp))
                                    .clickable {
                                        onTapFeedback()
                                        onGifSelected(gifItem)
                                    }
                                    .testTag("gif_item_${gifItem.tag}"),
                            ) {
                                AnimatedGifThumbnail(
                                    gifUrl = gifItem.url,
                                    contentDescription = gifItem.title,
                                    accentColor = colors.accentKeyBackground,
                                    fallbackColor = colors.keyHintText,
                                    sharedMovieTimeState = sharedMovieClock,
                                    modifier = Modifier.fillMaxSize(),
                                )

                                // Favorite Bookmark Toggle Badge
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(4.dp)
                                        .size(24.dp)
                                        .clip(CircleShape)
                                        .background(Color(0x99070912))
                                        .clickable {
                                            onTapFeedback()
                                            onToggleFavoriteGif(gifItem)
                                        }
                                        .testTag("gif_fav_button_${gifItem.tag}"),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = if (isSaved) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                        contentDescription = if (isSaved) "Remove saved GIF" else "Save GIF",
                                        tint = if (isSaved) Color(0xFFFF4D7E) else Color.White.copy(alpha = 0.90f),
                                        modifier = Modifier.size(13.dp),
                                    )
                                }

                                Box(
                                    modifier = Modifier
                                        .align(Alignment.BottomStart)
                                        .fillMaxWidth()
                                        .background(cellOverlayGradient)
                                        .padding(horizontal = 7.dp, vertical = 3.dp),
                                ) {
                                    Text(
                                        text = gifItem.title,
                                        color = Color.White,
                                        fontFamily = hintFont,
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 9.5.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }

                        if (activeCategory != null) {
                            item(span = { GridItemSpan(maxLineSpan) }) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 2.dp, bottom = 4.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(50))
                                            .background(colors.modifierKeyBackground)
                                            .border(0.75.dp, rimBorder, RoundedCornerShape(50))
                                            .clickable(enabled = !isLoadingMore) {
                                                onTapFeedback()
                                                loadMoreNonce++
                                            }
                                            .padding(horizontal = 16.dp, vertical = 7.dp)
                                            .testTag("gif_load_more_button"),
                                    ) {
                                        Text(
                                            text = if (isLoadingMore) "Loading more anime GIFs…" else "+ Load more anime GIFs",
                                            color = colors.accentKeyBackground,
                                            fontFamily = keyFont,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 11.5.sp,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Bottom Bar: ABC + Status + Refresh + Backspace
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .height(42.dp)
                    .clip(RoundedCornerShape(50))
                    .background(colors.modifierKeyBackground)
                    .border(0.75.dp, rimBorder, RoundedCornerShape(50))
                    .clickable {
                        onTapFeedback()
                        onReturnToAbc()
                    }
                    .padding(horizontal = 20.dp)
                    .testTag("gif_abc_button"),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "ABC",
                    color = colors.modifierKeyText,
                    fontFamily = keyFont,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                )
            }

            if (!statusMessage.isNullOrBlank()) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .height(36.dp)
                        .clip(RoundedCornerShape(50))
                        .background(colors.suggestionAutoCorrectBackground)
                        .border(0.75.dp, rimBorder, RoundedCornerShape(50))
                        .padding(start = 12.dp, end = if (fallbackLinkItem != null) 4.dp else 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = statusMessage,
                        color = colors.suggestionText,
                        fontFamily = hintFont,
                        fontWeight = FontWeight.Medium,
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    if (fallbackLinkItem != null) {
                        Box(
                            modifier = Modifier
                                .height(28.dp)
                                .clip(RoundedCornerShape(50))
                                .background(colors.accentKeyBackground)
                                .clickable {
                                    onTapFeedback()
                                    onSendFallbackLink(fallbackLinkItem)
                                }
                                .padding(horizontal = 10.dp)
                                .testTag("gif_send_link_button"),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "Link",
                                color = colors.accentKeyText,
                                fontFamily = keyFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.5.sp,
                            )
                        }
                    }
                }
            } else {
                Spacer(modifier = Modifier.weight(1f))
            }

            if (activeCategory != null) {
                IconButton(
                    onClick = {
                        onTapFeedback()
                        refreshNonce++
                    },
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(50))
                        .background(colors.modifierKeyBackground)
                        .border(0.75.dp, rimBorder, RoundedCornerShape(50))
                        .testTag("gif_refresh_button"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Refresh,
                        contentDescription = "Refresh GIFs",
                        tint = colors.modifierKeyText,
                        modifier = Modifier.size(19.dp),
                    )
                }
            }

            val currentOnBackspace by rememberUpdatedState(onBackspace)
            val currentTapFeedback by rememberUpdatedState(onTapFeedback)
            var backspacePressed by remember { mutableStateOf(false) }

            Box(
                modifier = Modifier
                    .height(42.dp)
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
                    .padding(horizontal = 20.dp)
                    .testTag("gif_backspace_button"),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Backspace,
                    contentDescription = stringResource(R.string.cd_backspace),
                    tint = colors.modifierKeyText,
                    modifier = Modifier.size(19.dp),
                )
            }
        }
    }
}

@Composable
private fun GifSubTagChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val colors = LocalLunaKeyboardColors.current
    val rimBorder = colors.keyBorderAccent.takeIf { it != Color.Transparent } ?: colors.divider.copy(alpha = 0.65f)
    Box(
        modifier = Modifier
            .height(27.dp)
            .clip(RoundedCornerShape(50))
            .background(
                if (selected) colors.suggestionAutoCorrectBackground else colors.suggestionPillBackground
            )
            .border(
                width = 0.75.dp,
                color = if (selected) colors.accentKeyBackground else rimBorder,
                shape = RoundedCornerShape(50),
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 11.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            color = if (selected) colors.suggestionText else colors.keyHintText,
            fontFamily = LocalLunaHintFontFamily.current,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            fontSize = 11.sp,
        )
    }
}

private sealed interface GifThumbState {
    data object Loading : GifThumbState
    data class DrawableReady(val drawable: Drawable) : GifThumbState
    @Suppress("DEPRECATION")
    data class MovieReady(val movie: Movie) : GifThumbState
    data class BitmapReady(val bitmap: ImageBitmap) : GifThumbState
    data object Error : GifThumbState
}

private object GifThumbMemoryCache {
    private val decodeSemaphore = Semaphore(3)
    private val cache = object : LruCache<String, GifThumbState>(24) {
        override fun entryRemoved(
            evicted: Boolean,
            key: String?,
            oldValue: GifThumbState?,
            newValue: GifThumbState?,
        ) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P && oldValue is GifThumbState.DrawableReady) {
                (oldValue.drawable as? AnimatedImageDrawable)?.stop()
            }
        }
    }

    fun get(url: String): GifThumbState? = cache.get(url)
    fun put(url: String, state: GifThumbState) {
        cache.put(url, state)
    }
    fun clear() {
        cache.evictAll()
    }
    suspend fun <T> withDecodePermit(block: suspend () -> T): T = decodeSemaphore.withPermit { block() }
}

@Composable
private fun AnimatedGifThumbnail(
    gifUrl: String,
    contentDescription: String,
    accentColor: Color,
    fallbackColor: Color,
    sharedMovieTimeState: State<Float>,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var thumbState by remember(gifUrl) {
        mutableStateOf<GifThumbState>(GifThumbMemoryCache.get(gifUrl) ?: GifThumbState.Loading)
    }

    LaunchedEffect(gifUrl) {
        val cached = GifThumbMemoryCache.get(gifUrl)
        if (cached != null) {
            thumbState = cached
            return@LaunchedEffect
        }
        thumbState = GifThumbState.Loading
        val finalState = GifThumbMemoryCache.withDecodePermit {
            val rechecked = GifThumbMemoryCache.get(gifUrl)
            if (rechecked != null) return@withDecodePermit rechecked
            val resolvedResult = AnimeGifRepository.downloadGifToShareCache(context, gifUrl)
            val decoded = resolvedResult.mapCatching { file ->
                withContext(Dispatchers.IO) {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                        val source = ImageDecoder.createSource(file)
                        val drawable = ImageDecoder.decodeDrawable(source) { decoder, info, _ ->
                            val maxDim = maxOf(info.size.width, info.size.height)
                            if (maxDim > 260) {
                                val ratio = 260f / maxDim.toFloat()
                                decoder.setTargetSize(
                                    (info.size.width * ratio).toInt().coerceAtLeast(1),
                                    (info.size.height * ratio).toInt().coerceAtLeast(1),
                                )
                            }
                        }
                        GifThumbState.DrawableReady(drawable)
                    } else {
                        @Suppress("DEPRECATION")
                        val movie = Movie.decodeFile(file.absolutePath)
                        if (movie != null && movie.width() > 0 && movie.height() > 0) {
                            GifThumbState.MovieReady(movie)
                        } else {
                            val bmp = BitmapFactory.decodeFile(file.absolutePath)
                                ?: error("Unable to decode GIF")
                            GifThumbState.BitmapReady(bmp.asImageBitmap())
                        }
                    }
                }
            }
            decoded.getOrElse { GifThumbState.Error }
        }
        if (finalState !is GifThumbState.Error) {
            GifThumbMemoryCache.put(gifUrl, finalState)
        }
        thumbState = finalState
    }

    when (val state = thumbState) {
        GifThumbState.Loading -> {
            Box(
                modifier = modifier,
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator(
                    color = accentColor,
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
        is GifThumbState.DrawableReady -> {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                DisposableEffect(state.drawable) {
                    onDispose {
                        (state.drawable as? AnimatedImageDrawable)?.stop()
                    }
                }
            }
            AndroidView(
                factory = { ctx ->
                    ImageView(ctx).apply {
                        scaleType = ImageView.ScaleType.CENTER_CROP
                        clipToOutline = true
                    }
                },
                update = { imageView ->
                    imageView.contentDescription = contentDescription
                    if (imageView.drawable !== state.drawable) {
                        imageView.setImageDrawable(state.drawable)
                    }
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                        (state.drawable as? AnimatedImageDrawable)?.let { anim ->
                            if (!anim.isRunning) anim.start()
                        }
                    }
                },
                onRelease = { imageView ->
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                        (imageView.drawable as? AnimatedImageDrawable)?.stop()
                    }
                    imageView.setImageDrawable(null)
                },
                modifier = modifier,
            )
        }
        is GifThumbState.MovieReady -> {
            Canvas(modifier = modifier) {
                @Suppress("DEPRECATION")
                val movie = state.movie
                val duration = movie.duration().takeIf { it > 0 } ?: 1000
                val relTime = ((sharedMovieTimeState.value * 1000f).toInt() % duration).coerceAtLeast(0)
                movie.setTime(relTime)
                val mw = movie.width().toFloat().coerceAtLeast(1f)
                val mh = movie.height().toFloat().coerceAtLeast(1f)
                val scale = maxOf(size.width / mw, size.height / mh)
                val dx = (size.width - mw * scale) * 0.5f
                val dy = (size.height - mh * scale) * 0.5f
                drawIntoCanvas { canvas ->
                    canvas.nativeCanvas.save()
                    canvas.nativeCanvas.clipRect(0f, 0f, size.width, size.height)
                    canvas.nativeCanvas.translate(dx, dy)
                    canvas.nativeCanvas.scale(scale, scale)
                    movie.draw(canvas.nativeCanvas, 0f, 0f)
                    canvas.nativeCanvas.restore()
                }
            }
        }
        is GifThumbState.BitmapReady -> {
            Image(
                bitmap = state.bitmap,
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = modifier,
            )
        }
        GifThumbState.Error -> {
            Box(
                modifier = modifier,
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Filled.GifBox,
                    contentDescription = contentDescription,
                    tint = fallbackColor,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}
