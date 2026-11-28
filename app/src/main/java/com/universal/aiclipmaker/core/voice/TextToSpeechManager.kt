package com.universal.aiclipmaker.core.voice

import android.content.Context
import android.speech.tts.TextToSpeech
import com.universal.aiclipmaker.core.utils.FileUtils
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TextToSpeechManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private var tts: TextToSpeech? = null
    private var isReady = false

    fun initialize(onReady: () -> Unit = {}) {
        if (tts != null) {
            onReady()
            return
        }
        tts = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                tts?.language = Locale("hi", "IN")
                isReady = true
                onReady()
            }
        }
    }

    fun speak(text: String, pitch: Float = 1.0f, rate: Float = 1.0f) {
        if (!isReady) initialize()
        tts?.setPitch(pitch)
        tts?.setSpeechRate(rate)
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "tts_preview")
    }

    fun synthesizeToFile(text: String, pitch: Float = 1.0f, rate: Float = 1.0f): File {
        val outFile = FileUtils.createAudioOutputFile(context, "TTS")
        tts?.setPitch(pitch)
        tts?.setSpeechRate(rate)
        tts?.synthesizeToFile(text, null, outFile, "tts_export")
        return outFile
    }

    fun shutdown() {
        tts?.stop()
        tts?.shutdown()
        tts = null
        isReady = false
    }
}
