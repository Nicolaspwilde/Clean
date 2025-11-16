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
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import kotlin.math.max

data class TimerPreset(
    val name: String,
    val durationMinutes: Int
)

enum class TimerState {
    IDLE, RUNNING, PAUSED
}

sealed class TimerEvent {
    object Finished : TimerEvent()
}

class PomodoroTimerViewModel(application: Application) : AndroidViewModel(application) {

    var timeRemaining by mutableLongStateOf(25 * 60 * 1000L) // default 25 min
        private set

    var timerState by mutableStateOf(TimerState.IDLE)
        private set

    var selectedPreset by mutableStateOf(0)
        private set

    var customDurationMinutes by mutableStateOf(30)
        private set

    var showCustomTimerDialog by mutableStateOf(false)
        private set

    // new: expose progress 0f..1f for UI fallback progress indicator
    var progress by mutableStateOf(0f)
        private set

    // new: total millis for the current session (used by UI and notifications)
    var currentSessionInitialTimeMillis by mutableLongStateOf(25 * 60 * 1000L)
        private set

    private var timerJob: Job? = null
    private val soundManager = SoundManager(application)
    // removed glyphService

    // event flow — UI can collect for one-shot events like Finished
    private val _events = MutableSharedFlow<TimerEvent>()
    val events = _events.asSharedFlow()

    val presets = listOf(
        TimerPreset("Pomodoro", 25),
        TimerPreset("Short Break", 5),
        TimerPreset("Long Break", 15),
        TimerPreset("Focus", 45),
        TimerPreset("Quick", 10),
        TimerPreset("Custom", -1) // -1 = custom
    )

    init {
        timeRemaining = presets[0].durationMinutes * 60 * 1000L
        currentSessionInitialTimeMillis = timeRemaining
        progress = 0f
    }

    fun selectPreset(index: Int) {
        if (timerState == TimerState.IDLE || timerState == TimerState.PAUSED) {
            selectedPreset = index
            timeRemaining =
                if (presets[index].durationMinutes == -1)
                    customDurationMinutes * 60 * 1000L
                else
                    presets[index].durationMinutes * 60 * 1000L

            // update session total & reset progress
            currentSessionInitialTimeMillis = timeRemaining
            progress = 0f
        }
    }

    fun openCustomTimerDialog() {
        showCustomTimerDialog = true
    }

    fun closeCustomTimerDialog() {
        showCustomTimerDialog = false
    }

    fun setCustomTimer(minutes: Int) {
        if (minutes in 1..999) {
            customDurationMinutes = minutes

            if (selectedPreset == presets.size - 1 || timerState != TimerState.RUNNING) {
                if (selectedPreset == presets.size - 1) {
                    timeRemaining = customDurationMinutes * 60 * 1000L
                }
            }
            closeCustomTimerDialog()
            // reset progress and session total
            currentSessionInitialTimeMillis = timeRemaining
            progress = 0f
        }
    }

    fun setTimerFromDial(minutes: Int) {
        if (minutes in 1..999 && timerState != TimerState.RUNNING) {

            val matchingPresetIndex = presets.indexOfFirst {
                it.durationMinutes == minutes && it.durationMinutes != -1
            }

            if (matchingPresetIndex != -1) {
                // exact preset match
                selectPreset(matchingPresetIndex)
            } else {
                // use custom
                customDurationMinutes = minutes
                selectedPreset = presets.size - 1
                timeRemaining = customDurationMinutes * 60 * 1000L
                currentSessionInitialTimeMillis = timeRemaining
                progress = 0f
            }
        }
    }

    fun startTimer() {
        if (timerState == TimerState.IDLE || timerState == TimerState.PAUSED) {

            // previously: glyphService.pulseOnStart()
            // now: we rely on UI to show a one-shot animation when collecting events if desired

            timerState = TimerState.RUNNING
            timerJob = viewModelScope.launch {

                val initialTime =
                    if (presets[selectedPreset].durationMinutes == -1)
                        customDurationMinutes * 60 * 1000L
                    else
                        presets[selectedPreset].durationMinutes * 60 * 1000L

                // set and guard current session millis (used by notification)
                currentSessionInitialTimeMillis = max(initialTime, 1L)
                val initTimeSafe = currentSessionInitialTimeMillis

                while (timeRemaining > 0 && timerState == TimerState.RUNNING) {
                    delay(100)
                    timeRemaining = max(0L, timeRemaining - 100L)

                    // compute progress (0..1)
                    val computedProgress = 1f - (timeRemaining.toFloat() / initTimeSafe.toFloat())
                    progress = computedProgress.coerceIn(0f, 1f)

                    // previously: glyphService.updateProgress(progress)
                    // now UI can read `progress` and render fallback progress ring
                }

                if (timeRemaining <= 0) {
                    timerState = TimerState.IDLE

                    timeRemaining =
                        if (presets[selectedPreset].durationMinutes == -1)
                            customDurationMinutes * 60 * 1000L
                        else
                            presets[selectedPreset].durationMinutes * 60 * 1000L

                    // Play alarm sound
                    soundManager.playAlarm()

                    // previously: glyphService.turnOff()
                    // now emit finished event so UI can show the one-shot AnimatedGlyph effect
                    _events.emit(TimerEvent.Finished)

                    // reset progress and session total (prepare for next start)
                    currentSessionInitialTimeMillis = timeRemaining
                    progress = 0f
                }
            }
        }
    }

    fun pauseTimer() {
        if (timerState == TimerState.RUNNING) {
            timerState = TimerState.PAUSED
            timerJob?.cancel()
            // previously: glyphService.turnOff()
            // no-op now
        }
    }

    fun resetTimer() {
        timerJob?.cancel()
        timerState = TimerState.IDLE

        timeRemaining =
            if (presets[selectedPreset].durationMinutes == -1)
                customDurationMinutes * 60 * 1000L
            else
                presets[selectedPreset].durationMinutes * 60 * 1000L

        // update session total and reset progress
        currentSessionInitialTimeMillis = timeRemaining
        soundManager.stopAlarm()
        // previously: glyphService.turnOff()
        progress = 0f
    }

    fun stopAlarm() {
        soundManager.stopAlarm()
    }

    override fun onCleared() {
        super.onCleared()
        soundManager.release()
        // previously: glyphService.shutdown() — removed
    }

    fun formatTime(milliseconds: Long): String {
        val totalSeconds = milliseconds / 1000
        val minutes = totalSeconds / 60
        val seconds = totalSeconds % 60
        return "%02d:%02d".format(minutes, seconds)
    }
}
