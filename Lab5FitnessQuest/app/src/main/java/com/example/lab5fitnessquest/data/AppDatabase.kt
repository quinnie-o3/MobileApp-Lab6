package com.example.lab5fitnessquest.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(entities = [StepLogEntity::class, AchievementEntity::class, AlarmEntity::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun stepDao(): StepDao
    abstract fun achievementDao(): AchievementDao
    abstract fun alarmDao(): AlarmDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "fitness_quest_database"
                )
                .addCallback(AppDatabaseCallback(scope))
                .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class AppDatabaseCallback(
        private val scope: CoroutineScope
    ) : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let { database ->
                scope.launch(Dispatchers.IO) {
                    populateInitialAchievements(database.achievementDao())
                }
            }
        }

        suspend fun populateInitialAchievements(achievementDao: AchievementDao) {
            val achievements = listOf(
                AchievementEntity(name = "Rookie Adventurer", description = "Reach 1,000 steps", thresholdSteps = 1000),
                AchievementEntity(name = "Forest Walker", description = "Reach 3,000 steps", thresholdSteps = 3000),
                AchievementEntity(name = "Mountain Climber", description = "Reach 5,000 steps", thresholdSteps = 5000),
                AchievementEntity(name = "Dragon Slayer", description = "Reach 10,000 steps", thresholdSteps = 10000)
            )
            achievementDao.insertAchievements(achievements)
        }
    }
}
