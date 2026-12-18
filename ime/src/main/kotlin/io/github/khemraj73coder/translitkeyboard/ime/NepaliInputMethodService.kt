// SPDX-License-Identifier: MIT
// Copyright (c) 2026 Khemraj Bhattarai
package io.github.khemraj73coder.translitkeyboard.ime

import android.content.res.Configuration
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.util.TypedValue
import android.view.HapticFeedbackConstants
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.view.inputmethodservice.InputMethodService
import android.widget.Button
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.TextView
import io.github.khemraj73coder.translitkeyboard.core.ComposingBuffer
import io.github.khemraj73coder.translitkeyboard.core.Mode

/** SharedPreferences contract between the setup app and this IME. */
object KeyboardSettings {
    const val PREFS = "translit_settings"
    const val KEY_MODE = "mode"
    const val KEY_HAPTICS = "haptics"
    const val KEY_THEME = "theme"
    const val KEY_ENGLISH = "english"
}

class NepaliInputMethodService : InputMethodService() {
    private enum class ShiftState { OFF, ONE_SHOT, CAPS }

    private data class Palette(
        val bg: Int,
        val keyBg: Int,
        val keyText: Int,
        val accentBg: Int,
        val accentText: Int,
        val stripBg: Int
    )

    private val buffer = ComposingBuffer()
    private var editorInfo: EditorInfo? = null
    private var privateInput = false
    private var numericInput = false
    private var englishMode = false
    private var shiftState = ShiftState.OFF
    private var symbolsOn = false
    private var mode: Mode = Mode.LENIENT
    private var hapticsEnabled = true
    private var themePref = "system"

    private var candidateRow: LinearLayout? = null
    private var keyboardContainer: LinearLayout? = null

    private val repeatHandler = Handler(Looper.getMainLooper())
    private var repeatRunnable: Runnable? = null
    private var suppressClick = false

    // ------------------------------------------------------------------ setup

