package com.example.lab5fitnessquest.ui

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.lab5fitnessquest.async.CaloriesAsyncTask
import com.example.lab5fitnessquest.data.AppDatabase
import com.example.lab5fitnessquest.data.StepRepository
import com.example.lab5fitnessquest.databinding.ActivityMainBinding
import com.example.lab5fitnessquest.gemini.GeminiSuggestionRepository
import com.example.lab5fitnessquest.service.StepBackgroundService
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private val geminiRepo = GeminiSuggestionRepository()
    private lateinit var repository: StepRepository
    private val badgeAdapter = BadgeAdapter()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val database = AppDatabase.getDatabase(this, lifecycleScope)
        repository = StepRepository(database.stepDao(), database.achievementDao())

        setupUI()
        observeData()
    }

    private fun setupUI() {
        binding.rvBadges.adapter = badgeAdapter

        binding.btnServiceDemo.setOnClickListener {
            startActivity(Intent(this, ServiceDemoActivity::class.java))
        }

        binding.btnAlarms.setOnClickListener {
            startActivity(Intent(this, AlarmListActivity::class.java))
        }

        binding.btnStartSimulation.setOnClickListener {
            startService(Intent(this, StepBackgroundService::class.java))
            Toast.makeText(this, "Simulation started", Toast.LENGTH_SHORT).show()
        }

        binding.btnAsyncTaskDemo.setOnClickListener {
            val steps = binding.tvSteps.text.toString().toIntOrNull() ?: 0
            CaloriesAsyncTask { result ->
                Toast.makeText(this, "Async Calc: ${result.calories} kcal", Toast.LENGTH_LONG).show()
                Log.d("Lab5_MainActivity", "AsyncTask result: ${result.calories} kcal, ${result.points} pts")
            }.execute(steps)
        }

        binding.btnAskGemini.setOnClickListener {
            val steps = binding.tvSteps.text.toString().toIntOrNull() ?: 0
            binding.tvGeminiSuggestion.text = "Asking Gemini..."
            lifecycleScope.launch {
                val suggestion = geminiRepo.getWorkoutSuggestion(steps)
                binding.tvGeminiSuggestion.text = suggestion
            }
        }
    }

    private fun observeData() {
        lifecycleScope.launch {
            repository.getTotalStepsToday().collect { steps ->
                val totalSteps = steps ?: 0
                binding.tvSteps.text = totalSteps.toString()
                binding.progressBarSteps.progress = totalSteps
                binding.progressBarSteps.max = 10000
                
                binding.tvCalories.text = String.format("%.1f kcal", totalSteps * 0.04)
                binding.tvPoints.text = "${totalSteps / 100} pts"
                
                // Check achievements
                repository.checkAchievements(totalSteps)
            }
        }

        lifecycleScope.launch {
            repository.getAllAchievements().collect { badges ->
                badgeAdapter.submitList(badges)
            }
        }
    }
}
