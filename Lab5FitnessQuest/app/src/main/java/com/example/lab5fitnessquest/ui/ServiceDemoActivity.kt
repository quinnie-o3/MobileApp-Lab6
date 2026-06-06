package com.example.lab5fitnessquest.ui

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.os.Bundle
import android.os.IBinder
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.lab5fitnessquest.databinding.ActivityServiceDemoBinding
import com.example.lab5fitnessquest.service.StepBackgroundService
import com.example.lab5fitnessquest.service.StepBoundService
import com.example.lab5fitnessquest.service.StepForegroundService
import kotlinx.coroutines.launch

class ServiceDemoActivity : AppCompatActivity() {
    private lateinit var binding: ActivityServiceDemoBinding
    private var boundService: StepBoundService? = null
    private var isBound = false

    private val connection = object : ServiceConnection {
        override fun onServiceConnected(className: ComponentName, service: IBinder) {
            val binder = service as StepBoundService.LocalBinder
            boundService = binder.getService()
            isBound = true
            binding.tvBoundStatus.text = "Status: Bound"
            observeBoundService()
        }

        override fun onServiceDisconnected(arg0: ComponentName) {
            isBound = false
            binding.tvBoundStatus.text = "Status: Unbound"
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityServiceDemoBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnStartBackground.setOnClickListener {
            startService(Intent(this, StepBackgroundService::class.java))
            Log.d("Lab5_ServiceDemo", "Requested Background Task")
        }

        binding.btnStartForeground.setOnClickListener {
            val intent = Intent(this, StepForegroundService::class.java)
            startService(intent)
            Log.d("Lab5_ServiceDemo", "Requested Foreground Service")
        }

        binding.btnBindService.setOnClickListener {
            if (!isBound) {
                val intent = Intent(this, StepBoundService::class.java)
                bindService(intent, connection, Context.BIND_AUTO_CREATE)
            }
        }
    }

    private fun observeBoundService() {
        lifecycleScope.launch {
            boundService?.currentSteps?.collect { steps ->
                binding.tvLiveSteps.text = "Steps: $steps (from Bound Service)"
            }
        }
    }

    override fun onStop() {
        super.onStop()
        if (isBound) {
            unbindService(connection)
            isBound = false
        }
    }
}
