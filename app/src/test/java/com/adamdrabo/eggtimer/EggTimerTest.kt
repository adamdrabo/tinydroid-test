package com.adamdrabo.eggtimer

import org.junit.Assert.assertEquals
import org.junit.Test

class EggTimerTest {
    @Test
    fun `runs from start to done`() {
        val started = EggTimer(Doneness.SOFT).start(nowMillis = 1_000L)
        val halfway = started.tick(nowMillis = 91_000L)
        val finished = halfway.tick(nowMillis = 500_000L)

        assertEquals(TimerStatus.RUNNING, halfway.status)
        assertEquals(90_000L, halfway.remainingMillis)
        assertEquals(0.5f, halfway.progress, 0.001f)
        assertEquals(TimerStatus.DONE, finished.status)
        assertEquals(0L, finished.remainingMillis)
    }

    @Test
    fun `time spent in pause is not counted`() {
        val paused = EggTimer(Doneness.MEDIUM).start(0L).pause(60_000L)
        val resumed = paused.start(600_000L).tick(660_000L)

        assertEquals(TimerStatus.PAUSED, paused.status)
        assertEquals(300_000L, paused.remainingMillis)
        assertEquals(240_000L, resumed.remainingMillis)
    }

    @Test
    fun `doneness cannot change while running`() {
        val running = EggTimer(Doneness.SOFT).start(0L)

        assertEquals(running, running.select(Doneness.HARD))
        assertEquals(EggTimer(Doneness.HARD), running.pause(5_000L).select(Doneness.HARD))
    }

    @Test
    fun `starting again after done uses the full duration`() {
        val restarted = EggTimer(Doneness.HARD).start(0L).tick(600_000L).start(700_000L)

        assertEquals(TimerStatus.RUNNING, restarted.status)
        assertEquals(600_000L, restarted.remainingMillis)
    }

    @Test
    fun `reset keeps the selected doneness`() {
        assertEquals(EggTimer(Doneness.MEDIUM), EggTimer(Doneness.MEDIUM).start(0L).tick(9_000L).reset())
    }

    @Test
    fun `time is rounded up to the next second`() {
        assertEquals("10:00", formatTime(600_000L))
        assertEquals("03:00", formatTime(179_001L))
        assertEquals("00:01", formatTime(1L))
        assertEquals("00:00", formatTime(0L))
    }
}
