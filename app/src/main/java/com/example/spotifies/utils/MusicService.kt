package com.example.spotifies.utils

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.drawable.Drawable
import android.os.Build
import android.os.IBinder
import android.support.v4.media.MediaMetadataCompat
import android.widget.Toast
import androidx.core.app.NotificationCompat
import androidx.media.session.MediaButtonReceiver
import android.support.v4.media.session.MediaSessionCompat
import android.support.v4.media.session.PlaybackStateCompat
import android.util.Log
import com.example.spotifies.MainActivity
import com.pro.spotifies.R
import com.squareup.picasso.Picasso

class MusicService : Service() {
    companion object {
        const val ACTION_PLAY = "ACTION_PLAY"
        const val ACTION_PAUSE = "ACTION_PAUSE"
    }
    private lateinit var mediaSession: MediaSessionCompat

    override fun onCreate() {
        super.onCreate()

        mediaSession = MediaSessionCompat(this, "MusicServiceSession")

        mediaSession.setCallback(object : MediaSessionCompat.Callback() {
            override fun onPlay() {
                Toast.makeText(this@MusicService, "Play", Toast.LENGTH_SHORT).show()
                updatePlaybackState(PlaybackStateCompat.STATE_PLAYING)
                MusicPlayerManager.resume() // <-- you need to implement this
            }

            override fun onPause() {
                Toast.makeText(this@MusicService, "Pause", Toast.LENGTH_SHORT).show()
                updatePlaybackState(PlaybackStateCompat.STATE_PAUSED)
                MusicPlayerManager.pause(this@MusicService)
            }
        })


        mediaSession.isActive = true

        // Initial playback state
        updatePlaybackState(PlaybackStateCompat.STATE_PAUSED)

        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent != null && intent.action != null) {
            when (intent.action) {
                ACTION_PLAY -> mediaSession.controller.transportControls.play()
                ACTION_PAUSE -> mediaSession.controller.transportControls.pause()
                "android.intent.action.MEDIA_BUTTON" -> {
                    MediaButtonReceiver.handleIntent(mediaSession, intent)
                }
            }
        }

        buildNotificationWithImage()
        return START_STICKY
    }
    private fun buildNotificationWithImage() {
        val isPlaying = mediaSession.controller.playbackState?.state == PlaybackStateCompat.STATE_PLAYING

        val action = if (isPlaying) {
            NotificationCompat.Action(
                android.R.drawable.ic_media_pause,
                "Pause",
                MediaButtonReceiver.buildMediaButtonPendingIntent(this, PlaybackStateCompat.ACTION_PAUSE)
            )
        } else {
            NotificationCompat.Action(
                android.R.drawable.ic_media_play,
                "Play",
                MediaButtonReceiver.buildMediaButtonPendingIntent(this, PlaybackStateCompat.ACTION_PLAY)
            )
        }

        val currentSong = MusicPlayerManager.currentSong
        val imageUrl = currentSong?.album?.cover

        if (imageUrl.isNullOrEmpty()) {
            buildNotificationFallback(action) // fallback if no image
            return
        }

        Picasso.get()
            .load(imageUrl)
            .into(object : com.squareup.picasso.Target {
                override fun onBitmapLoaded(bitmap: Bitmap, from: Picasso.LoadedFrom?) {
                    val metadata = MediaMetadataCompat.Builder()
                        .putBitmap(MediaMetadataCompat.METADATA_KEY_ALBUM_ART, bitmap)
                        .putString(MediaMetadataCompat.METADATA_KEY_TITLE, currentSong.title)
                        .putString(MediaMetadataCompat.METADATA_KEY_ARTIST, currentSong.artist.name)
                        .build()

                    mediaSession.setMetadata(metadata)
                    val intent = Intent(this@MusicService, MainActivity::class.java).apply {
                        flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
                    }

                    val pendingIntent = PendingIntent.getActivity(
                        this@MusicService,
                        0,
                        intent,
                        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                    )
                    val notification = NotificationCompat.Builder(this@MusicService, "media_channel")
                        .setPriority(NotificationCompat.PRIORITY_HIGH) // less intrusive
                        .setOngoing(true)
                        .setContentTitle(currentSong.title)
                        .setContentText(currentSong.artist.toString())
                        .setLargeIcon(bitmap)
                        .setContentIntent(pendingIntent)
                        .setSmallIcon(R.drawable.ic_launcher_foreground)
                        .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
                        .setStyle(
                            androidx.media.app.NotificationCompat.MediaStyle()
                                .setMediaSession(mediaSession.sessionToken)
                                .setShowActionsInCompactView(0)
                        )
                        .addAction(action)
                        .build()

                    // Start foreground service with notification
                    startForeground(1, notification)
                }

                override fun onBitmapFailed(e: Exception?, errorDrawable: Drawable?) {
                    buildNotificationFallback(action) // fallback if image fails
                }

                override fun onPrepareLoad(placeHolderDrawable: Drawable?) {}
            })
    }

    private fun buildNotificationFallback(action: NotificationCompat.Action) {
        val currentSong = MusicPlayerManager.currentSong

        val notification = NotificationCompat.Builder(this, "media_channel")
            .setContentTitle(currentSong?.title ?: "Unknown Title")
            .setContentText(currentSong?.artist.toString())
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setStyle(
                androidx.media.app.NotificationCompat.MediaStyle()
                    .setMediaSession(mediaSession.sessionToken)
                    .setShowActionsInCompactView(0)
            )
            .addAction(action)
            .build()

        startForeground(1, notification)
    }

    private fun buildNotification(): Notification {
        val isCurrentlyPlaying = mediaSession.controller.playbackState?.state == PlaybackStateCompat.STATE_PLAYING
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra("FROM_NOTIFICATION", true)
        }

        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val action = if (isCurrentlyPlaying) {
            NotificationCompat.Action(
                android.R.drawable.ic_media_pause,
                "Pause",
                MediaButtonReceiver.buildMediaButtonPendingIntent(this, PlaybackStateCompat.ACTION_PAUSE)
            )
        } else {
            NotificationCompat.Action(
                android.R.drawable.ic_media_play,
                "Play",
                MediaButtonReceiver.buildMediaButtonPendingIntent(this, PlaybackStateCompat.ACTION_PLAY)
            )
        }
        val currentSong = MusicPlayerManager.currentSong
        Log.d("CurrentSong", "buildNotification: ${currentSong}" )
        return NotificationCompat.Builder(this, "media_channel")
            .setContentTitle("Now Playing : ${currentSong?.title}")
            .setContentText("Enjoy your music!")
            .setSmallIcon(android.R.drawable.ic_media_play)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setStyle(
                androidx.media.app.NotificationCompat.MediaStyle()
                    .setMediaSession(mediaSession.sessionToken)
                    .setShowActionsInCompactView(0)
            )
            .addAction(action)
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .build()
    }


    private fun updatePlaybackState(state: Int) {
        val playbackState = PlaybackStateCompat.Builder()
            .setActions(
                PlaybackStateCompat.ACTION_PLAY or
                        PlaybackStateCompat.ACTION_PAUSE or
                        PlaybackStateCompat.ACTION_PLAY_PAUSE
            )
            .setState(state, PlaybackStateCompat.PLAYBACK_POSITION_UNKNOWN, 1.0f)
            .build()

        mediaSession.setPlaybackState(playbackState)
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                "media_channel",
                "Media Playback",
                NotificationManager.IMPORTANCE_LOW
            )
            val manager = getSystemService(NotificationManager::class.java)
            manager?.createNotificationChannel(channel)
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
