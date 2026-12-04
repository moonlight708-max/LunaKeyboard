package com.example.ime.model

import androidx.compose.runtime.Immutable

enum class KeyboardPage {
    QWERTY,
    SYMBOLS_PRIMARY,
    SYMBOLS_SECONDARY,
    EMOJI,
    GIF,
    CLIPBOARD,
    TEXT_TOOLS,
}

enum class TextEditAction {
    SELECT_ALL,
    COPY,
    CUT,
    PASTE,
    CURSOR_UP,
    CURSOR_DOWN,
    CURSOR_HOME,
    CURSOR_END,
    CASE_UPPER,
    CASE_LOWER,
    CASE_TITLE,
    INSERT_DATE,
    INSERT_TIME,
    WRAP_QUOTES,
    WRAP_PARENS,
    DUPLICATE_LINE,
    UNDO,
    REDO,
    CASE_CYCLE,
    INSERT_SIGNATURE,
}

enum class ShiftState {
    OFF,
    ON_SINGLE,
    CAPS_LOCK,
}

enum class ImeActionType {
    ENTER,
    GO,
    SEARCH,
    SEND,
    NEXT,
    DONE,
}

enum class SpecialKeyType {
    SHIFT,
    BACKSPACE,
    SYMBOLS_PRIMARY,
    SYMBOLS_SECONDARY,
    ABC,
    EMOJI,
    GLOBE,
    SPACE,
    ENTER,
}

@Immutable
sealed interface KeySpec {
    val weight: Float

    @Immutable
    data class CharKey(
        val id: String,
        val primary: String,
        val shiftLabel: String = primary.uppercase(),
        val hint: String? = null,
        val longPressChars: List<String> = emptyList(),
        override val weight: Float = 1f,
    ) : KeySpec

    @Immutable
    data class ActionKey(
        val id: String,
        val type: SpecialKeyType,
        val label: String = "",
        override val weight: Float = 1.5f,
    ) : KeySpec
}
