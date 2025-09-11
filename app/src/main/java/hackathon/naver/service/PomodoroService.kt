package hackathon.naver.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Binder
import android.os.Build
import android.os.CountDownTimer
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import hackathon.naver.MainActivity
import hackathon.naver.R

class PomodoroService : Service() {

    companion object {
        const val ACTION_TIMER_UPDATE = "hackathon.naver.TIMER_UPDATE"
        const val ACTION_TIMER_FINISHED = "hackathon.naver.TIMER_FINISHED"
        const val EXTRA_TIME_REMAINING = "time_remaining"
        const val ACTION_PAUSE = "pause"
        const val ACTION_RESUME = "resume"
        const val ACTION_STOP = "stop"
    }

    private val CHANNEL_ID = "pomodoro_channel"
    private var timer: CountDownTimer? = null
    private var isRunning = false
    private var isPaused = false
    private var remainingTimeMillis = 0L
    private var totalDuration = 0L

    // Binder for UI to communicate with service
    inner class PomodoroServiceBinder : Binder() {
        fun getService(): PomodoroService = this@PomodoroService
    }

    private val binder = PomodoroServiceBinder()

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_PAUSE -> pauseTimer()
            ACTION_RESUME -> resumeTimer()
            ACTION_STOP -> stopTimer()
            else -> {
                val duration = intent?.getLongExtra("duration", 25 * 60 * 1000L) ?: 25 * 60 * 1000L
                startTimer(duration)
            }
        }
        return START_NOT_STICKY
    }

    private fun startTimer(duration: Long) {
        if (isRunning) return

        totalDuration = duration
        remainingTimeMillis = duration
        isRunning = true
        isPaused = false

        // Start foreground service
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ServiceCompat.startForeground(
                this,
                1,
                buildNotification("Starting Pomodoro..."),
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SHORT_SERVICE
            )
        } else {
            startForeground(1, buildNotification("Starting Pomodoro..."))
        }

        startCountDown()
    }

    private fun startCountDown() {
        timer = object : CountDownTimer(remainingTimeMillis, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                remainingTimeMillis = millisUntilFinished
                val minutes = millisUntilFinished / 1000 / 60
                val seconds = (millisUntilFinished / 1000) % 60
                val timeText = String.format("%02d:%02d left", minutes, seconds)

                updateNotification(timeText)

                // Broadcast timer update to UI
                val updateIntent = Intent(ACTION_TIMER_UPDATE).apply {
                    putExtra(EXTRA_TIME_REMAINING, millisUntilFinished)
                }
                LocalBroadcastManager.getInstance(this@PomodoroService).sendBroadcast(updateIntent)
            }

            override fun onFinish() {
                isRunning = false
                isPaused = false
                updateNotification("Pomodoro finished 🎉")

                // Broadcast timer finished to UI
                val finishIntent = Intent(ACTION_TIMER_FINISHED)
                LocalBroadcastManager.getInstance(this@PomodoroService).sendBroadcast(finishIntent)

                // Stop service after a delay
                android.os.Handler().postDelayed({
                    stopSelf()
                }, 3000)
            }
        }.start()
    }

    fun pauseTimer() {
        if (isRunning && !isPaused) {
            timer?.cancel()
            isPaused = true
            updateNotification("Paused - ${formatTime(remainingTimeMillis)} left")
        }
    }

    fun resumeTimer() {
        if (isRunning && isPaused) {
            isPaused = false
            startCountDown()
        }
    }

    private fun stopTimer() {
        timer?.cancel()
        isRunning = false
        isPaused = false
        stopSelf()
    }

    private fun formatTime(millis: Long): String {
        val minutes = millis / 1000 / 60
        val seconds = (millis / 1000) % 60
        return String.format("%02d:%02d", minutes, seconds)
    }

    override fun onDestroy() {
        timer?.cancel()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder = binder

    fun getTimerState(): Triple<Boolean, Boolean, Long> {
        return Triple(isRunning, isPaused, remainingTimeMillis)
    }

    private fun buildNotification(content: String): Notification {
        val notificationIntent = Intent(this, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            this, 0, notificationIntent,
            PendingIntent.FLAG_IMMUTABLE
        )

        // Add pause/resume action
        val actionIntent = if (isPaused) {
            Intent(this, PomodoroService::class.java).apply { action = ACTION_RESUME }
        } else {
            Intent(this, PomodoroService::class.java).apply { action = ACTION_PAUSE }
        }
        val actionPendingIntent = PendingIntent.getService(
            this, 1, actionIntent, PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("⏳ Pomodoro Timer")
            .setContentText(content)
            .setSmallIcon(android.R.drawable.ic_menu_recent_history) // Use system icon as fallback
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT) // Changed from LOW to DEFAULT
            .setCategory(NotificationCompat.CATEGORY_PROGRESS)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setAutoCancel(false)
            .addAction(
                android.R.drawable.ic_media_pause, // Use system icons
                if (isPaused) "Resume" else "Pause",
                actionPendingIntent
            )
            .build()
    }

    private fun updateNotification(content: String) {
        val notification = buildNotification(content)
        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(1, notification)
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Pomodoro Timer",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Shows the current Pomodoro timer status"
                setSound(null, null)
                enableVibration(false)
            }
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }
}