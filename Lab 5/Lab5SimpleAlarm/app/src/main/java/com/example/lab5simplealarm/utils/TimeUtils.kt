package com.example.lab5simplealarm.utils

import java.text.SimpleDateFormat
import java.util.*

object TimeUtils {
    fun formatTime(hour: Int, minute: Int): String {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.HOUR_OF_DAY, hour)
        calendar.set(Calendar.MINUTE, minute)
        return SimpleDateFormat("h:mm a", Locale.getDefault()).format(calendar.time)
    }

    fun formatDays(daysMask: Int): String {
        if (daysMask == 0) return "Once"
        if (daysMask == 127) return "Every day"

        val days = mutableListOf<String>()
        if ((daysMask and 1) != 0) days.add("M")
        if ((daysMask and 2) != 0) days.add("Tu")
        if ((daysMask and 4) != 0) days.add("W")
        if ((daysMask and 8) != 0) days.add("Th")
        if ((daysMask and 16) != 0) days.add("F")
        if ((daysMask and 32) != 0) days.add("Sa")
        if ((daysMask and 64) != 0) days.add("Su")

        return days.joinToString(" ")
    }
}
