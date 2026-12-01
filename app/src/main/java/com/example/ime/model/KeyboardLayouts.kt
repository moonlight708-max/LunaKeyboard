package com.example.ime.model

object KeyboardLayouts {

    val numberRow: List<KeySpec> = listOf(
        KeySpec.CharKey("num_1", "1", "1", longPressChars = listOf("¹", "½", "⅓", "¼", "⅛")),
        KeySpec.CharKey("num_2", "2", "2", longPressChars = listOf("²", "⅔")),
        KeySpec.CharKey("num_3", "3", "3", longPressChars = listOf("³", "¾", "⅜")),
        KeySpec.CharKey("num_4", "4", "4", longPressChars = listOf("⁴")),
        KeySpec.CharKey("num_5", "5", "5", longPressChars = listOf("⁵", "⅝")),
        KeySpec.CharKey("num_6", "6", "6", longPressChars = listOf("⁶")),
        KeySpec.CharKey("num_7", "7", "7", longPressChars = listOf("⁷", "⅞")),
        KeySpec.CharKey("num_8", "8", "8", longPressChars = listOf("⁸")),
        KeySpec.CharKey("num_9", "9", "9", longPressChars = listOf("⁹")),
        KeySpec.CharKey("num_0", "0", "0", longPressChars = listOf("⁰", "°", "∅")),
    )

    private val qwertyRow1WithNumberRow: List<KeySpec> = listOf(
        KeySpec.CharKey("q", "q", "Q", hint = "@", longPressChars = listOf("@", "1")),
        KeySpec.CharKey("w", "w", "W", hint = "~", longPressChars = listOf("~", "2")),
        KeySpec.CharKey("e", "e", "E", hint = "é", longPressChars = listOf("é", "è", "ê", "ë", "€", "3")),
        KeySpec.CharKey("r", "r", "R", hint = "®", longPressChars = listOf("®", "4")),
        KeySpec.CharKey("t", "t", "T", hint = "™", longPressChars = listOf("™", "5")),
        KeySpec.CharKey("y", "y", "Y", hint = "¥", longPressChars = listOf("¥", "6")),
        KeySpec.CharKey("u", "u", "U", hint = "ú", longPressChars = listOf("ú", "ü", "û", "ù", "7")),
        KeySpec.CharKey("i", "i", "I", hint = "í", longPressChars = listOf("í", "î", "ï", "ì", "8")),
        KeySpec.CharKey("o", "o", "O", hint = "ó", longPressChars = listOf("ó", "ö", "ô", "ò", "ø", "9")),
        KeySpec.CharKey("p", "p", "P", hint = "π", longPressChars = listOf("π", "0")),
    )

    private val qwertyRow1Compact: List<KeySpec> = listOf(
        KeySpec.CharKey("q", "q", "Q", hint = "1", longPressChars = listOf("1", "@")),
        KeySpec.CharKey("w", "w", "W", hint = "2", longPressChars = listOf("2", "~")),
        KeySpec.CharKey("e", "e", "E", hint = "3", longPressChars = listOf("3", "é", "è", "ê", "ë", "€")),
        KeySpec.CharKey("r", "r", "R", hint = "4", longPressChars = listOf("4", "®")),
        KeySpec.CharKey("t", "t", "T", hint = "5", longPressChars = listOf("5", "™")),
        KeySpec.CharKey("y", "y", "Y", hint = "6", longPressChars = listOf("6", "¥")),
        KeySpec.CharKey("u", "u", "U", hint = "7", longPressChars = listOf("7", "ú", "ü", "û", "ù")),
        KeySpec.CharKey("i", "i", "I", hint = "8", longPressChars = listOf("8", "í", "î", "ï", "ì")),
        KeySpec.CharKey("o", "o", "O", hint = "9", longPressChars = listOf("9", "ó", "ö", "ô", "ò", "ø")),
        KeySpec.CharKey("p", "p", "P", hint = "0", longPressChars = listOf("0", "π")),
    )

