package com.example.lab5simplealarm.ui

import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.lab5simplealarm.R
import com.example.lab5simplealarm.alarm.AlarmScheduler
import com.example.lab5simplealarm.data.AlarmDatabase
import com.example.lab5simplealarm.data.AlarmEntity
import com.example.lab5simplealarm.data.AlarmRepository
import com.example.lab5simplealarm.databinding.ActivityAddEditAlarmBinding
import kotlinx.coroutines.launch
import java.util.*

class AddEditAlarmActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddEditAlarmBinding
    private lateinit var repository: AlarmRepository
    private var alarmId: Long = -1L
    private var existingAlarm: AlarmEntity? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddEditAlarmBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        val database = AlarmDatabase.getDatabase(this)
        repository = AlarmRepository(database.alarmDao())

        alarmId = intent.getLongExtra("ALARM_ID", -1L)

        if (alarmId != -1L) {
            title = "Edit Alarm"
            binding.btnDelete.visibility = View.VISIBLE
            loadAlarm()
        } else {
            title = "Add Alarm"
            // Set default time to current time + 1 minute
            val calendar = Calendar.getInstance()
            calendar.add(Calendar.MINUTE, 1)
            binding.timePicker.hour = calendar.get(Calendar.HOUR_OF_DAY)
            binding.timePicker.minute = calendar.get(Calendar.MINUTE)
        }

        binding.btnDelete.setOnClickListener {
            deleteAlarm()
        }
    }

    private fun loadAlarm() {
        lifecycleScope.launch {
            existingAlarm = repository.getAlarmById(alarmId)
            existingAlarm?.let {
                binding.timePicker.hour = it.hour
                binding.timePicker.minute = it.minute
                binding.etLabel.setText(it.label)
                
                binding.cbMon.isChecked = (it.daysMask and 1) != 0
                binding.cbTue.isChecked = (it.daysMask and 2) != 0
                binding.cbWed.isChecked = (it.daysMask and 4) != 0
                binding.cbThu.isChecked = (it.daysMask and 8) != 0
                binding.cbFri.isChecked = (it.daysMask and 16) != 0
                binding.cbSat.isChecked = (it.daysMask and 32) != 0
                binding.cbSun.isChecked = (it.daysMask and 64) != 0
            }
        }
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu_add_edit, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            android.R.id.home -> {
                finish()
                true
            }
            R.id.action_save -> {
                saveAlarm()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun saveAlarm() {
        val hour = binding.timePicker.hour
        val minute = binding.timePicker.minute
        val label = binding.etLabel.text.toString().ifEmpty { "A New Alarm!" }
        
        var daysMask = 0
        if (binding.cbMon.isChecked) daysMask = daysMask or 1
        if (binding.cbTue.isChecked) daysMask = daysMask or 2
        if (binding.cbWed.isChecked) daysMask = daysMask or 4
        if (binding.cbThu.isChecked) daysMask = daysMask or 8
        if (binding.cbFri.isChecked) daysMask = daysMask or 16
        if (binding.cbSat.isChecked) daysMask = daysMask or 32
        if (binding.cbSun.isChecked) daysMask = daysMask or 64

        val alarm = AlarmEntity(
            id = if (alarmId != -1L) alarmId else 0,
            hour = hour,
            minute = minute,
            label = label,
            daysMask = daysMask,
            enabled = true
        )

        lifecycleScope.launch {
            val id = if (alarmId != -1L) {
                repository.update(alarm)
                alarm.id
            } else {
                repository.insert(alarm)
            }
            
            val savedAlarm = alarm.copy(id = id)
            AlarmScheduler.scheduleAlarm(this@AddEditAlarmActivity, savedAlarm)
            
            Toast.makeText(this@AddEditAlarmActivity, "Alarm saved", Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    private fun deleteAlarm() {
        existingAlarm?.let {
            lifecycleScope.launch {
                AlarmScheduler.cancelAlarm(this@AddEditAlarmActivity, it)
                repository.delete(it)
                Toast.makeText(this@AddEditAlarmActivity, "Alarm deleted", Toast.LENGTH_SHORT).show()
                finish()
            }
        }
    }
}
