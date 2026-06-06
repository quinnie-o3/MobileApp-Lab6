package com.example.lab5fitnessquest.service

import android.app.Service
import android.content.Intent
import android.os.IBinder
import android.util.Log
import com.example.lab5fitnessquest.data.AppDatabase
import com.example.lab5fitnessquest.data.StepRepository
import kotlinx.coroutines.*

class StepBackgroundService : Service() {
    private val TAG = "Lab5_BackgroundService"
    private val serviceScope = CoroutineScope(Dispatchers.Default + SupervisorJob())
    private lateinit var repository: StepRepository

    override fun onCreate() {
        super.onCreate()
        Log.d(TAG, "onCreate: Background Service Started")
        val database = AppDatabase.getDatabase(this, serviceScope)
        repository = StepRepository(database.stepDao(), database.achievementDao())
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        Log.d(TAG, "onStartCommand: Starting simulation task")
        
        serviceScope.launch {
            for (i in 1..10) {
                delay(2000) // Simulate task every 2 seconds
                val randomSteps = (50..200).random()
                Log.d(TAG, "Simulation: Adding $randomSteps steps. Progress $i/10")
                repository.addSteps(randomSteps, "background_service")
            }
            Log.d(TAG, "Simulation complete. Stopping service.")
            stopSelf()
        }

        return START_NOT_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        super.onDestroy()
        Log.d(TAG, "onDestroy: Background Service Stopped")
        serviceScope.cancel()
    }
}
