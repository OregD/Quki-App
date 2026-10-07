package com.prototype001.app.ui.core

import android.media.AudioManager
import android.media.ToneGenerator
import android.view.SoundEffectConstants
import android.view.View
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalView

class SoundEffectManager(private val view: View) {
    private var toneGenerator: ToneGenerator? = null

    init {
        try {
            toneGenerator = ToneGenerator(AudioManager.STREAM_MUSIC, 70)
        } catch (_: Exception) {
            toneGenerator = null
        }
    }

    fun playClickSound() {
        try {
            view.playSoundEffect(SoundEffectConstants.CLICK)
        } catch (_: Exception) {}

        try {
            toneGenerator?.startTone(ToneGenerator.TONE_PROP_BEEP, 20)
        } catch (_: Exception) {}
    }

    fun playSuccessSound() {
        try {
            toneGenerator?.startTone(ToneGenerator.TONE_PROP_ACK, 40)
        } catch (_: Exception) {}
    }

    fun playErrorSound() {
        try {
            toneGenerator?.startTone(ToneGenerator.TONE_PROP_NACK, 50)
        } catch (_: Exception) {}
    }
}

@Composable
fun rememberSoundEffectManager(): SoundEffectManager {
    val view = LocalView.current
    return remember(view) { SoundEffectManager(view) }
}