package com.example.pomodorotimerfornothing

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun NothingGlyphProgress(
    progress: Float,
    modifier: Modifier = Modifier,
    activeColor: Color,
    inactiveColor: Color,
    dotCount: Int = 60
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(durationMillis = 300),
        label = "glyph_progress"
    )
    
    Canvas(modifier = modifier) {
        val centerX = size.width / 2
        val centerY = size.height / 2
        val radius = (size.minDimension - 40.dp.toPx()) / 2
        
        // Draw dots in a circle
        for (i in 0 until dotCount) {
            val angle = (i * 360f / dotCount - 90f) * (Math.PI / 180f).toFloat()
            val x = centerX + radius * cos(angle)
            val y = centerY + radius * sin(angle)
            
            // Calculate if this dot should be active based on progress
            val dotProgress = (i.toFloat() / dotCount)
            val isActive = dotProgress <= animatedProgress
            
            val dotColor = if (isActive) activeColor else inactiveColor
            val dotSize = if (isActive) 4.dp.toPx() else 2.dp.toPx()
            
            drawCircle(
                color = dotColor,
                radius = dotSize,
                center = androidx.compose.ui.geometry.Offset(x, y)
            )
        }
    }
}

