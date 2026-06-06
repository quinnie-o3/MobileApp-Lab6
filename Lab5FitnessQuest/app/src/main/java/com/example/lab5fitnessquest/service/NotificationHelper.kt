package com.example.lab5fitnessquest.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.lab5fitnessquest.R

class NotificationHelper(private val context: Context) {

    companion object {
        const val CHANNEL_ID_STEP = "step_tracking_channel"
        const val CHANNEL_ID_ALARM = "alarm_channel"
        const val STEP_NOTIFICATION_ID = 101
        const val ALARM_NOTIFICATION_ID = 102
    }

    init {
        createNotificationChannels()
    }

    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val stepChannel = NotificationChannel(
                CHANNEL_ID_STEP,
                "Step Tracking",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Shows real-time step count"
            }

            val alarmChannel = NotificationChannel(
                CHANNEL_ID_ALARM,
                "Alarms",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Notifications for scheduled alarms"
            }

            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(stepChannel)
            manager.createNotificationChannel(alarmChannel)
        }
    }

    fun getStepNotificationBuilder(steps: Int, quote: String): NotificationCompat.Builder {
        return NotificationCompat.Builder(context, CHANNEL_ID_STEP)
            .setSmallIcon(R.drawable.ic_fitness)
            .setContentTitle("Fitness Quest")
            .setContentText("Steps: $steps | $quote")
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setOngoing(true)
    }

    fun getAlarmNotificationBuilder(label: String): NotificationCompat.Builder {
        return NotificationCompat.Builder(context, CHANNEL_ID_ALARM)
            .setSmallIcon(R.drawable.ic_alarm)
            .setContentTitle("Alarm!")
            .setContentText(label)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
    }
}
