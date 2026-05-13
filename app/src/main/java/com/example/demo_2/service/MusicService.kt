package com.example.demo_2.service
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.ContentUris
import android.content.Intent
import android.graphics.BitmapFactory
import android.media.MediaPlayer
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import androidx.core.app.NotificationCompat
import androidx.media.app.NotificationCompat.MediaStyle
import android.provider.MediaStore
import android.support.v4.media.MediaMetadataCompat
import android.support.v4.media.session.MediaSessionCompat
import android.support.v4.media.session.PlaybackStateCompat
import com.example.demo_2.R
import com.example.demo_2.core.player.PlaybackMode
import com.example.demo_2.core.player.PlayerManager
import com.example.demo_2.core.player.PlayerState
import com.example.demo_2.core.session.SessionManager
import com.example.demo_2.data.local.database.AppDatabase
import com.example.demo_2.data.local.entity.RecentPlayEntity
import com.example.demo_2.data.local.entity.SongEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
class MusicService : Service() {
    private lateinit var mediaSession: MediaSessionCompat
    private var mediaPlayer: MediaPlayer? = null
    private var playlist: List<SongEntity> = emptyList()
    private var currentIndex = -1
    private var currentSong: SongEntity? = null
    private val handler = Handler(Looper.getMainLooper())
    private val serviceScope = CoroutineScope(Dispatchers.IO)
    private var playbackMode = PlaybackMode.LOOP

