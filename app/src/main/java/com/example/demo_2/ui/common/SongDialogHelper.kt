package com.example.demo_2.ui.common

import android.content.Context
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import com.example.demo_2.core.session.SessionManager
import com.example.demo_2.data.local.entity.FavoritePlaylistWithCount
import com.example.demo_2.data.local.entity.PlaylistWithCount
import com.example.demo_2.data.local.entity.SongEntity
import com.example.demo_2.data.repository.FavoritePlaylistRepository
import com.example.demo_2.data.repository.PlaylistRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

object SongDialogHelper {

    fun showAddToPlaylistDialog(
        context: Context,
        scope: CoroutineScope,
        playlistRepo: PlaylistRepository,
        song: SongEntity
    ) {
        val userId = SessionManager.getUserId(context)
        scope.launch {
            val playlists = playlistRepo.getAllPlaylists(userId).first()
            if (playlists.isEmpty()) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(context, "暂无歌单，请先创建", Toast.LENGTH_SHORT).show()
                }
                return@launch
            }

            val checked = BooleanArray(playlists.size)
            val names = playlists.map { it.playlist.name }.toTypedArray()

            withContext(Dispatchers.Main) {
                AlertDialog.Builder(context)
                    .setTitle("添加到歌单")
                    .setMultiChoiceItems(names, checked) { _, i, b ->
                        checked[i] = b
                    }
                    .setPositiveButton("确定") { _, _ ->
                        scope.launch {
                            val ids = playlists
                                .filterIndexed { i, _ -> checked[i] }
                                .map { it.playlist.id }
                            if (ids.isNotEmpty()) {
                                playlistRepo.addSongToPlaylists(song.id, ids)
                                withContext(Dispatchers.Main) {
                                    Toast.makeText(context, "已添加到歌单", Toast.LENGTH_SHORT).show()
                                }
                            }
                        }
                    }
                    .setNegativeButton("取消", null)
                    .show()
            }
        }
    }

    fun showAddToFavoritePlaylistDialog(
        context: Context,
        scope: CoroutineScope,
        favoriteRepo: FavoritePlaylistRepository,
        song: SongEntity,
        onComplete: (() -> Unit)? = null
    ) {
        val userId = SessionManager.getUserId(context)
        scope.launch {
            val playlists = favoriteRepo.getAll(userId).first()
            if (playlists.isEmpty()) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(context, "暂无收藏歌单，请先在收藏页创建", Toast.LENGTH_SHORT).show()
                }
                return@launch
            }

            val checked = BooleanArray(playlists.size)
            val names = playlists.map { it.playlist.name }.toTypedArray()

            withContext(Dispatchers.Main) {
                AlertDialog.Builder(context)
                    .setTitle("选择收藏歌单")
                    .setMultiChoiceItems(names, checked) { _, i, b ->
                        checked[i] = b
                    }
                    .setPositiveButton("确定") { _, _ ->
                        scope.launch {
                            playlists.forEachIndexed { i, item ->
                                if (checked[i]) {
                                    val exists = favoriteRepo.containsSong(item.playlist.id, song.id)
                                    if (!exists) {
                                        favoriteRepo.addSongToFavoritePlaylists(song.id, listOf(item.playlist.id))
                                    }
                                }
                            }
                            withContext(Dispatchers.Main) {
                                Toast.makeText(context, "收藏成功", Toast.LENGTH_SHORT).show()
                                onComplete?.invoke()
                            }
                        }
                    }
                    .setNegativeButton("取消", null)
                    .show()
            }
        }
    }
}
