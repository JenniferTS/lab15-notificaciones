package com.bpareja.pomodorotec

import android.Manifest
import android.app.Application
import android.app.Notification
import android.app.NotificationManager
import androidx.test.core.app.ApplicationProvider
import com.bpareja.pomodorotec.pomodoro.PomodoroViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class PomodoroNotificationsTest {

    private lateinit var app: Application
    private lateinit var manager: NotificationManager
    private lateinit var viewModel: PomodoroViewModel

    @Before
    fun setUp() {
        app = ApplicationProvider.getApplicationContext()
        shadowOf(app).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)
        manager = app.getSystemService(NotificationManager::class.java)
        PomodoroNotifications.createChannels(app)
        viewModel = PomodoroViewModel(app)
        viewModel.setTestMode(true) // 20 s de concentración y 10 s de descanso
    }

    private fun notificaciones() = shadowOf(manager).allNotifications

    private fun titulo(n: Notification) = n.extras.getString(Notification.EXTRA_TITLE)

    @Test
    fun seCreanLosDosCanales() {
        val ids = manager.notificationChannels.map { it.id }
        assertTrue(ids.contains(PomodoroNotifications.CHANNEL_FOCUS))
        assertTrue(ids.contains(PomodoroNotifications.CHANNEL_BREAK))
        assertFalse(ids.contains("pomodoro_channel"))
    }

    @Test
    fun alIniciarSaleLaNotificacionDeConcentracion() {
        viewModel.startFocusSession()
        val n = notificaciones().single()
        assertEquals(PomodoroNotifications.CHANNEL_FOCUS, n.channelId)
        assertTrue(titulo(n)!!.contains("Concentración"))
    }

    @Test
    fun alPausarElBotonPasaAReanudar() {
        viewModel.startFocusSession()
        assertEquals("Pausar", notificaciones().single().actions.first().title.toString())
        viewModel.pauseTimer()
        val n = notificaciones().single()
        assertEquals("Reanudar", n.actions.first().title.toString())
        assertTrue(titulo(n)!!.contains("pausa"))
        viewModel.resumeTimer()
        assertEquals("Pausar", notificaciones().single().actions.first().title.toString())
    }

    @Test
    fun terminarQuitaLaNotificacion() {
        viewModel.startFocusSession()
        viewModel.resetTimer()
        assertTrue(notificaciones().isEmpty())
    }

    @Test
    fun sinPermisoNoSePublicaNada() {
        shadowOf(app).denyPermissions(Manifest.permission.POST_NOTIFICATIONS)
        viewModel.startFocusSession()
        assertTrue(notificaciones().isEmpty())
    }
}
