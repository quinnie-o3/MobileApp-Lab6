package com.example.lab5recapservices.service

import android.app.Service
import android.content.Intent
import android.os.Binder
import android.os.IBinder
import android.util.Log

class MyBoundService : Service() {
    private val TAG = "MyBoundService"
    private val binder = LocalBinder()
    private var count = 0
    private var isRunning = false

    inner class LocalBinder : Binder() {
        fun getService(): MyBoundService = this@MyBoundService
    }

    override fun onCreate() {
        super.onCreate()
        Log.d(TAG, "Bound Service Created")
        startCounting()
    }

    private fun startCounting() {
        isRunning = true
        Thread {
            while (isRunning) {
                count++
                Log.d(TAG, "Bound Service Count: $count")
                try {
                    Thread.sleep(1000)
                } catch (e: InterruptedException) {
                    break
                }
            }
        }.start()
    }

    fun getCurrentCount(): Int = count

    override fun onBind(intent: Intent?): IBinder {
        Log.d(TAG, "onBind")
        return binder
    }

    override fun onUnbind(intent: Intent?): Boolean {
        Log.d(TAG, "onUnbind")
        return super.onUnbind(intent)
    }

    override fun onDestroy() {
        super.onDestroy()
        isRunning = false
        Log.d(TAG, "Bound Service Destroyed")
    }
}
