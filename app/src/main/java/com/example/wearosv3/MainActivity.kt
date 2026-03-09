package com.example.wearosv3

import com.google.firebase.FirebaseApp
import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import android.os.PowerManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.*
import kotlin.math.roundToInt

class MainActivity : ComponentActivity(), SensorEventListener {

    private lateinit var sensorManager: SensorManager
    private var heartRateSensor: Sensor? = null
    private var wakeLock: PowerManager.WakeLock? = null
    lateinit var viewModel: HeartRateViewModel
    private var sensorActive = false
    private var initialReadingJob: Job? = null
    private var timerJob: Job? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        FirebaseApp.initializeApp(this)


        // Keep screen awake
        val powerManager = getSystemService(Context.POWER_SERVICE) as PowerManager
        wakeLock = powerManager.newWakeLock(
            PowerManager.SCREEN_BRIGHT_WAKE_LOCK or PowerManager.ACQUIRE_CAUSES_WAKEUP,
            "HeartRateApp::WakelockTag"
        )
        wakeLock?.acquire()

        // Initialize sensor
        sensorManager = getSystemService(Context.SENSOR_SERVICE) as SensorManager
        heartRateSensor = sensorManager.getDefaultSensor(Sensor.TYPE_HEART_RATE)

        viewModel = HeartRateViewModel()

        setContent {
            HeartRateApp(viewModel, this)
        }
    }

    override fun onPause() {
        super.onPause()
        unregisterSensor()
        initialReadingJob?.cancel()
        timerJob?.cancel()
        wakeLock?.release()
    }

    override fun onResume() {
        super.onResume()
        wakeLock?.acquire()
    }

    fun registerSensor() {
        heartRateSensor?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_FASTEST)
            sensorActive = true
            viewModel.setIsInitialReading(true)
            
            // Start the 3-second reading period
            initialReadingJob?.cancel()
            initialReadingJob = CoroutineScope(Dispatchers.Main).launch {
                delay(3000L)
                viewModel.setIsInitialReading(false)
            }
        }
    }

    fun unregisterSensor() {
        if (sensorActive) {
            sensorManager.unregisterListener(this)
            sensorActive = false
            viewModel.setIsInitialReading(false)
        }
    }

    fun startTimer() {
        timerJob?.cancel()
        timerJob = CoroutineScope(Dispatchers.Main).launch {
            while (viewModel.getTimeLeft() > 0) {
                delay(1000L)
                viewModel.decrementTimeLeft()
            }
            viewModel.setIsMeasuring(false)
            unregisterSensor()
        }
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event?.sensor?.type == Sensor.TYPE_HEART_RATE) {
            val bpm = event.values[0]
            viewModel.setCurrentBPM(bpm)
            if (bpm > 0) {
                viewModel.addReading(bpm)
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
} 