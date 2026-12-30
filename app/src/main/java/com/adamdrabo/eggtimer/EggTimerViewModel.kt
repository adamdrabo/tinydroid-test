package com.adamdrabo.eggtimer

import android.os.SystemClock
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class EggTimerViewModel : ViewModel() {
    var timer by mutableStateOf(EggTimer())
        private set

    private var countdown: Job? = null

    fun select(doneness: Doneness) {
        if (timer.status == TimerStatus.DONE) countdown?.cancel()
        timer = timer.select(doneness)
    }

    fun toggle() {
        if (timer.status == TimerStatus.RUNNING) pause() else start()
    }

    fun reset() {
        countdown?.cancel()
        timer = timer.reset()
    }

    private fun start() {
        countdown?.cancel()
        timer = timer.start(SystemClock.elapsedRealtime())
        countdown = viewModelScope.launch {
            while (timer.status == TimerStatus.RUNNING) {
                delay(100)
                timer = timer.tick(SystemClock.elapsedRealtime())
            }
            playDoneSound()
        }
    }

    private fun pause() {
        countdown?.cancel()
        timer = timer.pause(SystemClock.elapsedRealtime())
    }
}
