package com.example.lab5simplealarm.alarm

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import com.example.lab5simplealarm.data.AlarmEntity
import java.util.*

class AlarmScheduler {

    companion object {
        private const val TAG = "Lab5_AlarmScheduler"

        fun scheduleAlarm(context: Context, alarm: AlarmEntity) {
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            val intent = Intent(context, AlarmReceiver::class.java).apply {
                putExtra("ALARM_ID", alarm.id)
                putExtra("ALARM_LABEL", alarm.label)
            }

            val pendingIntent = PendingIntent.getBroadcast(
                context,
                alarm.id.toInt(),
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val calendar = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, alarm.hour)
                set(Calendar.MINUTE, alarm.minute)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }

            // Calculate trigger time
            val triggerTime = getNextOccurrence(calendar, alarm.daysMask)

            Log.d(TAG, "Scheduling alarm id=${alarm.id} at ${Date(triggerTime)}")

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerTime,
                    pendingIntent
                )
            } else {
                alarmManager.setExact(
                    AlarmManager.RTC_WAKEUP,
                    triggerTime,
                    pendingIntent
                )
            }
        }

        fun cancelAlarm(context: Context, alarm: AlarmEntity) {
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            val intent = Intent(context, AlarmReceiver::class.java)
            val pendingIntent = PendingIntent.getBroadcast(
                context,
                alarm.id.toInt(),
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            alarmManager.cancel(pendingIntent)
            Log.d(TAG, "Alarm cancelled id=${alarm.id}")
        }

        private fun getNextOccurrence(calendar: Calendar, daysMask: Int): Long {
            val now = System.currentTimeMillis()
            
            if (daysMask == 0) {
                // One-time alarm
                if (calendar.timeInMillis <= now) {
                    calendar.add(Calendar.DAY_OF_YEAR, 1)
                }
                return calendar.timeInMillis
            }

            // Repeating alarm: find the next day in the mask
            val currentDay = calendar.get(Calendar.DAY_OF_WEEK) // Sunday=1, Monday=2...
            
            // Map Calendar.DAY_OF_WEEK to our bitmask (Mon=0, Tue=1... Sun=6)
            // Calendar: Sun=1, Mon=2, Tue=3, Wed=4, Thu=5, Fri=6, Sat=7
            val calendarToMask = mapOf(
                Calendar.MONDAY to 0,
                Calendar.TUESDAY to 1,
                Calendar.WEDNESDAY to 2,
                Calendar.THURSDAY to 3,
                Calendar.FRIDAY to 4,
                Calendar.SATURDAY to 5,
                Calendar.SUNDAY to 6
            )

            for (i in 0..7) {
                val checkCalendar = calendar.clone() as Calendar
                checkCalendar.add(Calendar.DAY_OF_YEAR, i)
                val dayOfWeek = checkCalendar.get(Calendar.DAY_OF_WEEK)
                val maskBit = calendarToMask[dayOfWeek] ?: continue
                
                if ((daysMask and (1 shl maskBit)) != 0) {
                    if (checkCalendar.timeInMillis > now) {
                        return checkCalendar.timeInMillis
                    }
                }
            }
            
            // Fallback (should not happen if daysMask > 0)
            return calendar.timeInMillis
        }
    }
}
