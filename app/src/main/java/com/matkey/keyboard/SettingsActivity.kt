package com.matkey.keyboard

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.widget.*
import android.view.ViewGroup

class SettingsActivity : Activity() {
    private val pickerCode = 4821
    private val stickerPickerCode = 4822
    private val themes = listOf("Neon", "Midnight", "Ocean", "Lavender", "Forest", "Sunset", "Rose Gold", "Light")
    private val languages = linkedMapOf(
        "فارسی" to "fa", "English" to "en", "العربية" to "ar",
        "Türkçe" to "tr", "Deutsch" to "de", "Français" to "fr"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        render()
    }

    private fun render() {
        val scroll = ScrollView(this).apply { setBackgroundColor(Color.rgb(15, 15, 28)) }
        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(22, 28, 22, 32)
        }
        scroll.addView(page)
        page.addView(TextView(this).apply {
            text = "شخصی‌سازی MatKey"; textSize = 25f; setTextColor(Color.WHITE)
        })
        page.addView(section("تم کیبورد"))
        val themeSpinner = Spinner(this)
        themeSpinner.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, themes)
        themeSpinner.setSelection(themes.indexOf(MatKeyPrefs.theme(this)).coerceAtLeast(0))
        themeSpinner.onItemSelectedListener = object : android.widget.AdapterView.OnItemSelectedListener {
            override fun onNothingSelected(parent: android.widget.AdapterView<*>?) {}
            override fun onItemSelected(parent: android.widget.AdapterView<*>?, view: android.view.View?, position: Int, id: Long) {
                MatKeyPrefs.setTheme(this@SettingsActivity, themes[position])
            }
        }
        page.addView(themeSpinner)
        page.addView(actionButton("انتخاب تصویر پس‌زمینه از گالری") { chooseImage() })
        page.addView(actionButton("حذف تصویر پس‌زمینه") {
            MatKeyPrefs.setBackgroundUri(this, null)
            Toast.makeText(this, "تصویر پس‌زمینه حذف شد", Toast.LENGTH_SHORT).show()
        })
        page.addView(section("زبان پیش‌فرض"))
        val languageSpinner = Spinner(this)
        languageSpinner.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, languages.keys.toList())
        val currentIndex = languages.values.toList().indexOf(MatKeyPrefs.language(this)).coerceAtLeast(0)
        languageSpinner.setSelection(currentIndex)
        languageSpinner.onItemSelectedListener = object : android.widget.AdapterView.OnItemSelectedListener {
            override fun onNothingSelected(parent: android.widget.AdapterView<*>?) {}
            override fun onItemSelected(parent: android.widget.AdapterView<*>?, view: android.view.View?, position: Int, id: Long) {
                MatKeyPrefs.setLanguage(this@SettingsActivity, languages.values.toList()[position])
            }
        }
        page.addView(languageSpinner)
        page.addView(section("اندازه و رفتار"))
        val heightLabel = TextView(this).apply { setTextColor(Color.WHITE); textSize = 14f }
        page.addView(heightLabel)
        val seek = SeekBar(this).apply {
            max = 26
            progress = MatKeyPrefs.keyHeight(this@SettingsActivity) - 42
        }
        fun updateHeight() {
            val h = seek.progress + 42
            MatKeyPrefs.setKeyHeight(this, h)
            heightLabel.text = "ارتفاع کلیدها: $h"
        }
        seek.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(sb: SeekBar?, progress: Int, fromUser: Boolean) { updateHeight() }
            override fun onStartTrackingTouch(sb: SeekBar?) {}
            override fun onStopTrackingTouch(sb: SeekBar?) {}
        })
        page.addView(seek)
        page.addView(toggle("ردیف اعداد", MatKeyPrefs.numberRow(this)) { MatKeyPrefs.setNumberRow(this, it) })
        page.addView(toggle("پیشنهادهای ساده هنگام تایپ", MatKeyPrefs.suggestions(this)) { MatKeyPrefs.setSuggestions(this, it) })
        page.addView(toggle("صدای کلیدها (پیش‌فرض خاموش)", MatKeyPrefs.sound(this)) { MatKeyPrefs.setSound(this, it) })
        page.addView(toggle("لرزش کلیدها (پیش‌فرض خاموش)", MatKeyPrefs.haptic(this)) { MatKeyPrefs.setHaptic(this, it) })
        page.addView(section("استیکرهای شخصی"))
        page.addView(actionButton("افزودن استیکر از گالری") { chooseSticker() })
        page.addView(actionButton("مدیریت استیکرهای ذخیره‌شده") { manageStickers() })
        page.addView(section("حریم خصوصی"))
        page.addView(TextView(this).apply {
            text = "اطلاعات تایپ‌شده توسط MatKey به سرور ارسال نمی‌شود. این نسخه برای تنظیمات و عملکرد پایه به اینترنت نیاز ندارد."
            setTextColor(0xFFD0CEE2.toInt()); textSize = 14f
        })
        page.addView(actionButton("بازگشت") { finish() })
        updateHeight()
        setContentView(scroll)
    }

    private fun chooseSticker() {
        val i=Intent(Intent.ACTION_OPEN_DOCUMENT).apply{addCategory(Intent.CATEGORY_OPENABLE);type="image/*";addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)}
        try{startActivityForResult(i,stickerPickerCode)}catch(_:Exception){Toast.makeText(this,"باز کردن گالری ممکن نشد",Toast.LENGTH_SHORT).show()}
    }
    private fun manageStickers(){val fs=StickerStore.all(this);if(fs.isEmpty()){Toast.makeText(this,"استیکری ذخیره نشده است",Toast.LENGTH_SHORT).show();return};android.app.AlertDialog.Builder(this).setTitle("استیکرهای من").setItems(fs.map{"${it.name.take(8)} • ${it.length()/1024}KB"}.toTypedArray()){_,i->android.app.AlertDialog.Builder(this).setMessage("این استیکر حذف شود؟").setNegativeButton("لغو",null).setPositiveButton("حذف"){_,_->fs[i].delete();Toast.makeText(this,"حذف شد",Toast.LENGTH_SHORT).show()}.show()}.setNegativeButton("بستن",null).show()}
    private fun chooseImage() {
        try {
            val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                addCategory(Intent.CATEGORY_OPENABLE)
                type = "image/*"
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION)
            }
            startActivityForResult(intent, pickerCode)
        } catch (_: Exception) {
            Toast.makeText(this, "باز کردن انتخاب‌گر تصویر ممکن نشد.", Toast.LENGTH_LONG).show()
        }
    }

    @Deprecated("Document picker result")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (resultCode != RESULT_OK) return
        val uri: Uri = data?.data ?: return
        if(requestCode==stickerPickerCode){try{StickerStore.import(this,uri);Toast.makeText(this,"استیکر ذخیره شد",Toast.LENGTH_SHORT).show()}catch(_:Exception){Toast.makeText(this,"فایل تصویری معتبر زیر ۱۲ مگابایت انتخاب کن",Toast.LENGTH_LONG).show()};return}
        if (requestCode != pickerCode) return
        try {
            val readFlag = data.flags and Intent.FLAG_GRANT_READ_URI_PERMISSION
            if (readFlag != 0) {
                try { contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION) }
                catch (_: SecurityException) { /* Provider may offer temporary URI access only. */ }
            }
            // Keep previous preference unless a valid URI was returned.
            MatKeyPrefs.setBackgroundUri(this, uri.toString())
            Toast.makeText(this, "تصویر انتخاب شد.", Toast.LENGTH_SHORT).show()
        } catch (_: Exception) {
            Toast.makeText(this, "استفاده از این تصویر ممکن نیست؛ تصویر دیگری انتخاب کن.", Toast.LENGTH_LONG).show()
        }
    }

    private fun section(text: String) = TextView(this).apply {
        this.text = text; textSize = 18f; setTextColor(0xFFB9A4FF.toInt())
        setPadding(0, 24, 0, 8)
    }
    private fun actionButton(text: String, action: () -> Unit) = Button(this).apply {
        this.text = text; isAllCaps = false; setOnClickListener { action() }
    }
    private fun toggle(text: String, initial: Boolean, save: (Boolean) -> Unit) =
        Switch(this).apply {
            this.text = text; setTextColor(Color.WHITE); isChecked = initial
            setOnCheckedChangeListener { _, checked -> save(checked) }
        }
}
