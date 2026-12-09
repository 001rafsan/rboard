package com.rboard.ime.voice

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.speech.RecognizerIntent
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow

object VoiceBridge {
    private val _results = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val results = _results.asSharedFlow()
    fun emit(text: String) { _results.tryEmit(text) }
}

class VoiceInputActivity : Activity() {
    companion object {
        const val EXTRA_LOCALE = "extra_locale"
        private const val REQ_VOICE = 7001
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val locale = intent.getStringExtra(EXTRA_LOCALE) ?: "en-US"
        val voiceIntent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, locale)
            putExtra(RecognizerIntent.EXTRA_PROMPT, "rboard Voice Typing ($locale)...")
        }
        runCatching { startActivityForResult(voiceIntent, REQ_VOICE) }.onFailure { finish() }
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == REQ_VOICE && resultCode == RESULT_OK) {
            val text = data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()
            if (!text.isNullOrBlank()) VoiceBridge.emit(text)
        }
        finish()
    }
}
