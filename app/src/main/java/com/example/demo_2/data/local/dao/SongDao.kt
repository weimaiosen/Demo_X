package com.example.demo_2.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.demo_2.data.local.entity.SongEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SongDao {

    // 插入

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSong(song: SongEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSongs(list: List<SongEntity>)
    // 查询

    @Query(
        "SELECT * FROM song_table ORDER BY createTime DESC"
    )
    fun getAllSongs(): Flow<List<SongEntity>>

    @Query("SELECT * FROM song_table WHERE id = :songId")
    suspend fun getSongById(songId: Int): SongEntity?

    //favorite_table
    @Query("""
        SELECT s.* 
        FROM favorite_table f
        INNER JOIN song_table s ON f.songId = s.id
        WHERE f.userId = :userId
        ORDER BY f.createTime DESC
    """)
    fun getFavoriteSongs(userId: Int): Flow<List<SongEntity>>

    @Query("SELECT * FROM song_table WHERE isLocal = 1")
    fun getLocalSongs(): Flow<List<SongEntity>>

    @Query("SELECT * FROM song_table ORDER BY createTime DESC")
    fun getRecentImportSongs(): Flow<List<SongEntity>>

    @Query("SELECT * FROM song_table ORDER BY playCount DESC")
    fun getHotSongs(): Flow<List<SongEntity>>

    @Query("""
        SELECT * FROM song_table 
        WHERE title LIKE '%' || :keyword || '%' 
        OR artist LIKE '%' || :keyword || '%'
    """)
    fun searchSongs(keyword: String): Flow<List<SongEntity>>


    // 更新（修复重点）



    @Query("""
        UPDATE song_table 
        SET playCount = playCount + 1 
        WHERE id = :songId
    """)
    suspend fun increasePlayCount(songId: Int)


    // 删除


    @Query("DELETE FROM song_table WHERE id = :id")
    suspend fun deleteSong(id: Int)

    @Query("DELETE FROM song_table")
    suspend fun deleteAllSongs()

    @Query("SELECT * FROM song_table")
    suspend fun getAllSongsOnce(): List<SongEntity>
}