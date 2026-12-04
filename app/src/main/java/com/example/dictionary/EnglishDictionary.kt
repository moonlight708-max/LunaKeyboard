package com.example.dictionary

import android.content.Context
import androidx.annotation.RawRes
import com.example.R
import androidx.compose.runtime.Immutable
import com.example.data.AutoCorrectSensitivity
import java.io.BufferedReader
import java.io.InputStreamReader
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.abs
import kotlin.math.roundToLong

@Immutable
data class SuggestionItem(
    val text: String,
    val isAutoCorrect: Boolean = false,
    val isRawKeep: Boolean = false,
    val isShortcut: Boolean = false,
    val isMathResult: Boolean = false,
)

@Immutable
data class SuggestionResult(
    val suggestions: List<SuggestionItem>,
    val autoCorrectWord: String? = null,
)

class EnglishDictionary {

    private class TrieNode {
        val children = HashMap<Char, TrieNode>(8)
        var word: String? = null
        var rank: Int = Int.MAX_VALUE
    }

    private val root = TrieNode()
    private val wordRanks = HashMap<String, Int>(4096)
    private val exactCaseForms = HashMap<String, String>(64)
    private val learnedWords = ConcurrentHashMap<String, Int>()
    private val suggestionCache = object : LinkedHashMap<String, SuggestionResult>(128, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, SuggestionResult>?): Boolean {
            return size > 96
        }
    }

    @Volatile
    var isLoaded: Boolean = false
        private set

    fun loadFromResources(context: Context, @RawRes resId: Int = R.raw.english_words) {
        if (isLoaded) return
        context.resources.openRawResource(resId).use { input ->
            BufferedReader(InputStreamReader(input)).useLines { lines ->
                loadLines(lines)
            }
        }
    }

    fun loadLines(lines: Sequence<String>) {
        var rank = 1
        lines.forEach { raw ->
            val trimmed = raw.trim()
            if (trimmed.isNotEmpty() && !trimmed.startsWith("#")) {
                val lower = trimmed.lowercase(Locale.US)
                if (!wordRanks.containsKey(lower)) {
                    wordRanks[lower] = rank
                    insertIntoTrie(lower, rank)
                    if (trimmed != lower) {
                        exactCaseForms[lower] = trimmed
                    }
                    rank++
                }
            }
        }
        isLoaded = true
        synchronized(suggestionCache) {
            suggestionCache.clear()
        }
    }

    fun learnWord(word: String) {
        val clean = word.trim()
        if (clean.length in 2..32 && clean.all { it.isLetter() || it == '\'' }) {
            val lower = clean.lowercase(Locale.US)
            learnedWords[lower] = 50
            insertIntoTrie(lower, 50)
            if (clean != lower) {
                exactCaseForms[lower] = clean
            }
            synchronized(suggestionCache) {
                suggestionCache.clear()
            }
        }
    }

    fun syncCustomWords(words: Set<String>) {
        words.forEach { learnWord(it) }
    }

    fun getLearnedWords(): List<String> = learnedWords.keys
        .map { exactCaseForms[it] ?: it }
        .sortedBy { it.lowercase(Locale.US) }

    fun clearLearnedWords() {
        learnedWords.clear()
        synchronized(suggestionCache) {
            suggestionCache.clear()
        }
    }

    fun isKnownWord(word: String): Boolean {
        val lower = word.lowercase(Locale.US)
        return wordRanks.containsKey(lower) || learnedWords.containsKey(lower)
    }

    fun suggest(
        rawInput: String,
        maxResults: Int = 3,
        sensitivity: AutoCorrectSensitivity = AutoCorrectSensitivity.BALANCED,
    ): SuggestionResult {
        if (rawInput.isBlank()) {
            return SuggestionResult(
                suggestions = emptyList(),
                autoCorrectWord = null,
            )
        }

        if (rawInput.any { it.isDigit() }) {
            return SuggestionResult(emptyList(), null)
        }

        val cacheKey = "$rawInput|$maxResults|${sensitivity.ordinal}"
        synchronized(suggestionCache) {
            suggestionCache[cacheKey]?.let { return it }
        }

        val lower = rawInput.lowercase(Locale.US)
        val isAllCaps = rawInput.length >= 2 && rawInput.all { !it.isLetter() || it.isUpperCase() }
        val isCapitalized = rawInput.firstOrNull()?.isUpperCase() == true && !isAllCaps

        // Check direct contraction/typo shortcuts first
        val shortcut = COMMON_TYPOS[lower]
        if (shortcut != null) {
            val formattedShortcut = formatCase(shortcut, isAllCaps, isCapitalized)
            val prefixCompletions = collectPrefixMatches(lower, 4)
                .map { formatCase(exactCaseForms[it] ?: it, isAllCaps, isCapitalized) }
                .filter { !it.equals(formattedShortcut, ignoreCase = true) }

            val items = buildList {
                add(SuggestionItem(formattedShortcut, isAutoCorrect = true))
                add(SuggestionItem(rawInput, isRawKeep = true))
                prefixCompletions.forEach {
                    if (size < maxResults) add(SuggestionItem(it))
                }
            }.take(maxResults)

            return SuggestionResult(items, autoCorrectWord = formattedShortcut)
        }

        val knownRank = wordRanks[lower] ?: learnedWords[lower]
        val exactDisplay = exactCaseForms[lower] ?: lower

        // Collect prefix completions
        val prefixMatches = collectPrefixMatches(lower, limit = 8)
            .filter { it != lower }

        // If exact word is known
        if (knownRank != null) {
            val exactFormatted = if (exactCaseForms.containsKey(lower) && !isAllCaps) {
                exactCaseForms[lower]!!
            } else {
                formatCase(exactDisplay, isAllCaps, isCapitalized)
            }

            // Special rule: lowercase standalone "i" should autocorrect to "I"
            val forceCapitalI = rawInput == "i"

            val items = buildList {
                add(SuggestionItem(exactFormatted, isAutoCorrect = forceCapitalI))
                prefixMatches.forEach { candidate ->
                    if (size < maxResults) {
                        val display = exactCaseForms[candidate] ?: candidate
                        add(SuggestionItem(formatCase(display, isAllCaps, isCapitalized)))
                    }
                }
                // Fill remaining slots with close contractions if relevant
                if (size < maxResults && lower == "well") add(SuggestionItem("we'll"))
                if (size < maxResults && lower == "were") add(SuggestionItem("we're"))
                if (size < maxResults && lower == "id") add(SuggestionItem("I'd"))
            }.distinctBy { it.text }.take(maxResults)

            return SuggestionResult(
                suggestions = items,
                autoCorrectWord = if (forceCapitalI) "I" else null,
            )
        }

        // Unknown word: check edit-distance 1 (and distance 2 depending on sensitivity)
        val fuzzyMatches = findFuzzyCorrections(lower, sensitivity)

        // Do not auto-replace all-caps acronyms unless it's clearly a typo in our map
        val bestCorrection = if (!isAllCaps && rawInput.length >= 2) {
            fuzzyMatches.firstOrNull()?.let { formatCase(exactCaseForms[it] ?: it, false, isCapitalized) }
        } else {
            null
        }

        val items = buildList {
            if (bestCorrection != null) {
                add(SuggestionItem(bestCorrection, isAutoCorrect = true))
                add(SuggestionItem(rawInput, isRawKeep = true))
                prefixMatches.forEach {
                    if (size < maxResults) {
                        val display = exactCaseForms[it] ?: it
                        add(SuggestionItem(formatCase(display, isAllCaps, isCapitalized)))
                    }
                }
                fuzzyMatches.drop(1).forEach {
                    if (size < maxResults) {
                        val display = exactCaseForms[it] ?: it
                        add(SuggestionItem(formatCase(display, isAllCaps, isCapitalized)))
                    }
                }
            } else {
                add(SuggestionItem(rawInput, isRawKeep = true))
                prefixMatches.forEach {
                    if (size < maxResults) {
                        val display = exactCaseForms[it] ?: it
                        add(SuggestionItem(formatCase(display, isAllCaps, isCapitalized)))
                    }
                }
                fuzzyMatches.forEach {
                    if (size < maxResults) {
                        val display = exactCaseForms[it] ?: it
                        add(SuggestionItem(formatCase(display, isAllCaps, isCapitalized)))
                    }
                }
            }
        }.distinctBy { it.text }.take(maxResults)

        val result = SuggestionResult(
            suggestions = items,
            autoCorrectWord = bestCorrection,
        )
        synchronized(suggestionCache) {
            suggestionCache[cacheKey] = result
        }
        return result
    }

    private fun insertIntoTrie(word: String, rank: Int) {
        var node = root
        for (ch in word) {
            node = node.children.getOrPut(ch) { TrieNode() }
        }
        node.word = word
        if (rank < node.rank) {
            node.rank = rank
        }
    }

    private fun collectPrefixMatches(prefix: String, limit: Int): List<String> {
        var node = root
        for (ch in prefix) {
            node = node.children[ch] ?: return emptyList()
        }
        val matches = ArrayList<Pair<String, Int>>(24)
        val queue = ArrayDeque<TrieNode>()
        queue.add(node)
        var visited = 0
        while (queue.isNotEmpty() && visited < 220) {
            val current = queue.removeFirst()
            visited++
            current.word?.let { w ->
                matches.add(w to current.rank)
            }
            for (child in current.children.values) {
                queue.add(child)
            }
        }
        return matches
            .sortedWith(compareBy<Pair<String, Int>> { it.second }.thenBy { it.first.length })
            .map { it.first }
            .take(limit)
    }

    private fun findFuzzyCorrections(
        lower: String,
        sensitivity: AutoCorrectSensitivity = AutoCorrectSensitivity.BALANCED,
    ): List<String> {
        if (lower.length < 2 || lower.length > 20) return emptyList()

        val scored = HashMap<String, Double>()
        val candidates1 = generateEdits1(lower)
        val rankLimit = when (sensitivity) {
            AutoCorrectSensitivity.STRICT -> 2500
            AutoCorrectSensitivity.BALANCED -> Int.MAX_VALUE
            AutoCorrectSensitivity.ULTRA_FORGIVING -> Int.MAX_VALUE
        }

        for ((candidate, penalty) in candidates1) {
            val rank = wordRanks[candidate] ?: learnedWords[candidate]
            if (rank != null && rank <= rankLimit) {
                if (sensitivity == AutoCorrectSensitivity.STRICT && penalty > 1.15) continue
                val score = rank.toDouble() * penalty
                val prev = scored[candidate]
                if (prev == null || score < prev) {
                    scored[candidate] = score
                }
            }
        }

        // Distance-2 scan tuned by AutoCorrectSensitivity
        val allowDistance2 = when (sensitivity) {
            AutoCorrectSensitivity.STRICT -> false
            AutoCorrectSensitivity.BALANCED -> lower.length in 3..9
            AutoCorrectSensitivity.ULTRA_FORGIVING -> lower.length in 2..12
        }
        val d2SampleCount = if (sensitivity == AutoCorrectSensitivity.ULTRA_FORGIVING) 44 else 28
        val d2RankLimit = if (sensitivity == AutoCorrectSensitivity.ULTRA_FORGIVING) 3500 else 1500
        if (scored.isEmpty() && allowDistance2) {
            val limited = candidates1.take(d2SampleCount)
            for ((mid, _) in limited) {
                for ((candidate, penalty) in generateEdits1(mid)) {
                    val rank = wordRanks[candidate]
                    if (rank != null && rank <= d2RankLimit) {
                        val score = rank.toDouble() * (penalty + 1.8)
                        val prev = scored[candidate]
                        if (prev == null || score < prev) {
                            scored[candidate] = score
                        }
                    }
                }
            }
        }

        return scored.entries
            .sortedBy { it.value }
            .map { it.key }
            .take(4)
    }

    private fun generateEdits1(word: String): List<Pair<String, Double>> {
        val result = ArrayList<Pair<String, Double>>(word.length * 10)
        val len = word.length

        // Deletions (e.g., "helllo" -> "hello")
        for (i in 0 until len) {
            result.add((word.substring(0, i) + word.substring(i + 1)) to 1.0)
        }

        // Adjacent transpositions (e.g., "hte" -> "the", "wrld" not here, "form" vs "from")
        for (i in 0 until len - 1) {
            if (word[i] != word[i + 1]) {
                val swapped = word.substring(0, i) + word[i + 1] + word[i] + word.substring(i + 2)
                result.add(swapped to 0.85)
            }
        }

        // Substitutions (boosted when keys are QWERTY neighbors)
        for (i in 0 until len) {
            val original = word[i]
            val neighbors = QWERTY_NEIGHBORS[original].orEmpty()
            for (ch in 'a'..'z') {
                if (ch != original) {
                    val penalty = if (ch in neighbors) 0.8 else 1.4
                    result.add((word.substring(0, i) + ch + word.substring(i + 1)) to penalty)
                }
            }
        }

        // Insertions (e.g., "helo" -> "hello", "wrld" -> "world")
        for (i in 0..len) {
            for (ch in 'a'..'z') {
                result.add((word.substring(0, i) + ch + word.substring(i)) to 1.05)
            }
            // Apostrophe insertion for contractions
            if (i in 1 until len) {
                result.add((word.substring(0, i) + '\'' + word.substring(i)) to 0.9)
            }
        }

        return result
    }

    private fun formatCase(word: String, allCaps: Boolean, capitalized: Boolean): String {
        return when {
            allCaps -> word.uppercase(Locale.US)
            capitalized -> word.replaceFirstChar {
                if (it.isLowerCase()) it.titlecase(Locale.US) else it.toString()
            }
            else -> word
        }
    }

    companion object {
        private val COMMON_TYPOS = mapOf(
            "im" to "I'm",
            "ive" to "I've",
            "ill" to "I'll",
            "dont" to "don't",
            "doesnt" to "doesn't",
            "didnt" to "didn't",
            "cant" to "can't",
            "couldnt" to "couldn't",
            "wont" to "won't",
            "wouldnt" to "wouldn't",
            "shouldnt" to "shouldn't",
            "isnt" to "isn't",
            "arent" to "aren't",
            "wasnt" to "wasn't",
            "werent" to "weren't",
            "havent" to "haven't",
            "hasnt" to "hasn't",
            "hadnt" to "hadn't",
            "youre" to "you're",
            "youve" to "you've",
            "youll" to "you'll",
            "youd" to "you'd",
            "theyre" to "they're",
            "theyve" to "they've",
            "theyll" to "they'll",
            "theyd" to "they'd",
            "weve" to "we've",
            "hes" to "he's",
            "shes" to "she's",
            "thats" to "that's",
            "whats" to "what's",
            "whos" to "who's",
            "wheres" to "where's",
            "heres" to "here's",
            "theres" to "there's",
            "teh" to "the",
            "adn" to "and",
            "taht" to "that",
            "tihs" to "this",
            "waht" to "what",
            "woudl" to "would",
            "shoudl" to "should",
            "coudl" to "could",
            "thier" to "their",
            "recieve" to "receive",
            "seperate" to "separate",
            "definately" to "definitely",
            "occured" to "occurred",
            "becuase" to "because",
            "tomorow" to "tomorrow",
            "helo" to "hello",
            "wrld" to "world",
            "thx" to "thanks",
            "pls" to "please",
            "plz" to "please",
        )

        private val QWERTY_NEIGHBORS = mapOf(
            'q' to "wa",
            'w' to "qesa",
            'e' to "wrds",
            'r' to "etfd",
            't' to "rygf",
            'y' to "tuhg",
            'u' to "yijh",
            'i' to "uokj",
            'o' to "iplk",
            'p' to "ol",
            'a' to "qwsz",
            's' to "qwedxza",
            'd' to "erfcxs",
            'f' to "rtgvcd",
            'g' to "tyhbvf",
            'h' to "yujnbg",
            'j' to "uikmnh",
            'k' to "iolmj",
            'l' to "opk",
            'z' to "asx",
            'x' to "zsdc",
            'c' to "xdfv",
            'v' to "cfgb",
            'b' to "vghn",
            'n' to "bhjm",
            'm' to "njk",
        )

        fun evaluateMathExpression(rawInput: String): String? {
            val cleaned = rawInput.trim()
                .removeSuffix("=")
                .replace('×', '*')
                .replace('÷', '/')
                .replace(" ", "")
            if (cleaned.length < 3 || cleaned.length > 40) return null
            if (!cleaned.any { it == '+' || it == '-' || it == '*' || it == '/' || it == '%' }) return null
            if (!cleaned.any { it.isDigit() }) return null
            val parser = MathParser(cleaned)
            val result = parser.parseOrNull() ?: return null
            if (result.isNaN() || result.isInfinite()) return null
            val rounded = result.roundToLong()
            return if (abs(result - rounded.toDouble()) < 1e-6 && abs(result) < 1e13) {
                rounded.toString()
            } else {
                String.format(Locale.US, "%.4f", result).trimEnd('0').trimEnd('.')
            }
        }

        private class MathParser(private val s: String) {
            private var pos = 0

            fun parseOrNull(): Double? {
                val v = parseExpr() ?: return null
                return if (pos == s.length) v else null
            }

            private fun parseExpr(): Double? {
                var left = parseTerm() ?: return null
                while (pos < s.length) {
                    val op = s[pos]
                    if (op != '+' && op != '-') break
                    pos++
                    val right = parseTerm() ?: return null
                    left = if (op == '+') left + right else left - right
                }
                return left
            }

            private fun parseTerm(): Double? {
                var left = parseFactor() ?: return null
                while (pos < s.length) {
                    val op = s[pos]
                    if (op != '*' && op != '/' && op != '%') break
                    pos++
                    val right = parseFactor() ?: return null
                    left = when (op) {
                        '*' -> left * right
                        '/' -> if (abs(right) < 1e-9) return null else left / right
                        '%' -> if (abs(right) < 1e-9) return null else left % right
                        else -> left
                    }
                }
                return left
            }

            private fun parseFactor(): Double? {
                if (pos >= s.length) return null
                if (s[pos] == '+') {
                    pos++
                    return parseFactor()
                }
                if (s[pos] == '-') {
                    pos++
                    val v = parseFactor() ?: return null
                    return -v
                }
                if (s[pos] == '(') {
                    pos++
                    val inner = parseExpr() ?: return null
                    if (pos >= s.length || s[pos] != ')') return null
                    pos++
                    return inner
                }
                val start = pos
                var dots = 0
                while (pos < s.length && (s[pos].isDigit() || s[pos] == '.')) {
                    if (s[pos] == '.') dots++
                    if (dots > 1) return null
                    pos++
                }
                if (pos == start) return null
                return s.substring(start, pos).toDoubleOrNull()
            }
        }
    }
}
