package com.example.pomodorotimerfornothing

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun PomodoroTimerScreen(
    viewModel: PomodoroTimerViewModel = viewModel(),
    isDarkTheme: Boolean = true,
    onThemeToggle: () -> Unit = {}
) {
    val timeRemaining = viewModel.timeRemaining
    val timerState = viewModel.timerState
    val selectedPreset = viewModel.selectedPreset
    val presets = viewModel.presets
    
    // Calculate progress (0f to 1f)
    val initialTime = if (presets[selectedPreset].durationMinutes == -1) {
        viewModel.customDurationMinutes * 60 * 1000L
    } else {
        presets[selectedPreset].durationMinutes * 60 * 1000L
    }
    val progress = if (initialTime > 0) {
        1f - (timeRemaining.toFloat() / initialTime.toFloat())
    } else {
        0f
    }
    
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(durationMillis = 300),
        label = "progress"
    )
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Theme Toggle Button (top right)
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.TopEnd
            ) {
                IconButton(
                    onClick = onThemeToggle,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = if (isDarkTheme) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                        contentDescription = if (isDarkTheme) "Switch to Light Mode" else "Switch to Dark Mode",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // Presets Row
            Text(
                text = "PRESETS",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 16.dp)
            )
            
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 48.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                presets.forEachIndexed { index, preset ->
                    PresetButton(
                        preset = preset,
                        isSelected = index == selectedPreset,
                        enabled = timerState == TimerState.IDLE || timerState == TimerState.PAUSED,
                        onClick = { 
                            if (preset.durationMinutes == -1) {
                                // Custom timer - open dialog
                                viewModel.openCustomTimerDialog()
                            } else {
                                viewModel.selectPreset(index)
                            }
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            
            // Custom Timer Dialog
            if (viewModel.showCustomTimerDialog) {
                CustomTimerDialog(
                    onDismiss = { viewModel.closeCustomTimerDialog() },
                    onConfirm = { minutes ->
                        viewModel.setCustomTimer(minutes)
                        // Select custom preset after setting
                        viewModel.selectPreset(presets.size - 1)
                    },
                    currentMinutes = viewModel.customDurationMinutes
                )
            }
            
            // Timer Circle with Circular Dial
            Box(
                modifier = Modifier.size(280.dp),
                contentAlignment = Alignment.Center
            ) {
                // Background circle
                Box(
                    modifier = Modifier
                        .size(280.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surface)
                )
                
                // Circular Timer Dial (shows progress and allows dragging)
                val currentMinutes = if (presets[selectedPreset].durationMinutes == -1) {
                    viewModel.customDurationMinutes
                } else {
                    presets[selectedPreset].durationMinutes
                }
                
                CircularTimerDial(
                    modifier = Modifier.size(280.dp),
                    onTimeChange = { minutes ->
                        viewModel.setTimerFromDial(minutes)
                    },
                    currentMinutes = currentMinutes,
                    enabled = timerState == TimerState.IDLE || timerState == TimerState.PAUSED
                )
                
                // Nothing Glyph Progress Indicator (for Nothing Phone glyph lights)
                NothingGlyphProgress(
                    progress = animatedProgress,
                    modifier = Modifier.size(280.dp),
                    activeColor = MaterialTheme.colorScheme.primary,
                    inactiveColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f)
                )

                // Time Text
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = viewModel.formatTime(timeRemaining),
                        fontSize = 56.sp,
                        fontWeight = FontWeight.Light,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = if (presets[selectedPreset].durationMinutes == -1) {
                            "CUSTOM (${viewModel.customDurationMinutes}m)"
                        } else {
                            presets[selectedPreset].name.uppercase()
                        },
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Normal,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        letterSpacing = 2.sp
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(48.dp))
            
            // Control Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Reset Button
                IconButton(
                    onClick = { viewModel.resetTimer() },
                    modifier = Modifier.size(56.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Refresh,
                        contentDescription = "Reset",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(24.dp)
                    )
                }
                
                Spacer(modifier = Modifier.width(32.dp))
                
                // Play/Pause Button (also stops alarm if playing)
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary)
                        .clickable {
                            // If alarm is playing, stop it first
                            viewModel.stopAlarm()
                            when (timerState) {
                                TimerState.IDLE, TimerState.PAUSED -> viewModel.startTimer()
                                TimerState.RUNNING -> viewModel.pauseTimer()
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (timerState == TimerState.RUNNING) {
                            Icons.Filled.Pause
                        } else {
                            Icons.Filled.PlayArrow
                        },
                        contentDescription = if (timerState == TimerState.RUNNING) "Pause" else "Start",
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(32.dp)
                    )
                }
                
                Spacer(modifier = Modifier.width(32.dp))
                
                // Placeholder for symmetry
                Spacer(modifier = Modifier.size(56.dp))
            }
        }
    }
}

@Composable
fun PresetButton(
    preset: TimerPreset,
    isSelected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(
                if (isSelected) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.surface
                }
            )
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = preset.name,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            color = if (isSelected) {
                MaterialTheme.colorScheme.onPrimary
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            },
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

