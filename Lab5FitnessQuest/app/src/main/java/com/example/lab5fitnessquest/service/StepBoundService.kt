package com.example.lab5fitnessquest.service

import android.app.Service
import android.content.Intent
import android.os.Binder
import android.os.IBinder
import android.util.Log
import com.example.lab5fitnessquest.data.AppDatabase
import com.example.lab5fitnessquest.data.StepRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class StepBoundService : Service() {
    private val TAG = "Lab5_BoundService"
    private val binder = LocalBinder()
    private val serviceScope = CoroutineScope(Dispatchers.Main + SupervisorJob())
    private lateinit var repository: StepRepository

    private val _currentSteps = MutableStateFlow(0)
    val currentSteps: StateFlow<Int> = _currentSteps

    inner class LocalBinder : Binder() {
        fun getService(): StepBoundService = this@StepBoundService
    }

    override fun onCreate() {
        super.onCreate()
        Log.d(TAG, "onCreate: Bound Service Created")
        val database = AppDatabase.getDatabase(this, serviceScope)
        repository = StepRepository(database.stepDao(), database.achievementDao())
        
        observeSteps()
    }

    private fun observeSteps() {
        serviceScope.launch {
            repository.getTotalStepsToday().collect { steps ->
                _currentSteps.value = steps ?: 0
            }
        }
    }

    fun getCalories(): Double = _currentSteps.value * 0.04
    fun getPoints(): Int = _currentSteps.value / 100

    override fun onBind(intent: Intent?): IBinder {
        Log.d(TAG, "onBind: Activity bound to service")
        return binder
    }

    override fun onUnbind(intent: Intent?): Boolean {
        Log.d(TAG, "onUnbind: Activity unbound from service")
        return super.onUnbind(intent)
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d(TAG, "onDestroy: Bound Service Stopped")
    }
}
