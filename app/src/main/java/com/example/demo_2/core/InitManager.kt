package com.example.demo_2.core

import android.content.Context
import android.util.Log
import com.example.demo_2.core.session.SessionManager
import com.example.demo_2.data.local.database.AppDatabase
import com.example.demo_2.data.local.entity.PlaylistEntity
import com.example.demo_2.data.local.entity.PlaylistSongCrossRef
import com.example.demo_2.data.local.scanner.MusicScanner
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

object InitManager {

    fun init(context: Context) {

        CoroutineScope(Dispatchers.IO).launch {

            val db = AppDatabase.getDatabase(context)
            val songDao = db.songDao()
            val playlistDao = db.playlistDao()

            Log.e("INIT", "开始扫描本地音乐")

            val songs = MusicScanner.scanLocalMusic(context)

            Log.e("INIT", "扫描结束 size=${songs.size}")

            // =========================
            // ⭐ 关键修复：去重插入
            // =========================

            val oldSongs = songDao.getAllSongs().first()
            val oldPaths = oldSongs.map { it.playPath }.toSet()

            val newSongs = songs.filter {
                it.playPath !in oldPaths
            }

            if (newSongs.isNotEmpty()) {
                songDao.insertSongs(newSongs)
            }

            // 重新读取真实数据
            val insertedSongs = songDao.getAllSongs().first()

            val userId = SessionManager.getUserId(context)
            // 防止歌单重复创建
            val existing = playlistDao.getPlaylistByNameAndUser("本地音乐", userId)

            val playlistId = existing?.id ?: playlistDao.insertPlaylist(
                PlaylistEntity(
                    userId = userId,
                    name = "本地音乐",
                    cover = "",
                    createTime = System.currentTimeMillis()
                )
            ).toInt()


            // 清空旧关系
            playlistDao.clearSongsFromPlaylist(playlistId)


            // 重新建立关系

            val relations = insertedSongs.map {
                PlaylistSongCrossRef(
                    playlistId = playlistId,
                    songId = it.id
                )
            }

            playlistDao.addSongsToPlaylist(relations)

            Log.e("INIT", "初始化完成 size=${relations.size}")
        }
    }
}