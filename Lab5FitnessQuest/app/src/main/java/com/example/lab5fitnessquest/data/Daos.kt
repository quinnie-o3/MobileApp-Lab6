package com.example.lab5fitnessquest.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface StepDao {
    @Query("SELECT * FROM step_logs WHERE dateKey = :dateKey")
    fun getStepsForDate(dateKey: String): Flow<List<StepLogEntity>>

    @Insert
    suspend fun insertStepLog(stepLog: StepLogEntity)

    @Query("SELECT SUM(steps) FROM step_logs WHERE dateKey = :dateKey")
    fun getTotalStepsForDate(dateKey: String): Flow<Int?>
}

@Dao
interface AchievementDao {
    @Query("SELECT * FROM achievements")
    fun getAllAchievements(): Flow<List<AchievementEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAchievements(achievements: List<AchievementEntity>)

    @Update
    suspend fun updateAchievement(achievement: AchievementEntity)

    @Query("SELECT * FROM achievements WHERE thresholdSteps <= :steps AND unlocked = 0")
    suspend fun getNewlyUnlockedAchievements(steps: Int): List<AchievementEntity>
}

@Dao
interface AlarmDao {
    @Query("SELECT * FROM alarms ORDER BY createdAt DESC")
    fun getAllAlarms(): Flow<List<AlarmEntity>>

    @Insert
    suspend fun insertAlarm(alarm: AlarmEntity): Long

    @Update
    suspend fun updateAlarm(alarm: AlarmEntity)

    @Delete
    suspend fun deleteAlarm(alarm: AlarmEntity)

    @Query("SELECT * FROM alarms WHERE id = :id")
    suspend fun getAlarmById(id: Long): AlarmEntity?
}
