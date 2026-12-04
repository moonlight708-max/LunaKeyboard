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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.SpaceBar
import androidx.compose.material.icons.filled.Spellcheck
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AutoCorrectSensitivity
import com.example.data.KeyboardPreferences
import com.example.data.LunaSettingsRepository
import com.example.dictionary.SuggestionResult

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TypingTab(
    preferences: KeyboardPreferences,
    dictionaryLoaded: Boolean,
    learnedWords: List<String> = emptyList(),
    onInspectWord: (String) -> SuggestionResult,
    onAutoCorrectChange: (Boolean) -> Unit,
    onAutoCorrectSensitivityChange: (AutoCorrectSensitivity) -> Unit = {},
    onAutoCapChange: (Boolean) -> Unit,
    onDoubleSpacePeriodChange: (Boolean) -> Unit,
    onAutoSpaceAfterPunctuationChange: (Boolean) -> Unit = {},
    onSwipeBackspaceDeletesWordChange: (Boolean) -> Unit = {},
    onIncognitoModeChange: (Boolean) -> Unit = {},
    onAddCustomWord: (String) -> Unit,
    onRemoveCustomWord: (String) -> Unit,
    onClearLearnedWords: () -> Unit = {},
    onCustomSignatureChange: (String) -> Unit = {},
    onAddTextShortcut: (String, String) -> Unit = { _, _ -> },
    onRemoveTextShortcut: (String) -> Unit = {},
    onImportBackupJson: (String, (Boolean) -> Unit) -> Unit = { _, _ -> },
    onResetVisualDefaults: () -> Unit = {},
    onResetWordsTyped: () -> Unit = {},
) {
    val colorScheme = MaterialTheme.colorScheme
    var inspectorQuery by remember { mutableStateOf("helo") }
    var newCustomWord by remember { mutableStateOf("") }
    var signatureDraft by remember(preferences.customSignature) { mutableStateOf(preferences.customSignature) }
    var shortcutTrigger by remember { mutableStateOf("") }
    var shortcutPhrase by remember { mutableStateOf("") }

    val inspectionResult = remember(
        inspectorQuery,
        dictionaryLoaded,
        preferences.customWords,
        preferences.autoCorrectSensitivity,
    ) {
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

                // Auto-Correct Sensitivity Selector
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 34.dp, bottom = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Tune,
                            contentDescription = null,
                            tint = colorScheme.primary,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = "Correction Sensitivity",
                            style = MaterialTheme.typography.labelLarge,
                            color = colorScheme.onSurface,
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        listOf(
                            Triple(AutoCorrectSensitivity.STRICT, "Strict", "sensitivity_strict"),
                            Triple(AutoCorrectSensitivity.BALANCED, "Balanced", "sensitivity_balanced"),
                            Triple(AutoCorrectSensitivity.ULTRA_FORGIVING, "Ultra Forgiving", "sensitivity_ultra_forgiving"),
                        ).forEach { (mode, label, tag) ->
                            val selected = preferences.autoCorrectSensitivity == mode
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 42.dp)
                                    .clip(RoundedCornerShape(11.dp))
                                    .background(
                                        if (selected) colorScheme.primaryContainer else colorScheme.surfaceVariant
                                    )
                                    .border(
                                        width = if (selected) 1.5.dp else 1.dp,
                                        color = if (selected) colorScheme.primary else colorScheme.outline.copy(alpha = 0.35f),
                                        shape = RoundedCornerShape(11.dp),
                                    )
                                    .clickable { onAutoCorrectSensitivityChange(mode) }
                                    .padding(horizontal = 6.dp, vertical = 6.dp)
                                    .testTag(tag),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = label,
                                    fontSize = 11.5.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (selected) colorScheme.onPrimaryContainer else colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }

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
                    icon = Icons.Filled.SpaceBar,
                    title = "Auto-Space After Punctuation",
                    subtitle = "Automatically add a trailing space after , ! ? ; :",
                    checked = preferences.autoSpaceAfterPunctuation,
                    onCheckedChange = onAutoSpaceAfterPunctuationChange,
                    testTag = "switch_auto_space_punct",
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

                HorizontalDivider(color = colorScheme.outline.copy(alpha = 0.25f))

                // Auto-Learned Words Manager
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Auto-Learned Words (${learnedWords.size})",
                            style = MaterialTheme.typography.labelLarge,
                            color = colorScheme.onSurface,
                        )
                        Text(
                            text = "Learned automatically when keeping un-autocorrected words",
                            style = MaterialTheme.typography.bodySmall,
                            color = colorScheme.onSurfaceVariant,
                        )
                    }
                    if (learnedWords.isNotEmpty()) {
                        TextButton(
                            onClick = onClearLearnedWords,
                            modifier = Modifier.testTag("clear_learned_words_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.DeleteSweep,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(" Clear", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }

                if (learnedWords.isNotEmpty()) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        learnedWords.take(18).forEach { word ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(colorScheme.primaryContainer.copy(alpha = 0.45f))
                                    .padding(horizontal = 10.dp, vertical = 4.dp),
                            ) {
                                Text(
                                    text = word,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = colorScheme.onPrimaryContainer,
                                )
                            }
                        }
                    }
                }
            }
        }

        // Custom Signature & Quick Bio Card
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
                        imageVector = Icons.Filled.Badge,
                        contentDescription = null,
                        tint = colorScheme.primary,
                    )
                    Column {
                        Text(
                            text = "Custom Signature",
                            style = MaterialTheme.typography.titleMedium,
                            color = colorScheme.onSurface,
                        )
                        Text(
                            text = "Insert with 1 tap using \"Sign\" inside Text Tools",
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
                        value = signatureDraft,
                        onValueChange = { signatureDraft = it.take(120) },
                        placeholder = { Text("e.g. Sent from Luna Keyboard ✨") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("signature_input"),
                    )
                    Button(
                        onClick = { onCustomSignatureChange(signatureDraft) },
                        modifier = Modifier
                            .height(52.dp)
                            .testTag("save_signature_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = "Save signature",
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
        }

        // Typing Insights & Settings Backup Card
        TypingInsightsAndBackupCard(
            preferences = preferences,
            onImportBackupJson = onImportBackupJson,
            onResetVisualDefaults = onResetVisualDefaults,
            onResetWordsTyped = onResetWordsTyped,
        )
    }
}

@Composable
private fun TypingInsightsAndBackupCard(
    preferences: KeyboardPreferences,
    onImportBackupJson: (String, (Boolean) -> Unit) -> Unit,
    onResetVisualDefaults: () -> Unit,
    onResetWordsTyped: () -> Unit,
) {
    val colorScheme = MaterialTheme.colorScheme
    @Suppress("DEPRECATION")
    val clipboard = LocalClipboardManager.current
    var statusMessage by remember { mutableStateOf<String?>(null) }
    var showRestoreDialog by remember { mutableStateOf(false) }
    var restoreJsonInput by remember { mutableStateOf("") }
    var showResetConfirm by remember { mutableStateOf(false) }

    if (showRestoreDialog) {
        AlertDialog(
            onDismissRequest = { showRestoreDialog = false },
            title = { Text("Restore Keyboard Backup") },
            text = {
                OutlinedTextField(
                    value = restoreJsonInput,
                    onValueChange = { restoreJsonInput = it },
                    label = { Text("Paste Luna Backup JSON") },
                    minLines = 3,
                    maxLines = 5,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("backup_json_input"),
                )
            },
            dismissButton = {
                TextButton(onClick = { showRestoreDialog = false }) {
                    Text("Cancel")
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onImportBackupJson(restoreJsonInput) { ok ->
                            statusMessage = if (ok) {
                                "Backup restored cleanly!"
                            } else {
                                "Invalid backup JSON format."
                            }
                        }
                        showRestoreDialog = false
                    },
                    modifier = Modifier.testTag("confirm_restore_backup_button"),
                ) {
                    Text("Restore")
                }
            },
        )
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            title = { Text("Reset Studio Visuals?") },
            text = { Text("Restores default Starlight Prism theme, keycap geometry, and sound defaults.") },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) {
                    Text("Cancel")
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showResetConfirm = false
                        onResetVisualDefaults()
                        statusMessage = "Visual defaults restored."
                    },
                ) {
                    Text("Reset", color = colorScheme.error)
                }
            },
        )
    }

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
                    imageVector = Icons.Filled.Analytics,
                    contentDescription = null,
                    tint = colorScheme.primary,
                )
                Column {
                    Text(
                        text = "Typing Insights & Backup",
                        style = MaterialTheme.typography.titleMedium,
                        color = colorScheme.onSurface,
                    )
                    Text(
                        text = "Backup v4 includes themes, v2.2 Ultra tuning, favorites, signature & shortcuts",
                        style = MaterialTheme.typography.bodySmall,
                        color = colorScheme.onSurfaceVariant,
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                InsightMetricTile("${preferences.totalWordsTyped}", "Words Typed", Modifier.weight(1f))
                InsightMetricTile("${preferences.textShortcuts.size}", "Shortcuts", Modifier.weight(1f))
                InsightMetricTile("${preferences.customWords.size}", "Custom Words", Modifier.weight(1f))
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FilledTonalButton(
                    onClick = {
                        val json = LunaSettingsRepository.encodeBackupJson(preferences)
                        clipboard.setText(AnnotatedString(json))
                        statusMessage = "Copied backup JSON to clipboard!"
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("backup_copy_button"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.ContentCopy,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(" Copy Backup", style = MaterialTheme.typography.labelLarge)
                }

                OutlinedButton(
                    onClick = {
                        restoreJsonInput = ""
                        showRestoreDialog = true
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("backup_restore_button"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Restore,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(" Restore", style = MaterialTheme.typography.labelLarge)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TextButton(
                    onClick = {
                        onResetWordsTyped()
                        statusMessage = "Word counter reset to 0."
                    },
                    modifier = Modifier.testTag("reset_word_count_button"),
                ) {
                    Text("Reset Word Count", color = colorScheme.onSurfaceVariant)
                }

                TextButton(
                    onClick = { showResetConfirm = true },
                    modifier = Modifier.testTag("reset_defaults_button"),
                ) {
                    Text("Reset Studio Visuals", color = colorScheme.onSurfaceVariant)
                }
            }

            if (statusMessage != null) {
                Text(
                    text = statusMessage.orEmpty(),
                    style = MaterialTheme.typography.bodySmall,
                    color = colorScheme.primary,
                )
            }
        }
    }
}

@Composable
private fun InsightMetricTile(
    value: String,
    label: String,
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(colorScheme.surfaceVariant)
            .padding(vertical = 10.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = colorScheme.primary,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = colorScheme.onSurfaceVariant,
        )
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
