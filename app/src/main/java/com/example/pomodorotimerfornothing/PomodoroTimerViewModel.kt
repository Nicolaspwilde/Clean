package com.example.pomodorotimerfornothing

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

data class TimerPreset(
    val name: String,
    val durationMinutes: Int
)

enum class TimerState {
    IDLE, RUNNING, PAUSED
}

class PomodoroTimerViewModel(application: Application) : AndroidViewModel(application) {
    var timeRemaining by mutableLongStateOf(25 * 60 * 1000L) // Default 25 minutes in milliseconds
        private set
    
    var timerState by mutableStateOf(TimerState.IDLE)
        private set
    
    var selectedPreset by mutableStateOf(0)
        private set
    
    var customDurationMinutes by mutableStateOf(30)
        private set
    
    var showCustomTimerDialog by mutableStateOf(false)
        private set
    
    private var timerJob: Job? = null
    private val soundManager = SoundManager(application)
    private val glyphService = NothingGlyphService(application)
    
    val presets = listOf(
        TimerPreset("Pomodoro", 25),
        TimerPreset("Short Break", 5),
        TimerPreset("Long Break", 15),
        TimerPreset("Focus", 45),
        TimerPreset("Quick", 10),
        TimerPreset("Custom", -1) // -1 indicates custom timer
    )
    
    init {
        timeRemaining = presets[0].durationMinutes * 60 * 1000L
    }
    
    fun selectPreset(index: Int) {
        // Allow preset changes when IDLE or PAUSED (not when RUNNING)
        if (timerState == TimerState.IDLE || timerState == TimerState.PAUSED) {
            selectedPreset = index
            if (presets[index].durationMinutes == -1) {
                // Custom timer - use customDurationMinutes
                timeRemaining = customDurationMinutes * 60 * 1000L
            } else {
                timeRemaining = presets[index].durationMinutes * 60 * 1000L
            }
        }
    }
    
    fun openCustomTimerDialog() {
        showCustomTimerDialog = true
    }
    
    fun closeCustomTimerDialog() {
        showCustomTimerDialog = false
    }
    
    fun setCustomTimer(minutes: Int) {
        if (minutes > 0 && minutes <= 999) {
            customDurationMinutes = minutes
            // Update timer if custom is selected or if timer is paused/idle
            if (selectedPreset == presets.size - 1 || timerState == TimerState.IDLE || timerState == TimerState.PAUSED) {
                if (selectedPreset == presets.size - 1) {
                    timeRemaining = customDurationMinutes * 60 * 1000L
                }
            }
            closeCustomTimerDialog()
        }
    }
    
    fun setTimerFromDial(minutes: Int) {
        if (minutes > 0 && minutes <= 999 && (timerState == TimerState.IDLE || timerState == TimerState.PAUSED)) {
            // Check if minutes match any preset
            val matchingPresetIndex = presets.indexOfFirst { 
                it.durationMinutes == minutes && it.durationMinutes != -1 
            }
            
            if (matchingPresetIndex != -1) {
                // Match found - use preset
                selectPreset(matchingPresetIndex)
            } else {
                // No match - switch to custom
                customDurationMinutes = minutes
                selectedPreset = presets.size - 1 // Custom preset index
                timeRemaining = customDurationMinutes * 60 * 1000L
            }
        }
    }
    
    fun startTimer() {
        if (timerState == TimerState.IDLE || timerState == TimerState.PAUSED) {
            timerState = TimerState.RUNNING
            timerJob = viewModelScope.launch {
                val initialTime = if (presets[selectedPreset].durationMinutes == -1) {
                    customDurationMinutes * 60 * 1000L
                } else {
                    presets[selectedPreset].durationMinutes * 60 * 1000L
                }
                
                while (timeRemaining > 0 && timerState == TimerState.RUNNING) {
                    delay(100)
                    timeRemaining -= 100
                    
                    // Update glyph progress
                    val progress = 1f - (timeRemaining.toFloat() / initialTime.toFloat())
                    glyphService.setProgress(progress)
                }
                if (timeRemaining <= 0) {
                    timerState = TimerState.IDLE
                    // Reset to the selected preset duration
                    if (presets[selectedPreset].durationMinutes == -1) {
                        timeRemaining = customDurationMinutes * 60 * 1000L
                    } else {
                        timeRemaining = presets[selectedPreset].durationMinutes * 60 * 1000L
                    }
                    // Play alarm sound when timer ends
                    soundManager.playAlarm()
                    glyphService.stop()
                }
            }
        }
    }
    
    fun pauseTimer() {
        if (timerState == TimerState.RUNNING) {
            timerState = TimerState.PAUSED
            timerJob?.cancel()
            glyphService.stop()
        }
    }
    
    fun resetTimer() {
        timerJob?.cancel()
        timerState = TimerState.IDLE
        if (presets[selectedPreset].durationMinutes == -1) {
            timeRemaining = customDurationMinutes * 60 * 1000L
        } else {
            timeRemaining = presets[selectedPreset].durationMinutes * 60 * 1000L
        }
        soundManager.stopAlarm()
        glyphService.stop()
    }
    
    fun stopAlarm() {
        soundManager.stopAlarm()
    }
    
    override fun onCleared() {
        super.onCleared()
        soundManager.release()
    }
    
    fun formatTime(milliseconds: Long): String {
        val totalSeconds = milliseconds / 1000
        val minutes = totalSeconds / 60
        val seconds = totalSeconds % 60
        return String.format("%02d:%02d", minutes, seconds)
    }
}

