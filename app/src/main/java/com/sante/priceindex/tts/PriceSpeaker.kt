package com.sante.priceindex.tts

import android.content.Context
import android.speech.tts.TextToSpeech
import java.util.Locale

class PriceSpeaker(context: Context) : TextToSpeech.OnInitListener {
    private var tts: TextToSpeech? = TextToSpeech(context.applicationContext, this)
    @Volatile private var initialized = false
    @Volatile private var ready = false
    @Volatile private var failed = false

    override fun onInit(status: Int) {
        initialized = true
        if (status == TextToSpeech.SUCCESS) {
            failed = false
            setLanguage("en-IN")
        } else {
            ready = false
            failed = true
        }
    }

    fun setLanguage(tag: String): Boolean {
        val engine = tts ?: return false
        if (!initialized) return false
        val locale = if (tag.equals("en-IN", ignoreCase = true)) Locale("en", "IN") else Locale.forLanguageTag(tag)
        val result = engine.setLanguage(locale)
        ready = result != TextToSpeech.LANG_MISSING_DATA && result != TextToSpeech.LANG_NOT_SUPPORTED
        failed = !ready
        return ready
    }

    fun speak(text: String): Boolean {
        val engine = tts ?: return false
        if (!ready || text.isBlank()) return false
        return engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, "price-${System.currentTimeMillis()}") != TextToSpeech.ERROR
    }

    fun isReady(): Boolean = ready

    fun hasFailed(): Boolean = failed

    fun shutdown() {
        tts?.stop()
        tts?.shutdown()
        tts = null
        initialized = false
        ready = false
    }
}