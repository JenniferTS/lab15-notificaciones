package com.bpareja.pomodorotec

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import com.bpareja.pomodorotec.pomodoro.PomodoroScreen
import com.bpareja.pomodorotec.pomodoro.PomodoroViewModel


class MainActivity : ComponentActivity() {

    private val viewModel: PomodoroViewModel by viewModels()


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        viewModel.updateTimerData()

        // Canales de notificación (concentración y descanso)
        PomodoroNotifications.createChannels(this)

        // El permiso POST_NOTIFICATIONS (Android 13+) se pide desde PomodoroScreen
        setContent {
            PomodoroScreen(viewModel)
        }
    }

    companion object {
        const val NOTIFICATION_ID = 1
    }
}
