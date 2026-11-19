package com.bpareja.pomodorotec

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.graphics.Color
import android.media.AudioAttributes
import android.media.RingtoneManager
import com.bpareja.pomodorotec.pomodoro.Phase

// Canales de la app: uno para concentración y otro para descanso, así el usuario
// puede silenciar uno sin perder el otro desde los ajustes del sistema.
object PomodoroNotifications {
    const val CHANNEL_FOCUS = "pomodoro_focus"
    const val CHANNEL_BREAK = "pomodoro_break"
    private const val OLD_CHANNEL = "pomodoro_channel"

    fun channelFor(phase: Phase?): String =
        if (phase == Phase.BREAK) CHANNEL_BREAK else CHANNEL_FOCUS

    fun createChannels(context: Context) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        // El canal de la versión base ya no se usa
        manager.deleteNotificationChannel(OLD_CHANNEL)

        val sound = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
        val audio = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_NOTIFICATION)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        val focus = NotificationChannel(CHANNEL_FOCUS, "Concentración", NotificationManager.IMPORTANCE_HIGH).apply {
            description = "Avisos cuando empieza una sesión de concentración"
            setSound(sound, audio)
            enableVibration(true)
            vibrationPattern = longArrayOf(0, 100, 100, 100)
            enableLights(true)
            lightColor = Color.rgb(178, 34, 34)
            lockscreenVisibility = Notification.VISIBILITY_PUBLIC
        }
        val rest = NotificationChannel(CHANNEL_BREAK, "Descanso", NotificationManager.IMPORTANCE_HIGH).apply {
            description = "Avisos cuando empieza un descanso"
            setSound(sound, audio)
            enableVibration(true)
            vibrationPattern = longArrayOf(0, 500, 500)
            enableLights(true)
            lightColor = Color.rgb(46, 139, 87)
            lockscreenVisibility = Notification.VISIBILITY_PUBLIC
        }
        manager.createNotificationChannels(listOf(focus, rest))
    }
}
