package com.example.demo_2.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.demo_2.data.local.entity.RecentPlayEntity
import com.example.demo_2.data.local.entity.SongEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface RecentPlayDao {

    @Insert
    suspend fun insert(play: RecentPlayEntity)

    // 最近播放列表联表查询获取歌曲详情
    @Query("""
        SELECT s.* FROM song_table s
        INNER JOIN recent_play_table r ON s.id = r.songId
        WHERE r.userId = :userId
        ORDER BY r.playTime DESC
    """)
    fun getRecentSongs(userId: Int): Flow<List<SongEntity>>

    // 插入前先删除该歌曲的旧记录
    @Query("DELETE FROM recent_play_table WHERE userId = :userId AND songId = :songId")
    suspend fun deleteBySongAndUser(userId: Int, songId: Int)

    //  数量统计
    @Query("SELECT COUNT(*) FROM recent_play_table WHERE userId = :userId")
    fun getRecentCountFlow(userId: Int): Flow<Int>

    //  清空
    @Query("DELETE FROM recent_play_table WHERE userId = :userId")
    suspend fun clearAll(userId: Int)
}