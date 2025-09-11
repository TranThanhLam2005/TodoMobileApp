package hackathon.naver.presentation.timer

import android.Manifest
import android.app.Activity
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.ServiceConnection
import android.content.pm.PackageManager
import android.os.Build
import android.os.IBinder
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import hackathon.naver.service.PomodoroService



@Composable
fun PoroporoTimerScreen(
    sessionName: String = "Focus Session",
    sessionMinutes: Int = 60,
    onFinish: () -> Unit = {}
) {
    val context = LocalContext.current

    var remainingTime by remember { mutableStateOf(sessionMinutes * 60) } // seconds
    var isRunning by remember { mutableStateOf(false) }
    var isPaused by remember { mutableStateOf(false) }
    var serviceBinder by remember { mutableStateOf<PomodoroService.PomodoroServiceBinder?>(null) }

    // Service connection
    val serviceConnection = remember {
        object : ServiceConnection {
            override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
                serviceBinder = service as? PomodoroService.PomodoroServiceBinder
                // Get current timer state when connected
                serviceBinder?.getService()?.getTimerState()?.let { (running, paused, timeLeft) ->
                    isRunning = running
                    isPaused = paused
                    remainingTime = (timeLeft / 1000).toInt()
                }
            }

            override fun onServiceDisconnected(name: ComponentName?) {
                serviceBinder = null
            }
        }
    }

    // Broadcast receiver for timer updates
    val timerReceiver = remember {
        object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) {
                when (intent?.action) {
                    PomodoroService.ACTION_TIMER_UPDATE -> {
                        isRunning = true
                        val timeLeft = intent.getLongExtra(PomodoroService.EXTRA_TIME_REMAINING, 0L)
                        remainingTime = (timeLeft / 1000).toInt()
                    }
                    PomodoroService.ACTION_TIMER_FINISHED -> {
                        isRunning = false
                        isPaused = false
                        remainingTime = 0
                        onFinish()
                    }
                }
            }
        }
    }

    // Register/unregister broadcast receiver and service connection
    DisposableEffect(context) {
        val intentFilter = IntentFilter().apply {
            addAction(PomodoroService.ACTION_TIMER_UPDATE)
            addAction(PomodoroService.ACTION_TIMER_FINISHED)
        }

        LocalBroadcastManager.getInstance(context).registerReceiver(timerReceiver, intentFilter)

        // Try to bind to existing service
        val serviceIntent = Intent(context, PomodoroService::class.java)
        context.bindService(serviceIntent, serviceConnection, Context.BIND_AUTO_CREATE)

        onDispose {
            LocalBroadcastManager.getInstance(context).unregisterReceiver(timerReceiver)
            context.unbindService(serviceConnection)
        }
    }

    val minutes = remainingTime / 60
    val seconds = remainingTime % 60

    // Cartoon background
    val bgBrush = Brush.verticalGradient(
        listOf(Color(0xFFFFF1C1), Color(0xFFFFD6E0))
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(bgBrush)
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = sessionName,
                fontSize = 28.sp,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center,
                color = Color(0xFF6A8CFF)
            )
            Spacer(modifier = Modifier.height(20.dp))

            // Big cartoon timer bubble
            Box(
                modifier = Modifier
                    .size(240.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            listOf(
                                if (isPaused) Color(0xFFFFB74D) else Color(0xFFFFD3A5),
                                if (isPaused) Color(0xFFFF8A65) else Color(0xFFFFA07A)
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = String.format("%02d:%02d", minutes, seconds),
                        fontSize = 48.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                    if (isPaused) {
                        Text(
                            text = "PAUSED",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(40.dp))

            // Controls row
            Row(
                horizontalArrangement = Arrangement.spacedBy(24.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Play / Pause button
                FloatingActionButton(
                    onClick = {
                        if (!isRunning) {
                            // Check and request notification permission first
                            if (!NotificationPermissionHelper.hasNotificationPermission(context)) {
                                if (context is Activity) {
                                    NotificationPermissionHelper.requestNotificationPermission(context)
                                }
                                return@FloatingActionButton
                            }

                            // Start timer service
                            val intent = Intent(context, PomodoroService::class.java).apply {
                                putExtra("duration", sessionMinutes * 60 * 1000L)
                            }
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                                context.startForegroundService(intent)
                            } else {
                                context.startService(intent)
                            }
                        } else if (isPaused) {
                            // Resume timer
                            serviceBinder?.getService()?.resumeTimer()
                        } else {
                            // Pause timer
                            serviceBinder?.getService()?.pauseTimer()
                        }
                    },
                    containerColor = if (isPaused) Color(0xFFFF8A65) else Color(0xFF6A8CFF)
                ) {
                    Icon(
                        imageVector = if (!isRunning || isPaused) Icons.Default.PlayArrow else Icons.Default.Pause,
                        contentDescription = if (!isRunning || isPaused) "Start/Resume" else "Pause",
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                }

                // Stop button
                FloatingActionButton(
                    onClick = {
                        val stopIntent = Intent(context, PomodoroService::class.java).apply {
                            action = PomodoroService.ACTION_STOP
                        }
                        context.startService(stopIntent)

                        isRunning = false
                        isPaused = false
                        remainingTime = sessionMinutes * 60
                    },
                    containerColor = Color(0xFFFF80AB)
                ) {
                    Icon(
                        imageVector = Icons.Default.Stop,
                        contentDescription = "Stop",
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Status text
            Text(
                text = when {
                    !isRunning -> "Ready to start"
                    isPaused -> "Timer paused"
                    else -> "Timer running"
                },
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                color = Color(0xFF6A8CFF).copy(alpha = 0.7f)
            )
        }
    }
}
object NotificationPermissionHelper {

    const val NOTIFICATION_PERMISSION_REQUEST_CODE = 1001

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            // Notifications are allowed by default on Android 12 and below
            true
        }
    }

    fun requestNotificationPermission(activity: Activity) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (!hasNotificationPermission(activity)) {
                ActivityCompat.requestPermissions(
                    activity,
                    arrayOf(Manifest.permission.POST_NOTIFICATIONS),
                    NOTIFICATION_PERMISSION_REQUEST_CODE
                )
            }
        }
    }
}