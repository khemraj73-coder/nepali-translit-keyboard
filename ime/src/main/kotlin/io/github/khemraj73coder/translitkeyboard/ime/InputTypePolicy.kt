// SPDX-License-Identifier: MIT
// Copyright (c) 2026 Khemraj Bhattarai
package io.github.khemraj73coder.translitkeyboard.ime

import android.view.inputmethod.EditorInfo

/**
 * Decides how the keyboard must behave for an editor.
 *
 * Password editors (text, visible and web passwords, plus numeric PIN pads)
 * always get plain English passthrough: no transliteration, no composing,
 * no suggestions. Numeric, phone and datetime editors also get passthrough
 * because Devanagari conversion there would corrupt numbers and dates.
 *
 * Incognito editors (IME_FLAG_NO_PERSONALIZED_LEARNING) still transliterate:
 * this keyboard never learns, stores or transmits anything, so there is
 * nothing to suppress. Password behavior is covered by JVM tests.
 */
@Suppress("UNUSED_PARAMETER")
internal fun isPrivateInput(inputType: Int, imeOptions: Int): Boolean {
    val variation = inputType and EditorInfo.TYPE_MASK_VARIATION
    val clazz = inputType and EditorInfo.TYPE_MASK_CLASS
    if (variation == EditorInfo.TYPE_TEXT_VARIATION_PASSWORD ||
        variation == EditorInfo.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD ||
        variation == EditorInfo.TYPE_TEXT_VARIATION_WEB_PASSWORD
    ) return true
    if (clazz == EditorInfo.TYPE_CLASS_NUMBER &&
        variation == EditorInfo.TYPE_NUMBER_VARIATION_PASSWORD
    ) return true
    return false
}

internal fun isNumericInput(inputType: Int): Boolean {
    val clazz = inputType and EditorInfo.TYPE_MASK_CLASS
    return clazz == EditorInfo.TYPE_CLASS_NUMBER ||
        clazz == EditorInfo.TYPE_CLASS_PHONE ||
        clazz == EditorInfo.TYPE_CLASS_DATETIME
}
