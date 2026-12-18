package com.example.ui.components

import android.content.Context
import android.speech.tts.TextToSpeech
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import java.util.Locale

@Stable
class OfflineSpeechSpeaker(context: Context) {
    private var tts: TextToSpeech? = null
    var isAvailable by mutableStateOf(false)
        private set
    var activeLocaleLabel by mutableStateOf("en-US")
        private set

    init {
        try {
            tts = TextToSpeech(context.applicationContext) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    val usResult = tts?.setLanguage(Locale.US)
                    val usSupported = usResult != null &&
                        usResult != TextToSpeech.LANG_MISSING_DATA &&
                        usResult != TextToSpeech.LANG_NOT_SUPPORTED
                    if (usSupported) {
                        activeLocaleLabel = "en-US"
                        isAvailable = true
                    } else {
                        val gbResult = tts?.setLanguage(Locale.UK)
                        val gbSupported = gbResult != null &&
                            gbResult != TextToSpeech.LANG_MISSING_DATA &&
                            gbResult != TextToSpeech.LANG_NOT_SUPPORTED
                        if (gbSupported) {
                            activeLocaleLabel = "en-GB"
                            isAvailable = true
                        } else {
                            isAvailable = false
                        }
                    }
                } else {
                    isAvailable = false
                }
            }
        } catch (_: Exception) {
            isAvailable = false
        }
    }

    fun speak(text: String): Boolean {
        val engine = tts
        if (!isAvailable || engine == null || text.isBlank()) return false
        return try {
            engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, "sandcat_tts_${text.hashCode()}") ==
                TextToSpeech.SUCCESS
        } catch (_: Exception) {
            false
        }
    }

    fun stop() {
        try {
            tts?.stop()
        } catch (_: Exception) {
            // Ignore safe cleanup errors
        }
    }

    fun shutdown() {
        try {
            tts?.stop()
            tts?.shutdown()
        } catch (_: Exception) {
            // Ignore safe cleanup errors
        } finally {
            tts = null
            isAvailable = false
        }
    }
}

@Composable
fun rememberOfflineSpeechSpeaker(): OfflineSpeechSpeaker {
    val context = LocalContext.current
    val speaker = remember(context) { OfflineSpeechSpeaker(context) }
    DisposableEffect(speaker) {
        onDispose {
            speaker.shutdown()
        }
    }
    return speaker
}
