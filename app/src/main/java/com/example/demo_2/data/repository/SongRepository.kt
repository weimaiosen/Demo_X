package com.example.demo_2.data.repository

import com.example.demo_2.data.local.dao.SongDao
import com.example.demo_2.data.local.entity.SongEntity

class SongRepository(
    private val dao: SongDao
) {

    // 基础能力（保留）

    fun getAllSongs() = dao.getAllSongs()

    suspend fun insert(song: SongEntity) {
        dao.insertSong(song)
    }

    suspend fun insertList(list: List<SongEntity>) {
        dao.insertSongs(list)
    }

    suspend fun delete(id: Int) {
        dao.deleteSong(id)
    }


    // 查询能力
    fun getLocalSongs() = dao.getLocalSongs()

    fun getRecentSongs() = dao.getRecentImportSongs()

    fun getHotSongs() = dao.getHotSongs()

    fun search(keyword: String) = dao.searchSongs(keyword)

    suspend fun getSongById(id: Int) = dao.getSongById(id)
    // 新增：行为能力

    suspend fun increasePlayCount(songId: Int) {
        dao.increasePlayCount(songId)
    }

    // 批量操作（导入音乐核心）

    suspend fun importSongs(list: List<SongEntity>) {
        dao.insertSongs(list)
    }

    suspend fun clearAll() {
        dao.deleteAllSongs()
    }
    suspend fun getSong(songId: Int) =
        dao.getSongById(songId)
}