    private val qwertyRow2: List<KeySpec> = listOf(
        KeySpec.CharKey("a", "a", "A", hint = "@", longPressChars = listOf("@", "á", "à", "â", "ä", "æ")),
        KeySpec.CharKey("s", "s", "S", hint = "#", longPressChars = listOf("#", "ß", "$")),
        KeySpec.CharKey("d", "d", "D", hint = "$", longPressChars = listOf("$", "°")),
        KeySpec.CharKey("f", "f", "F", hint = "%", longPressChars = listOf("%", "_")),
        KeySpec.CharKey("g", "g", "G", hint = "&", longPressChars = listOf("&")),
        KeySpec.CharKey("h", "h", "H", hint = "-", longPressChars = listOf("-", "—")),
        KeySpec.CharKey("j", "j", "J", hint = "+", longPressChars = listOf("+", "±")),
        KeySpec.CharKey("k", "k", "K", hint = "(", longPressChars = listOf("(", "[")),
        KeySpec.CharKey("l", "l", "L", hint = ")", longPressChars = listOf(")", "]")),
    )

    private val qwertyRow3: List<KeySpec> = listOf(
        KeySpec.ActionKey("shift", SpecialKeyType.SHIFT, weight = 1.45f),
        KeySpec.CharKey("z", "z", "Z", hint = "*", longPressChars = listOf("*")),
        KeySpec.CharKey("x", "x", "X", hint = "\"", longPressChars = listOf("\"")),
        KeySpec.CharKey("c", "c", "C", hint = "'", longPressChars = listOf("'", "ç", "©")),
        KeySpec.CharKey("v", "v", "V", hint = ":", longPressChars = listOf(":")),
        KeySpec.CharKey("b", "b", "B", hint = ";", longPressChars = listOf(";")),
        KeySpec.CharKey("n", "n", "N", hint = "!", longPressChars = listOf("!", "ñ")),
        KeySpec.CharKey("m", "m", "M", hint = "?", longPressChars = listOf("?")),
        KeySpec.ActionKey("backspace", SpecialKeyType.BACKSPACE, weight = 1.45f),
    )

    fun qwertyRows(
        showNumberRow: Boolean,
        showGlobeKey: Boolean,
    ): List<List<KeySpec>> {
        val bottomRow = buildList {
            add(KeySpec.ActionKey("sym", SpecialKeyType.SYMBOLS_PRIMARY, label = "?123", weight = 1.35f))
            add(KeySpec.CharKey("comma", ",", ",", longPressChars = listOf(",", ";", ":", "'", "\""), weight = 0.9f))
            if (showGlobeKey) {
                add(KeySpec.ActionKey("globe", SpecialKeyType.GLOBE, weight = 0.95f))
            } else {
                add(KeySpec.ActionKey("emoji", SpecialKeyType.EMOJI, weight = 0.95f))
            }
            add(KeySpec.ActionKey("space", SpecialKeyType.SPACE, label = "English", weight = if (showGlobeKey) 4.1f else 4.2f))
            add(
                KeySpec.CharKey(
                    id = "period",
                    primary = ".",
                    shiftLabel = ".",
                    hint = "…",
                    longPressChars = listOf(".", ",", "?", "!", "'", "\"", ":", ";", "-", "/", "@", "(", ")"),
                    weight = 0.95f,
                )
            )
            add(KeySpec.ActionKey("enter", SpecialKeyType.ENTER, weight = 1.45f))
        }

        return buildList {
            if (showNumberRow) add(numberRow)
            add(if (showNumberRow) qwertyRow1WithNumberRow else qwertyRow1Compact)
            add(qwertyRow2)
            add(qwertyRow3)
            add(bottomRow)
        }
    }

