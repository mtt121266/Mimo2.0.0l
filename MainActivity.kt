package com.mimo.assistant

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Bundle
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import java.util.Locale

class MainActivity : Activity(), TextToSpeech.OnInitListener {
    private lateinit var speech: TextToSpeech
    private lateinit var status: TextView
    private lateinit var orb: OrbView
    private val requestCode = 42

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(7, 9, 22)
        window.navigationBarColor = Color.rgb(7, 9, 22)
        speech = TextToSpeech(this, this)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(28, 36, 28, 28)
            setBackgroundColor(Color.rgb(7, 9, 22))
        }
        val title = TextView(this).apply {
            text = "M I M O"; textSize = 30f
            setTextColor(Color.WHITE); gravity = Gravity.CENTER
        }
        val subtitle = TextView(this).apply {
            text = "YOUR VOICE ASSISTANT"; textSize = 11f
            setTextColor(Color.rgb(135, 157, 205)); gravity = Gravity.CENTER
        }
        orb = OrbView(this)
        status = TextView(this).apply {
            text = "سلام! من میمو هستم."; textSize = 18f
            setTextColor(Color.WHITE); gravity = Gravity.CENTER
        }
        val button = Button(this).apply {
            text = "🎙  صحبت با میمو"
            setOnClickListener { startListening() }
        }
        val hint = TextView(this).apply {
            text = "برای شروع، دکمه میکروفون را بزن"
            textSize = 12f; setTextColor(Color.LTGRAY); gravity = Gravity.CENTER
        }
        layout.addView(title)
        layout.addView(subtitle)
        layout.addView(orb, LinearLayout.LayoutParams(300, 300))
        layout.addView(status)
        layout.addView(button)
        layout.addView(hint)
        setContentView(layout)
    }

    private fun startListening() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO)
            != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.RECORD_AUDIO), requestCode)
            return
        }
        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            status.text = "سرویس تشخیص گفتار روی این دستگاه در دسترس نیست."
            return
        }
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "fa-IR")
            putExtra(RecognizerIntent.EXTRA_PROMPT, "با میمو صحبت کن")
        }
        try {
            status.text = "دارم گوش می‌دم..."
            startActivityForResult(intent, 100)
        } catch (_: Exception) {
            status.text = "اجرای تشخیص گفتار ناموفق بود."
        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, results: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, results)
        if (requestCode == this.requestCode && results.isNotEmpty() && results[0] == PackageManager.PERMISSION_GRANTED) {
            startListening()
        } else {
            status.text = "برای شنیدن صدایت باید اجازه میکروفون بدهی."
        }
    }

    @Deprecated("Legacy speech activity result")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 100 && resultCode == RESULT_OK) {
            val words = data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            val heard = words?.firstOrNull() ?: return
            status.text = "تو گفتی: $heard"
            respond(heard)
        } else if (requestCode == 100) {
            status.text = "صدا دریافت نشد؛ دوباره امتحان کن."
        }
    }

    private fun respond(text: String) {
        val lower = text.lowercase(Locale.ROOT)
        val answer = when {
            text.contains("سلام") || lower.contains("hello") -> "سلام! خوش اومدی. من میمو هستم."
            text.contains("اسمت") || lower.contains("your name") -> "اسم من میمو است."
            text.contains("خوبی") || lower.contains("how are you") -> "ممنون! آماده کمک هستم."
            else -> "صدات رو شنیدم. برای پاسخ‌های هوشمند آنلاین، اتصال امن به سرویس هوش مصنوعی باید اضافه بشه."
        }
        status.text = answer
        val locale = if (text.any { it in 'آ'..'ی' }) Locale("fa", "IR") else Locale.US
        speech.language = locale
        speech.speak(answer, TextToSpeech.QUEUE_FLUSH, null, "mimo_reply")
    }

    override fun onInit(result: Int) {
        if (result == TextToSpeech.SUCCESS) speech.language = Locale("fa", "IR")
    }

    override fun onDestroy() {
        if (::speech.isInitialized) { speech.stop(); speech.shutdown() }
        super.onDestroy()
    }
}
