package com.example.lab5fitnessquest.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "step_logs")
data class StepLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestamp: Long,
    val dateKey: String, // yyyy-MM-dd
    val steps: Int,
    val calories: Double,
    val points: Int,
    val source: String
)

@Entity(tableName = "achievements")
data class AchievementEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val description: String,
    val thresholdSteps: Int,
    val unlocked: Boolean = false,
    val unlockedAt: Long? = null
)

@Entity(tableName = "alarms")
data class AlarmEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val hour: Int,
    val minute: Int,
    val label: String,
    val daysMask: Int, // bitmask: Mon=1, Tue=2, Wed=4, Thu=8, Fri=16, Sat=32, Sun=64
    val enabled: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)
