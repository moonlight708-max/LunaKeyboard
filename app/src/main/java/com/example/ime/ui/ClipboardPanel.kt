package com.example.ime.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.LocalLunaHintFontFamily
import com.example.ui.theme.LocalLunaKeyFontFamily
import com.example.ui.theme.LocalLunaKeyboardColors
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private sealed interface ClipboardDeletePrompt {
    data class SingleItem(val text: String) : ClipboardDeletePrompt
    data object ClearAll : ClipboardDeletePrompt
}

private val URL_EXTRACT_REGEX = Regex("https?://\\S+")

@Composable
fun ClipboardPanel(
    items: List<String>,
    pinnedClips: Set<String> = emptySet(),
    heightScale: Float = 1.0f,
    onClipSelected: (String) -> Unit,
    onTogglePinClip: (String) -> Unit = {},
    onDeleteClip: (String) -> Unit,
    onClearAll: () -> Unit,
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
    var pendingDeletePrompt by remember { mutableStateOf<ClipboardDeletePrompt?>(null) }
    var activeFilter by remember { mutableStateOf("ALL") }
    var privacyBlurEnabled by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(colors.deckBackground),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp),
        ) {
            // Header row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.ContentPaste,
                        contentDescription = null,
                        tint = colors.accentKeyBackground,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = "Clipboard",
                        color = colors.keyText,
                        fontFamily = keyFont,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                    )
                    if (pinnedClips.isNotEmpty()) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(colors.accentKeyBackground.copy(alpha = 0.22f))
                                .padding(horizontal = 7.dp, vertical = 2.dp)
                                .testTag("clipboard_pinned_badge"),
                        ) {
                            Text(
                                text = "${pinnedClips.size} pinned",
                                color = colors.accentKeyBackground,
                                fontFamily = hintFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp,
                            )
                        }
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (items.isNotEmpty()) {
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(
                                    if (privacyBlurEnabled) colors.accentKeyBackground else colors.modifierKeyBackground
                                )
                                .border(0.75.dp, rimBorder, RoundedCornerShape(50))
                                .clickable {
                                    onTapFeedback()
                                    privacyBlurEnabled = !privacyBlurEnabled
                                }
                                .padding(horizontal = 9.dp, vertical = 5.dp)
                                .testTag("clipboard_privacy_toggle"),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = if (privacyBlurEnabled) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                contentDescription = "Toggle clipboard privacy blur",
                                tint = if (privacyBlurEnabled) colors.accentKeyText else colors.modifierKeyText,
                                modifier = Modifier.size(13.dp),
                            )
                            Text(
                                text = if (privacyBlurEnabled) "Hidden" else "Mask",
                                color = if (privacyBlurEnabled) colors.accentKeyText else colors.modifierKeyText,
                                fontFamily = hintFont,
                                fontWeight = FontWeight.Medium,
                                fontSize = 11.sp,
                            )
                        }
                    }

                    val hasUnpinned = items.any { it !in pinnedClips }
                    if (hasUnpinned) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(colors.modifierKeyBackground)
                                .border(0.75.dp, rimBorder, RoundedCornerShape(50))
                                .clickable {
                                    onTapFeedback()
                                    pendingDeletePrompt = ClipboardDeletePrompt.ClearAll
                                }
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                                .testTag("clipboard_clear_all_button"),
                        ) {
                            Text(
                                text = if (pinnedClips.isEmpty()) "Clear all" else "Clear unpinned",
                                color = colors.modifierKeyText,
                                fontFamily = hintFont,
                                fontWeight = FontWeight.Medium,
                                fontSize = 11.5.sp,
                            )
                        }
                    }
                }
            }

            // Smart Clipboard Filter Chips
            if (items.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 3.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    listOf(
                        "ALL" to "All",
                        "PINNED" to "Pinned",
                        "LINKS" to "Links",
                        "NUMBERS" to "Numbers",
                    ).forEach { (id, label) ->
                        val selected = activeFilter == id
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(
                                    if (selected) colors.accentKeyBackground else colors.modifierKeyBackground
                                )
                                .border(
                                    width = 0.75.dp,
                                    color = if (selected) Color.White.copy(alpha = 0.28f) else rimBorder,
                                    shape = RoundedCornerShape(50),
                                )
                                .clickable {
                                    onTapFeedback()
                                    activeFilter = id
                                }
                                .padding(horizontal = 11.dp, vertical = 4.dp)
                                .testTag("clipboard_filter_${id.lowercase()}"),
                        ) {
                            Text(
                                text = label,
                                color = if (selected) colors.accentKeyText else colors.modifierKeyText,
                                fontFamily = hintFont,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 11.sp,
                            )
                        }
                    }
                }
            }

            // Clipboard List
            val listHeight = 164.dp * heightScale.coerceIn(0.80f, 1.25f)
            val filteredItems = remember(items, pinnedClips, activeFilter) {
                val base = items.filter { it in pinnedClips } + items.filter { it !in pinnedClips }
                when (activeFilter) {
                    "PINNED" -> base.filter { it in pinnedClips }
                    "LINKS" -> base.filter { it.contains("http://", true) || it.contains("https://", true) || it.contains("www.", true) }
                    "NUMBERS" -> base.filter { clip -> clip.any { it.isDigit() } }
                    else -> base
                }
            }
            if (filteredItems.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(listHeight)
                        .padding(horizontal = 24.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ContentPaste,
                            contentDescription = null,
                            tint = colors.keyHintText,
                            modifier = Modifier.size(28.dp),
                        )
                        Text(
                            text = if (items.isEmpty()) "Clipboard is empty" else "No matching clips",
                            color = colors.keyText,
                            fontFamily = keyFont,
                            fontWeight = FontWeight.Medium,
                            fontSize = 14.sp,
                        )
                        Text(
                            text = if (items.isEmpty()) {
                                "Copy any text to save it here for 1-tap pasting."
                            } else {
                                "Switch filter above to view your other saved clips."
                            },
                            color = colors.keyHintText,
                            fontFamily = hintFont,
                            fontSize = 12.sp,
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(listHeight)
                        .padding(horizontal = 8.dp),
                    contentPadding = PaddingValues(vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    items(filteredItems, key = { it }) { clip ->
                        val isPinned = clip in pinnedClips
                        val extractedUrl = remember(clip) { URL_EXTRACT_REGEX.find(clip)?.value }
                        val clipTypeTag = when {
                            extractedUrl != null || clip.contains("www.", true) -> "LINK"
                            clip.any { it.isDigit() } -> "NUM"
                            else -> "CLIP"
                        }
                        val displayClipText = if (privacyBlurEnabled) {
                            "•••• •••• (${clip.length} chars)"
                        } else {
                            clip
                        }
                        val quickTransformAction: Pair<String, String>? = when {
                            privacyBlurEnabled -> null
                            extractedUrl != null && extractedUrl != clip -> "URL" to extractedUrl
                            clip != clip.trim() -> "Trim" to clip.trim()
                            clip.any { it.isLowerCase() } -> "UPPER" to clip.uppercase()
                            else -> null
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(colors.keyBackground)
                                .border(
                                    width = if (isPinned) 1.dp else 0.75.dp,
                                    color = if (isPinned) colors.accentKeyBackground.copy(alpha = 0.65f) else rimBorder,
                                    shape = RoundedCornerShape(16.dp),
                                )
                                .clickable {
                                    onTapFeedback()
                                    onClipSelected(clip)
                                }
                                .padding(start = 10.dp, end = 4.dp, top = 7.dp, bottom = 7.dp)
                                .testTag("clipboard_item"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(colors.suggestionPillBackground)
                                    .padding(horizontal = 5.dp, vertical = 2.dp),
                            ) {
                                Text(
                                    text = clipTypeTag,
                                    color = colors.accentKeyBackground,
                                    fontFamily = hintFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 9.sp,
                                )
                            }
                            Text(
                                text = displayClipText,
                                color = colors.keyText,
                                fontFamily = hintFont,
                                fontSize = 12.5.sp,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f),
                            )
                            if (quickTransformAction != null) {
                                val (transformLabel, transformedValue) = quickTransformAction
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .background(colors.modifierKeyBackground)
                                        .border(0.75.dp, rimBorder, RoundedCornerShape(50))
                                        .clickable {
                                            onTapFeedback()
                                            onClipSelected(transformedValue)
                                        }
                                        .padding(horizontal = 7.dp, vertical = 3.dp),
                                ) {
                                    Text(
                                        text = transformLabel,
                                        color = colors.modifierKeyText,
                                        fontFamily = hintFont,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 9.5.sp,
                                        maxLines = 1,
                                    )
                                }
                            }
                            IconButton(
                                onClick = {
                                    onTapFeedback()
                                    onTogglePinClip(clip)
                                },
                                modifier = Modifier
                                    .size(34.dp)
                                    .testTag("clipboard_pin_item_button"),
                            ) {
                                Icon(
                                    imageVector = if (isPinned) Icons.Filled.PushPin else Icons.Outlined.PushPin,
                                    contentDescription = if (isPinned) "Unpin clip" else "Pin clip",
                                    tint = if (isPinned) colors.accentKeyBackground else colors.keyHintText,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                            IconButton(
                                onClick = {
                                    onTapFeedback()
                                    pendingDeletePrompt = ClipboardDeletePrompt.SingleItem(clip)
                                },
                                modifier = Modifier
                                    .size(34.dp)
                                    .testTag("clipboard_delete_item_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.DeleteOutline,
                                    contentDescription = "Delete clip",
                                    tint = colors.keyHintText,
                                    modifier = Modifier.size(17.dp),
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
                        .testTag("clipboard_abc_button"),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "ABC",
                        color = colors.modifierKeyText,
                        fontFamily = keyFont,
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
                        .testTag("clipboard_backspace_button"),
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

        // In-panel confirmation overlay when deleting text from clipboard
        val prompt = pendingDeletePrompt
        if (prompt != null) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(Color.Black.copy(alpha = 0.52f))
                    .clickable(enabled = false) {},
                contentAlignment = Alignment.Center,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth(0.86f)
                        .clip(RoundedCornerShape(22.dp))
                        .background(colors.popupBackground)
                        .border(1.dp, colors.popupBorder, RoundedCornerShape(22.dp))
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(
                        text = if (prompt is ClipboardDeletePrompt.ClearAll) {
                            "Clear all clipboard items?"
                        } else {
                            "Delete this copied text?"
                        },
                        color = colors.popupText,
                        fontFamily = keyFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                    )
                    Text(
                        text = if (prompt is ClipboardDeletePrompt.SingleItem) {
                            "\"${prompt.text.take(60)}${if (prompt.text.length > 60) "…" else ""}\""
                        } else {
                            "Are you sure you want to remove all saved clipboard items?"
                        },
                        color = colors.keyHintText,
                        fontFamily = hintFont,
                        fontSize = 13.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        OutlinedButton(
                            onClick = {
                                onTapFeedback()
                                pendingDeletePrompt = null
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(42.dp)
                                .testTag("clipboard_cancel_delete_button"),
                        ) {
                            Text("Cancel", color = colors.popupText)
                        }
                        Button(
                            onClick = {
                                onTapFeedback()
                                when (prompt) {
                                    is ClipboardDeletePrompt.SingleItem -> onDeleteClip(prompt.text)
                                    ClipboardDeletePrompt.ClearAll -> onClearAll()
                                }
                                pendingDeletePrompt = null
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFFEF4444),
                                contentColor = Color.White,
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(42.dp)
                                .testTag("clipboard_confirm_delete_button"),
                        ) {
                            Text("Delete")
                        }
                    }
                }
            }
        }
    }
}
