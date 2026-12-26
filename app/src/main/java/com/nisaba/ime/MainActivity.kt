package com.nisaba.ime

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.inputmethod.InputMethodManager
import android.content.Context
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val pad = (24 * resources.displayMetrics.density).toInt()
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(pad, pad, pad, pad)
            setBackgroundColor(0xFFF4F1E9.toInt())
        }
        val title = TextView(this).apply {
            text = "𒀭  NISABA"
            textSize = 30f
            setTextColor(0xFF292D35.toInt())
            gravity = Gravity.CENTER
        }
        val intro = TextView(this).apply {
            text = "苏美尔语 · 阿卡德语\n楔形文字输入法 V1.0"
            textSize = 17f
            gravity = Gravity.CENTER
            setTextColor(0xFF454B56.toInt())
            setPadding(0, 18, 0, 28)
        }
        val enable = Button(this).apply {
            text = "① 启用 Nisaba 输入法"
            setOnClickListener { startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)) }
        }
        val choose = Button(this).apply {
            text = "② 切换到 Nisaba"
            setOnClickListener {
                (getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager)
                    .showInputMethodPicker()
            }
        }
        val note = TextView(this).apply {
            text = "启用后，在任意文本框中切换键盘即可使用。\n输入拉丁转写，例如 dingir、lugal、šarru。"
            textSize = 14f
            gravity = Gravity.CENTER
            setTextColor(0xFF666666.toInt())
            setPadding(0, 24, 0, 0)
        }
        layout.addView(title)
        layout.addView(intro)
        layout.addView(enable)
        layout.addView(choose)
        layout.addView(note)
        setContentView(layout)
    }
}
