// SPDX-License-Identifier: LicenseRef-KRB-Proprietary-Source-Available
// Copyright (c) 2026 Khemraj Bhattarai
package io.github.khemraj73coder.translitkeyboard.ime

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.inputmethodservice.InputMethodService
import android.util.TypedValue
import android.view.MotionEvent
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.view.inputmethod.InputMethodSubtype
import io.github.khemraj73coder.translitkeyboard.core.Transliterator
import java.util.Locale
import kotlin.math.min
import kotlin.math.roundToInt

class NepaliInputMethodService : InputMethodService() {
    private val raw = StringBuilder()
    private var password = false
    private var english = false

    private fun editorAction() =
        currentInputEditorInfo?.imeOptions?.and(EditorInfo.IME_MASK_ACTION) ?: EditorInfo.IME_ACTION_NONE

    private fun currentSubtypeIsEnglish(): Boolean {
        val manager = getSystemService(InputMethodManager::class.java) ?: return false
        return isEnglishSubtype(manager.currentInputMethodSubtype)
    }

    override fun onStartInput(attribute: EditorInfo?, restarting: Boolean) {
        super.onStartInput(attribute, restarting)
        raw.clear()
        english = currentSubtypeIsEnglish()
        val variation = attribute?.inputType?.and(0x000000f0)
        password = variation == 0x80 || variation == 0x90 || variation == 0xe0
    }

    override fun onStartInputView(info: EditorInfo?, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        english = currentSubtypeIsEnglish()
    }

    override fun onCurrentInputMethodSubtypeChanged(subtype: InputMethodSubtype?) {
        super.onCurrentInputMethodSubtypeChanged(subtype)
        val wasEnglish = english
        english = isEnglishSubtype(subtype)
        if (wasEnglish != english) {
            raw.clear()
            currentInputConnection?.finishComposingText()
        }
    }

    override fun onCreateInputView(): View = CanvasKeys(this) { key ->
        val ic = currentInputConnection ?: return@CanvasKeys
        if (password || english) {
            // Password fields and the English subtype are direct Latin pass-through:
            // no transliteration, no composing text, just what the user pressed.
            when (key) {
                "⌫" -> ic.deleteSurroundingText(1, 0)
                "space" -> ic.commitText(" ", 1)
                "↵" -> ic.performEditorAction(editorAction())
                else -> ic.commitText(key, 1)
            }
        } else when (key) {
            "⌫" -> {
                if (raw.isNotEmpty()) {
                    raw.deleteCharAt(raw.lastIndex)
                    if (raw.isEmpty()) ic.finishComposingText()
                    else ic.setComposingText(Transliterator.translit(raw.toString()), 1)
                } else ic.deleteSurroundingText(1, 0)
            }
            "space", "↵" -> {
                if (raw.isNotEmpty()) {
                    ic.commitText(Transliterator.translit(raw.toString()), 1)
                    raw.clear()
                }
                ic.finishComposingText()
                if (key == "space") ic.commitText(" ", 1) else ic.performEditorAction(editorAction())
            }
            else -> {
                raw.append(key)
                ic.setComposingText(Transliterator.translit(raw.toString()), 1)
            }
        }
    }

    override fun onFinishInput() {
        currentInputConnection?.finishComposingText()
        raw.clear()
        super.onFinishInput()
    }
}

internal fun isEnglishLocale(tag: String?): Boolean {
    if (tag.isNullOrBlank()) return false
    return Locale.forLanguageTag(tag.replace('_', '-')).language.equals("en", ignoreCase = true)
}

@Suppress("DEPRECATION") // getLocale() is only a fallback for subtypes without a language tag.
internal fun isEnglishSubtype(subtype: InputMethodSubtype?): Boolean =
    isEnglishLocale(subtype?.languageTag ?: subtype?.locale)

internal const val KEY_ROWS = 4
internal const val ROW_HEIGHT_DP = 56f
private const val MIN_WIDTH_DP = 320f

/** Keyboard height in pixels: four rows of [ROW_HEIGHT_DP] dp, capped by an AT_MOST parent. */
internal fun keyboardHeightPx(mode: Int, availableHeight: Int, density: Float): Int {
    val desired = (KEY_ROWS * ROW_HEIGHT_DP * density).roundToInt()
    return when (mode) {
        View.MeasureSpec.EXACTLY -> availableHeight
        View.MeasureSpec.AT_MOST -> min(desired, availableHeight)
        else -> desired
    }
}

private class CanvasKeys(ctx: Context, val press: (String) -> Unit) : View(ctx) {
    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val rows = listOf("qwertyuiop", "asdfghjkl", "zxcvbnm")
    private val actions = listOf("⌫", "space", "↵")
    private val density = resources.displayMetrics.density

    private fun dp(value: Float) =
        TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value, resources.displayMetrics)

    private fun sp(value: Float) =
        TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, value, resources.displayMetrics)

    private fun rowHeight() = height / KEY_ROWS.toFloat()

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val width = when (MeasureSpec.getMode(widthMeasureSpec)) {
            MeasureSpec.UNSPECIFIED -> dp(MIN_WIDTH_DP).roundToInt()
            else -> MeasureSpec.getSize(widthMeasureSpec)
        }
        val height = keyboardHeightPx(
            MeasureSpec.getMode(heightMeasureSpec),
            MeasureSpec.getSize(heightMeasureSpec),
            density
        )
        setMeasuredDimension(width, height)
    }

    override fun onDraw(c: Canvas) {
        c.drawColor(Color.rgb(232, 235, 241))
        val h = rowHeight()
        p.textSize = sp(20f)
        rows.forEachIndexed { r, s ->
            val w = width / s.length.toFloat()
            s.forEachIndexed { i, ch ->
                drawKey(c, i * w + dp(2f), r * h + dp(3f), (i + 1) * w - dp(2f), (r + 1) * h - dp(3f))
                p.color = Color.DKGRAY
                drawCentered(c, ch.toString(), i * w + w / 2f, r * h + h / 2f)
            }
        }
        p.textSize = sp(16f)
        val actionWidth = width / actions.size.toFloat()
        actions.forEachIndexed { i, label ->
            drawKey(c, i * actionWidth + dp(2f), 3 * h + dp(3f), (i + 1) * actionWidth - dp(2f), height - dp(3f))
            p.color = Color.DKGRAY
            drawCentered(c, label, i * actionWidth + actionWidth / 2f, 3 * h + h / 2f)
        }
    }

    private fun drawKey(c: Canvas, left: Float, top: Float, right: Float, bottom: Float) {
        p.color = Color.WHITE
        c.drawRoundRect(left, top, right, bottom, dp(8f), dp(8f), p)
    }

    private fun drawCentered(c: Canvas, text: String, cx: Float, cy: Float) {
        val metrics = p.fontMetrics
        c.drawText(text, cx - p.measureText(text) / 2f, cy - (metrics.ascent + metrics.descent) / 2f, p)
    }

    override fun onTouchEvent(e: MotionEvent): Boolean {
        if (e.action == MotionEvent.ACTION_UP) {
            val h = rowHeight()
            if (e.y >= 3 * h) {
                val i = (e.x / (width / actions.size.toFloat())).toInt().coerceIn(0, actions.lastIndex)
                press(actions[i])
            } else {
                val r = (e.y / h).toInt().coerceIn(0, rows.lastIndex)
                val s = rows[r]
                val i = (e.x / width * s.length).toInt().coerceIn(0, s.lastIndex)
                press(s[i].toString())
            }
        }
        return true
    }
}
