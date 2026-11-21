package com.example.starjar.ui

import android.speech.tts.TextToSpeech
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext

/** Reads item names aloud for pre-readers, in the app language (uses the phone's own voice). */
@Composable
fun rememberSpeaker(): (String) -> Unit {
    val context = LocalContext.current
    val locale = LocalConfiguration.current.locales[0]
    var tts by remember { mutableStateOf<TextToSpeech?>(null) }

    DisposableEffect(locale) {
        var engine: TextToSpeech? = null
        engine = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                engine?.setLanguage(locale)
                tts = engine
            }
        }
        onDispose {
            engine?.shutdown()
            tts = null
        }
    }
    return { text -> tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "item") }
}
