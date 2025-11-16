package com.example.pomodorotimerfornothing.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pomodorotimerfornothing.TimerPreset

@Composable
fun PresetBox(
    preset: TimerPreset,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bg = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface
    val fg = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface

    Surface(
        modifier = modifier
            .clickable { onClick() }
            .padding(0.dp),
        shape = RoundedCornerShape(12.dp),
        color = bg,
        tonalElevation = if (isSelected) 6.dp else 1.dp
    ) {
        Column(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.Start
        ) {
            Text(text = preset.name, fontSize = 18.sp, color = fg)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = if (preset.durationMinutes == -1) "Custom" else "${preset.durationMinutes} min",
                color = fg,
                fontSize = 14.sp
            )
        }
    }
}

@Composable
fun PresetsGrid(
    presets: List<TimerPreset>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val safePresets = presets + List(maxOf(0, 4 - presets.size)) { TimerPreset("", -1) }

    Column(modifier = modifier.fillMaxWidth()) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            PresetBox(preset = safePresets[0], isSelected = selectedIndex == 0, onClick = { onSelect(0) }, modifier = Modifier.weight(1f))
            PresetBox(preset = safePresets[1], isSelected = selectedIndex == 1, onClick = { onSelect(1) }, modifier = Modifier.weight(1f))
        }
        Spacer(modifier = Modifier.height(12.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            PresetBox(preset = safePresets[2], isSelected = selectedIndex == 2, onClick = { onSelect(2) }, modifier = Modifier.weight(1f))
            PresetBox(preset = safePresets[3], isSelected = selectedIndex == 3, onClick = { onSelect(3) }, modifier = Modifier.weight(1f))
        }
    }
}
