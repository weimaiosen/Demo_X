package com.example.demo_2.data.repository

import com.example.demo_2.data.local.dao.RecentPlayDao
import com.example.demo_2.data.local.entity.RecentPlayEntity
import com.example.demo_2.data.local.entity.SongEntity
import kotlinx.coroutines.flow.Flow

class RecentPlayRepository(
    private val dao: RecentPlayDao
) {
    // 获取完整的歌曲列表
    fun getRecentSongs(userId: Int): Flow<List<SongEntity>> = dao.getRecentSongs(userId)

    // 记录播放：先删旧的再插新的，保证它出现在列表最上方且不重复
    suspend fun recordPlay(userId: Int, songId: Int) {
        dao.deleteBySongAndUser(userId, songId)
        dao.insert(RecentPlayEntity(userId = userId, songId = songId))
    }

    // 实时监听播放数量
    fun getRecentCountFlow(userId: Int): Flow<Int> {
        return dao.getRecentCountFlow(userId)
    }

    suspend fun clear(userId: Int) {
        dao.clearAll(userId)
    }
}