    override fun onCreate() {
        super.onCreate()
        createChannel()
        mediaSession = MediaSessionCompat(this, "MusicService")
        mediaSession.setCallback(object : MediaSessionCompat.Callback() {
            override fun onPlay() {
                resume()
            }
            override fun onPause() {
                pause()
            }
            override fun onSkipToNext() {
                next()
            }
            override fun onSkipToPrevious() {
                previous()
            }
            override fun onSeekTo(pos: Long) {
                try {
                    mediaPlayer?.seekTo(pos.toInt())
                } catch (e: Exception) {
                    e.printStackTrace()
                }
                syncState()
            }
        })
        mediaSession.isActive = true
        startForeground(1, buildNotification())
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(
        intent: Intent?,
        flags: Int,
        startId: Int
    ): Int {

        when (intent?.action) {

            ACTION_PLAY -> {

                val song = getSong(intent) ?: return START_STICKY

                val list =
                    intent.getParcelableArrayListExtra<SongEntity>(EXTRA_LIST)
                        ?: emptyList()

                val index = intent.getIntExtra(EXTRA_INDEX, 0)

                playlist = list
                currentIndex = index

                play(song)
            }

            ACTION_PAUSE -> pause()

            ACTION_RESUME -> resume()

            ACTION_NEXT -> next()

            ACTION_PREV -> previous()

            ACTION_MODE -> {
                playbackMode = when (playbackMode) {
                    PlaybackMode.LOOP -> PlaybackMode.ONE
                    PlaybackMode.ONE -> PlaybackMode.SHUFFLE
                    PlaybackMode.SHUFFLE -> PlaybackMode.LOOP
                }
                syncState()
            }

            ACTION_SEEK -> {

                val pos = intent.getIntExtra(EXTRA_POSITION, 0)

                try {
                    mediaPlayer?.seekTo(pos)
                } catch (e: Exception) {
                    e.printStackTrace()
                }

                syncState()
            }
        }

        return START_STICKY
    }

    private fun getSong(intent: Intent): SongEntity? {

        return if (Build.VERSION.SDK_INT >= 33) {

            intent.getParcelableExtra(
                EXTRA_SONG,
                SongEntity::class.java
            )

        } else {

            @Suppress("DEPRECATION")
            intent.getParcelableExtra(EXTRA_SONG)
        }
    }

    private fun play(song: SongEntity) {

        stopProgress()

        currentSong = song

        serviceScope.launch {

            val userId = SessionManager.getUserId(this@MusicService)

            val dao =
                AppDatabase.getDatabase(this@MusicService)
                    .recentPlayDao()

            dao.deleteBySongAndUser(userId, song.id)

            dao.insert(
                RecentPlayEntity(
                    userId = userId,
                    songId = song.id
                )
            )
        }

        try {
            mediaPlayer?.release()
        } catch (e: Exception) {
            e.printStackTrace()
        }

        mediaPlayer = null

        mediaPlayer = MediaPlayer()

        syncState(isLoading = true)

        mediaPlayer?.apply {

            reset()

            try {

                if (song.isLocal) {

                    val uri = ContentUris.withAppendedId(
                        MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
                        song.mediaId
                    )

                    setDataSource(this@MusicService, uri)

                } else {

                    setDataSource(song.playPath)
                }

            } catch (e: Exception) {

                e.printStackTrace()

                syncState(
                    error = "无法播放该文件"
                )

                return@apply
            }

            setOnPreparedListener {

                try {

                    it.start()

                    syncState()

                    updateMetadata(song)

                    updatePlaybackState()

                    updateNotification()

                    handler.post(progressRunnable)

                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }

            setOnCompletionListener {
                when (playbackMode) {
                    PlaybackMode.ONE -> play(currentSong ?: return@setOnCompletionListener)
                    PlaybackMode.SHUFFLE -> {
                        if (playlist.isNotEmpty()) {
                            currentIndex = (0 until playlist.size).random()
                            play(playlist[currentIndex])
                        }
                    }
                    PlaybackMode.LOOP -> next()
                }
            }

            setOnErrorListener { _, what, extra ->

                syncState(
                    error = "播放失败 what=$what extra=$extra"
                )

                true
            }

            prepareAsync()
        }
    }

    private fun pause() {

        try {

            mediaPlayer?.pause()

        } catch (e: Exception) {
            e.printStackTrace()
        }

        stopProgress()

        syncState()

        updatePlaybackState()

        updateNotification()
    }

    private fun resume() {

        try {

            mediaPlayer?.start()

        } catch (e: Exception) {
            e.printStackTrace()
        }

        handler.post(progressRunnable)

        syncState()

        updatePlaybackState()

        updateNotification()
    }

    private fun next() {

        if (playlist.isEmpty()) return

        if (playbackMode == PlaybackMode.SHUFFLE) {
            currentIndex = (0 until playlist.size).random()
        } else {
            currentIndex = (currentIndex + 1) % playlist.size
        }

        play(playlist[currentIndex])
    }

    private fun previous() {

        if (playlist.isEmpty()) return

        if (playbackMode == PlaybackMode.SHUFFLE) {
            currentIndex = (0 until playlist.size).random()
        } else {
            currentIndex =
                if (currentIndex - 1 < 0)
                    playlist.size - 1
                else
                    currentIndex - 1
        }

        play(playlist[currentIndex])
    }

    private fun syncState(
        isLoading: Boolean = false,
        isBuffering: Boolean = false,
        error: String? = null
    ) {

        val mp = mediaPlayer

        val isPlaying = try {
            mp?.isPlaying == true
        } catch (e: Exception) {
            false
        }

        val duration = try {
            mp?.duration ?: 0
        } catch (e: Exception) {
            0
        }

        val currentPosition = try {
            mp?.currentPosition ?: 0
        } catch (e: Exception) {
            0
        }

        PlayerManager.updateState(
            PlayerState(
                isLoading = isLoading,
                isBuffering = isBuffering,
                error = error,
                isPlaying = isPlaying,
                currentSong = currentSong,
                playlist = playlist,
                currentIndex = currentIndex,
                duration = duration,
                currentPosition = currentPosition,
                playbackMode = playbackMode
            )
        )
    }

    private val progressRunnable = object : Runnable {

        override fun run() {

            syncState()

            handler.postDelayed(this, 1000)
        }
    }

    private fun stopProgress() {

        handler.removeCallbacks(progressRunnable)
    }

    private fun updatePlaybackState() {

        val state =
            if (mediaPlayer?.isPlaying == true)
                PlaybackStateCompat.STATE_PLAYING
            else
                PlaybackStateCompat.STATE_PAUSED

        val position = try {
            mediaPlayer?.currentPosition?.toLong() ?: 0L
        } catch (e: Exception) {
            0L
        }

        mediaSession.setPlaybackState(
            PlaybackStateCompat.Builder()
                .setActions(
                    PlaybackStateCompat.ACTION_PLAY or
                            PlaybackStateCompat.ACTION_PAUSE or
                            PlaybackStateCompat.ACTION_PLAY_PAUSE or
                            PlaybackStateCompat.ACTION_STOP or
                            PlaybackStateCompat.ACTION_SEEK_TO or
                            PlaybackStateCompat.ACTION_SKIP_TO_NEXT or
                            PlaybackStateCompat.ACTION_SKIP_TO_PREVIOUS
                )
                .setState(state, position, 1f)
                .build()
        )
    }

    private fun updateMetadata(song: SongEntity) {

        mediaSession.setMetadata(
            MediaMetadataCompat.Builder()
                .putString(
                    MediaMetadataCompat.METADATA_KEY_TITLE,
                    song.title
                )
                .putString(
                    MediaMetadataCompat.METADATA_KEY_ARTIST,
                    song.artist
                )
                .build()
        )
    }

    private fun buildNotification(): Notification {

        val title = currentSong?.title ?: "未播放"

        val playPauseAction =
            if (mediaPlayer?.isPlaying == true) {

                NotificationCompat.Action(
                    android.R.drawable.ic_media_pause,
                    "Pause",
                    getPendingIntent(ACTION_PAUSE)
                )

            } else {

                NotificationCompat.Action(
                    android.R.drawable.ic_media_play,
                    "Play",
                    getPendingIntent(ACTION_RESUME)
                )
            }

        return NotificationCompat.Builder(
            this,
            CHANNEL_ID
        )
            .setContentTitle("Music App")
            .setContentText(title)
            .setSmallIcon(android.R.drawable.ic_media_play)
            .setLargeIcon(
                BitmapFactory.decodeResource(
                    resources,
                    R.drawable.ic_launcher_foreground
                )
            )
            .setStyle(
                MediaStyle()
                    .setMediaSession(
                        mediaSession.sessionToken
                    )
                    .setShowActionsInCompactView(0, 1, 2)
            )
            .addAction(
                NotificationCompat.Action(
                    android.R.drawable.ic_media_previous,
                    "Prev",
                    getPendingIntent(ACTION_PREV)
                )
            )
            .addAction(playPauseAction)
            .addAction(
                NotificationCompat.Action(
                    android.R.drawable.ic_media_next,
                    "Next",
                    getPendingIntent(ACTION_NEXT)
                )
            )
            .build()
    }

    private fun updateNotification() {

        val manager =
            getSystemService(NotificationManager::class.java)

        manager.notify(1, buildNotification())
    }

    private fun getPendingIntent(
        action: String
    ): PendingIntent {

        val intent =
            Intent(this, MusicService::class.java).apply {
                this.action = action
            }

        return PendingIntent.getService(
            this,
            action.hashCode(),
            intent,
            PendingIntent.FLAG_IMMUTABLE
        )
    }
    private fun createChannel() {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            val channel = NotificationChannel(
                CHANNEL_ID,
                "Music",
                NotificationManager.IMPORTANCE_LOW
            )

            getSystemService(NotificationManager::class.java)
                .createNotificationChannel(channel)
        }
    }

    override fun onDestroy() {

        super.onDestroy()

        stopProgress()

        try {
            mediaPlayer?.release()
        } catch (e: Exception) {
            e.printStackTrace()
        }

        mediaPlayer = null

        mediaSession.release()
    }

    companion object {

        const val CHANNEL_ID = "music_channel"

        const val ACTION_PLAY = "PLAY"

        const val ACTION_PAUSE = "PAUSE"

        const val ACTION_RESUME = "RESUME"

        const val ACTION_NEXT = "NEXT"

        const val ACTION_PREV = "PREV"

        const val ACTION_SEEK = "SEEK"

        const val ACTION_MODE = "MODE"

        const val EXTRA_SONG = "song"

        const val EXTRA_POSITION = "pos"

        const val EXTRA_LIST = "list"

        const val EXTRA_INDEX = "index"
    }
}