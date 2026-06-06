package com.example.lab5fitnessquest.ui

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.lab5fitnessquest.alarm.AlarmScheduler
import com.example.lab5fitnessquest.data.AppDatabase
import com.example.lab5fitnessquest.databinding.ActivityAlarmListBinding
import kotlinx.coroutines.launch

class AlarmListActivity : AppCompatActivity() {
    private lateinit var binding: ActivityAlarmListBinding
    private lateinit var alarmScheduler: AlarmScheduler
    private lateinit var database: AppDatabase
    private val alarmAdapter = AlarmAdapter(
        onToggle = { alarm, isEnabled ->
            lifecycleScope.launch {
                val updated = alarm.copy(enabled = isEnabled)
                database.alarmDao().updateAlarm(updated)
                if (isEnabled) alarmScheduler.schedule(updated)
                else alarmScheduler.cancel(updated)
            }
        },
        onDelete = { alarm ->
            lifecycleScope.launch {
                database.alarmDao().deleteAlarm(alarm)
                alarmScheduler.cancel(alarm)
            }
        }
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAlarmListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { finish() }

        database = AppDatabase.getDatabase(this, lifecycleScope)
        alarmScheduler = AlarmScheduler(this)

        binding.rvAlarms.adapter = alarmAdapter

        binding.fabAddAlarm.setOnClickListener {
            startActivity(Intent(this, AddAlarmActivity::class.java))
        }

        observeAlarms()
    }

    private fun observeAlarms() {
        lifecycleScope.launch {
            database.alarmDao().getAllAlarms().collect { alarms ->
                alarmAdapter.submitList(alarms)
            }
        }
    }
}
