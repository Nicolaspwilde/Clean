package com.example.pomodorotimerfornothing.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun GlyphProgressFallback(
    progress: Float,                  // 0f–1f
    modifier: Modifier = Modifier,
    activeColor: Color,
    inactiveColor: Color,
    dotCount: Int = 60,
    activeDotSize: Dp = 4.dp,
    inactiveDotSize: Dp = 2.dp,
    activeAlpha: Float = 1f,
    inactiveAlpha: Float = 0.25f
) {
    val clampedTarget = progress.coerceIn(0f, 1f)

    val animatedProgress by animateFloatAsState(
        targetValue = clampedTarget,
        animationSpec = tween(durationMillis = 300),
        label = "glyph_progress"
    )

    Canvas(modifier = modifier) {

        val cx = size.width / 2f
        val cy = size.height / 2f

        val radius = (min(size.width, size.height) - 20.dp.toPx()) / 2f

        val activeDots = (animatedProgress * dotCount).roundToInt()
        val step = 360f / dotCount

        val activePx = activeDotSize.toPx()
        val inactivePx = inactiveDotSize.toPx()

        for (i in 0 until dotCount) {

            val angleDeg = i * step - 90f
            val angleRad = Math.toRadians(angleDeg.toDouble())   // ✅ FIXED

            val x = cx + radius * cos(angleRad).toFloat()
            val y = cy + radius * sin(angleRad).toFloat()

            val isActive = i < activeDots

            drawCircle(
                color = if (isActive) activeColor else inactiveColor,
                radius = if (isActive) activePx else inactivePx,
                center = Offset(x, y),
                alpha = if (isActive) activeAlpha else inactiveAlpha
            )
        }
    }
}
