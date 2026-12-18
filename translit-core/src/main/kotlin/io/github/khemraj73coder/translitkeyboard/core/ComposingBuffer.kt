// SPDX-License-Identifier: MIT
// Copyright (c) 2026 Khemraj Bhattarai
package io.github.khemraj73coder.translitkeyboard.core

/**
 * Pure composing state for the IME: the Roman text typed so far, its live
 * Devanagari preview and candidate list. Kept free of Android APIs so the
 * exact behavior the keyboard ships is covered by JVM tests.
 *
 * Nothing here is persisted and nothing is learned: the buffer lives only
 * while a word is being composed and is cleared on commit, cancel or editor
 * change.
 */
class ComposingBuffer {
    private val raw = StringBuilder()

    val text: String get() = raw.toString()
    val isEmpty: Boolean get() = raw.isEmpty()

    fun append(value: String) {
        raw.append(value)
    }

    /** Deletes the last Roman character. Returns false when already empty. */
    fun backspace(): Boolean {
        if (raw.isEmpty()) return false
        raw.deleteCharAt(raw.lastIndex)
        return true
    }

    fun clear() {
        raw.clear()
    }

    /** Live transliteration of the current buffer ("" when empty). */
    fun preview(mode: Mode, userDict: Map<String, String> = emptyMap()): String =
        if (raw.isEmpty()) "" else Transliterator.translit(raw.toString(), mode, userDict)

    /**
     * Candidates for the strip: the transliteration of the whole buffer first,
     * then user-dictionary completions, then built-in dictionary completions.
     * De-duplicated, at most [limit] entries.
     */
    fun candidates(mode: Mode, userDict: Map<String, String> = emptyMap(), limit: Int = 8): List<String> {
        if (raw.isEmpty() || limit <= 0) return emptyList()
        val current = raw.toString()
        val out = ArrayList<String>()
        out += Transliterator.translit(current, mode, userDict)
        val prefix = current.lowercase(java.util.Locale.ROOT)
        for ((key, value) in userDict) {
            if (key.lowercase(java.util.Locale.ROOT).startsWith(prefix) && value !in out) out += value
            if (out.size >= limit) return out.take(limit)
        }
        for (value in Transliterator.suggest(current, limit)) {
            if (value !in out) out += value
            if (out.size >= limit) return out.take(limit)
        }
        return out.take(limit)
    }
}
