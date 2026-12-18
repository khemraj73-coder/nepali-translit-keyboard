// SPDX-License-Identifier: MIT
// Copyright (c) 2026 Khemraj Bhattarai
package io.github.khemraj73coder.translitkeyboard.core

import kotlinx.serialization.json.*
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ConformanceTest {
    @Test fun everySharedVectorPasses() {
        val raw = javaClass.classLoader.getResourceAsStream("test-vectors.json")!!.bufferedReader().use { it.readText() }
        Json.parseToJsonElement(raw).jsonArray.forEach { row ->
            val v = row.jsonObject
            val input = v.getValue("input").jsonPrimitive.content
            assertEquals(v.getValue("expected").jsonPrimitive.content, Transliterator.translit(input), "input=$input")
        }
    }

    @Test fun strictAndLenientAreDistinct() {
        assertEquals("जान्चु", Transliterator.translit("jaanchu", Mode.STRICT))
        assertEquals("जान्छु", Transliterator.translit("jaanchu", Mode.LENIENT))
        assertEquals("पन्चु", Transliterator.translit("panchu", Mode.STRICT))
        assertEquals("पन्छु", Transliterator.translit("panchu", Mode.LENIENT))
        assertEquals("गौचु", Transliterator.translit("gauchu", Mode.STRICT))
        assertEquals("गौछु", Transliterator.translit("gauchu", Mode.LENIENT))
    }

    @Test fun customDictionaryWins() {
        assertEquals("नमस्कार", Transliterator.translit("namaste", userDict = mapOf("namaste" to "नमस्कार")))
    }

    @Test fun customDictionaryKeysAreCaseInsensitive() {
        assertEquals("नमस्कार", Transliterator.translit("namaste", userDict = mapOf("Namaste" to "नमस्कार")))
        assertEquals("नमस्ते", Transliterator.translit("hello", userDict = mapOf("HELLO" to "नमस्ते")))
    }

    @Test fun customDictionaryAppliesToLocativeFusion() {
        assertEquals("घरमा!", Transliterator.translit("ghar ma", userDict = mapOf("gharma" to "घरमा!")))
    }

    @Test fun protectedTextPassesThrough() {
        val x = Transliterator.translit("hello {World} https://example.com 2026 😊")
        listOf("{World}", "https://example.com", "2026", "😊").forEach { assert(x.contains(it)) }
    }

    @Test fun nasalizationMarkers() {
        assertEquals("मं", Transliterator.translit("maM"))
        assertEquals("मँ", Transliterator.translit("ma~"))
        assertEquals("मः", Transliterator.translit("maH"))
        assertEquals("मं", Transliterator.translit("maṃ"))
        assertEquals("सं", Transliterator.translit("saM"))
        assertEquals("सः", Transliterator.translit("saH"))
        assertEquals("तं", Transliterator.translit("taM"))
        assertEquals("तः", Transliterator.translit("taH"))
        assertEquals("दुःख", Transliterator.translit("duHkha"))
    }

    @Test fun punctuationMapsDotToDanda() {
        assertEquals("नमस्ते।", Transliterator.translit("namaste."))
        assertEquals("म।", Transliterator.translit("ma."))
        assertEquals("म।।।", Transliterator.translit("ma..."))
        assertEquals("म,", Transliterator.translit("ma,"))
        assertEquals("म?", Transliterator.translit("ma?"))
        assertEquals("म!", Transliterator.translit("ma!"))
        assertEquals("म;", Transliterator.translit("ma;"))
        assertEquals("म:", Transliterator.translit("ma:"))
        assertEquals("(म)", Transliterator.translit("(ma)"))
        assertEquals("[म]", Transliterator.translit("[ma]"))
    }

    @Test fun numbersPassThrough() {
        assertEquals("2026.12", Transliterator.translit("2026.12"))
        assertEquals("1,000", Transliterator.translit("1,000"))
        assertEquals("12:30", Transliterator.translit("12:30"))
        assertEquals("2026-12-18", Transliterator.translit("2026-12-18"))
        assertEquals("1/2", Transliterator.translit("1/2"))
        assertEquals("123", Transliterator.translit("123"))
    }

    @Test fun alreadyDevanagariPassesThrough() {
        assertEquals("१२३", Transliterator.translit("१२३"))
        assertEquals("गृह", Transliterator.translit("गृह"))
        assertEquals("नमस्ते", Transliterator.translit("नमस्ते"))
        assertEquals("नमस्ते म", Transliterator.translit("नमस्ते म"))
        assertEquals("मेरो नाम", Transliterator.translit("मेरो नाम"))
    }

    @Test fun urlsAndBracesPassThrough() {
        assertEquals("www.example.com", Transliterator.translit("www.example.com"))
        assertEquals("http://a.b/c", Transliterator.translit("http://a.b/c"))
        assertEquals("https://x.y/z?q=1", Transliterator.translit("https://x.y/z?q=1"))
        assertEquals("{test}", Transliterator.translit("{test}"))
        assertEquals("{a b}", Transliterator.translit("{a b}"))
        assertEquals("{}", Transliterator.translit("{}"))
    }

    @Test fun locativeFusionOnlyForKnownWords() {
        assertEquals("घरमा", Transliterator.translit("ghar ma"))
        assertEquals("मेरो घरमा", Transliterator.translit("mero ghar ma"))
        assertEquals("म घरमा", Transliterator.translit("ma ghar ma"))
        assertEquals("तिमी घरमा", Transliterator.translit("timi ghar ma"))
        assertEquals("घरमा घर", Transliterator.translit("ghar ma ghar"))
        assertEquals("घरमा", Transliterator.translit("Ghar Ma"))
        // "rama", "mama", "nepalma", "schoolma" are not dictionary keys: no fusion.
        assertEquals("र म", Transliterator.translit("ra ma"))
        assertEquals("म म", Transliterator.translit("ma ma"))
        assertEquals("नेपाल म", Transliterator.translit("nepal ma"))
        assertEquals("स्चोओल म", Transliterator.translit("school ma"))
    }

    @Test fun commonWords() {
        assertEquals("धन्यवाद", Transliterator.translit("dhanyabad"))
        assertEquals("नमस्कार", Transliterator.translit("namaskar"))
        assertEquals("शुभ", Transliterator.translit("shubh"))
        assertEquals("आज", Transliterator.translit("aaja"))
        assertEquals("भोलि", Transliterator.translit("bholi"))
        assertEquals("हिजो", Transliterator.translit("hijo"))
        assertEquals("समय", Transliterator.translit("samaya"))
        assertEquals("पुस्तक", Transliterator.translit("pustak"))
        assertEquals("विद्यालय", Transliterator.translit("vidyalaya"))
        assertEquals("नेपाली", Transliterator.translit("nepali"))
        assertEquals("भाषा", Transliterator.translit("bhasha"))
        assertEquals("सरकार", Transliterator.translit("sarkar"))
        assertEquals("प्रदेश", Transliterator.translit("pradesh"))
        assertEquals("तृभुवन", Transliterator.translit("tribhuvan"))
        assertEquals("क्षम", Transliterator.translit("kshama"))
        assertEquals("ज्ञन", Transliterator.translit("gyan"))
        assertEquals("क्षतृय", Transliterator.translit("kshatriya"))
        assertEquals("धन्यवाद हजुर", Transliterator.translit("dhanyabad hajur"))
    }

    @Test fun phrases() {
        assertEquals("म घर जान्छु", Transliterator.translit("ma ghar jaanchu"))
        assertEquals("तपाईंको घर राम्रो छ", Transliterator.translit("Tapaiko ghar ramro xa"))
        assertEquals("म सँग", Transliterator.translit("ma sanga"))
        assertEquals("म बाट", Transliterator.translit("ma bata"))
        assertEquals("म लाई", Transliterator.translit("ma lai"))
        assertEquals("म को", Transliterator.translit("ma ko"))
        assertEquals("म ले", Transliterator.translit("ma le"))
        assertEquals("मेरो नाम", Transliterator.translit("Mero naam"))
        assertEquals("मेरो घर", Transliterator.translit("Mero ghar"))
    }

    @Test fun singleLettersMatchUpstream() {
        // Dictionary hits and tokenization quirks, locked for upstream parity.
        assertEquals("के", Transliterator.translit("k"))
        assertEquals("क्ष", Transliterator.translit("x"))
        assertEquals("ज", Transliterator.translit("z"))
        assertEquals("क", Transliterator.translit("q"))
        assertEquals("फ", Transliterator.translit("f"))
        assertEquals("व", Transliterator.translit("w"))
        assertEquals("च", Transliterator.translit("c"))
        assertEquals("य", Transliterator.translit("y"))
        assertEquals("ऊ", Transliterator.translit("u"))
        assertEquals("", Transliterator.translit("a"))
        assertEquals("आ", Transliterator.translit("aa"))
        assertEquals("क्त", Transliterator.translit("kt"))
        assertEquals("क्त", Transliterator.translit("kta"))
        assertEquals("बब", Transliterator.translit("baba"))
    }

    @Test fun emptyAndWhitespace() {
        assertEquals("", Transliterator.translit(""))
        assertEquals("   ", Transliterator.translit("   "))
        assertEquals(" ब च", Transliterator.translit("a b c"))
    }

    @Test fun uppercaseWordsLowercaseForLookup() {
        assertEquals("तपाईंको", Transliterator.translit("TAPAIKO"))
        assertEquals("मेरो", Transliterator.translit("Mero"))
        assertEquals("मेरा", Transliterator.translit("Mera"))
        assertEquals("मेरी", Transliterator.translit("Meri"))
        assertEquals("ओं", Transliterator.translit("OM"))
        assertEquals("ओम", Transliterator.translit("Om"))
    }

    @Test fun upstreamQuirksLocked() {
        // Word-initial H and unclosed braces behave exactly like upstream.
        assertEquals("ःअऋ", Transliterator.translit("Hari"))
        assertEquals("{उन्च्लोसेद", Transliterator.translit("{unclosed"))
        assertEquals("दोन'त", Transliterator.translit("don't"))
        assertEquals("ए-मैल", Transliterator.translit("e-mail"))
        assertEquals("😊ब", Transliterator.translit("a😊b"))
    }

    @Test fun suggestReturnsShortestCompletionsFirst() {
        assertEquals(listOf("घर", "घरमा"), Transliterator.suggest("ghar"))
        assertEquals(listOf("नमस्ते", "नमस्कार"), Transliterator.suggest("namas"))
        assertEquals(listOf("नेपाल", "नेपाली"), Transliterator.suggest("ne"))
        assertEquals(listOf("मेरो"), Transliterator.suggest("mero"))
        assertEquals(listOf("नमस्ते"), Transliterator.suggest("namaste"))
    }

    @Test fun suggestEdgeCases() {
        assertTrue(Transliterator.suggest("").isEmpty())
        assertTrue(Transliterator.suggest("zzz").isEmpty())
        assertTrue(Transliterator.suggest("school").isEmpty())
        assertTrue(Transliterator.suggest("ghar", 0).isEmpty())
        assertEquals(2, Transliterator.suggest("ma", 2).size)
        // Values are de-duplicated even when several keys share one value.
        val values = Transliterator.suggest("ghar", 8)
        assertEquals(values.distinct(), values)
    }
}
