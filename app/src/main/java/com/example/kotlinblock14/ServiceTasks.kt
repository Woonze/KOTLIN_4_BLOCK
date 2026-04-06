package com.example.kotlinblock14

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Binder
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.random.Random

object CounterServiceState {
    private val _seconds = MutableStateFlow(0)
    val seconds = _seconds.asStateFlow()

    fun reset() {
        _seconds.value = 0
    }

    fun update(value: Int) {
        _seconds.value = value
    }
}

object NotificationHelper {
    const val COUNTER_CHANNEL_ID = "counter_channel"
    const val TIMER_CHANNEL_ID = "timer_channel"
    const val COUNTER_NOTIFICATION_ID = 1001
    const val TIMER_NOTIFICATION_ID = 1002

    fun createChannels(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val counterChannel = NotificationChannel(
            COUNTER_CHANNEL_ID,
            "Counter service",
            NotificationManager.IMPORTANCE_DEFAULT
        )
        val timerChannel = NotificationChannel(
            TIMER_CHANNEL_ID,
            "Timer service",
            NotificationManager.IMPORTANCE_DEFAULT
        )

        manager.createNotificationChannel(counterChannel)
        manager.createNotificationChannel(timerChannel)
    }

    fun counterNotification(context: Context, seconds: Int) =
        NotificationCompat.Builder(context, COUNTER_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("Счётчик времени")
            .setContentText("Прошло: $seconds секунд")
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText("Прошло: $seconds секунд")
            )
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setForegroundServiceBehavior(NotificationCompat.FOREGROUND_SERVICE_IMMEDIATE)
            .setOnlyAlertOnce(true)
            .setOngoing(true)
            .build()

    fun timerFinishedNotification(context: Context) =
        NotificationCompat.Builder(context, TIMER_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("Таймер завершён!")
            .setContentText("Время вышло!")
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText("Время вышло!")
            )
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setAutoCancel(true)
            .build()
}

class CounterForegroundService : Service() {
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var timerJob: Job? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        NotificationHelper.createChannels(this)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        timerJob?.cancel()
        var seconds = 0
        CounterServiceState.reset()
        startForeground(
            NotificationHelper.COUNTER_NOTIFICATION_ID,
            NotificationHelper.counterNotification(this, seconds)
        )

        timerJob = serviceScope.launch {
            while (true) {
                delay(1000)
                seconds += 1
                CounterServiceState.update(seconds)
                val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                manager.notify(
                    NotificationHelper.COUNTER_NOTIFICATION_ID,
                    NotificationHelper.counterNotification(this@CounterForegroundService, seconds)
                )
            }
        }

        return START_STICKY
    }

    override fun onDestroy() {
        timerJob?.cancel()
        CounterServiceState.reset()
        serviceScope.cancel()
        super.onDestroy()
    }
}

class OneShotTimerService : Service() {
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var timerJob: Job? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        NotificationHelper.createChannels(this)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val seconds = intent?.getIntExtra(EXTRA_SECONDS, 0) ?: 0
        timerJob?.cancel()
        timerJob = serviceScope.launch {
            delay(seconds * 1000L)
            val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.notify(
                NotificationHelper.TIMER_NOTIFICATION_ID,
                NotificationHelper.timerFinishedNotification(this@OneShotTimerService)
            )
            stopSelf()
        }
        return START_NOT_STICKY
    }

    override fun onDestroy() {
        timerJob?.cancel()
        serviceScope.cancel()
        super.onDestroy()
    }

    companion object {
        const val EXTRA_SECONDS = "extra_seconds"
    }
}

class RandomNumberBoundService : Service() {
    private val logTag = "RandomBoundService"
    private val binder = LocalBinder()
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var randomJob: Job? = null

    @Volatile
    private var latestNumber: Int = 0

    inner class LocalBinder : Binder() {
        fun getService(): RandomNumberBoundService = this@RandomNumberBoundService
    }

    override fun onBind(intent: Intent?): IBinder {
        Log.d(logTag, "onBind")
        startGenerator()
        return binder
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        Log.d(logTag, "onStartCommand")
        startGenerator()
        return START_STICKY
    }

    override fun onUnbind(intent: Intent?): Boolean {
        Log.d(logTag, "onUnbind")
        stopGenerator()
        return super.onUnbind(intent)
    }

    private fun startGenerator() {
        if (randomJob != null) return
        Log.d(logTag, "startGenerator")
        randomJob = serviceScope.launch {
            while (true) {
                latestNumber = Random.nextInt(0, 101)
                delay(1000)
            }
        }
    }

    private fun stopGenerator() {
        Log.d(logTag, "stopGenerator")
        randomJob?.cancel()
        randomJob = null
    }

    fun currentNumber(): Int = latestNumber

    override fun onDestroy() {
        Log.d(logTag, "onDestroy")
        stopGenerator()
        serviceScope.cancel()
        super.onDestroy()
    }
}
