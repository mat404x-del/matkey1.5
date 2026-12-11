package com.matkey.keyboard

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.inputmethod.InputMethodManager
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.widget.*

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val scroll = ScrollView(this).apply { setBackgroundColor(Color.rgb(14, 15, 27)) }
        val column = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 34, 24, 32)
        }
        scroll.addView(column)

        column.addView(TextView(this).apply {
            text = "MATKEY"
            textSize = 32f
            setTextColor(Color.WHITE)
            typeface = Typeface.create("sans-serif-black", Typeface.BOLD)
        })
        column.addView(TextView(this).apply {
            text = "کیبوردی با امضای تو"
            textSize = 16f
            setTextColor(0xFFC9C5E8.toInt())
            setPadding(0, 4, 0, 20)
        })
        column.addView(TextView(this).apply {
            text = "شخصی‌سازی، تایپ چندزبانه و ابزارهای کاربردی در یک تجربه یکپارچه."
            textSize = 16f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setPadding(18, 24, 18, 24)
            background = rounded(0xFF26243D.toInt(), 24)
        })
        column.addView(section("راه‌اندازی"))
        column.addView(actionButton("فعال‌سازی MatKey") {
            startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS))
        })
        column.addView(actionButton("انتخاب MatKey برای تایپ") {
            (getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager).showInputMethodPicker()
        })
        column.addView(section("شخصی‌سازی"))
        column.addView(actionButton("تنظیم ظاهر، زبان‌ها و کلیدها") {
            startActivity(Intent(this, SettingsActivity::class.java))
        })
        column.addView(section("آزمایش"))
        column.addView(EditText(this).apply {
            hint = "برای آزمایش کیبورد اینجا تایپ کن..."
            textSize = 17f
            minLines = 2
        })
        column.addView(TextView(this).apply {
            text = "MatKey 1.0.0 • Android 10+"
            setTextColor(0xFF9B98B5.toInt())
            textSize = 12f
            setPadding(0, 24, 0, 0)
        })
        setContentView(scroll)
    }

    private fun section(s: String) = TextView(this).apply {
        text = s; textSize = 19f; setTextColor(0xFFB9A4FF.toInt())
        typeface = Typeface.DEFAULT_BOLD; setPadding(0, 25, 0, 10)
    }
    private fun actionButton(s: String, action: () -> Unit) = Button(this).apply {
        text = s; isAllCaps = false; setOnClickListener { action() }
    }
    private fun rounded(color: Int, radius: Int) = GradientDrawable().apply {
        setColor(color); cornerRadius = radius.toFloat()
    }
}
