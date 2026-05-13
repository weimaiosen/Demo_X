package com.example.demo_2.ui.player

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.demo_2.core.player.PlayerController
import com.example.demo_2.core.player.PlayerManager
import com.example.demo_2.data.local.entity.SongEntity

class PlayerViewModel(application: Application) : AndroidViewModel(application) {

    val playerState = PlayerManager.playerState

    private val context get() = getApplication<Application>()

    fun play(song: SongEntity, list: List<SongEntity>, index: Int) {
        // 2. 传入 context 参数
        PlayerController.play(context, song, list, index)
    }

    fun pause() = PlayerController.pause(context)

    fun resume() = PlayerController.resume(context)

    fun next() = PlayerController.next(context)

    fun previous() = PlayerController.previous(context)

    fun changeMode() {
        val intent = android.content.Intent(context, com.example.demo_2.service.MusicService::class.java).apply {
            action = com.example.demo_2.service.MusicService.ACTION_MODE
        }
        context.startService(intent)
    }

    fun seekTo(position: Int) = PlayerController.seekTo(context, position)
}