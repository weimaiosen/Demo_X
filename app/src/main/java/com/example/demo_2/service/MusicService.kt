package com.example.demo_2.service

import android.app.*
import android.content.Intent
import android.graphics.BitmapFactory
import android.media.MediaPlayer
import android.net.Uri
import android.os.*
import androidx.core.app.NotificationCompat
import androidx.media.app.NotificationCompat.MediaStyle
import android.support.v4.media.session.MediaSessionCompat
import android.support.v4.media.session.PlaybackStateCompat
import android.support.v4.media.MediaMetadataCompat
import com.example.demo_2.R
import com.example.demo_2.core.session.SessionManager
import com.example.demo_2.data.local.database.AppDatabase
import com.example.demo_2.data.local.entity.RecentPlayEntity
import com.example.demo_2.data.local.entity.SongEntity
import com.example.demo_2.core.player.PlayerManager
import com.example.demo_2.core.player.PlayerState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MusicService : Service() {

    private lateinit var mediaSession: MediaSessionCompat
    private var mediaPlayer: MediaPlayer? = null

    private var playlist: List<SongEntity> = emptyList()
    private var currentIndex: Int = -1
    private var currentSong: SongEntity? = null

    private val handler = Handler(Looper.getMainLooper())
    private val serviceScope = CoroutineScope(Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        createChannel()

        mediaSession = MediaSessionCompat(this, "MusicService")

        mediaSession.setCallback(object : MediaSessionCompat.Callback() {
            override fun onPlay() = resume()
            override fun onPause() = pause()

            override fun onSeekTo(pos: Long) {
                mediaPlayer?.seekTo(pos.toInt())
                syncState()
                updatePlaybackState()
                updateNotification()
            }

            override fun onSkipToNext() = next()
            override fun onSkipToPrevious() = previous()
        })

        mediaSession.isActive = true

        startForeground(1, buildNotification())
    }

    override fun onBind(intent: Intent?) = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {

        when (intent?.action) {

            ACTION_PLAY -> {
                val song = getSong(intent) ?: return START_STICKY
                val list = intent.getParcelableArrayListExtra<SongEntity>(EXTRA_LIST) ?: emptyList()
                val index = intent.getIntExtra(EXTRA_INDEX, 0)

                playlist = list
                currentIndex = index
                play(song)
            }

            ACTION_PAUSE -> pause()
            ACTION_RESUME -> resume()
            ACTION_NEXT -> next()
            ACTION_PREV -> previous()

            ACTION_SEEK -> {
                val pos = intent.getIntExtra(EXTRA_POSITION, 0)
                mediaPlayer?.seekTo(pos)
                syncState()
                updateNotification()
            }
        }

        return START_STICKY
    }

    private fun getSong(intent: Intent): SongEntity? {
        return if (Build.VERSION.SDK_INT >= 33) {
            intent.getParcelableExtra(EXTRA_SONG, SongEntity::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent.getParcelableExtra(EXTRA_SONG)
        }
    }


    private fun play(song: SongEntity) {

        currentSong = song

        //  记录最近播放 (加入 userId 以支持多用户)
        serviceScope.launch {
            val userId = SessionManager.getUserId(this@MusicService)
            val dao = AppDatabase.getDatabase(this@MusicService).recentPlayDao()

            // 维护同一个用户下歌曲唯一性：先删再插
            dao.deleteBySongAndUser(userId, song.id)
            dao.insert(RecentPlayEntity(userId = userId, songId = song.id))
        }

        mediaPlayer?.release()
        mediaPlayer = MediaPlayer()

        syncState(isLoading = true)

        val source = song.playPath
        val uri = Uri.parse(source)

        mediaPlayer?.apply {

            reset()

            try {
                if (song.isLocal) {
                    // 对于本地文件，直接设置路径通常更稳定
                    setDataSource(song.playPath)
                } else {
                    setDataSource(source)
                }
            } catch (e: Exception) {
                e.printStackTrace()
                syncState(error = "无法播放该文件: ${e.message}")
                return@apply
            }

            setOnPreparedListener {

                it.start()

                syncState(isLoading = false)
                syncState()

                updateMetadata(song)
                updatePlaybackState()
                updateNotification()

                handler.post(progressRunnable)
            }

            setOnCompletionListener {
                next()
            }

            prepareAsync()
        }
    }

    private fun pause() {
        mediaPlayer?.pause()
        stopProgress()
        syncState()
        updatePlaybackState()
        updateNotification()
    }

    private fun resume() {
        mediaPlayer?.start()
        handler.post(progressRunnable)
        syncState()
        updatePlaybackState()
        updateNotification()
    }

    private fun next() {
        if (playlist.isEmpty()) return
        currentIndex = (currentIndex + 1) % playlist.size
        play(playlist[currentIndex])
    }

    private fun previous() {
        if (playlist.isEmpty()) return
        currentIndex = if (currentIndex - 1 < 0) playlist.size - 1 else currentIndex - 1
        play(playlist[currentIndex])
    }

    private fun syncState(
        isLoading: Boolean = false,
        isBuffering: Boolean = false,
        error: String? = null
    ) {
        val mp = mediaPlayer

        PlayerManager.updateState(
            PlayerState(
                isLoading = isLoading,
                isBuffering = isBuffering,
                error = error,
                isPlaying = mp?.isPlaying == true,
                currentSong = currentSong,
                playlist = playlist,
                currentIndex = currentIndex,
                duration = mp?.duration ?: 0,
                currentPosition = mp?.currentPosition ?: 0
            )
        )
    }


    private val progressRunnable = object : Runnable {
        override fun run() {
            syncState()
            updateNotification()
            handler.postDelayed(this, 500)
        }
    }

    private fun stopProgress() {
        handler.removeCallbacks(progressRunnable)
    }

    private fun updatePlaybackState() {

        val state = if (mediaPlayer?.isPlaying == true)
            PlaybackStateCompat.STATE_PLAYING
        else
            PlaybackStateCompat.STATE_PAUSED

        mediaSession.setPlaybackState(
            PlaybackStateCompat.Builder()
                .setActions(
                    PlaybackStateCompat.ACTION_PLAY or
                            PlaybackStateCompat.ACTION_PAUSE or
                            PlaybackStateCompat.ACTION_SKIP_TO_NEXT or
                            PlaybackStateCompat.ACTION_SKIP_TO_PREVIOUS or
                            PlaybackStateCompat.ACTION_SEEK_TO
                )
                .setState(state, mediaPlayer?.currentPosition?.toLong() ?: 0, 1f)
                .build()
        )
    }

    private fun updateMetadata(song: SongEntity) {
        mediaSession.setMetadata(
            MediaMetadataCompat.Builder()
                .putString(MediaMetadataCompat.METADATA_KEY_TITLE, song.title)
                .putString(MediaMetadataCompat.METADATA_KEY_ARTIST, song.artist)
                .build()
        )
    }


    private fun buildNotification(): Notification {

        val song = currentSong?.title ?: "未播放"

        val playPause = if (mediaPlayer?.isPlaying == true) {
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

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Music App")
            .setContentText(song)
            .setSmallIcon(android.R.drawable.ic_media_play)
            .setLargeIcon(
                BitmapFactory.decodeResource(
                    resources,
                    R.drawable.ic_launcher_foreground
                )
            )
            .setStyle(
                MediaStyle()
                    .setMediaSession(mediaSession.sessionToken)
                    .setShowActionsInCompactView(0, 1, 2)
            )
            .addAction(NotificationCompat.Action(
                android.R.drawable.ic_media_previous,
                "Prev",
                getPendingIntent(ACTION_PREV)
            ))
            .addAction(playPause)
            .addAction(NotificationCompat.Action(
                android.R.drawable.ic_media_next,
                "Next",
                getPendingIntent(ACTION_NEXT)
            ))
            .build()
    }

    private fun updateNotification() {
        val manager = getSystemService(NotificationManager::class.java)
        manager.notify(1, buildNotification())
    }

    private fun getPendingIntent(action: String): PendingIntent {
        val intent = Intent(this, MusicService::class.java).apply {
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
        mediaPlayer?.release()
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

        const val EXTRA_SONG = "song"
        const val EXTRA_POSITION = "pos"
        const val EXTRA_LIST = "list"
        const val EXTRA_INDEX = "index"
    }
}