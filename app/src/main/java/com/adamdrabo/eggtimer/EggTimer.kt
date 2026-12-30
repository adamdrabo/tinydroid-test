package com.adamdrabo.eggtimer

enum class Doneness(val minutes: Int) {
    SOFT(3),
    MEDIUM(6),
    HARD(10);

    val durationMillis: Long get() = minutes * 60_000L
}

enum class TimerStatus { READY, RUNNING, PAUSED, DONE }

data class EggTimer(
    val doneness: Doneness = Doneness.SOFT,
    val status: TimerStatus = TimerStatus.READY,
    val remainingMillis: Long = doneness.durationMillis,
    val endsAtMillis: Long = 0L
) {
    val progress: Float
        get() = 1f - remainingMillis.toFloat() / doneness.durationMillis

    fun select(newDoneness: Doneness): EggTimer =
        if (status == TimerStatus.RUNNING) this else EggTimer(newDoneness)

    fun start(nowMillis: Long): EggTimer {
        if (status == TimerStatus.RUNNING) return this
        val timer = if (status == TimerStatus.DONE) reset() else this
        return timer.copy(
            status = TimerStatus.RUNNING,
            endsAtMillis = nowMillis + timer.remainingMillis
        )
    }

    fun pause(nowMillis: Long): EggTimer {
        val updated = tick(nowMillis)
        return if (updated.status == TimerStatus.RUNNING) updated.copy(status = TimerStatus.PAUSED) else updated
    }

    fun tick(nowMillis: Long): EggTimer {
        if (status != TimerStatus.RUNNING) return this
        val remaining = (endsAtMillis - nowMillis).coerceAtLeast(0L)
        return copy(
            remainingMillis = remaining,
            status = if (remaining == 0L) TimerStatus.DONE else TimerStatus.RUNNING
        )
    }

    fun reset(): EggTimer = EggTimer(doneness)
}

fun formatTime(millis: Long): String {
    val totalSeconds = (millis + 999) / 1000
    val minutes = (totalSeconds / 60).toString().padStart(2, '0')
    val seconds = (totalSeconds % 60).toString().padStart(2, '0')
    return "$minutes:$seconds"
}
