package com.example.lab5fitnessquest.data

import kotlinx.coroutines.flow.Flow
import java.text.SimpleDateFormat
import java.util.*

class StepRepository(private val stepDao: StepDao, private val achievementDao: AchievementDao) {

    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    fun getTodayDateKey(): String = dateFormat.format(Date())

    fun getTotalStepsToday(): Flow<Int?> {
        return stepDao.getTotalStepsForDate(getTodayDateKey())
    }

    suspend fun addSteps(steps: Int, source: String) {
        val timestamp = System.currentTimeMillis()
        val dateKey = getTodayDateKey()
        val calories = steps * 0.04
        val points = steps / 100
        
        val log = StepLogEntity(
            timestamp = timestamp,
            dateKey = dateKey,
            steps = steps,
            calories = calories,
            points = points,
            source = source
        )
        stepDao.insertStepLog(log)
    }

    fun getAllAchievements(): Flow<List<AchievementEntity>> = achievementDao.getAllAchievements()

    suspend fun checkAchievements(totalSteps: Int): List<AchievementEntity> {
        val newOnes = achievementDao.getNewlyUnlockedAchievements(totalSteps)
        newOnes.forEach {
            achievementDao.updateAchievement(it.copy(unlocked = true, unlockedAt = System.currentTimeMillis()))
        }
        return newOnes
    }
}