    val symbolsPrimaryRows: List<List<KeySpec>> = listOf(
        numberRow,
        listOf(
            KeySpec.CharKey("at", "@", "@"),
            KeySpec.CharKey("hash", "#", "#"),
            KeySpec.CharKey("dollar", "$", "$", longPressChars = listOf("$", "€", "£", "¥", "¢")),
            KeySpec.CharKey("underscore", "_", "_"),
            KeySpec.CharKey("amp", "&", "&"),
            KeySpec.CharKey("minus", "-", "-", longPressChars = listOf("-", "–", "—")),
            KeySpec.CharKey("plus", "+", "+", longPressChars = listOf("+", "±")),
            KeySpec.CharKey("lparen", "(", "(", longPressChars = listOf("(", "[", "{", "<")),
            KeySpec.CharKey("rparen", ")", ")", longPressChars = listOf(")", "]", "}", ">")),
            KeySpec.CharKey("slash", "/", "/", longPressChars = listOf("/", "\\")),
        ),
        listOf(
            KeySpec.ActionKey("sym2", SpecialKeyType.SYMBOLS_SECONDARY, label = "=\\<", weight = 1.45f),
            KeySpec.CharKey("star", "*", "*"),
            KeySpec.CharKey("dquote", "\"", "\""),
            KeySpec.CharKey("squote", "'", "'"),
            KeySpec.CharKey("colon", ":", ":"),
            KeySpec.CharKey("semi", ";", ";"),
            KeySpec.CharKey("excl", "!", "!", longPressChars = listOf("!", "¡")),
            KeySpec.CharKey("quest", "?", "?", longPressChars = listOf("?", "¿")),
            KeySpec.ActionKey("backspace_sym1", SpecialKeyType.BACKSPACE, weight = 1.45f),
        ),
        listOf(
            KeySpec.ActionKey("abc1", SpecialKeyType.ABC, label = "ABC", weight = 1.45f),
            KeySpec.CharKey("comma_sym", ",", ",", weight = 1f),
            KeySpec.ActionKey("emoji_sym", SpecialKeyType.EMOJI, weight = 1f),
            KeySpec.ActionKey("space_sym", SpecialKeyType.SPACE, label = "English", weight = 4.0f),
            KeySpec.CharKey("dot_sym", ".", ".", longPressChars = listOf(".", "…"), weight = 1f),
            KeySpec.ActionKey("enter_sym", SpecialKeyType.ENTER, weight = 1.55f),
        ),
    )

    val symbolsSecondaryRows: List<List<KeySpec>> = listOf(
        listOf(
            KeySpec.CharKey("tilde", "~", "~"),
            KeySpec.CharKey("backtick", "`", "`"),
            KeySpec.CharKey("pipe", "|", "|"),
            KeySpec.CharKey("bullet", "•", "•"),
            KeySpec.CharKey("sqrt", "√", "√"),
            KeySpec.CharKey("pi", "π", "π"),
            KeySpec.CharKey("div", "÷", "÷"),
            KeySpec.CharKey("mul", "×", "×"),
            KeySpec.CharKey("sec", "§", "§"),
            KeySpec.CharKey("delta", "Δ", "Δ"),
        ),
        listOf(
            KeySpec.CharKey("pound", "£", "£"),
            KeySpec.CharKey("cent", "¢", "¢"),
            KeySpec.CharKey("euro", "€", "€"),
            KeySpec.CharKey("yen", "¥", "¥"),
            KeySpec.CharKey("caret", "^", "^"),
            KeySpec.CharKey("deg", "°", "°"),
            KeySpec.CharKey("eq", "=", "=", longPressChars = listOf("=", "≠", "≈")),
            KeySpec.CharKey("lbrace", "{", "{"),
            KeySpec.CharKey("rbrace", "}", "}"),
            KeySpec.CharKey("bslash", "\\", "\\"),
        ),
        listOf(
            KeySpec.ActionKey("sym1_back", SpecialKeyType.SYMBOLS_PRIMARY, label = "?123", weight = 1.45f),
            KeySpec.CharKey("pct", "%", "%"),
            KeySpec.CharKey("copy", "©", "©"),
            KeySpec.CharKey("reg", "®", "®"),
            KeySpec.CharKey("tm", "™", "™"),
            KeySpec.CharKey("check", "✓", "✓"),
            KeySpec.CharKey("lbrack", "[", "["),
            KeySpec.CharKey("rbrack", "]", "]"),
            KeySpec.ActionKey("backspace_sym2", SpecialKeyType.BACKSPACE, weight = 1.45f),
        ),
        listOf(
            KeySpec.ActionKey("abc2", SpecialKeyType.ABC, label = "ABC", weight = 1.45f),
            KeySpec.CharKey("lt", "<", "<"),
            KeySpec.ActionKey("emoji_sym2", SpecialKeyType.EMOJI, weight = 1f),
            KeySpec.ActionKey("space_sym2", SpecialKeyType.SPACE, label = "English", weight = 4.0f),
            KeySpec.CharKey("gt", ">", ">"),
            KeySpec.ActionKey("enter_sym2", SpecialKeyType.ENTER, weight = 1.55f),
        ),
    )
}
