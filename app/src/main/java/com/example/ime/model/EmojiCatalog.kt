package com.example.ime.model

data class EmojiCategory(
    val id: String,
    val label: String,
    val icon: String,
    val emojis: List<String>,
)

object EmojiCatalog {

    val defaultRecent: List<String> = listOf(
        "😊", "😂", "❤️", "👍", "🙏", "🔥", "✨", "🎉",
        "😭", "😍", "🤔", "👏", "💯", "🥳", "🌙", "☕",
    )

    val categories: List<EmojiCategory> = listOf(
        EmojiCategory(
            id = "smileys",
            label = "Smileys",
            icon = "😊",
            emojis = listOf(
                "😀", "😃", "😄", "😁", "😆", "😅", "🤣", "😂",
                "🙂", "🙃", "😉", "😊", "😇", "🥰", "😍", "🤩",
                "😘", "😗", "😚", "😋", "😛", "😜", "🤪", "😝",
                "🤑", "🤗", "🤭", "🤫", "🤔", "🤐", "🤨", "😐",
                "😑", "😶", "😏", "😒", "🙄", "😬", "😌", "😔",
                "😪", "🤤", "😴", "😷", "🤒", "🤕", "🤢", "🤧",
                "🥵", "🥶", "🥴", "😵", "🤯", "🤠", "🥳", "😎",
                "🤓", "🧐", "😕", "😟", "🙁", "😮", "😯", "😲",
                "😳", "🥺", "😦", "😧", "😨", "😰", "😥", "😢",
                "😭", "😱", "😖", "😣", "😞", "😓", "😩", "😫",
            ),
        ),
        EmojiCategory(
            id = "gestures",
            label = "People",
            icon = "👍",
            emojis = listOf(
                "👋", "🤚", "🖐️", "✋", "🖖", "👌", "🤌", "🤏",
                "✌️", "🤞", "🤟", "🤘", "🤙", "👈", "👉", "👆",
                "👇", "☝️", "👍", "👎", "✊", "👊", "🤛", "🤜",
                "👏", "🙌", "👐", "🤲", "🤝", "🙏", "💪", "🫶",
                "👀", "🧠", "🫀", "🫂", "💃", "🕺", "🏃", "🧘",
            ),
        ),
        EmojiCategory(
            id = "hearts",
            label = "Hearts",
            icon = "❤️",
            emojis = listOf(
                "❤️", "🧡", "💛", "💚", "💙", "💜", "🖤", "🤍",
                "🤎", "💔", "❣️", "💕", "💞", "💓", "💗", "💖",
                "💘", "💝", "💟", "✨", "🌟", "💫", "🔥", "💥",
                "💯", "💢", "💬", "💭", "💤", "🎵", "🎶", "🎉",
                "🎊", "🎈", "🎁", "🏆", "🥇", "🎯", "🚀", "⚡",
            ),
        ),
        EmojiCategory(
            id = "nature",
            label = "Nature",
            icon = "🌙",
            emojis = listOf(
                "🌙", "🌒", "🌓", "🌔", "🌕", "🌖", "🌗", "🌘",
                "⭐", "🌟", "☀️", "🌤️", "⛅", "🌧️", "⛈️", "❄️",
                "🌈", "🌊", "🌸", "🌺", "🌻", "🌹", "🌷", "🌱",
                "🌿", "🍀", "🍁", "🍂", "🌴", "🌲", "🐶", "🐱",
                "🐭", "🐰", "🦊", "🐻", "🐼", "🐨", "🦁", "🦋",
            ),
        ),
        EmojiCategory(
            id = "food",
            label = "Food",
            icon = "☕",
            emojis = listOf(
                "☕", "🍵", "🧋", "🥤", "🍺", "🍷", "🥂", "🍾",
                "🍎", "🍓", "🍒", "🍑", "🥭", "🍍", "🍌", "🍋",
                "🍉", "🍇", "🥑", "🍅", "🍔", "🍟", "🍕", "🌮",
                "🌯", "🍜", "🍝", "🍣", "🍤", "🥐", "🍞", "🥞",
                "🧀", "🍳", "🍰", "🧁", "🍪", "🍩", "🍫", "🍦",
            ),
        ),
        EmojiCategory(
            id = "objects",
            label = "Objects",
            icon = "📱",
            emojis = listOf(
                "📱", "💻", "⌨️", "🖥️", "🎧", "📷", "🎥", "📺",
                "⌚", "⏰", "🔋", "💡", "🔑", "🔒", "🔓", "📌",
                "📎", "✏️", "📝", "📖", "📚", "📅", "📂", "✉️",
                "📦", "🛒", "💳", "💰", "🏠", "🚗", "✈️", "🚆",
                "⚽", "🏀", "🎮", "🎨", "🎬", "🎤", "🎸", "🎹",
            ),
        ),
        EmojiCategory(
            id = "symbols",
            label = "Symbols",
            icon = "✅",
            emojis = listOf(
                "✅", "❌", "⭕", "❗", "❓", "‼️", "⁉️", "⚠️",
                "🚫", "🔞", "♻️", "✔️", "➕", "➖", "✖️", "➗",
                "➡️", "⬅️", "⬆️", "⬇️", "↗️", "↘️", "🔄", "🔀",
                "▶️", "⏸️", "⏹️", "🔊", "🔇", "🔔", "🔕", "♾️",
                "💲", "©️", "®️", "™️", "🔟", "#️⃣", "*️⃣", "🏁",
            ),
        ),
        EmojiCategory(
            id = "kaomoji",
            label = "Kaomoji",
            icon = "(◕‿◕)",
            emojis = listOf(
                "(◕‿◕✿)", "¯\\_(ツ)_/¯", "(｡•̀ᴗ-)✧", "(づ｡◕‿‿◕｡)づ",
                "(つ✧ω✧)つ", "(ﾉ◕ヮ◕)ﾉ*:･ﾟ✧", "(╯°□°）╯︵ ┻━┻", "┬─┬ ノ( ゜-゜ノ)",
                "(╥﹏╥)", "(っ˘ω˘ς )", "(¬_¬ )", "(•_•) ( •_•)>⌐■-■ (⌐■_■)",
                "ʕ•ᴥ•ʔ", "(＾▽＾)", "o(>ω<)o", "(♡°▽°♡)",
            ),
        ),
    )

