package com.example.lab5fitnessquest.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.core.app.NotificationManagerCompat
import com.example.lab5fitnessquest.service.NotificationHelper

class AlarmReceiver : BroadcastReceiver() {
    private val TAG = "Lab5_AlarmReceiver"

    override fun onReceive(context: Context, intent: Intent) {
        val label = intent.getStringExtra("ALARM_LABEL") ?: "A New Alarm!"
        val alarmId = intent.getLongExtra("ALARM_ID", -1L)
        
        Log.d(TAG, "Alarm triggered! ID: $alarmId, Label: $label")

        val notificationHelper = NotificationHelper(context)
        val notification = notificationHelper.getAlarmNotificationBuilder(label).build()
        
        try {
            val notificationManager = NotificationManagerCompat.from(context)
            notificationManager.notify(NotificationHelper.ALARM_NOTIFICATION_ID + alarmId.toInt(), notification)
        } catch (e: SecurityException) {
            Log.e(TAG, "SecurityException: Cannot show notification without permission", e)
        }
        
        // In a real app, you might want to reschedule if it's a repeating alarm
    }
}
