package com.example.lab5simplealarm.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.example.lab5simplealarm.data.AlarmDatabase
import com.example.lab5simplealarm.data.AlarmRepository
import com.example.lab5simplealarm.utils.NotificationHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class AlarmReceiver : BroadcastReceiver() {

    companion object {
        private const val TAG = "Lab5_AlarmReceiver"
    }

    override fun onReceive(context: Context, intent: Intent) {
        val alarmId = intent.getLongExtra("ALARM_ID", -1L)
        val alarmLabel = intent.getStringExtra("ALARM_LABEL") ?: "Alarm"

        Log.d(TAG, "Alarm triggered id=$alarmId label=$alarmLabel")

        // Show notification
        NotificationHelper.showNotification(context, alarmId.toInt(), "Alarm", alarmLabel)

        if (alarmId != -1L) {
            val database = AlarmDatabase.getDatabase(context)
            val repository = AlarmRepository(database.alarmDao())

            CoroutineScope(Dispatchers.IO).launch {
                val alarm = repository.getAlarmById(alarmId)
                alarm?.let {
                    if (it.daysMask != 0) {
                        // Repeating alarm, schedule next occurrence
                        AlarmScheduler.scheduleAlarm(context, it)
                    } else {
                        // One-time alarm, disable it
                        repository.update(it.copy(enabled = false))
                    }
                }
            }
        }
    }
}
