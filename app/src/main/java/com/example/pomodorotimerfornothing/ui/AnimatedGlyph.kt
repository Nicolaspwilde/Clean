package com.example.pomodorotimerfornothing.ui

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.updateTransition
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.PI

@Composable
fun AnimatedGlyph(
    visible: Boolean,
    modifier: Modifier = Modifier,
    ringColor: Color = Color(0xFFFF2D2D),
    dotColor: Color = Color(0xFFB0B0B0)
) {
    val transition = updateTransition(targetState = visible, label = "glyphAnimation")

    val alpha by transition.animateFloat(
        label = "glyphAlpha",
        transitionSpec = { tween(400, easing = FastOutSlowInEasing) }
    ) { v -> if (v) 1f else 0f }

    val scale by transition.animateFloat(
        label = "glyphScale",
        transitionSpec = { tween(400, easing = FastOutSlowInEasing) }
    ) { v -> if (v) 1f else 0.9f }

    Box(
        modifier = modifier
            .alpha(alpha)
            .scale(scale)
    ) {
        Canvas(modifier = Modifier.size(180.dp)) {

            val w = size.width
            val h = size.height
            val center = Offset(w / 2f, h / 2f)
            val radius = min(w, h) / 2f * 0.85f

            drawCircle(
                color = ringColor,
                radius = radius,
                style = Stroke(width = radius * 0.12f)
            )

            val dots = 40
            val innerRadius = radius * 0.75f
            val dotSize = radius * 0.03f

            for (i in 0 until dots) {
                val angle = (2 * PI * i / dots).toFloat() - (PI / 2).toFloat()
                val x = center.x + innerRadius * cos(angle)
                val y = center.y + innerRadius * sin(angle)

                drawCircle(dotColor.copy(alpha = 0.2f), dotSize, Offset(x, y))
            }

            val t = (System.currentTimeMillis() % 2000L) / 2000f
            val angle = (2 * PI * t).toFloat() - (PI / 2).toFloat()
            val x = center.x + radius * cos(angle)
            val y = center.y + radius * sin(angle)

            drawCircle(ringColor, radius * 0.06f, Offset(x, y))
        }
    }
}
