package com.example.ui.companion

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Dialpad
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SpaceBar
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.outlined.Circle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.KeyboardPreferences
import com.example.data.LunaThemeMode
import kotlin.math.roundToInt

@Composable
fun LunaCompanionScreen(
    preferences: KeyboardPreferences,
    imeStatus: ImeActivationStatus,
    sandboxText: String,
    onOpenImeSettings: () -> Unit,
    onShowImePicker: () -> Unit,
    onSandboxTextChange: (String) -> Unit,
    onClearSandbox: () -> Unit,
    onThemeModeChange: (LunaThemeMode) -> Unit,
    onShowNumberRowChange: (Boolean) -> Unit,
    onAutoCorrectChange: (Boolean) -> Unit,
    onAutoCapChange: (Boolean) -> Unit,
    onDoubleSpacePeriodChange: (Boolean) -> Unit,
    onKeyPopupChange: (Boolean) -> Unit,
    onHapticEnabledChange: (Boolean) -> Unit,
    onHapticStrengthChange: (Int) -> Unit,
) {
    val colorScheme = MaterialTheme.colorScheme
    val scrollState = rememberScrollState()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 640.dp)
                    .verticalScroll(scrollState)
                    .padding(horizontal = 16.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                HeroHeaderCard(imeStatus = imeStatus)

                SetupChecklistCard(
                    imeStatus = imeStatus,
                    onOpenImeSettings = onOpenImeSettings,
                    onShowImePicker = onShowImePicker,
                )

                LiveTestSandboxCard(
                    sandboxText = sandboxText,
                    onSandboxTextChange = onSandboxTextChange,
                    onClearSandbox = onClearSandbox,
                )

                ThemeSelectorCard(
                    selectedMode = preferences.themeMode,
                    onThemeModeChange = onThemeModeChange,
                )

                PreferencesCard(
                    preferences = preferences,
                    onShowNumberRowChange = onShowNumberRowChange,
                    onAutoCorrectChange = onAutoCorrectChange,
                    onAutoCapChange = onAutoCapChange,
                    onDoubleSpacePeriodChange = onDoubleSpacePeriodChange,
                    onKeyPopupChange = onKeyPopupChange,
                    onHapticEnabledChange = onHapticEnabledChange,
                    onHapticStrengthChange = onHapticStrengthChange,
                )

                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun HeroHeaderCard(imeStatus: ImeActivationStatus) {
    val colorScheme = MaterialTheme.colorScheme
    val gradient = Brush.linearGradient(
        colors = listOf(
            colorScheme.primaryContainer,
            colorScheme.surfaceVariant,
        )
    )

    val statusText = when {
        imeStatus.isEnabled && imeStatus.isSelectedAsDefault -> stringResource(R.string.status_ready)
        imeStatus.isEnabled -> stringResource(R.string.status_enabled_only)
        else -> stringResource(R.string.status_not_enabled)
    }

    val statusColor = when {
        imeStatus.isEnabled && imeStatus.isSelectedAsDefault -> Color(0xFF22C55E)
        imeStatus.isEnabled -> colorScheme.primary
        else -> colorScheme.secondary
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(gradient)
                .border(1.dp, colorScheme.outline.copy(alpha = 0.45f), RoundedCornerShape(24.dp))
                .padding(20.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Image(
                    painter = painterResource(id = R.drawable.luna_keyboard_icon_1796102144532),
                    contentDescription = stringResource(R.string.cd_app_icon),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(64.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .border(1.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(18.dp)),
                )

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.headlineSmall,
                        color = colorScheme.onSurface,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = stringResource(R.string.app_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = colorScheme.onSurfaceVariant,
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(colorScheme.surface.copy(alpha = 0.72f))
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(statusColor),
                        )
                        Text(
                            text = statusText,
                            style = MaterialTheme.typography.labelMedium,
                            color = colorScheme.onSurface,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SetupChecklistCard(
    imeStatus: ImeActivationStatus,
    onOpenImeSettings: () -> Unit,
    onShowImePicker: () -> Unit,
) {
    val colorScheme = MaterialTheme.colorScheme

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.Keyboard,
                    contentDescription = null,
                    tint = colorScheme.primary,
                )
                Text(
                    text = stringResource(R.string.setup_card_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = colorScheme.onSurface,
                )
            }

            SetupStepRow(
                title = stringResource(R.string.setup_step_1_title),
                description = stringResource(R.string.setup_step_1_desc),
                actionLabel = if (imeStatus.isEnabled) {
                    stringResource(R.string.setup_step_1_done)
                } else {
                    stringResource(R.string.setup_step_1_action)
                },
                isCompleted = imeStatus.isEnabled,
                onClick = onOpenImeSettings,
                testTag = "enable_keyboard_button",
            )

            HorizontalDivider(color = colorScheme.outline.copy(alpha = 0.35f))

            SetupStepRow(
                title = stringResource(R.string.setup_step_2_title),
                description = stringResource(R.string.setup_step_2_desc),
                actionLabel = if (imeStatus.isSelectedAsDefault) {
                    stringResource(R.string.setup_step_2_done)
                } else {
                    stringResource(R.string.setup_step_2_action)
                },
                isCompleted = imeStatus.isSelectedAsDefault,
                onClick = onShowImePicker,
                testTag = "select_keyboard_button",
            )
        }
    }
}

@Composable
private fun SetupStepRow(
    title: String,
    description: String,
    actionLabel: String,
    isCompleted: Boolean,
    onClick: () -> Unit,
    testTag: String,
) {
    val colorScheme = MaterialTheme.colorScheme

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Icon(
            imageVector = if (isCompleted) Icons.Filled.CheckCircle else Icons.Outlined.Circle,
            contentDescription = null,
            tint = if (isCompleted) Color(0xFF22C55E) else colorScheme.onSurfaceVariant,
            modifier = Modifier.size(24.dp),
        )

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold,
                color = colorScheme.onSurface,
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = colorScheme.onSurfaceVariant,
            )
        }

        if (isCompleted) {
            FilledTonalButton(
                onClick = onClick,
                modifier = Modifier
                    .height(48.dp)
                    .testTag(testTag),
            ) {
                Text(actionLabel)
            }
        } else {
            Button(
                onClick = onClick,
                colors = ButtonDefaults.buttonColors(
                    containerColor = colorScheme.primary,
                    contentColor = colorScheme.onPrimary,
                ),
                modifier = Modifier
                    .height(48.dp)
                    .testTag(testTag),
            ) {
                Text(actionLabel)
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}

@Composable
private fun LiveTestSandboxCard(
    sandboxText: String,
    onSandboxTextChange: (String) -> Unit,
    onClearSandbox: () -> Unit,
) {
    val colorScheme = MaterialTheme.colorScheme

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.TextFields,
                        contentDescription = null,
                        tint = colorScheme.primary,
                    )
                    Text(
                        text = stringResource(R.string.sandbox_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = colorScheme.onSurface,
                    )
                }

                if (sandboxText.isNotEmpty()) {
                    IconButton(
                        onClick = onClearSandbox,
                        modifier = Modifier.testTag("clear_sandbox_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Clear,
                            contentDescription = stringResource(R.string.sandbox_clear),
                            tint = colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            OutlinedTextField(
                value = sandboxText,
                onValueChange = onSandboxTextChange,
                placeholder = {
                    Text(
                        text = stringResource(R.string.sandbox_placeholder),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                },
                minLines = 3,
                maxLines = 5,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("test_typing_field"),
            )
        }
    }
}

@Composable
private fun ThemeSelectorCard(
    selectedMode: LunaThemeMode,
    onThemeModeChange: (LunaThemeMode) -> Unit,
) {
    val colorScheme = MaterialTheme.colorScheme

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.Palette,
                    contentDescription = null,
                    tint = colorScheme.primary,
                )
                Column {
                    Text(
                        text = "Luna Theme",
                        style = MaterialTheme.typography.titleMedium,
                        color = colorScheme.onSurface,
                    )
                    Text(
                        text = "Automatically adapts between Midnight Dark and Lunar Daylight",
                        style = MaterialTheme.typography.bodySmall,
                        color = colorScheme.onSurfaceVariant,
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ThemeOptionChip(
                    label = "Auto",
                    selected = selectedMode == LunaThemeMode.AUTO,
                    onClick = { onThemeModeChange(LunaThemeMode.AUTO) },
                    testTag = "theme_auto",
                    modifier = Modifier.weight(1f),
                )
                ThemeOptionChip(
                    label = "Midnight",
                    selected = selectedMode == LunaThemeMode.DARK,
                    onClick = { onThemeModeChange(LunaThemeMode.DARK) },
                    testTag = "theme_dark",
                    modifier = Modifier.weight(1f),
                )
                ThemeOptionChip(
                    label = "Daylight",
                    selected = selectedMode == LunaThemeMode.LIGHT,
                    onClick = { onThemeModeChange(LunaThemeMode.LIGHT) },
                    testTag = "theme_light",
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun ThemeOptionChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme

    Box(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(
                if (selected) colorScheme.primaryContainer else colorScheme.surfaceVariant
            )
            .border(
                width = if (selected) 1.5.dp else 1.dp,
                color = if (selected) colorScheme.primary else colorScheme.outline.copy(alpha = 0.4f),
                shape = RoundedCornerShape(14.dp),
            )
            .clickable(onClick = onClick)
            .testTag(testTag),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) colorScheme.onPrimaryContainer else colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun PreferencesCard(
    preferences: KeyboardPreferences,
    onShowNumberRowChange: (Boolean) -> Unit,
    onAutoCorrectChange: (Boolean) -> Unit,
    onAutoCapChange: (Boolean) -> Unit,
    onDoubleSpacePeriodChange: (Boolean) -> Unit,
    onKeyPopupChange: (Boolean) -> Unit,
    onHapticEnabledChange: (Boolean) -> Unit,
    onHapticStrengthChange: (Int) -> Unit,
) {
    val colorScheme = MaterialTheme.colorScheme

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.Settings,
                    contentDescription = null,
                    tint = colorScheme.primary,
                )
                Text(
                    text = stringResource(R.string.settings_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = colorScheme.onSurface,
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            PreferenceSwitchRow(
                icon = Icons.Filled.Dialpad,
                title = "Top Number Row",
                subtitle = "Always show digits 1–0 above the QWERTY keys",
                checked = preferences.showNumberRow,
                onCheckedChange = onShowNumberRowChange,
                testTag = "switch_number_row",
            )

            HorizontalDivider(color = colorScheme.outline.copy(alpha = 0.25f))

            PreferenceSwitchRow(
                icon = Icons.Filled.AutoFixHigh,
                title = "English Auto-Correct",
                subtitle = "Automatically fix English typos on space or punctuation",
                checked = preferences.autoCorrectEnabled,
                onCheckedChange = onAutoCorrectChange,
                testTag = "switch_autocorrect",
            )

            HorizontalDivider(color = colorScheme.outline.copy(alpha = 0.25f))

            PreferenceSwitchRow(
                icon = Icons.Filled.NightsStay,
                title = "Auto-Capitalization",
                subtitle = "Capitalize the first letter of each sentence",
                checked = preferences.autoCapEnabled,
                onCheckedChange = onAutoCapChange,
                testTag = "switch_autocap",
            )

            HorizontalDivider(color = colorScheme.outline.copy(alpha = 0.25f))

            PreferenceSwitchRow(
                icon = Icons.Filled.SpaceBar,
                title = "Double-Space Period",
                subtitle = "Tap Space twice to insert a period and space",
                checked = preferences.doubleSpacePeriod,
                onCheckedChange = onDoubleSpacePeriodChange,
                testTag = "switch_double_space",
            )

            HorizontalDivider(color = colorScheme.outline.copy(alpha = 0.25f))

            PreferenceSwitchRow(
                icon = Icons.Filled.TouchApp,
                title = "Key Preview Popup",
                subtitle = "Show magnified character bubble above pressed keys",
                checked = preferences.keyPopupEnabled,
                onCheckedChange = onKeyPopupChange,
                testTag = "switch_key_popup",
            )

            HorizontalDivider(color = colorScheme.outline.copy(alpha = 0.25f))

            PreferenceSwitchRow(
                icon = Icons.Filled.Vibration,
                title = "Haptic Vibration",
                subtitle = "Subtle tactile feedback on every key press",
                checked = preferences.hapticEnabled,
                onCheckedChange = onHapticEnabledChange,
                testTag = "switch_haptic",
            )

            AnimatedVisibility(visible = preferences.hapticEnabled) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 36.dp, top = 4.dp, end = 4.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = "Vibration Strength",
                            style = MaterialTheme.typography.bodySmall,
                            color = colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = "${preferences.hapticStrengthMs} ms",
                            style = MaterialTheme.typography.labelMedium,
                            color = colorScheme.primary,
                        )
                    }
                    Slider(
                        value = preferences.hapticStrengthMs.toFloat(),
                        onValueChange = { onHapticStrengthChange(it.roundToInt()) },
                        valueRange = 8f..40f,
                        modifier = Modifier.testTag("slider_haptic_strength"),
                    )
                }
            }
        }
    }
}

@Composable
private fun PreferenceSwitchRow(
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
