package com.example.lab5simplealarm.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "alarms")
data class AlarmEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val hour: Int,
    val minute: Int,
    val label: String,
    val daysMask: Int, // Bitmask for 7 days
    val enabled: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)
