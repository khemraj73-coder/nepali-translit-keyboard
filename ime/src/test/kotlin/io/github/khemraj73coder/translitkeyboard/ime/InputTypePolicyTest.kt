// SPDX-License-Identifier: MIT
// Copyright (c) 2026 Khemraj Bhattarai
package io.github.khemraj73coder.translitkeyboard.ime

import android.view.inputmethod.EditorInfo
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class InputTypePolicyTest {
    @Test fun textPasswordIsPrivate() {
        assertTrue(
            isPrivateInput(
                EditorInfo.TYPE_CLASS_TEXT or EditorInfo.TYPE_TEXT_VARIATION_PASSWORD,
                EditorInfo.IME_NULL
            )
        )
    }

    @Test fun visiblePasswordIsPrivate() {
        assertTrue(
            isPrivateInput(
                EditorInfo.TYPE_CLASS_TEXT or EditorInfo.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD,
                EditorInfo.IME_NULL
            )
        )
    }

    @Test fun webPasswordIsPrivate() {
        assertTrue(
            isPrivateInput(
                EditorInfo.TYPE_CLASS_TEXT or EditorInfo.TYPE_TEXT_VARIATION_WEB_PASSWORD,
                EditorInfo.IME_NULL
            )
        )
    }

    @Test fun numericPinPadIsPrivate() {
        assertTrue(
            isPrivateInput(
                EditorInfo.TYPE_CLASS_NUMBER or EditorInfo.TYPE_NUMBER_VARIATION_PASSWORD,
                EditorInfo.IME_NULL
            )
        )
    }

    @Test fun normalTextIsNotPrivate() {
        assertFalse(isPrivateInput(EditorInfo.TYPE_CLASS_TEXT, EditorInfo.IME_NULL))
        assertFalse(
            isPrivateInput(
                EditorInfo.TYPE_CLASS_TEXT or EditorInfo.TYPE_TEXT_VARIATION_EMAIL_ADDRESS,
                EditorInfo.IME_NULL
            )
        )
        assertFalse(
            isPrivateInput(
                EditorInfo.TYPE_CLASS_TEXT or EditorInfo.TYPE_TEXT_VARIATION_URI,
                EditorInfo.IME_NULL
            )
        )
    }

    @Test fun numericFieldIsNotPrivateButIsNumeric() {
        val t = EditorInfo.TYPE_CLASS_NUMBER
        assertFalse(isPrivateInput(t, EditorInfo.IME_NULL))
        assertTrue(isNumericInput(t))
    }

    @Test fun phoneAndDatetimeAreNumeric() {
        assertTrue(isNumericInput(EditorInfo.TYPE_CLASS_PHONE))
        assertTrue(isNumericInput(EditorInfo.TYPE_CLASS_DATETIME))
        assertFalse(isNumericInput(EditorInfo.TYPE_CLASS_TEXT))
    }

    @Test fun incognitoStillTransliteratesBecauseNothingIsLearned() {
        assertFalse(
            isPrivateInput(
                EditorInfo.TYPE_CLASS_TEXT,
                EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING
            )
        )
    }
}
