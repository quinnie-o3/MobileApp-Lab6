package com.example.lab5fitnessquest.ui

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.lab5fitnessquest.alarm.AlarmScheduler
import com.example.lab5fitnessquest.data.AlarmEntity
import com.example.lab5fitnessquest.data.AppDatabase
import com.example.lab5fitnessquest.databinding.ActivityAddAlarmBinding
import kotlinx.coroutines.launch

class AddAlarmActivity : AppCompatActivity() {
    private lateinit var binding: ActivityAddAlarmBinding
    private lateinit var alarmScheduler: AlarmScheduler
    private lateinit var database: AppDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddAlarmBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { finish() }

        database = AppDatabase.getDatabase(this, lifecycleScope)
        alarmScheduler = AlarmScheduler(this)

        binding.btnSaveAlarm.setOnClickListener {
            saveAlarm()
        }
    }

    private fun saveAlarm() {
        val hour = binding.timePicker.hour
        val minute = binding.timePicker.minute
        val label = binding.etAlarmLabel.text.toString().ifEmpty { "A New Alarm!" }
        
        var mask = 0
        if (binding.chipMon.isChecked) mask = mask or 1
        if (binding.chipTue.isChecked) mask = mask or 2
        if (binding.chipWed.isChecked) mask = mask or 4
        if (binding.chipThu.isChecked) mask = mask or 8
        if (binding.chipFri.isChecked) mask = mask or 16
        if (binding.chipSat.isChecked) mask = mask or 32
        if (binding.chipSun.isChecked) mask = mask or 64

        val alarm = AlarmEntity(
            hour = hour,
            minute = minute,
            label = label,
            daysMask = mask,
            enabled = true
        )

        lifecycleScope.launch {
            val id = database.alarmDao().insertAlarm(alarm)
            val savedAlarm = alarm.copy(id = id)
            alarmScheduler.schedule(savedAlarm)
            finish()
        }
    }
}
