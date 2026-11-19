package com.bpareja.pomodorotec.pomodoro

// Duraciones de cada fase. El modo prueba deja los tiempos en segundos para
// poder ver las notificaciones sin esperar 25 minutos.
object PomodoroConfig {
    private const val FOCUS_MINUTES = 25L
    private const val BREAK_MINUTES = 5L
    private const val TEST_FOCUS_SECONDS = 20L
    private const val TEST_BREAK_SECONDS = 10L

    fun focusMillis(testMode: Boolean): Long =
        if (testMode) TEST_FOCUS_SECONDS * 1000L else FOCUS_MINUTES * 60 * 1000L

    fun breakMillis(testMode: Boolean): Long =
        if (testMode) TEST_BREAK_SECONDS * 1000L else BREAK_MINUTES * 60 * 1000L

    fun format(millis: Long): String {
        val totalSeconds = millis / 1000
        return String.format("%02d:%02d", totalSeconds / 60, totalSeconds % 60)
    }
}
