package com.example.spotifies.utils

import android.content.Context
import android.media.MediaPlayer
import android.util.Log
import com.example.spotifies.data.local.entity.songData.Data
import kotlin.math.log

object MusicPlayerManager {
    private var mediaPlayer: MediaPlayer? = null
    var currentSong: Data? = null
    fun play(context: Context, url: String) {
        stop()
        Log.d("CURRENTSONG", "play: ${currentSong}")
        mediaPlayer = MediaPlayer().apply {
            setDataSource(url)
            prepare()
            start()
            setOnCompletionListener {
                onCompletion?.invoke()
            }
        }
        onPlay?.invoke()

    }

    fun pause(context: Context) {
        mediaPlayer?.pause()
        onPause?.invoke()
    }

    fun resume() {
        mediaPlayer?.start()
        onPlay?.invoke()
    }

    fun stop() {
        mediaPlayer?.stop()
        mediaPlayer?.release()
        mediaPlayer = null
    }

    var onPlay: (() -> Unit)? = null
    var onPause: (() -> Unit)? = null
    var onCompletion: (() -> Unit)? = null
}