    override fun onCreateInputView(): View {
        loadSettings()
        val root = LinearLayout(this)
        root.orientation = LinearLayout.VERTICAL
        root.layoutParams = ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        val stripScroll = HorizontalScrollView(this)
        stripScroll.isHorizontalScrollBarEnabled = false
        stripScroll.layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, dp(48f)
        )
        val strip = LinearLayout(this)
        strip.orientation = LinearLayout.HORIZONTAL
        stripScroll.addView(strip)
        candidateRow = strip
        root.addView(stripScroll)
        val keyboard = LinearLayout(this)
        keyboard.orientation = LinearLayout.VERTICAL
        keyboard.layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )
        keyboardContainer = keyboard
        root.addView(keyboard)
        buildKeyboard()
        refreshCandidates()
        return root
    }

    override fun onStartInput(attribute: EditorInfo?, restarting: Boolean) {
        super.onStartInput(attribute, restarting)
        editorInfo = attribute
        loadSettings()
        privateInput = attribute?.let { isPrivateInput(it.inputType, it.imeOptions) } ?: false
        numericInput = attribute?.let { isNumericInput(it.inputType) } ?: false
        if (restarting) {
            currentInputConnection?.finishComposingText()
        }
        buffer.clear()
        shiftState = ShiftState.OFF
        symbolsOn = numericInput
        buildKeyboard()
        refreshCandidates()
    }

    override fun onStartInputView(info: EditorInfo?, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        editorInfo = info ?: editorInfo
        buildKeyboard()
        refreshCandidates()
    }

    override fun onFinishInput() {
        currentInputConnection?.finishComposingText()
        buffer.clear()
        stopRepeat()
        super.onFinishInput()
    }

    override fun onFinishInputView(finishingInput: Boolean) {
        stopRepeat()
        super.onFinishInputView(finishingInput)
    }

    override fun onDestroy() {
        stopRepeat()
        super.onDestroy()
    }

    override fun onComputeInsets(outInsets: InputMethodService.Insets) {
        super.onComputeInsets(outInsets)
        outInsets.contentTopInsets = outInsets.visibleTopInsets
    }

    override fun onUpdateSelection(
        oldSelStart: Int,
        oldSelEnd: Int,
        newSelStart: Int,
        newSelEnd: Int,
        candidatesStart: Int,
        candidatesEnd: Int
    ) {
        super.onUpdateSelection(oldSelStart, oldSelEnd, newSelStart, newSelEnd, candidatesStart, candidatesEnd)
        if (buffer.isEmpty) return
        val cursorLeftComposing = candidatesStart >= 0 &&
            (newSelStart < candidatesStart || newSelStart > candidatesEnd)
        val selectionMade = newSelStart != newSelEnd
        if (cursorLeftComposing || selectionMade) {
            currentInputConnection?.finishComposingText()
            buffer.clear()
            refreshCandidates()
        }
    }

    // ------------------------------------------------------------- hardware

    override fun onKeyDown(keyCode: Int, event: KeyEvent): Boolean {
        when (keyCode) {
            KeyEvent.KEYCODE_DEL -> { onBackspace(); return true }
            KeyEvent.KEYCODE_SPACE -> { onSpace(); return true }
            KeyEvent.KEYCODE_ENTER, KeyEvent.KEYCODE_DPAD_CENTER, KeyEvent.KEYCODE_NUMPAD_ENTER -> {
                onEnter(); return true
            }
            in KeyEvent.KEYCODE_A..KeyEvent.KEYCODE_Z -> {
                val fromEvent = event.unicodeChar
                if (fromEvent != 0) {
                    onChar(fromEvent.toChar().toString())
                } else {
                    val letter = ('a' + (keyCode - KeyEvent.KEYCODE_A)).toString()
                    onChar(if (event.isShiftPressed) letter.uppercase(java.util.Locale.ROOT) else letter)
                }
                return true
            }
            in KeyEvent.KEYCODE_0..KeyEvent.KEYCODE_9 -> {
                onChar((keyCode - KeyEvent.KEYCODE_0).toString())
                return true
            }
            KeyEvent.KEYCODE_PERIOD -> { onChar("."); return true }
            KeyEvent.KEYCODE_COMMA -> { onChar(","); return true }
            KeyEvent.KEYCODE_MINUS -> { onChar("-"); return true }
            KeyEvent.KEYCODE_APOSTROPHE -> { onChar("'"); return true }
        }
        return super.onKeyDown(keyCode, event)
    }

    // ----------------------------------------------------------------- input

    private fun passthrough(): Boolean = privateInput || numericInput || englishMode

    private fun onChar(text: String) {
        val ic = currentInputConnection ?: return
        haptic()
        if (passthrough()) {
            ic.commitText(text, 1)
            return
        }
        buffer.append(text)
        ic.setComposingText(safePreview(), 1)
        refreshCandidates()
        consumeShift()
    }

    private fun onBackspace() {
        val ic = currentInputConnection ?: return
        haptic()
        if (!passthrough() && buffer.backspace()) {
            if (buffer.isEmpty) ic.finishComposingText()
            else ic.setComposingText(safePreview(), 1)
            refreshCandidates()
            return
        }
        val selected = ic.getSelectedText(0)
        if (selected != null && selected.isNotEmpty()) ic.commitText("", 0)
        else ic.deleteSurroundingText(1, 0)
    }

    private fun onSpace() {
        val ic = currentInputConnection ?: return
        haptic()
        if (!passthrough() && !buffer.isEmpty) {
            ic.commitText(safePreview(), 1)
            buffer.clear()
        }
        ic.commitText(" ", 1)
        refreshCandidates()
    }

    private fun onEnter() {
        val ic = currentInputConnection ?: return
        haptic()
        if (!passthrough() && !buffer.isEmpty) {
            ic.commitText(safePreview(), 1)
            buffer.clear()
        }
        refreshCandidates()
        val action = editorInfo?.imeOptions?.and(EditorInfo.IME_MASK_ACTION)
            ?: EditorInfo.IME_ACTION_NONE
        if (action != EditorInfo.IME_ACTION_NONE) {
            ic.performEditorAction(action)
        } else {
            ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_ENTER))
            ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_ENTER))
        }
    }

    private fun onCandidate(text: String) {
        val ic = currentInputConnection ?: return
        haptic()
        ic.commitText(text, 1)
        buffer.clear()
        refreshCandidates()
    }

    private fun toggleShift() {
        shiftState = when (shiftState) {
            ShiftState.OFF -> ShiftState.ONE_SHOT
            ShiftState.ONE_SHOT -> ShiftState.CAPS
            ShiftState.CAPS -> ShiftState.OFF
        }
        buildKeyboard()
    }

    private fun consumeShift() {
        if (shiftState == ShiftState.ONE_SHOT) {
            shiftState = ShiftState.OFF
            buildKeyboard()
        }
    }

    private fun toggleSymbols() {
        symbolsOn = !symbolsOn
        buildKeyboard()
    }

    private fun toggleLanguage() {
        if (privateInput || numericInput) return
        englishMode = !englishMode
        getSharedPreferences(KeyboardSettings.PREFS, MODE_PRIVATE)
            .edit().putBoolean(KeyboardSettings.KEY_ENGLISH, englishMode).apply()
        buildKeyboard()
        refreshCandidates()
    }

    // ------------------------------------------------------------- composing

    private fun safePreview(): String =
        runCatching { buffer.preview(mode) }.getOrDefault(buffer.text)

    private fun safeCandidates(): List<String> =
        runCatching { buffer.candidates(mode) }.getOrDefault(listOf(buffer.text))

    private fun refreshCandidates() {
        val strip = candidateRow ?: return
        strip.removeAllViews()
        val p = palette()
        strip.setBackgroundColor(p.stripBg)
        if (passthrough()) {
            val hint = if (privateInput || numericInput) {
                "English only · गोपनीयता"
            } else {
                "English mode · नेपालीको लागि EN बटन"
            }
            strip.addView(hintText(hint))
            strip.addView(languageButton())
            return
        }
        if (buffer.isEmpty) {
            strip.addView(hintText("Roman लेख्नुहोस् · नेपाली पाउनुहोस्"))
            strip.addView(languageButton())
            return
        }
        safeCandidates().forEachIndexed { index, candidate ->
            strip.addView(chip(candidate, index == 0) { onCandidate(candidate) })
        }
        strip.addView(languageButton())
        (strip.parent as? HorizontalScrollView)?.scrollTo(0, 0)
    }

    // -------------------------------------------------------------- keyboard

    private fun buildKeyboard() {
        val container = keyboardContainer ?: return
        container.removeAllViews()
        container.setBackgroundColor(palette().bg)
        if (symbolsOn) buildSymbols(container) else buildLetters(container)
    }

    private fun buildLetters(container: LinearLayout) {
        container.addView(row("1234567890".map { charKey(it.toString()) }))
        container.addView(row("qwertyuiop".map { letterKey(it) }))
        container.addView(row("asdfghjkl".map { letterKey(it) }))
        val shift = keyButton("⇧", 1.5f, highlighted = shiftState != ShiftState.OFF) { toggleShift() }
        val backspace = backspaceButton(1.5f)
        container.addView(row(listOf(shift) + "zxcvbnm".map { letterKey(it) } + listOf(backspace)))
        val symbols = keyButton("?123", 1.5f) { toggleSymbols() }
        val space = keyButton("space", 4f) { onSpace() }
        val enter = keyButton("⏎", 1.5f) { onEnter() }
        container.addView(row(listOf(symbols, space, enter)))
    }

    private fun buildSymbols(container: LinearLayout) {
        container.addView(row("1234567890".map { charKey(it.toString()) }))
        container.addView(row("-/:;()$&@\"".map { charKey(it.toString()) }))
        container.addView(row(".,?!'+=_~".map { charKey(it.toString()) }))
        container.addView(row("%^*<>[]{}".map { charKey(it.toString()) }))
        val letters = keyButton("ABC", 1.5f) { toggleSymbols() }
        val space = keyButton("space", 4f) { onSpace() }
        val enter = keyButton("⏎", 1.5f) { onEnter() }
        container.addView(row(listOf(letters, space, enter)))
    }

    private fun row(keys: List<Button>): LinearLayout {
        val r = LinearLayout(this)
        r.orientation = LinearLayout.HORIZONTAL
        keys.forEach { r.addView(it) }
        return r
    }

    private fun charKey(text: String): Button = keyButton(text, 1f) { onChar(text) }

    private fun letterKey(ch: Char): Button {
        val upper = shiftState != ShiftState.OFF
        val label = if (upper) ch.uppercaseChar().toString() else ch.toString()
        return keyButton(label, 1f) { onChar(label) }
    }

    private fun backspaceButton(weight: Float): Button {
        val b = keyButton("⌫", weight) {
            if (suppressClick) {
                suppressClick = false
            } else {
                onBackspace()
            }
        }
        b.setOnLongClickListener {
            startRepeat()
            true
        }
        b.setOnTouchListener { _, ev ->
            if (ev.action == MotionEvent.ACTION_UP || ev.action == MotionEvent.ACTION_CANCEL) {
                if (repeatRunnable != null) suppressClick = true
                stopRepeat()
            }
            false
        }
        return b
    }

    private fun keyButton(label: String, weight: Float, highlighted: Boolean = false, onClick: () -> Unit): Button {
        val p = palette()
        val b = Button(this)
        b.text = label
        b.isAllCaps = false
        b.isFocusable = false
        b.textSize = 18f
        b.setTextColor(if (highlighted) p.accentText else p.keyText)
        b.background = keyBackground(if (highlighted) p.accentBg else p.keyBg)
        b.setPadding(dp(4f), dp(12f), dp(4f), dp(12f))
        b.minimumHeight = 0
        b.setOnClickListener { onClick() }
        val lp = LinearLayout.LayoutParams(0, dp(52f), weight)
        lp.setMargins(dp(2f), dp(2f), dp(2f), dp(2f))
        b.layoutParams = lp
        return b
    }

    private fun chip(text: String, highlighted: Boolean, onClick: () -> Unit): Button {
        val p = palette()
        val b = Button(this)
        b.text = text
        b.isAllCaps = false
        b.isFocusable = false
        b.textSize = 16f
        b.setTextColor(if (highlighted) p.accentText else p.keyText)
        b.background = keyBackground(if (highlighted) p.accentBg else p.keyBg)
        b.setPadding(dp(14f), dp(6f), dp(14f), dp(6f))
        b.minimumHeight = 0
        b.setOnClickListener { onClick() }
        val lp = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT
        )
        lp.setMargins(dp(3f), dp(6f), dp(3f), dp(6f))
        b.layoutParams = lp
        return b
    }

    private fun hintText(text: String): TextView {
        val p = palette()
        val t = TextView(this)
        t.text = text
        t.textSize = 14f
        t.setTextColor(p.keyText)
        t.setPadding(dp(12f), dp(6f), dp(12f), dp(6f))
        val lp = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT
        )
        lp.setMargins(0, dp(6f), 0, dp(6f))
        t.layoutParams = lp
        return t
    }

    private fun languageButton(): Button {
        val b = Button(this)
        b.text = if (englishMode) "ने" else "EN"
        b.isAllCaps = false
        b.isFocusable = false
        b.textSize = 14f
        val p = palette()
        b.setTextColor(p.accentText)
        b.background = keyBackground(p.accentBg)
        b.setPadding(dp(12f), dp(6f), dp(12f), dp(6f))
        b.minimumHeight = 0
        b.isEnabled = !(privateInput || numericInput)
        b.setOnClickListener { toggleLanguage() }
        val lp = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT
        )
        lp.setMargins(dp(3f), dp(6f), dp(3f), dp(6f))
        b.layoutParams = lp
        return b
    }

    private fun keyBackground(color: Int): GradientDrawable =
        GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = dp(8f).toFloat()
            setColor(color)
        }

    // --------------------------------------------------------------- helpers

    private fun startRepeat() {
        stopRepeat()
        val runnable = object : Runnable {
            override fun run() {
                onBackspace()
                repeatHandler.postDelayed(this, 50)
            }
        }
        repeatRunnable = runnable
        repeatHandler.postDelayed(runnable, 500)
    }

    private fun stopRepeat() {
        repeatRunnable?.let { repeatHandler.removeCallbacks(it) }
        repeatRunnable = null
    }

    private fun haptic() {
        if (!hapticsEnabled) return
        val view = keyboardContainer ?: return
        val constant = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            HapticFeedbackConstants.KEYBOARD_TAP
        } else {
            HapticFeedbackConstants.VIRTUAL_KEY
        }
        view.performHapticFeedback(constant)
    }

    private fun loadSettings() {
        val prefs = getSharedPreferences(KeyboardSettings.PREFS, MODE_PRIVATE)
        mode = if (prefs.getString(KeyboardSettings.KEY_MODE, "lenient") == "strict") {
            Mode.STRICT
        } else {
            Mode.LENIENT
        }
        hapticsEnabled = prefs.getBoolean(KeyboardSettings.KEY_HAPTICS, true)
        themePref = prefs.getString(KeyboardSettings.KEY_THEME, "system") ?: "system"
        englishMode = prefs.getBoolean(KeyboardSettings.KEY_ENGLISH, false)
    }

    private fun palette(): Palette {
        val night = when (themePref) {
            "dark" -> true
            "light" -> false
            else -> (resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
                Configuration.UI_MODE_NIGHT_YES
        }
        return if (night) {
            Palette(
                bg = Color.parseColor("#202124"),
                keyBg = Color.parseColor("#3C4043"),
                keyText = Color.parseColor("#E8EAED"),
                accentBg = Color.parseColor("#8AB4F8"),
                accentText = Color.parseColor("#202124"),
                stripBg = Color.parseColor("#303134")
            )
        } else {
            Palette(
                bg = Color.parseColor("#E8EAED"),
                keyBg = Color.parseColor("#FFFFFF"),
                keyText = Color.parseColor("#202124"),
                accentBg = Color.parseColor("#D2E3FC"),
                accentText = Color.parseColor("#174EA6"),
                stripBg = Color.parseColor("#F1F3F4")
            )
        }
    }

    private fun dp(value: Float): Int =
        TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP, value, resources.displayMetrics
        ).toInt()
}
