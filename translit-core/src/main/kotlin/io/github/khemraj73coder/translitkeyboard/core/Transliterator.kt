// SPDX-License-Identifier: MIT
// Copyright (c) 2026 Khemraj Bhattarai
package io.github.khemraj73coder.translitkeyboard.core

import kotlinx.serialization.json.*
import java.util.Locale

enum class Mode { STRICT, LENIENT }

/**
 * Kotlin port of nepali_translit.engine. JSON resources are the shared source of truth.
 *
 * Committed-word output is byte-identical to the upstream Python engine for every
 * shared test vector. Only locale handling is pinned to [Locale.ROOT] (Python's
 * str.lower() is locale-independent; Kotlin's default-locale lowercase is not,
 * which would corrupt words such as "I" on Turkish-locale devices).
 */
object Transliterator {
    private val json = Json { ignoreUnknownKeys = true }

    private fun resource(name: String): String {
        val loader = javaClass.classLoader
        loader?.getResourceAsStream(name)?.bufferedReader()?.use { return it.readText() }
        javaClass.getResourceAsStream("/$name")?.bufferedReader()?.use { return it.readText() }
        javaClass.getResourceAsStream(name)?.bufferedReader()?.use { return it.readText() }
        error("Missing $name")
    }

    private val mapping by lazy { json.parseToJsonElement(resource("mapping.json")).jsonObject }
    private val dictionary by lazy {
        json.parseToJsonElement(resource("dictionary.json")).jsonObject
            .mapValues { it.value.jsonPrimitive.content }
    }
    private val corrections by lazy {
        json.parseToJsonElement(resource("orthography_corrections.json")).jsonObject
            .mapValues { it.value.jsonPrimitive.content }
    }

    private fun section(key: String) =
        mapping.getValue(key).jsonObject.mapValues { it.value.jsonPrimitive.content }

    private val vowels by lazy { section("vowels") }
    private val consonants by lazy { section("consonants") }
    private val matras by lazy { section("matras") }
    private val special by lazy { section("special") }

    /** Combined token table, merged once instead of once per word. */
    private val combined: Map<String, String> by lazy { vowels + consonants + special }

    /**
     * Longest-match keys grouped by first character, each group ordered by
     * descending length (stable, so ties keep JSON order exactly like the
     * upstream sorted() call). Tokenization output is unchanged; only the
     * per-keystroke scan is cheaper.
     */
    private val tokenKeysByFirstChar: Map<Char, List<String>> by lazy {
        combined.keys.sortedByDescending { it.length }.groupBy { it.first() }
    }

    /** Dictionary keys in suggestion order: shortest first, then alphabetical. */
    private val sortedDictionaryKeys: List<String> by lazy {
        dictionary.keys.sortedWith(compareBy({ it.length }, { it }))
    }

    private val pattern = Regex(
        "(\\{[^}]*\\}|https?://\\S+|www\\.\\S+|[A-Za-z~]+(?:'[A-Za-z]+)?|\\d+(?:[.,:/-]\\d+)*|\\s+|[^A-Za-z]+)"
    )
    private val locative = Regex("(?i)\\b([a-z]+)(\\s+)ma\\b")

    private fun tokenize(input: String): List<String> {
        val out = ArrayList<String>(input.length)
        var i = 0
        while (i < input.length) {
            val bucket = tokenKeysByFirstChar[input[i]]
            val hit = bucket?.firstOrNull { input.startsWith(it, i) }
            if (hit == null) {
                out += input[i].toString()
                i++
            } else {
                out += hit
                i += hit.length
            }
        }
        return out
    }

    private fun correct(value: String) = corrections[value] ?: value

    private fun word(source: String, mode: Mode): String {
        var s = source.replace("M", "ṃ").replace("H", "ḥ").lowercase(Locale.ROOT)
        dictionary[s]?.let { return it }
        if (mode == Mode.LENIENT) {
            s = when {
                s.endsWith("chu") && s.length > 3 -> s.dropLast(3) + "chhu"
                s.endsWith("chan") && s.length > 4 -> s.dropLast(4) + "chhan"
                s.endsWith("cha") && s.length > 3 -> s.dropLast(3) + "chha"
                else -> s
            }
        }
        val ts = tokenize(s)
        val out = StringBuilder()
        var i = 0
        while (i < ts.size) {
            val t = ts[i]
            val next = ts.getOrNull(i + 1)
            when {
                consonants.containsKey(t) -> {
                    out.append(consonants.getValue(t))
                    if (next != null && vowels.containsKey(next)) {
                        if (next != "a") out.append(matras.getValue(next))
                        i += 2
                    } else {
                        if (next != null && consonants.containsKey(next)) out.append('्')
                        i++
                    }
                }
                vowels.containsKey(t) -> { out.append(vowels.getValue(t)); i++ }
                special.containsKey(t) -> { out.append(special.getValue(t)); i++ }
                else -> { out.append(t); i++ }
            }
        }
        return out.toString().removeSuffix("अ")
    }

    fun translit(text: String, mode: Mode = Mode.LENIENT, userDict: Map<String, String> = emptyMap()): String {
        val custom = userDict.mapKeys { it.key.lowercase(Locale.ROOT) }
        val prepared = locative.replace(text) { m ->
            val key = (m.groupValues[1] + "ma").lowercase(Locale.ROOT)
            custom[key] ?: dictionary[key]?.let(::correct) ?: m.value
        }
        return pattern.replace(prepared) { m ->
            val token = m.value
            when {
                special.containsKey(token) -> special.getValue(token)
                token.startsWith("{") || token.startsWith("http://") ||
                    token.startsWith("https://") || token.startsWith("www.") -> token
                token.firstOrNull()?.isDigit() == true -> token
                token.firstOrNull()?.isLetter() != true ||
                    token.firstOrNull()?.code?.let { it < 128 } != true ->
                    token.map { special[it.toString()] ?: it.toString() }.joinToString("")
                else -> {
                    val key = token.lowercase(Locale.ROOT)
                    custom[key] ?: correct(dictionary[key] ?: word(token, mode))
                }
            }
        }
    }

    /**
     * Dictionary completions for a Roman prefix, for the IME candidate strip.
     * Returns corrected Devanagari values, shortest keys first, de-duplicated,
     * at most [limit] entries. Empty prefix yields no suggestions.
     */
    fun suggest(prefix: String, limit: Int = 8): List<String> {
        val p = prefix.lowercase(Locale.ROOT)
        if (p.isEmpty() || limit <= 0) return emptyList()
        val out = ArrayList<String>()
        for (key in sortedDictionaryKeys) {
            if (key.startsWith(p)) {
                val value = correct(dictionary.getValue(key))
                if (value !in out) out += value
                if (out.size >= limit) break
            }
        }
        return out
    }
}
