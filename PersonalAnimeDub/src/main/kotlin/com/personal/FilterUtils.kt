package com.personal

object FilterUtils {
    private val NON_ENGLISH_PATTERN = Regex(
        """\b(sub|subbed|raw|german|deutsch|spanish|español|french|français|italian|italiano|portuguese|português|turkish|türkçe|polish|polski|russian|русский|arabic|hindi|tamil|telugu)\b""",
        RegexOption.IGNORE_CASE
    )
    private val DUB_PATTERN = Regex("""\b(dub|dubbed|english dub|eng dub)\b""", RegexOption.IGNORE_CASE)

    fun isEnglishDub(label: String): Boolean {
        if (label.isBlank()) return false
        val hasDub = DUB_PATTERN.containsMatchIn(label)
        if (hasDub) return true
        return !NON_ENGLISH_PATTERN.containsMatchIn(label) && false
    }

    fun isEnglishOnly(label: String): Boolean {
        if (label.isBlank()) return true
        return !NON_ENGLISH_PATTERN.containsMatchIn(label)
    }
}
