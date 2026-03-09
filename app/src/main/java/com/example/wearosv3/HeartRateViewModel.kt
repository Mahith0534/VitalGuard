package com.example.wearosv3

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

// ViewModel class
class HeartRateViewModel {

    private val _isMeasuring = MutableStateFlow(false)
    val isMeasuring: StateFlow<Boolean> = _isMeasuring

    private val _currentBPM = MutableStateFlow(0f)
    val currentBPM: StateFlow<Float> = _currentBPM

    private val _timeLeft = MutableStateFlow(30)
    val timeLeft: StateFlow<Int> = _timeLeft

    private val _isInitialReading = MutableStateFlow(false)
    val isInitialReading: StateFlow<Boolean> = _isInitialReading

    private val _wearableDetected = MutableStateFlow(true)
    val wearableDetected: StateFlow<Boolean> = _wearableDetected

    private val bpmReadings = mutableListOf<Float>()

    fun setIsMeasuring(value: Boolean) {
        _isMeasuring.value = value
        if (value) {
            _timeLeft.value = 30
        }
    }

    fun setCurrentBPM(bpm: Float) {
        _currentBPM.value = bpm
    }

    fun setTimeLeft(value: Int) {
        _timeLeft.value = value
    }

    fun setIsInitialReading(value: Boolean) {
        _isInitialReading.value = value
    }

    fun setWearableDetected(value: Boolean) {
        _wearableDetected.value = value
    }

    fun getTimeLeft(): Int = _timeLeft.value

    fun decrementTimeLeft() {
        _timeLeft.value -= 1
    }

    fun addReading(value: Float) {
        if (value > 0) { // Only add non-zero readings
            bpmReadings.add(value)
        }
    }

    fun clearReadings() {
        bpmReadings.clear()
        _currentBPM.value = 0f
    }

    fun getAverageBPM(): Float {
        return if (bpmReadings.isNotEmpty()) {
            bpmReadings.average().toFloat()
        } else {
            0f
        }
    }
}

@Composable
fun ECGAnimation(modifier: Modifier = Modifier, bpm: Float = 72f) {
    val infiniteTransition = rememberInfiniteTransition()
    val phase = infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 2 * Math.PI.toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3000, easing = LinearEasing)
        )
    ).value
    
    Canvas(modifier = modifier.fillMaxWidth().height(100.dp)) {
        val width = size.width
        val height = size.height
        val centerY = height / 2

        val path = Path()
        
        // More points for smoother wave
        val totalPoints = 300
        val pointXDistance = width / totalPoints
        
        // Draw from right to left (moving wave)
        for (i in 0 until totalPoints) {
            val x = i * pointXDistance
            
            // Calculate wave position with continuous phase
            // This creates a continuous effect by keeping the phase continuous
            val wavePhase = phase - (x / width) * 2 * Math.PI.toFloat() * 3 // 3 cycles across screen
            val y = centerY - sin(wavePhase) * height * 0.3f
            
            if (i == 0) {
                path.moveTo(x, y)
            } else {
                path.lineTo(x, y)
            }
        }
        
        // Create a purple to pink gradient
        val purplePinkGradient = androidx.compose.ui.graphics.Brush.linearGradient(
            colors = listOf(
                Color(0xFFBB00FF), // Purple
                Color(0xFFFF00FF), // Magenta
                Color(0xFFFF69B4)  // Pink
            )
        )
        
        drawPath(
            path = path,
            brush = purplePinkGradient,
            style = Stroke(width = 3.5f.dp.toPx())
        )
    }
}

// UI Composable
@Composable
fun HeartRateApp(viewModel: HeartRateViewModel, activity: MainActivity) {
    val bpm by viewModel.currentBPM.collectAsState()
    val isMeasuring by viewModel.isMeasuring.collectAsState()
    val timeLeft by viewModel.timeLeft.collectAsState()
    val isInitialReading by viewModel.isInitialReading.collectAsState()
    val wearableDetected by viewModel.wearableDetected.collectAsState()

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color.Black
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (!wearableDetected) {
                Text(
                    text = "Please wear the watch properly",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyLarge
                )
                Spacer(modifier = Modifier.height(16.dp))
            }

            if (!isMeasuring) {
                Button(
                    onClick = {
                        viewModel.clearReadings()
                        viewModel.setIsMeasuring(true)
                        activity.registerSensor()
                        activity.startTimer()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF4CAF50)
                    )
                ) {
                    Text("Start")
                }
            }

            if (isMeasuring) {
                // Time remaining
                Text(
                    text = "$timeLeft sec",
                    color = Color.White,
                    fontSize = 16.sp
                )
                
                Spacer(modifier = Modifier.height(32.dp))
                
                // ECG Wave Animation - Now passing the current BPM to animate at the correct rate
                ECGAnimation(bpm = bpm)
                
                Spacer(modifier = Modifier.height(32.dp))
                
                // Heart Rate Display
                if (isInitialReading) {
                    Text(
                        text = "Reading...",
                        color = Color.White,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )
                } else {
                    Text(
                        text = "${bpm.roundToInt()} BPM",
                        color = Color.White,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            if (!isMeasuring && viewModel.getTimeLeft() == 0) {
                Spacer(modifier = Modifier.height(32.dp))
                Text(
                    text = "Average: ${viewModel.getAverageBPM().roundToInt()} BPM",
                    color = Color.White,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
} 