package com.example.pomodorotimerfornothing

import android.view.HapticFeedbackConstants
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pomodorotimerfornothing.ui.AnimatedGlyph
import com.example.pomodorotimerfornothing.ui.GlyphProgressFallback
import com.example.pomodorotimerfornothing.ui.PresetsGrid
import com.example.pomodorotimerfornothing.util.NotificationUtil
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@Composable
fun PomodoroTimerScreen(viewModel: PomodoroTimerViewModel) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val view = LocalView.current

    // read state from viewModel
    val timeRemaining by remember { derivedStateOf { viewModel.timeRemaining } }
    val timerState by remember { derivedStateOf { viewModel.timerState } }
    val selectedPreset by remember { derivedStateOf { viewModel.selectedPreset } }
    val progress by remember { derivedStateOf { viewModel.progress } }
    val initialMillis = remember(selectedPreset) {
        val preset = viewModel.presets.getOrNull(selectedPreset)

        if (preset?.durationMinutes == -1)
            viewModel.customDurationMinutes * 60 * 1000L
        else
            (preset?.durationMinutes ?: 25) * 60 * 1000L
    }


    // one-shot finished overlay
    var showGlyph by remember { mutableStateOf(false) }

    // collect finished event to trigger AnimatedGlyph
    LaunchedEffect(viewModel) {
        viewModel.events.collectLatest { ev ->
            when (ev) {
                is TimerEvent.Finished -> {
                    showGlyph = true
                    kotlinx.coroutines.delay(1200)
                    showGlyph = false
                }
            }
        }
    }

    // Notification wiring: update on state/time changes
    LaunchedEffect(timerState, timeRemaining) {
        NotificationUtil.createChannelIfNeeded(context)
        when (timerState) {
            TimerState.RUNNING -> {
                val total = initialMillis.coerceAtLeast(1L)
                val elapsed = (total - timeRemaining).coerceAtLeast(0L)
                val percent = ((elapsed.toFloat() / total.toFloat()) * 100f).toInt().coerceIn(0, 100)
                val timeText = viewModel.formatTime(timeRemaining)
                NotificationUtil.showOrUpdateTimer(context, timeText, percent)
            }
            TimerState.PAUSED -> {
                val timeText = viewModel.formatTime(timeRemaining)
                NotificationUtil.showOrUpdateTimer(context, "Paused • $timeText", null)
            }
            else -> NotificationUtil.cancelTimerNotification(context)
        }
    }

    // Main layout
    Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 18.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Title above presets
            Text(
                text = "PRESETS",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 8.dp, bottom = 12.dp)
            )

            // Presets 2x2 grid (big boxes)
            PresetsGrid(
                presets = viewModel.presets,
                selectedIndex = viewModel.selectedPreset,
                onSelect = { idx ->
                    // small haptic
                    view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
                    viewModel.selectPreset(idx)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp)
            )

            Spacer(modifier = Modifier.height(18.dp))

            // Center area: progress ring + circular dial
            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxWidth()) {
                // dotted progress fallback ring
                GlyphProgressFallback(
                    progress = progress,
                    modifier = Modifier.size(320.dp),
                    activeColor = Color(0xFFFF2D2D),
                    inactiveColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f),
                    dotCount = 60
                )

                // main circular dial (reuse your CircularTimerDial)
                CircularTimerDial(
                    modifier = Modifier.size(280.dp),
                    currentMinutes = (viewModel.timeRemaining / 1000 / 60).toInt(),
                    onTimeChange = { mins -> viewModel.setTimerFromDial(mins) },
                    minMinutes = 1,
                    maxMinutes = 180,
                    enabled = (viewModel.timerState != TimerState.RUNNING)
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Controls row: reset icon + play circle
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 40.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = { viewModel.resetTimer() }) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "Reset",
                        tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f),
                        modifier = Modifier.size(36.dp)
                    )
                }

                // big circular play button
                val playLabel = if (timerState == TimerState.RUNNING) "Pause" else "Start"
                // small scale animation for tap feedback
                val scale by animateFloatAsState(targetValue = if (timerState == TimerState.RUNNING) 0.98f else 1f)
                Box(
                    modifier = Modifier
                        .size(84.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFFF2D2D))
                        .pointerInput(Unit) {
                            detectTapGestures {
                                // haptic and toggle
                                view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
                                if (timerState == TimerState.RUNNING) viewModel.pauseTimer() else viewModel.startTimer()
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = playLabel,
                        tint = Color.White,
                        modifier = Modifier.size(40.dp)
                    )
                }

                // invisible spacer to balance layout
                Spacer(modifier = Modifier.size(36.dp))
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Display current label and time for accessibility
            Text(
                text = viewModel.formatTime(timeRemaining),
                fontSize = 32.sp,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(top = 6.dp)
            )

            Text(
                text = viewModel.presets.getOrNull(viewModel.selectedPreset)?.name ?: "",
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 6.dp)
            )
        }

        // AnimatedGlyph overlay when finished (center)
        if (showGlyph) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                AnimatedGlyph(visible = true, modifier = Modifier.size(320.dp))
            }
        }
    }
}
