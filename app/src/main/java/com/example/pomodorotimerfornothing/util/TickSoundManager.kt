package com.example.pomodorotimerfornothing.util

import android.content.Context
import android.media.MediaPlayer
import com.example.pomodorotimerfornothing.R

class TickSoundManager(private val context: Context) {

    private var player: MediaPlayer? = null

    fun startTicking() {
        stopTicking() // prevent duplicates

        player = MediaPlayer.create(context, R.raw.tick)
        player?.isLooping = true
        player?.start()
    }

    fun stopTicking() {
        player?.apply {
            stop()
            release()
        }
        player = null
    }

    fun release() {
        stopTicking()
    }
}
