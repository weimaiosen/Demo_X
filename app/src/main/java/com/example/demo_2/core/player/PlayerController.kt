package com.example.demo_2.core.player

import android.content.Context
import android.content.Intent
import com.example.demo_2.data.local.entity.SongEntity
import com.example.demo_2.service.MusicService

object PlayerController {

    private const val EXTRA_LIST = "list"
    private const val EXTRA_INDEX = "index"

    fun play(
        context: Context,
        song: SongEntity,
        list: List<SongEntity>,
        index: Int
    ) {
        val intent = Intent(context, MusicService::class.java).apply {
            action = MusicService.ACTION_PLAY
            putExtra(MusicService.EXTRA_SONG, song)
            putParcelableArrayListExtra(EXTRA_LIST, ArrayList(list))
            putExtra(EXTRA_INDEX, index)
        }
        context.startService(intent)
    }

    fun pause(context: Context) = send(context, MusicService.ACTION_PAUSE)
    fun resume(context: Context) = send(context, MusicService.ACTION_RESUME)
    fun next(context: Context) = send(context, MusicService.ACTION_NEXT)
    fun previous(context: Context) = send(context, MusicService.ACTION_PREV)

    fun seekTo(context: Context, pos: Int) {
        val intent = Intent(context, MusicService::class.java).apply {
            action = MusicService.ACTION_SEEK
            putExtra(MusicService.EXTRA_POSITION, pos)
        }
        context.startService(intent)
    }

    private fun send(context: Context, action: String) {
        context.startService(
            Intent(context, MusicService::class.java).apply {
                this.action = action
            }
        )
    }
}