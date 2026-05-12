package com.example.demo_2.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.demo_2.data.local.entity.FavoriteEntity
import com.example.demo_2.data.local.entity.SongEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoriteDao {

    // 添加收藏

    @Insert
    suspend fun insert(favorite: FavoriteEntity)


    // 删除收藏
    @Query("""
        DELETE FROM favorite_table 
        WHERE userId = :userId AND songId = :songId
    """)
    suspend fun delete(userId: Int, songId: Int)


    // 收藏列表

    @Query("""
        SELECT s.* 
        FROM favorite_table f
        INNER JOIN song_table s ON f.songId = s.id
        WHERE f.userId = :userId
        ORDER BY f.createTime DESC
    """)
    fun getFavoriteSongs(userId: Int): Flow<List<SongEntity>>

    // 收藏数量（Profile）

    @Query("""
        SELECT COUNT(*) 
        FROM favorite_table 
        WHERE userId = :userId
    """)
    suspend fun getFavoriteCount(userId: Int): Int

    // 是否已收藏（UI必须用）
    @Query("""
        SELECT EXISTS(
            SELECT 1 
            FROM favorite_table 
            WHERE userId = :userId AND songId = :songId
        )
    """)
    suspend fun isFavorite(userId: Int, songId: Int): Boolean

}