    private val emojiKeywords: Map<String, String> = mapOf(
        "😀" to "smile happy grin",
        "😃" to "smile happy joy",
        "😄" to "smile laugh happy",
        "😁" to "grin happy teeth",
        "😆" to "laugh haha xd",
        "😅" to "sweat laugh nervous",
        "🤣" to "rofl laugh lol",
        "😂" to "lol laugh cry tears joy",
        "🙂" to "smile soft calm",
        "😉" to "wink flirt",
        "😊" to "blush happy cute smile",
        "😇" to "angel halo innocent",
        "🥰" to "love heart adore cute",
        "😍" to "love heart eyes crush",
        "🤩" to "star wow excited",
        "😘" to "kiss love heart",
        "😋" to "yum delicious food",
        "😜" to "crazy wink tongue",
        "🤔" to "think hmm wonder",
        "😎" to "cool sunglasses vibe",
        "🥳" to "party celebrate birthday",
        "🥺" to "plead cute puppy eyes",
        "😭" to "cry sob sad tears",
        "😱" to "shock scream omg",
        "😴" to "sleep tired zzz",
        "👋" to "wave hello hi bye",
        "👌" to "ok nice good",
        "✌️" to "peace victory two",
        "👍" to "like yes good thumbs up",
        "👎" to "dislike no bad",
        "👏" to "clap applause bravo",
        "🙏" to "pray thanks please hope",
        "💪" to "strong muscle gym power",
        "🫶" to "heart hands love",
        "❤️" to "love heart red romance",
        "🧡" to "orange heart",
        "💛" to "yellow gold heart",
        "💚" to "green heart",
        "💙" to "blue heart",
        "💜" to "purple violet heart",
        "🖤" to "black dark heart",
        "🤍" to "white pure heart",
        "💔" to "broken heart sad",
        "💖" to "sparkle love pink heart",
        "✨" to "sparkle magic star shine",
        "🌟" to "star glow bright",
        "💫" to "dizzy star magic",
        "🔥" to "fire hot lit flame",
        "💯" to "100 perfect score",
        "🎉" to "party popper celebrate",
        "🎁" to "gift present reward box",
        "🏆" to "trophy win award champion",
        "🚀" to "rocket launch space fast",
        "⚡" to "lightning bolt energy fast",
        "🌙" to "moon luna night crescent",
        "⭐" to "star night sky",
        "☀️" to "sun bright morning",
        "🌈" to "rainbow color",
        "🌊" to "ocean wave water sea",
        "🌸" to "sakura flower blossom pink",
        "🌹" to "rose flower love",
        "🐶" to "dog puppy pet",
        "🐱" to "cat kitty pet",
        "🦋" to "butterfly nature",
        "☕" to "coffee cafe morning tea",
        "🧋" to "boba bubble tea milk",
        "🍕" to "pizza food",
        "🍔" to "burger food",
        "🍰" to "cake dessert sweet",
        "📱" to "phone mobile call",
        "💻" to "laptop computer code",
        "⌨️" to "keyboard type",
        "🎧" to "music headphones audio",
        "🎮" to "game gaming play",
        "✅" to "check done yes ok",
        "❌" to "cross no cancel close",
        "🎵" to "music note song",
        "🎶" to "music notes song",
    )

    fun searchEmojis(query: String): List<String> {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return defaultRecent
        val directMatches = emojiKeywords.entries
            .filter { (_, keywords) -> keywords.contains(q) }
            .map { it.key }
        val categoryMatches = categories
            .filter { it.label.lowercase().contains(q) }
            .flatMap { it.emojis }
        return (directMatches + categoryMatches).distinct()
    }
}
