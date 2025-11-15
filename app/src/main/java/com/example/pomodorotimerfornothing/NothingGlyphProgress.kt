package com.example.pomodorotimerfornothing

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.ui.geometry.Offset
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun NothingGlyphProgress(
    progress: Float,                  // 0f–1f
    modifier: Modifier = Modifier,
    activeColor: Color,
    inactiveColor: Color,
    dotCount: Int = 60
) {
    // Smooth animation
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 300),
        label = "glyph_progress"
    )

    Canvas(modifier = modifier) {

        val centerX = size.width / 2
        val centerY = size.height / 2

        // Match dial size (uses 20.dp offset)
        val radius = (size.minDimension - 20.dp.toPx()) / 2f

        val activeDots = (animatedProgress * dotCount).toInt()

        for (i in 0 until dotCount) {

            val angleDeg = (i * (360f / dotCount) - 90f)
            val angleRad = Math.toRadians(angleDeg.toDouble())

            val x = centerX + radius * cos(angleRad).toFloat()
            val y = centerY + radius * sin(angleRad).toFloat()

            val isActive = i <= activeDots

            val dotColor = if (isActive) activeColor else inactiveColor
            val dotSize = if (isActive) 4.dp.toPx() else 2.dp.toPx()

            drawCircle(
                color = dotColor,
                radius = dotSize,
                center = Offset(x, y)
            )
        }
    }
}
