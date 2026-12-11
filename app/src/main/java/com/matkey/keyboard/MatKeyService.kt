package com.matkey.keyboard

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.inputmethodservice.InputMethodService
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.view.Gravity
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputConnection
import android.view.inputmethod.InputContentInfo
import android.content.ClipDescription
import android.widget.EditText
import android.widget.HorizontalScrollView
import android.widget.ScrollView
import android.text.TextWatcher
import android.text.Editable
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import android.net.Uri
import java.io.InputStream

class MatKeyService : InputMethodService() {
    private var language = "fa"
    private var symbolsMode = false
    private var emojiMode = false
    private var emojiCategory = "همه"
    private var emojiQuery = ""
    private lateinit var board: LinearLayout

    override fun onCreateInputView(): View {
        language = MatKeyPrefs.language(this)
        board = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(5, 6, 5, 6)
        }
        rebuild()
        return board
    }

    override fun onStartInput(attribute: EditorInfo?, restarting: Boolean) {
        super.onStartInput(attribute, restarting)
        if (!restarting && ::board.isInitialized) rebuild()
    }

    private fun rebuild() {
        if (!::board.isInitialized) return
        val palette = ThemePalette.get(this)
        board.removeAllViews()
        board.setBackgroundColor(palette.background)
        applySafeBackground()
        val toolbar = LinearLayout(this).apply { gravity = Gravity.CENTER }
        addTool(toolbar, "☷") { showClipboard() }
        addTool(toolbar, "☺") { emojiMode = !emojiMode; emojiCategory = "همه"; symbolsMode = false; rebuild() }
        addTool(toolbar, "▧") { emojiMode = true; emojiCategory = "استیکر"; symbolsMode = false; rebuild() }
        addTool(toolbar, language.uppercase()) { cycleLanguage() }
        addTool(toolbar, "⚙") {
            Toast.makeText(this, "تنظیمات را از برنامه MatKey باز کن", Toast.LENGTH_SHORT).show()
        }
        board.addView(toolbar)
        if (emojiMode) { showEmojiPanel(); return }
        if (MatKeyPrefs.numberRow(this)) addRow("1 2 3 4 5 6 7 8 9 0".split(" "))
        val rows = when {
            symbolsMode -> listOf(
                "1 2 3 4 5 6 7 8 9 0".split(" "),
                "@ # $ % & - + ( ) /".split(" "),
                "* \" ' : ; ! ?".split(" ")
            )
            language == "en" -> listOf(
                "q w e r t y u i o p".split(" "),
                "a s d f g h j k l".split(" "),
                "z x c v b n m".split(" ")
            )
            language == "fa" -> listOf(
                "ض ص ث ق ف غ ع ه خ ح ج چ".split(" "),
                "ش س ی ب ل ا ت ن م ک گ".split(" "),
                "ظ ط ز ر ذ د پ و".split(" ")
            )
            language == "ar" -> listOf(
                "ض ص ث ق ف غ ع ه خ ح ج".split(" "),
                "ش س ي ب ل ا ت ن م ك".split(" "),
                "ئ ء ؤ ر لا ى ة و".split(" ")
            )
            language == "tr" -> listOf(
                "q w e r t y u ı o p ğ ü".split(" "),
                "a s d f g h j k l ş i".split(" "),
                "z x c v b n m ö ç".split(" ")
            )
            language == "de" -> listOf(
                "q w e r t z u i o p ü".split(" "),
                "a s d f g h j k l ö ä".split(" "),
                "y x c v b n m".split(" ")
            )
            else -> listOf(
                "a z e r t y u i o p".split(" "),
                "q s d f g h j k l m".split(" "),
                "w x c v b n".split(" ")
            )
        }
        rows.forEach { addRow(it) }
        val bottom = LinearLayout(this).apply { gravity = Gravity.CENTER }
        addSpecial(bottom, "?123", 1) { symbolsMode = !symbolsMode; emojiMode = false; rebuild() }
        addSpecial(bottom, ",", 1) { commit(if (language == "en") "," else "،") }
        addSpecial(bottom, "🌐", 1) { cycleLanguage() }
        addSpecial(bottom, "English/فارسی", 2) { cycleLanguage() }
        addSpecial(bottom, "space", 3) { commit(" ") }
        addSpecial(bottom, "⌫", 1) { currentInputConnection?.deleteSurroundingText(1, 0) }
        addSpecial(bottom, "↵", 1) { enterAction() }
        board.addView(bottom)
    }


    private fun showEmojiPanel(){
        val search=EditText(this).apply{hint="جست‌وجوی ایموجی...";setSingleLine(true);textSize=14f;setText(emojiQuery);addTextChangedListener(object:TextWatcher{override fun beforeTextChanged(s:CharSequence?,start:Int,count:Int,after:Int){};override fun onTextChanged(s:CharSequence?,start:Int,before:Int,count:Int){emojiQuery=s?.toString().orEmpty();renderEmojiItems()};override fun afterTextChanged(s:Editable?){}})}
        board.addView(search,LinearLayout.LayoutParams(-1,42))
        val hsv=HorizontalScrollView(this).apply{isHorizontalScrollBarEnabled=false};val cats=LinearLayout(this).apply{gravity=Gravity.CENTER_VERTICAL}
        (EmojiCatalog.categories+"استیکر").forEach{cat->val b=Button(this).apply{text=cat;isAllCaps=false;textSize=11f;setOnClickListener{emojiCategory=cat;rebuild()}};cats.addView(b)};hsv.addView(cats);board.addView(hsv)
        renderEmojiItems()
        val actions=LinearLayout(this).apply{gravity=Gravity.CENTER};addTool(actions,"★"){showEmojiSaved("favorites","علاقه‌مندی‌ها")};addTool(actions,"◷"){showEmojiSaved("recent","اخیر")};addTool(actions,"⌨"){emojiMode=false;emojiQuery="";rebuild()};board.addView(actions)
    }
    private fun renderEmojiItems(){
        if(!::board.isInitialized)return
        // Replace only the grid container, leaving search and category controls intact.
        if(board.childCount<3)return
        val old=board.getChildAt(2);if(old.tag=="emoji-grid")board.removeViewAt(2)
        val scroll=ScrollView(this);val grid=android.widget.GridLayout(this).apply{columnCount=8}
        if(emojiCategory=="استیکر"){
            StickerStore.all(this).forEach{f->val tile=TextView(this).apply{text="▧";textSize=27f;gravity=Gravity.CENTER;setTextColor(Color.WHITE);setOnClickListener{sendSticker(f)};setOnLongClickListener{android.app.AlertDialog.Builder(this@MatKeyService).setMessage("استیکر حذف شود؟").setNegativeButton("لغو",null).setPositiveButton("حذف"){_,_->f.delete();rebuild()}.show();true}};grid.addView(tile,android.widget.GridLayout.LayoutParams().apply{width=0;height=44;columnSpec=android.widget.GridLayout.spec(android.widget.GridLayout.UNDEFINED,1f)})}
            if(StickerStore.all(this).isEmpty())grid.addView(TextView(this).apply{text="از تنظیمات MatKey استیکر به گالری شخصی اضافه کن";setTextColor(Color.WHITE);textSize=12f})
        }else{
            val q=emojiQuery.trim().lowercase();EmojiCatalog.items.filter{(emojiCategory=="همه"||it.category==emojiCategory)&&(q.isEmpty()||it.keywords.contains(q)||it.category.contains(q)||it.value.contains(q))}.forEach{item->val tile=TextView(this).apply{text=item.value;textSize=25f;gravity=Gravity.CENTER;setTextColor(Color.WHITE);setOnClickListener{commit(item.value);rememberEmoji(item.value)};setOnLongClickListener{toggleFavorite(item.value);true}};grid.addView(tile,android.widget.GridLayout.LayoutParams().apply{width=0;height=43;columnSpec=android.widget.GridLayout.spec(android.widget.GridLayout.UNDEFINED,1f)})}
        }
        scroll.addView(grid);scroll.tag="emoji-grid";board.addView(scroll,2,LinearLayout.LayoutParams(-1,170))
    }
    private fun rememberEmoji(v:String){val p=getSharedPreferences("matkey_emoji",MODE_PRIVATE);val l=p.getString("recent","").orEmpty().split(" ").filter{it.isNotBlank()}.toMutableList();l.remove(v);l.add(0,v);p.edit().putString("recent",l.take(40).joinToString(" ")).apply()}
    private fun toggleFavorite(v:String){val p=getSharedPreferences("matkey_emoji",MODE_PRIVATE);val set=p.getStringSet("favorites",emptySet())?.toMutableSet()?:mutableSetOf();if(!set.add(v))set.remove(v);p.edit().putStringSet("favorites",set).apply();Toast.makeText(this,if(set.contains(v))"به علاقه‌مندی‌ها اضافه شد" else "حذف شد",Toast.LENGTH_SHORT).show()}
    private fun showEmojiSaved(key:String,title:String){val p=getSharedPreferences("matkey_emoji",MODE_PRIVATE);val list=if(key=="recent")p.getString(key,"").orEmpty().split(" ").filter{it.isNotBlank()}else p.getStringSet(key,emptySet()).orEmpty().toList();if(list.isEmpty()){Toast.makeText(this,"موردی وجود ندارد",Toast.LENGTH_SHORT).show();return};android.app.AlertDialog.Builder(this).setTitle(title).setItems(list.toTypedArray()){_,i->commit(list[i])}.show()}
    private fun sendSticker(file:java.io.File){try{val uri=StickerStore.uri(this,file);val mime=contentResolver.getType(uri)?:"image/png";val info=InputContentInfo(uri,ClipDescription("MatKey sticker",arrayOf(mime)),null);val ok=currentInputConnection?.commitContent(info,InputConnection.INPUT_CONTENT_GRANT_READ_URI_PERMISSION,null)?:false;if(!ok)Toast.makeText(this,"برنامه مقصد ارسال تصویر از کیبورد را پشتیبانی نمی‌کند",Toast.LENGTH_LONG).show()}catch(_:Exception){Toast.makeText(this,"ارسال استیکر ممکن نشد",Toast.LENGTH_SHORT).show()}}

    private fun addRow(keys: List<String>) {
        val row = LinearLayout(this).apply { gravity = Gravity.CENTER }
        keys.forEach { symbol -> row.addView(makeKey(symbol, 1f) { commit(symbol) }) }
        if (!emojiMode && !symbolsMode && keys.size < 11) {
            row.addView(makeKey("⌫", 1f) { currentInputConnection?.deleteSurroundingText(1, 0) })
        }
        board.addView(row)
    }

    private fun addTool(row: LinearLayout, title: String, action: () -> Unit) {
        row.addView(makeKey(title, 1f, 38) { action() })
    }

    private fun addSpecial(row: LinearLayout, title: String, weight: Int, action: () -> Unit) {
        row.addView(makeKey(title, weight.toFloat(), 45) { action() })
    }

    private fun makeKey(label: String, weight: Float, fallbackHeight: Int = MatKeyPrefs.keyHeight(this), action: () -> Unit): Button {
        val palette = ThemePalette.get(this)
        return Button(this).apply {
            text = label
            isAllCaps = false
            textSize = when { label.length > 5 -> 10f; label.length > 2 -> 12f; else -> 17f }
            setTextColor(palette.text)
            typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
            background = GradientDrawable().apply {
                setColor(palette.key)
                cornerRadius = 11f
                setStroke(1, palette.accent and 0x44FFFFFF)
            }
            val lp = LinearLayout.LayoutParams(0, fallbackHeight, weight)
            lp.setMargins(2, 2, 2, 2)
            layoutParams = lp
            setOnClickListener {
                if (MatKeyPrefs.haptic(this@MatKeyService)) vibrate()
                if (MatKeyPrefs.sound(this@MatKeyService)) playClick()
                action()
            }
            setOnLongClickListener {
                if (label.length == 1 && label[0].isLetter()) {
                    commit(label.uppercase())
                    true
                } else false
            }
        }
    }

    private fun commit(text: String) {
        currentInputConnection?.commitText(text, 1)
    }

    private fun enterAction() {
        val info = currentInputEditorInfo
        val action = info?.imeOptions?.and(EditorInfo.IME_MASK_ACTION) ?: EditorInfo.IME_ACTION_NONE
        if (action != EditorInfo.IME_ACTION_NONE && action != EditorInfo.IME_ACTION_UNSPECIFIED) {
            currentInputConnection?.performEditorAction(action)
        } else {
            currentInputConnection?.commitText("\n", 1)
        }
    }

    private fun cycleLanguage() {
        val order = listOf("fa", "en", "ar", "tr", "de", "fr")
        language = order[(order.indexOf(language).coerceAtLeast(0) + 1) % order.size]
        MatKeyPrefs.setLanguage(this, language)
        symbolsMode = false
        emojiMode = false
        rebuild()
    }

    private fun showClipboard() {
        val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val item = clipboard.primaryClip?.getItemAt(0)
        val text = item?.coerceToText(this)?.toString()
        if (text.isNullOrEmpty()) {
            Toast.makeText(this, "متنی در کلیپ‌بورد نیست", Toast.LENGTH_SHORT).show()
        } else {
            currentInputConnection?.commitText(text, 1)
        }
    }

    private fun applySafeBackground() {
        val raw = MatKeyPrefs.backgroundUri(this) ?: return
        try {
            val uri = Uri.parse(raw)
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return
            val options = BitmapFactory.Options().apply { inSampleSize = 16 }
            val bitmap = contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, options)
            } ?: return
            // Background is intentionally kept subtle and bounded in memory.
            board.background = android.graphics.drawable.BitmapDrawable(resources, bitmap).apply {
                alpha = 48
            }
        } catch (_: Exception) {
            // A revoked, malformed, or unsupported URI must never crash the IME.
            MatKeyPrefs.setBackgroundUri(this, null)
        }
    }

    private fun vibrate() {
        try {
            val vibrator = getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
            if (Build.VERSION.SDK_INT >= 26) vibrator.vibrate(VibrationEffect.createOneShot(12, 35))
            else @Suppress("DEPRECATION") vibrator.vibrate(12)
        } catch (_: Exception) {}
    }

    private fun playClick() {
        try {
            val audio = getSystemService(Context.AUDIO_SERVICE) as android.media.AudioManager
            audio.playSoundEffect(android.media.AudioManager.FX_KEYPRESS_STANDARD)
        } catch (_: Exception) {}
    }
}
