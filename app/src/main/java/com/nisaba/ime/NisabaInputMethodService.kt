package com.nisaba.ime

import android.inputmethodservice.InputMethodService
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.HorizontalScrollView
import android.widget.Toast

class NisabaInputMethodService : InputMethodService() {
    private var composing = ""
    private var mode = "全部"
    private lateinit var root: LinearLayout
    private lateinit var candidateRow: LinearLayout
    private lateinit var preview: TextView
    private val bg = Color.rgb(0x24, 0x27, 0x30)
    private val keyBg = Color.rgb(245, 246, 249)
    private val accent = Color.rgb(91, 111, 145)

    override fun onCreateInputView(): View {
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(5), dp(7), dp(5), dp(7))
            setBackgroundColor(bg)
        }
        val top = LinearLayout(this).apply {
            gravity = Gravity.CENTER_VERTICAL
            orientation = LinearLayout.HORIZONTAL
        }
        val brand = label("𒀭  NISABA", 16f, Color.WHITE, true)
        top.addView(brand, LinearLayout.LayoutParams(0, dp(38), 1f))
        top.addView(action("全部") { mode = "全部"; refreshCandidates() })
        top.addView(action("苏") { mode = "Sumerian"; refreshCandidates() })
        top.addView(action("阿") { mode = "Akkadian"; refreshCandidates() })
        top.addView(action("⌫") { backspace() })
        root.addView(top)

        preview = label("输入拉丁转写以查找楔形文字", 13f, Color.LTGRAY, false)
        preview.setPadding(dp(8), dp(5), dp(8), dp(5))
        root.addView(preview)

        val scroll = HorizontalScrollView(this).apply { isHorizontalScrollBarEnabled = false }
        candidateRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        scroll.addView(candidateRow)
        root.addView(scroll, LinearLayout.LayoutParams(-1, dp(48)))

        listOf("qwertyuiop", "asdfghjkl", "⇧zxcvbnm⌫").forEach { row ->
            val line = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER
            }
            row.forEach { ch ->
                val key = keyView(ch.toString(), if (ch == '⌫' || ch == '⇧') accent else keyBg)
                line.addView(key, LinearLayout.LayoutParams(0, dp(47), 1f).apply {
                    setMargins(dp(2), dp(3), dp(2), dp(3))
                })
            }
            root.addView(line)
        }
        val bottom = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        bottom.addView(keyView("?123", accent) { insertText("?123") },
            LinearLayout.LayoutParams(0, dp(46), 1.2f))
        bottom.addView(keyView("空格", keyBg) { commitComposition(); currentInputConnection?.commitText(" ", 1) },
            LinearLayout.LayoutParams(0, dp(46), 3.5f))
        bottom.addView(keyView("回车", accent) { commitComposition(); currentInputConnection?.sendKeyEvent(android.view.KeyEvent(android.view.KeyEvent.ACTION_DOWN, android.view.KeyEvent.KEYCODE_ENTER)); },
            LinearLayout.LayoutParams(0, dp(46), 1.2f))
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
                    "⇧" -> Toast.makeText(this@NisabaInputMethodService, "特殊转写：长按或直接输入 š ṣ ṭ ḫ ĝ", Toast.LENGTH_SHORT).show()
                    else -> click?.invoke() ?: type(text)
                }
            }
            setOnLongClickListener {
                if (text.length == 1 && text[0].isLetter()) {
                    val variants = mapOf("s" to "šṣ", "t" to "ṭ", "h" to "ḫ", "g" to "ĝ")
                    val v = variants[text]
                    if (v != null) {
                        val popup = android.widget.PopupMenu(this@NisabaInputMethodService, this)
                        v.forEach { c -> popup.menu.add(c.toString()).setOnMenuItemClickListener { type(c.toString()); true } }
                        popup.show()
                        true
                    } else false
                } else false
            }
        }
    }

    private fun type(value: String) {
        composing += value
        currentInputConnection?.setComposingText(composing, 1)
        refreshCandidates()
    }

    private fun backspace() {
        if (composing.isNotEmpty()) {
            composing = composing.dropLast(1)
            if (composing.isEmpty()) currentInputConnection?.finishComposingText()
            else currentInputConnection?.setComposingText(composing, 1)
            refreshCandidates()
        } else {
            currentInputConnection?.deleteSurroundingText(1, 0)
        }
    }

    private fun commitComposition() {
        if (composing.isNotEmpty()) {
            currentInputConnection?.commitText(composing, 1)
            composing = ""
            refreshCandidates()
        }
    }

    private fun refreshCandidates() {
        if (!::candidateRow.isInitialized) return
        candidateRow.removeAllViews()
        preview.text = if (composing.isBlank()) "输入转写 · 选择候选楔形文字" else "转写：$composing"
        val candidates = Lexicon.candidates(composing, mode).take(12)
        candidates.forEach { entry ->
            val item = TextView(this).apply {
                text = "${entry.sign}\n${entry.input}"
                textSize = 16f
                gravity = Gravity.CENTER
                setTextColor(Color.WHITE)
                setPadding(dp(9), dp(2), dp(9), dp(2))
                setOnClickListener {
                    currentInputConnection?.commitText(entry.sign, 1)
                    composing = ""
                    refreshCandidates()
                }
                setOnLongClickListener {
                    Toast.makeText(this@NisabaInputMethodService, "${entry.language} · ${entry.note}", Toast.LENGTH_SHORT).show()
                    true
                }
            }
            candidateRow.addView(item)
        }
        if (composing.isNotEmpty()) {
            val raw = TextView(this).apply {
                text = "ABC\n原文"
                textSize = 13f
                gravity = Gravity.CENTER
                setTextColor(Color.LTGRAY)
                setPadding(dp(8), 0, dp(8), 0)
                setOnClickListener { commitComposition() }
            }
            candidateRow.addView(raw)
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

    private fun insertText(s: String) { commitComposition(); currentInputConnection?.commitText(s, 1) }
    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    override fun onStartInput(attribute: EditorInfo?, restarting: Boolean) {
        super.onStartInput(attribute, restarting)
        composing = ""
    }
}
