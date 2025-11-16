package com.example.pomodorotimerfornothing.util

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.pomodorotimerfornothing.MainActivity
import com.example.pomodorotimerfornothing.R

object NotificationUtil {
    private const val CHANNEL_ID = "clean_timer_channel"
    private const val CHANNEL_NAME = "Clean Timer"
    const val NOTIFICATION_ID_TIMER = 1001

    fun createChannelIfNeeded(context: Context) {
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(CHANNEL_ID, CHANNEL_NAME, NotificationManager.IMPORTANCE_LOW)
            channel.description = "Ongoing timer"
            nm.createNotificationChannel(channel)
        }
    }

    private fun buildBaseBuilder(context: Context): NotificationCompat.Builder {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pi = PendingIntent.getActivity(
            context, 0, intent,
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S)
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            else PendingIntent.FLAG_UPDATE_CURRENT
        )

        val iconRes = try {
            R.drawable.ic_notification
        } catch (_: Exception) {
            android.R.drawable.ic_lock_idle_alarm
        }

        return NotificationCompat.Builder(context, CHANNEL_ID)
            .setContentIntent(pi)
            .setSmallIcon(iconRes)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
    }

    fun showOrUpdateTimer(context: Context, timeText: String, percent: Int? = null) {
        createChannelIfNeeded(context)
        val b = buildBaseBuilder(context)
            .setContentTitle("Clean — Focus timer")
            .setContentText(timeText)

        percent?.let {
            val p = it.coerceIn(0, 100)
            b.setProgress(100, p, false)
        } ?: b.setProgress(0, 0, false)

        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.notify(NOTIFICATION_ID_TIMER, b.build())
    }

    fun cancelTimerNotification(context: Context) {
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.cancel(NOTIFICATION_ID_TIMER)
    }
}
