package com.example.pomodorotimerfornothing

import android.view.HapticFeedbackConstants
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun CircularTimerDial(
    modifier: Modifier = Modifier,
    onTimeChange: (Int) -> Unit,
    minMinutes: Int = 1,
    maxMinutes: Int = 180, // Hard max = 180 minutes
    currentMinutes: Int,
    enabled: Boolean = true
) {
    val view = LocalView.current
    var lastHapticMinutes by remember { mutableStateOf(currentMinutes) }

    // Pre-captured colors
    val primaryColor = MaterialTheme.colorScheme.primary
    val backgroundColor = primaryColor.copy(alpha = 0.2f)

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(enabled) {
            if (!enabled) return@pointerInput

                detectDragGestures(
                    onDragStart = {
                        lastHapticMinutes = currentMinutes
                    },
                    onDrag = { change, _ ->

                        val cx = size.width / 2
                        val cy = size.height / 2

                        val x = (change.position.x - cx).toDouble()
                        val y = (change.position.y - cy).toDouble()

                        // Convert drag position → angle in degrees
                        val angle = (atan2(y, x) * 180.0 / Math.PI + 90.0 + 360.0) % 360.0
                        val ratio = angle / 360.0

                        // Raw minutes (Double)
                        val raw = minMinutes + (maxMinutes - minMinutes) * ratio

                        // Clamp
                        val clamped = raw.coerceIn(
                            minMinutes.toDouble(),
                            maxMinutes.toDouble()
                        )

                        // Step: 30 seconds = 0.5 minutes
                        val stepped = (clamped * 2).roundToInt() / 2.0

                        // Result for timer (Int)
                        val steppedMinutes = stepped.roundToInt()

                        if (steppedMinutes != currentMinutes) {
                            if (steppedMinutes != lastHapticMinutes) {
                                view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                                lastHapticMinutes = steppedMinutes
                            }
                            onTimeChange(steppedMinutes)
                        }
                    }
                )
            }
    ) {
        val cx = size.width / 2
        val cy = size.height / 2
        val radius = (size.minDimension - 20.dp.toPx()) / 2

        // Background ring
        drawArc(
            color = backgroundColor,
            startAngle = -90f,
            sweepAngle = 360f,
            useCenter = false,
            style = Stroke(
                width = 8.dp.toPx(),
                cap = StrokeCap.Round
            )
        )
        // Timer arc (based on minutes)
        val sweep = ((currentMinutes - minMinutes).toFloat() /
                (maxMinutes - minMinutes)) * 360f

        if (sweep > 0f) {
            drawArc(
                color = primaryColor,
                startAngle = -90f,
                sweepAngle = sweep,
                useCenter = false,
                style = Stroke(
                    width = 8.dp.toPx(),
                    cap = StrokeCap.Round
                )
            )
        }


        // Indicator dot
        if (enabled) {
            val deg = sweep - 90f
            val rad = Math.toRadians(deg.toDouble())

            val ix = cx + radius * cos(rad)
            val iy = cy + radius * sin(rad)

            drawCircle(
                color = primaryColor,
                radius = 12.dp.toPx(),
                center = Offset(ix.toFloat(), iy.toFloat())
            )
        }

    }
}
