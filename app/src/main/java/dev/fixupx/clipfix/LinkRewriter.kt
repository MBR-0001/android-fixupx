package dev.fixupx.clipfix

/** Pure string logic, kept free of Android classes so it can be unit-tested. */
object LinkRewriter {

    // Matches the whole URL token. The lookahead after the host makes sure
    // "x.com.evil.com" or "xx.com" are not matched, and fixupx.com never matches.
    private val URL = Regex(
        """https?://(?:www\.|mobile\.)?(?:x|twitter)\.com(?=[/?#\s]|$)\S*""",
        RegexOption.IGNORE_CASE
    )
    private val HOST = Regex(
        """^https?://(?:www\.|mobile\.)?(?:x|twitter)\.com""",
        RegexOption.IGNORE_CASE
    )
    private const val TRAILING_PUNCT = ".,;:!?)]}>\"'"

    /** Returns the rewritten text, or null if nothing matched / nothing changed. */
    fun rewrite(text: String): String? {
        var changed = false
        val out = URL.replace(text) { m ->
            var token = m.value
            // Keep sentence punctuation that follows the link outside of it.
            var end = token.length
            while (end > 0 && token[end - 1] in TRAILING_PUNCT) end--
            // But a '?' / '#' followed by junk is part of the query, handled below, so
            // only peel punctuation off the *end* of the token.
            val trailing = token.substring(end)
            token = token.substring(0, end)

            val rest = HOST.replaceFirst(token, "")
            val cut = rest.indexOfFirst { it == '?' || it == '#' }
            val path = if (cut >= 0) rest.substring(0, cut) else rest

            val result = "https://fixupx.com" + path + trailing
            if (result != m.value) changed = true
            result
        }
        return if (changed) out else null
    }
}
