# Cómo funcionan las notificaciones de PomodoroTec

Documento del ejercicio 1 del laboratorio 15. Está escrito leyendo el código del proyecto base, antes de cambiar nada de las notificaciones.

## 1. Piezas que intervienen

| Pieza | Dónde está | Para qué sirve |
|---|---|---|
| Permiso `POST_NOTIFICATIONS` | `AndroidManifest.xml` y `MainActivity.requestNotificationPermission()` | Desde Android 13 hay que pedirlo en ejecución, si no la notificación no se muestra. |
| Canal `pomodoro_channel` | `MainActivity.createNotificationChannel()` | Desde Android 8 toda notificación pertenece a un canal; ahí se define la importancia. |
| `NotificationCompat.Builder` | `PomodoroViewModel.showNotification()` | Arma el contenido: ícono, título, texto, imagen, color y botones. |
| `PendingIntent` | `PomodoroViewModel.showNotification()` | Permiten que al tocar la notificación o un botón se ejecute algo de la app. |
| `PomodoroReceiver` | `PomodoroReceiver.kt` | `BroadcastReceiver` que recibe las acciones de los botones y llama al ViewModel. |
| `NotificationManagerCompat.notify()` | `PomodoroViewModel.showNotification()` | Publica la notificación con el id `NOTIFICATION_ID = 1`. |

## 2. Permiso

En el manifiesto está `<uses-permission android:name="android.permission.POST_NOTIFICATIONS" />`. Como es un permiso "peligroso" desde la API 33, `MainActivity` revisa con `ContextCompat.checkSelfPermission` y, si no está concedido, llama a `ActivityCompat.requestPermissions`. Antes de Android 13 no hace falta pedir nada, por eso todo va dentro de `Build.VERSION.SDK_INT >= TIRAMISU`.

Antes de publicar, el ViewModel vuelve a comprobar el permiso y solo llama a `notify()` si está concedido; si el usuario lo negó, la app sigue funcionando pero sin avisos.

## 3. Canal

```kotlin
val channel = NotificationChannel(CHANNEL_ID, "Canal Pomodoro", NotificationManager.IMPORTANCE_HIGH)
notificationManager.createNotificationChannel(channel)
```

Se crea en `onCreate` de la actividad. Crear un canal que ya existe no hace nada, así que no importa que se ejecute cada vez que se abre la app. La importancia `HIGH` es la que hace que la notificación salga como banner flotante con sonido.

## 4. Contenido de la notificación

En `showNotification(title, message)` se arma con `NotificationCompat.Builder(context, CHANNEL_ID)`:

- `setSmallIcon`: ícono distinto según la fase (un objetivo para concentración, una taza para descanso).
- `setContentTitle` y `setContentText`: el título cambia según la fase (por ejemplo "¡Tiempo de Concentración!") y el texto muestra el tiempo restante.
- `setStyle(BigPictureStyle)`: al expandir la notificación aparece una imagen (`focus_image` o `break_image`).
- `setColor` y `setColorized`: rojo para concentración y verde para descanso.
- `setProgress(100, progress, false)`: barra de progreso determinada.
- `setCategory(CATEGORY_ALARM)` y `setPriority(PRIORITY_MAX)`.
- `setAutoCancel(true)`: se quita al tocarla.

## 5. PendingIntent y botones

Al tocar el cuerpo de la notificación se abre `MainActivity` con `PendingIntent.getActivity` y la bandera `FLAG_ACTIVITY_REORDER_TO_FRONT`, que trae al frente la actividad que ya existe en lugar de crear otra; por eso el contador no se reinicia.

Los botones (`addAction`) usan `PendingIntent.getBroadcast` hacia `PomodoroReceiver` con una acción de texto distinta cada uno: `PAUSE_TIMER`, `RESUME_TIMER`, `END_TIMER` y, solo en el descanso, `SKIP_BREAK`. Cada uno lleva un `requestCode` diferente (1 a 4); si todos usaran el mismo, Android los trataría como el mismo PendingIntent. Todos usan `FLAG_IMMUTABLE`, obligatorio desde Android 12.

El receptor llega al ViewModel a través de `PomodoroViewModel.instance`, una referencia estática que se guarda en el `init`.

## 6. Cuándo se dispara cada notificación

1. Al apretar **Iniciar** se llama a `startFocusSession()`, que muestra "Inicio de Concentración" y arranca el `CountDownTimer`.
2. Cuando el contador de concentración llega a cero, `onFinish()` llama a `startBreakSession()`, que muestra "Inicio de Descanso".
3. Cuando termina el descanso, `onFinish()` vuelve a llamar a `startFocusSession()` y se repite el ciclo.

## 7. Cosas que noté

- En `app/build.gradle.kts` está la dependencia de WorkManager, pero en el código no se usa ningún `Worker`; las notificaciones salen del `CountDownTimer` del ViewModel. Si Android cierra la app en segundo plano, las notificaciones de fin de fase ya no se disparan.
- `setSound`, `setVibrate` y `setLights` del builder no tienen efecto desde Android 8: el sonido y la vibración los decide el canal, que en el proyecto base no los configura.
- Los botones Pausar y Reanudar aparecen siempre juntos y la notificación no cambia al pausar.
