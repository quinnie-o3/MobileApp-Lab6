package com.example.lab5fitnessquest.service

import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import com.example.lab5fitnessquest.data.AppDatabase
import com.example.lab5fitnessquest.data.StepRepository
import kotlinx.coroutines.*

class StepForegroundService : Service() {
    private val TAG = "Lab5_ForegroundService"
    private val serviceScope = CoroutineScope(Dispatchers.Default + SupervisorJob())
    private lateinit var repository: StepRepository
    private lateinit var notificationHelper: NotificationHelper
    
    private var currentStepsToday = 0
    private var isRunning = false

    override fun onCreate() {
        super.onCreate()
        Log.d(TAG, "onCreate: Foreground Service Created")
        val database = AppDatabase.getDatabase(this, serviceScope)
        repository = StepRepository(database.stepDao(), database.achievementDao())
        notificationHelper = NotificationHelper(this)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == "STOP_SERVICE") {
            stopForeground(STOP_FOREGROUND_REMOVE)
            stopSelf()
            return START_NOT_STICKY
        }

        if (!isRunning) {
            isRunning = true
            startAsForeground()
            startTracking()
        }
        
        return START_STICKY
    }

    private fun startAsForeground() {
        val notification = notificationHelper.getStepNotificationBuilder(0, "Quest started!").build()
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ServiceCompat.startForeground(
                this,
                NotificationHelper.STEP_NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC
            )
        } else {
            startForeground(NotificationHelper.STEP_NOTIFICATION_ID, notification)
        }
    }

    private fun startTracking() {
        serviceScope.launch {
            // Observe steps to update notification
            repository.getTotalStepsToday().collect { steps ->
                currentStepsToday = steps ?: 0
                updateNotification()
            }
        }

        serviceScope.launch {
            // Simulate steps adding while in foreground
            while (isActive) {
                delay(5000)
                val newSteps = (10..50).random()
                repository.addSteps(newSteps, "foreground_service")
                Log.d(TAG, "Added $newSteps steps from foreground service")
            }
        }
    }

    private fun updateNotification() {
        val quotes = listOf(
            "Keep moving!",
            "Every step counts.",
            "You are doing great!",
            "Almost there!",
            "Stay hydrated!"
        )
        val quote = quotes.random()
        val notification = notificationHelper.getStepNotificationBuilder(currentStepsToday, quote).build()
        val manager = getSystemService(NOTIFICATION_SERVICE) as android.app.NotificationManager
        manager.notify(NotificationHelper.STEP_NOTIFICATION_ID, notification)
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        super.onDestroy()
        Log.d(TAG, "onDestroy: Foreground Service Stopped")
        serviceScope.cancel()
        isRunning = false
    }
}
