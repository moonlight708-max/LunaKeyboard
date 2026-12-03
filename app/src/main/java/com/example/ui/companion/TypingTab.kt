package com.example.ui.companion

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.SpaceBar
import androidx.compose.material.icons.filled.Spellcheck
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.KeyboardPreferences
import com.example.dictionary.SuggestionResult

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TypingTab(
    preferences: KeyboardPreferences,
    dictionaryLoaded: Boolean,
    onInspectWord: (String) -> SuggestionResult,
    onAutoCorrectChange: (Boolean) -> Unit,
    onAutoCapChange: (Boolean) -> Unit,
    onDoubleSpacePeriodChange: (Boolean) -> Unit,
    onSwipeBackspaceDeletesWordChange: (Boolean) -> Unit = {},
    onIncognitoModeChange: (Boolean) -> Unit = {},
    onAddCustomWord: (String) -> Unit,
    onRemoveCustomWord: (String) -> Unit,
    onAddTextShortcut: (String, String) -> Unit = { _, _ -> },
    onRemoveTextShortcut: (String) -> Unit = {},
) {
    val colorScheme = MaterialTheme.colorScheme
    var inspectorQuery by remember { mutableStateOf("helo") }
    var newCustomWord by remember { mutableStateOf("") }
    var shortcutTrigger by remember { mutableStateOf("") }
    var shortcutPhrase by remember { mutableStateOf("") }

    val inspectionResult = remember(inspectorQuery, dictionaryLoaded, preferences.customWords) {
        onInspectWord(inspectorQuery)
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Smart English Controls
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, colorScheme.outline.copy(alpha = 0.45f), RoundedCornerShape(22.dp))
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.AutoFixHigh,
                        contentDescription = null,
                        tint = colorScheme.primary,
                    )
                    Text(
                        text = "Smart English Typing",
                        style = MaterialTheme.typography.titleMedium,
                        color = colorScheme.onSurface,
                    )
                }

                PreferenceToggleItem(
                    icon = Icons.Filled.Spellcheck,
                    title = "English Auto-Correct",
                    subtitle = "Fix English typos on space or punctuation; tap Backspace to undo",
                    checked = preferences.autoCorrectEnabled,
                    onCheckedChange = onAutoCorrectChange,
                    testTag = "switch_autocorrect",
                )

                HorizontalDivider(color = colorScheme.outline.copy(alpha = 0.25f))

                PreferenceToggleItem(
                    icon = Icons.Filled.NightsStay,
                    title = "Auto-Capitalization",
                    subtitle = "Capitalize the first letter of new sentences",
                    checked = preferences.autoCapEnabled,
                    onCheckedChange = onAutoCapChange,
                    testTag = "switch_autocap",
                )

                HorizontalDivider(color = colorScheme.outline.copy(alpha = 0.25f))

                PreferenceToggleItem(
                    icon = Icons.Filled.SpaceBar,
                    title = "Double-Space Period",
                    subtitle = "Tap Space twice to insert a period and space",
                    checked = preferences.doubleSpacePeriod,
                    onCheckedChange = onDoubleSpacePeriodChange,
                    testTag = "switch_double_space",
                )

                HorizontalDivider(color = colorScheme.outline.copy(alpha = 0.25f))

                PreferenceToggleItem(
                    icon = Icons.AutoMirrored.Filled.Backspace,
                    title = "Swipe Backspace to Delete Word",
                    subtitle = "Swipe left across the Backspace key to erase a whole word",
                    checked = preferences.swipeBackspaceDeletesWord,
                    onCheckedChange = onSwipeBackspaceDeletesWordChange,
                    testTag = "switch_swipe_backspace_word",
                )

                HorizontalDivider(color = colorScheme.outline.copy(alpha = 0.25f))

                PreferenceToggleItem(
                    icon = Icons.Filled.VisibilityOff,
                    title = "Incognito Typing Mode",
                    subtitle = "Pause personal word learning and clipboard capture while active",
                    checked = preferences.incognitoMode,
                    onCheckedChange = onIncognitoModeChange,
                    testTag = "switch_incognito_mode",
                )
            }
        }

        // Live Autocorrect Inspector
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, colorScheme.outline.copy(alpha = 0.45f), RoundedCornerShape(22.dp))
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = "English Suggestion Inspector",
                    style = MaterialTheme.typography.titleMedium,
                    color = colorScheme.onSurface,
                )

                OutlinedTextField(
                    value = inspectorQuery,
                    onValueChange = { inspectorQuery = it },
                    label = { Text("Try an English word or typo") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("inspector_input"),
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    listOf("helo", "im", "dont", "tomorow", "becuase", "keyb").forEach { sample ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (inspectorQuery == sample) {
                                        colorScheme.primaryContainer
                                    } else {
                                        colorScheme.surfaceVariant
                                    }
                                )
                                .clickable { inspectorQuery = sample }
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                        ) {
                            Text(
                                text = sample,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (inspectorQuery == sample) {
                                    colorScheme.onPrimaryContainer
                                } else {
                                    colorScheme.onSurfaceVariant
                                },
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    inspectionResult.suggestions.forEach { item ->
                        val label = if (item.isRawKeep) "\"${item.text}\"" else item.text
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (item.isAutoCorrect) {
                                        colorScheme.primaryContainer
                                    } else {
                                        colorScheme.surfaceVariant
                                    }
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = if (item.isAutoCorrect) FontWeight.Bold else FontWeight.Medium,
                                color = if (item.isAutoCorrect) {
                                    colorScheme.onPrimaryContainer
                                } else {
                                    colorScheme.onSurfaceVariant
                                },
                            )
                        }
                    }
                }
            }
        }

        // Personal Text Shortcuts
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, colorScheme.outline.copy(alpha = 0.45f), RoundedCornerShape(22.dp))
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Bolt,
                        contentDescription = null,
                        tint = colorScheme.primary,
                    )
                    Column {
                        Text(
                            text = "Personal Text Shortcuts",
                            style = MaterialTheme.typography.titleMedium,
                            color = colorScheme.onSurface,
                        )
                        Text(
                            text = "Type a short trigger + Space to expand instantly (Backspace undoes)",
                            style = MaterialTheme.typography.bodySmall,
                            color = colorScheme.onSurfaceVariant,
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedTextField(
                        value = shortcutTrigger,
                        onValueChange = { value ->
                            shortcutTrigger = value.filter { !it.isWhitespace() }.take(16)
                        },
                        placeholder = { Text("gm") },
                        label = { Text("Trigger") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(0.36f)
                            .testTag("shortcut_trigger_input"),
                    )
                    OutlinedTextField(
                        value = shortcutPhrase,
                        onValueChange = { shortcutPhrase = it },
                        placeholder = { Text("Good morning!") },
                        label = { Text("Phrase") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(0.64f)
                            .testTag("shortcut_phrase_input"),
                    )
                    Button(
                        onClick = {
                            if (shortcutTrigger.isNotBlank() && shortcutPhrase.isNotBlank()) {
                                onAddTextShortcut(shortcutTrigger, shortcutPhrase)
                                shortcutTrigger = ""
                                shortcutPhrase = ""
                            }
                        },
                        modifier = Modifier
                            .height(52.dp)
                            .testTag("add_shortcut_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Add,
                            contentDescription = "Add shortcut",
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }

                val presetShortcuts = listOf(
                    "gm" to "Good morning!",
                    "omw" to "On my way!",
                    "ty" to "Thank you so much!",
                    "brb" to "Be right back!",
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    presetShortcuts.forEach { (trigger, phrase) ->
                        val exists = preferences.textShortcuts.containsKey(trigger)
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (exists) colorScheme.primaryContainer else colorScheme.surfaceVariant
                                )
                                .clickable {
                                    if (!exists) onAddTextShortcut(trigger, phrase)
                                }
                                .padding(horizontal = 10.dp, vertical = 7.dp),
                        ) {
                            Text(
                                text = if (exists) "✓ $trigger" else "+ $trigger → $phrase",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (exists) colorScheme.onPrimaryContainer else colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }

                if (preferences.textShortcuts.isEmpty()) {
                    Text(
                        text = "No text shortcuts saved yet. Tap a preset above or create your own.",
                        style = MaterialTheme.typography.bodySmall,
                        color = colorScheme.onSurfaceVariant,
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        preferences.textShortcuts.entries.sortedBy { it.key }.forEach { (trigger, expansion) ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(colorScheme.surfaceVariant)
                                    .padding(start = 12.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(colorScheme.primaryContainer)
                                        .padding(horizontal = 8.dp, vertical = 4.dp),
                                ) {
                                    Text(
                                        text = "⚡ $trigger",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = colorScheme.onPrimaryContainer,
                                    )
                                }
                                Text(
                                    text = expansion,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colorScheme.onSurface,
                                    modifier = Modifier.weight(1f),
                                )
                                IconButton(
                                    onClick = { onRemoveTextShortcut(trigger) },
                                    modifier = Modifier.size(48.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Close,
                                        contentDescription = "Remove shortcut $trigger",
                                        tint = colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Personal Vocabulary
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, colorScheme.outline.copy(alpha = 0.45f), RoundedCornerShape(22.dp))
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Book,
                        contentDescription = null,
                        tint = colorScheme.primary,
                    )
                    Column {
                        Text(
                            text = "Personal Vocabulary",
                            style = MaterialTheme.typography.titleMedium,
                            color = colorScheme.onSurface,
                        )
                        Text(
                            text = "Words added here will appear in suggestions and won't be overwritten",
                            style = MaterialTheme.typography.bodySmall,
                            color = colorScheme.onSurfaceVariant,
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedTextField(
                        value = newCustomWord,
                        onValueChange = { newCustomWord = it },
                        placeholder = { Text("Add a word (e.g. Luna)") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("custom_word_input"),
                    )
                    Button(
                        onClick = {
                            if (newCustomWord.isNotBlank()) {
                                onAddCustomWord(newCustomWord)
                                newCustomWord = ""
                            }
                        },
                        modifier = Modifier
                            .height(52.dp)
                            .testTag("add_custom_word_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Add,
                            contentDescription = "Add word",
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }

                if (preferences.customWords.isEmpty()) {
                    Text(
                        text = "No custom words added yet.",
                        style = MaterialTheme.typography.bodySmall,
                        color = colorScheme.onSurfaceVariant,
                    )
                } else {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        preferences.customWords.sorted().forEach { word ->
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(colorScheme.surfaceVariant)
                                    .padding(start = 12.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = word,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = colorScheme.onSurface,
                                )
                                IconButton(
                                    onClick = { onRemoveCustomWord(word) },
                                    modifier = Modifier.size(32.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Close,
                                        contentDescription = "Remove $word",
                                        tint = colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(16.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PreferenceToggleItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String,
) {
    val colorScheme = MaterialTheme.colorScheme

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = colorScheme.onSurfaceVariant,
            modifier = Modifier.size(22.dp),
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = colorScheme.onSurface,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = colorScheme.onSurfaceVariant,
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag),
        )
    }
}
