// SPDX-License-Identifier: MIT
// Copyright (c) 2026 Khemraj Bhattarai
package io.github.khemraj73coder.translitkeyboard.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ComposingBufferTest {
    @Test fun appendBackspaceClear() {
        val b = ComposingBuffer()
        assertTrue(b.isEmpty)
        assertFalse(b.backspace())
        b.append("ghar")
        assertEquals("ghar", b.text)
        assertFalse(b.isEmpty)
        assertTrue(b.backspace())
        assertEquals("gha", b.text)
        b.clear()
        assertTrue(b.isEmpty)
        assertEquals("", b.text)
    }

    @Test fun previewTransliteratesBuffer() {
        val b = ComposingBuffer()
        assertEquals("", b.preview(Mode.LENIENT))
        b.append("ma ghar jaanchu")
        assertEquals("म घर जान्छु", b.preview(Mode.LENIENT))
        b.clear()
        b.append("jaanchu")
        assertEquals("जान्चु", b.preview(Mode.STRICT))
        assertEquals("जान्छु", b.preview(Mode.LENIENT))
    }

    @Test fun candidatesStartWithTransliteration() {
        val b = ComposingBuffer()
        assertTrue(b.candidates(Mode.LENIENT).isEmpty())
        b.append("ghar")
        val c = b.candidates(Mode.LENIENT)
        assertEquals("घर", c.first())
        assertTrue(c.contains("घरमा"))
    }

    @Test fun candidatesIncludeUserDictionaryFirst() {
        val b = ComposingBuffer()
        b.append("namas")
        val c = b.candidates(Mode.LENIENT, userDict = mapOf("namaskar" to "नमस्कार!"))
        assertEquals("नमस्कार!", c[1])
    }

    @Test fun candidatesRespectLimitAndDeduplicate() {
        val b = ComposingBuffer()
        b.append("ma")
        val c = b.candidates(Mode.LENIENT, limit = 3)
        assertEquals(3, c.size)
        assertEquals(c.distinct(), c)
    }
}
