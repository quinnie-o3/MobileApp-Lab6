package com.example.androiddocumentfilter

import android.util.Log
import org.opencv.android.OpenCVLoader

object OpenCvManager {
    private const val TAG = "OpenCvManager"
    private var isInitialized = false

    fun init(): Boolean {
        if (isInitialized) return true
        
        isInitialized = try {
            if (OpenCVLoader.initLocal()) {
                Log.d(TAG, "OpenCV initialization succeeded")
                true
            } else {
                Log.e(TAG, "OpenCV initialization failed")
                false
            }
        } catch (e: Exception) {
            Log.e(TAG, "OpenCV initialization error: ${e.message}")
            false
        }
        return isInitialized
    }

    fun isReady(): Boolean = isInitialized
}
