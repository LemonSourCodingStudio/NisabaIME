package com.nisaba.ime

import android.graphics.Color
import android.graphics.Typeface
import android.inputmethodservice.InputMethodService
import android.view.Gravity
import android.view.KeyEvent
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.LinearLayout
import android.widget.PopupMenu
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

class NisabaInputMethodService : InputMethodService() {
    private var composing = ""
    private var mode = "全部"

    private lateinit var root: LinearLayout
    private lateinit var candidateGrid: LinearLayout
    private lateinit var preview: TextView

    private val bg = Color.rgb(0x24, 0x27, 0x30)
    private val keyBg = Color.rgb(245, 246, 249)
    private val accent = Color.rgb(91, 111, 145)
    private val muted = Color.rgb(185, 192, 205)

    override fun onCreateInputView(): View {
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(5), dp(6), dp(5), dp(6))
            setBackgroundColor(bg)
            // The IME window may otherwise draw behind Android's 3-button navigation bar.
            setOnApplyWindowInsetsListener { view, insets ->
                val bottomInset = insets.systemWindowInsetBottom.coerceAtLeast(0)
                view.setPadding(dp(5), dp(6), dp(5), dp(6) + bottomInset)
                insets
            }
        }

        val top = LinearLayout(this).apply {
            gravity = Gravity.CENTER_VERTICAL
            orientation = LinearLayout.HORIZONTAL
        }
        top.addView(label("𒀭  NISABA", 16f, Color.WHITE, true),
            LinearLayout.LayoutParams(0, dp(40), 1f))
        top.addView(action("全部") { mode = "全部"; refreshCandidates() })
        top.addView(action("苏") { mode = "Sumerian"; refreshCandidates() })
        top.addView(action("阿") { mode = "Akkadian"; refreshCandidates() })
        top.addView(action("⌫") { backspace() })
        root.addView(top)

        preview = label("输入拉丁转写 · 选择楔形文字候选", 13f, muted, false)
        preview.setPadding(dp(8), dp(3), dp(8), dp(3))
        root.addView(preview, LinearLayout.LayoutParams(-1, dp(28)))

        // A real vertical candidate panel: several candidates are visible and can be scrolled.
        val candidateScroll = ScrollView(this).apply {
            isFillViewport = false
            isVerticalScrollBarEnabled = true
            overScrollMode = View.OVER_SCROLL_IF_CONTENT_SCROLLS
        }
        candidateGrid = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        candidateScroll.addView(candidateGrid)
        root.addView(candidateScroll, LinearLayout.LayoutParams(-1, dp(104)))

        listOf("qwertyuiop", "asdfghjkl", "⇧zxcvbnm⌫").forEach { row ->
            val line = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER
            }
            row.forEach { ch ->
                val special = ch == '⌫' || ch == '⇧'
                line.addView(keyView(ch.toString(), if (special) accent else keyBg),
                    LinearLayout.LayoutParams(0, dp(47), 1f).apply {
                        setMargins(dp(2), dp(3), dp(2), dp(3))
                    })
            }
            root.addView(line)
        }

        val bottom = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        bottom.addView(keyView("?123", accent) {
            Toast.makeText(this@NisabaInputMethodService, "数字与标点键盘将在后续版本加入；目前可用系统符号键盘。", Toast.LENGTH_SHORT).show()
        }, LinearLayout.LayoutParams(0, dp(44), 1.2f))
        bottom.addView(keyView("空格", keyBg) {
            commitComposition()
            currentInputConnection?.commitText(" ", 1)
        }, LinearLayout.LayoutParams(0, dp(44), 3.5f))
        bottom.addView(keyView("回车", accent) { sendEnter() },
            LinearLayout.LayoutParams(0, dp(44), 1.2f))
        root.addView(bottom)

        refreshCandidates()
        return root
    }

    private fun keyView(text: String, color: Int, click: (() -> Unit)? = null): TextView {
        return TextView(this).apply {
            this.text = text
            textSize = if (text.length > 1) 13f else 20f
            gravity = Gravity.CENTER
            setTextColor(if (color == keyBg) Color.rgb(35, 38, 46) else Color.WHITE)
            setBackgroundColor(color)
            setOnClickListener {
                when (text) {
                    "⌫" -> backspace()
                    "⇧" -> showSpecialCharacters(this)
                    else -> click?.invoke() ?: type(text)
                }
            }
            setOnLongClickListener {
                if (text.length == 1 && text[0].isLetter()) {
                    val variants = when (text.lowercase()) {
                        "s" -> listOf("š", "ṣ")
                        "t" -> listOf("ṭ")
                        "h" -> listOf("ḫ")
                        "g" -> listOf("ĝ")
                        "n" -> listOf("ŋ")
                        else -> emptyList()
                    }
                    if (variants.isNotEmpty()) {
                        val popup = PopupMenu(this@NisabaInputMethodService, this)
                        variants.forEach { variant ->
                            popup.menu.add(variant).setOnMenuItemClickListener {
                                type(variant)
                                true
                            }
                        }
                        popup.show()
                        true
                    } else false
                } else false
            }
        }
    }

    private fun showSpecialCharacters(anchor: View) {
        val popup = PopupMenu(this, anchor)
        listOf("š", "ṣ", "ṭ", "ḫ", "ĝ", "ŋ", "ā", "ē", "ī", "ū").forEach { symbol ->
            popup.menu.add(symbol).setOnMenuItemClickListener {
                type(symbol)
                true
            }
        }
        popup.show()
    }

    private fun type(value: String) {
        composing += value
        currentInputConnection?.setComposingText(composing, 1)
        refreshCandidates()
    }

    private fun backspace() {
        if (composing.isNotEmpty()) {
            composing = composing.dropLast(1)
            // Explicitly replace the composing region, including with an empty string.
            // finishComposingText() alone can leave the first composing character behind
            // in some third-party editors/IME hosts.
            currentInputConnection?.setComposingText(composing, 1)
            if (composing.isEmpty()) currentInputConnection?.finishComposingText()
            refreshCandidates()
        } else {
            val connection = currentInputConnection ?: return
            // Delete a Unicode code point rather than half of a surrogate pair.
            val before = connection.getTextBeforeCursor(2, 0)?.toString().orEmpty()
            if (before.isNotEmpty() && Character.isLowSurrogate(before.last()) && before.length >= 2) {
                connection.deleteSurroundingText(2, 0)
            } else {
                connection.deleteSurroundingText(1, 0)
            }
        }
    }

    private fun commitComposition() {
        if (composing.isNotEmpty()) {
            currentInputConnection?.commitText(composing, 1)
            composing = ""
            refreshCandidates()
        }
    }

    private fun sendEnter() {
        commitComposition()
        val connection = currentInputConnection ?: return
        val action = currentInputEditorInfo?.imeOptions?.and(EditorInfo.IME_MASK_ACTION)
        if (action != null && action != EditorInfo.IME_ACTION_NONE && action != EditorInfo.IME_ACTION_UNSPECIFIED) {
            connection.performEditorAction(action)
        } else {
            connection.sendKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_ENTER))
            connection.sendKeyEvent(KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_ENTER))
        }
    }

    private fun refreshCandidates() {
        if (!::candidateGrid.isInitialized) return
        candidateGrid.removeAllViews()
        preview.text = if (composing.isBlank()) "输入拉丁转写 · 选择楔形文字候选"
            else "转写：$composing   ·   ${if (mode == "全部") "全部语言" else mode}"

        val results = Lexicon.candidates(composing, mode).take(40).toMutableList()
        if (composing.isNotEmpty()) {
            // Keep a separate raw-transliteration option; it must not be confused with a sign.
            results.add(SignEntry(composing, "ABC", "原文", "提交原始转写"))
        }
        if (results.isEmpty()) {
            val empty = label("暂无匹配字形；可选择 ABC 原文继续输入", 13f, muted, false)
            empty.setPadding(dp(10), dp(8), dp(10), dp(8))
            candidateGrid.addView(empty)
            return
        }

        val columns = 4
        results.chunked(columns).forEach { rowEntries ->
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
            }
            rowEntries.forEach { entry ->
                val isRaw = entry.sign == "ABC"
                val item = TextView(this).apply {
                    text = if (isRaw) "ABC\n原文" else "${entry.sign}\n${entry.input}"
                    textSize = if (isRaw) 13f else 19f
                    gravity = Gravity.CENTER
                    setTextColor(Color.WHITE)
                    setPadding(dp(4), dp(3), dp(4), dp(3))
                    setBackgroundColor(if (isRaw) Color.rgb(63, 69, 82) else Color.rgb(49, 55, 67))
                    setOnClickListener {
                        if (isRaw) {
                            commitComposition()
                        } else {
                            currentInputConnection?.commitText(entry.sign, 1)
                            composing = ""
                            refreshCandidates()
                        }
                    }
                    setOnLongClickListener {
                        Toast.makeText(this@NisabaInputMethodService,
                            "${entry.language} · ${entry.note}", Toast.LENGTH_SHORT).show()
                        true
                    }
                }
                row.addView(item, LinearLayout.LayoutParams(0, dp(48), 1f).apply {
                    setMargins(dp(2), dp(2), dp(2), dp(2))
                })
            }
            repeat(columns - rowEntries.size) {
                row.addView(View(this), LinearLayout.LayoutParams(0, dp(48), 1f))
            }
            candidateGrid.addView(row)
        }
    }

    private fun action(text: String, run: () -> Unit) = TextView(this).apply {
        this.text = text
        textSize = 12f
        gravity = Gravity.CENTER
        setTextColor(Color.WHITE)
        setPadding(dp(7), 0, dp(7), 0)
        setOnClickListener { run() }
    }

    private fun label(text: String, size: Float, color: Int, bold: Boolean) = TextView(this).apply {
        this.text = text
        textSize = size
        setTextColor(color)
        if (bold) typeface = Typeface.DEFAULT_BOLD
        gravity = Gravity.CENTER_VERTICAL
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    override fun onStartInput(attribute: EditorInfo?, restarting: Boolean) {
        super.onStartInput(attribute, restarting)
        composing = ""
    }

    override fun onFinishInput() {
        commitComposition()
        super.onFinishInput()
    }
}
