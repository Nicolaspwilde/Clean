package com.example.pomodorotimerfornothing

import android.view.HapticFeedbackConstants
import androidx.compose.runtime.DisposableEffect
import com.example.pomodorotimerfornothing.util.TickSoundManager
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.BrightnessHigh
import androidx.compose.material.icons.filled.BrightnessLow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.LinearEasing
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pomodorotimerfornothing.ui.GlyphProgressFallback
import com.example.pomodorotimerfornothing.ui.PresetsGrid
import com.example.pomodorotimerfornothing.util.NotificationUtil
import kotlinx.coroutines.flow.collectLatest

@Composable
fun PomodoroTimerScreen(
    viewModel: PomodoroTimerViewModel,
    isDarkTheme: Boolean,
    onThemeToggle: () -> Unit
) {
    val context = LocalContext.current
    val view = LocalView.current

    // ViewModel state
    val timeRemaining by remember { derivedStateOf { viewModel.timeRemaining } }
    val timerState by remember { derivedStateOf { viewModel.timerState } }
    val selectedPreset by remember { derivedStateOf { viewModel.selectedPreset } }
    val progress by remember { derivedStateOf { viewModel.progress } }

    val labelText = viewModel.presets[selectedPreset].name

    // show finished overlay flag
    var showGlyphOverlay by remember { mutableStateOf(false) }

    // --- TICK SOUND MANAGER: start/stop while running ---
    val tickManager = remember { TickSoundManager(context) }
    var tickEnabled by remember { mutableStateOf(true) }


    // Start/stop ticking when timerState or toggle changes
    LaunchedEffect(timerState, tickEnabled) {
        if (!tickEnabled) {
            tickManager.stopTicking()
        } else {
            when (timerState) {
                TimerState.RUNNING -> tickManager.startTicking()
                else -> tickManager.stopTicking()
            }
        }
    }

    // Ensure resource cleanup when composable is disposed
    DisposableEffect(Unit) {
        onDispose {
            tickManager.stopTicking()
            tickManager.release()
        }
    }


    // FINISH ANIMATION
    LaunchedEffect(viewModel) {
        viewModel.events.collectLatest { event ->
            if (event is TimerEvent.Finished) {
                showGlyphOverlay = true
                kotlinx.coroutines.delay(1200)
                showGlyphOverlay = false
            }
        }
    }

    // NOTIFICATION SYNC
    LaunchedEffect(timerState, timeRemaining) {
        NotificationUtil.createChannelIfNeeded(context)

        when (timerState) {
            TimerState.RUNNING -> {
                val total = viewModel.currentSessionInitialTimeMillis.coerceAtLeast(1L)
                val elapsed = (total - timeRemaining).coerceAtLeast(0L)
                val percent = ((elapsed.toFloat() / total) * 100).toInt()

                NotificationUtil.showOrUpdateTimer(
                    context,
                    viewModel.formatTime(timeRemaining),
                    percent
                )
            }

            TimerState.PAUSED -> {
                NotificationUtil.showOrUpdateTimer(
                    context,
                    "Paused • ${viewModel.formatTime(timeRemaining)}",
                    null
                )
            }

            else -> NotificationUtil.cancelTimerNotification(context)
        }
    }

    // UI LAYOUT --------------------------------------------------------
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(top = 40.dp, bottom = 20.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            // THEME TOGGLE — TOP RIGHT
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                IconButton(onClick = onThemeToggle) {
                    Icon(
                        imageVector = if (isDarkTheme) Icons.Filled.BrightnessHigh else Icons.Filled.BrightnessLow,
                        contentDescription = "Theme Toggle",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            // PRESETS TITLE
            Text(
                text = "PRESETS",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            // PRESET GRID
            PresetsGrid(
                presets = viewModel.presets,
                selectedIndex = selectedPreset,
                onSelect = {
                    view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
                    viewModel.selectPreset(it)
                },
                modifier = Modifier.padding(horizontal = 4.dp)
            )

            Spacer(modifier = Modifier.height(24.dp))

            // MAIN PROGRESS + DIAL
            Box(contentAlignment = Alignment.Center) {

                // ACTIVE dot: always your theme primary (red)
                val activeDotColor = MaterialTheme.colorScheme.primary

                // INACTIVE dot: full contrast, no alpha tricks
                val inactiveDotColor = if (isDarkTheme) {
                    Color.White       // visible on black
                } else {
                    Color.Black       // visible on white
                }

                GlyphProgressFallback(
                    progress = progress,
                    activeColor = activeDotColor,
                    inactiveColor = inactiveDotColor,
                    modifier = Modifier.size(330.dp),
                    dotCount = 60,
                    activeDotSize = 5.dp,
                    inactiveDotSize = 3.dp
                )

                // central dial
                CircularTimerDial(
                    modifier = Modifier.size(280.dp),
                    currentMinutes = (timeRemaining / 1000 / 60).toInt(),
                    onTimeChange = { mins -> viewModel.setTimerFromDial(mins) },
                    enabled = (timerState != TimerState.RUNNING)
                )

                // Text inside ring
                // Text inside ring (theme-aware)
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = viewModel.formatTime(timeRemaining),
                        color = MaterialTheme.colorScheme.onSurface, // adapts to light/dark
                        fontSize = 44.sp,
                        modifier = Modifier.padding(top = 90.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = labelText,
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(22.dp))

            // CONTROLS ROW
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {

                // RESET BUTTON
                IconButton(onClick = { viewModel.resetTimer() }) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "Reset",
                        tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f),
                        modifier = Modifier.size(36.dp)
                    )
                }

                // PLAY BUTTON
                PlayButtonWithGlow(
                    isRunning = timerState == TimerState.RUNNING,
                    onClick = {
                        view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
                        if (timerState == TimerState.RUNNING) viewModel.pauseTimer()
                        else viewModel.startTimer()
                    }
                )

                Spacer(modifier = Modifier.size(36.dp))
            }
        }
    }

    // Overlay ✔ when done
    if (showGlyphOverlay) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text("✔", color = MaterialTheme.colorScheme.onBackground, fontSize = 48.sp)
        }
    }
}


// ------------------------------------------------------------------
// PLAY BUTTON WITH GLOW
// ------------------------------------------------------------------

@Composable
fun PlayButtonWithGlow(
    isRunning: Boolean,
    onClick: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition()

    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = if (isRunning) 0.9f else 0f,
        animationSpec = infiniteRepeatable(
            animation = keyframes {
                durationMillis = 1400
                0.3f at 0
                0.9f at 700
                0.3f at 1400
            }
        )
    )

    Box(contentAlignment = Alignment.Center) {

        Canvas(modifier = Modifier.size(120.dp)) {
            drawCircle(
                color = Color(0xFFFF2D2D).copy(alpha = glowAlpha),
                radius = size.minDimension / 2f
            )
        }

        Box(
            modifier = Modifier
                .size(88.dp)
                .clip(CircleShape)
                .background(Color(0xFFFF2D2D))
                .pointerInput(Unit) { detectTapGestures { onClick() } },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.PlayArrow,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(42.dp)
            )
        }
    }
}
