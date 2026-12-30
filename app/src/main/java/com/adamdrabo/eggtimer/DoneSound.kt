package com.adamdrabo.eggtimer

import android.media.AudioManager
import android.media.ToneGenerator
import kotlinx.coroutines.delay

suspend fun playDoneSound() {
    val generator = runCatching {
        ToneGenerator(AudioManager.STREAM_ALARM, ToneGenerator.MAX_VOLUME)
    }.getOrNull() ?: return
    try {
        repeat(5) {
            generator.startTone(ToneGenerator.TONE_PROP_ACK)
            delay(700)
        }
    } finally {
        generator.release()
    }
}
