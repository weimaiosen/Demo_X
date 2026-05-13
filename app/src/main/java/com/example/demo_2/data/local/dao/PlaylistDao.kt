package com.example.demo_2.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.example.demo_2.data.local.entity.PlaylistEntity
import com.example.demo_2.data.local.entity.PlaylistSongCrossRef
import com.example.demo_2.data.local.entity.PlaylistWithCount
import com.example.demo_2.data.local.entity.SongEntity
import com.example.demo_2.data.local.relation.PlaylistWithSongs
import kotlinx.coroutines.flow.Flow

@Dao
interface PlaylistDao {

    @Query("""
        SELECT p.*, (SELECT COUNT(*) FROM playlist_song_cross_ref WHERE playlistId = p.id) as songCount
        FROM playlist_table p
        WHERE p.userId = :userId
        ORDER BY p.createTime DESC
    """)
    fun getAllPlaylistsWithCount(userId: Int): Flow<List<PlaylistWithCount>>

    @Insert
    suspend fun insertPlaylist(playlist: PlaylistEntity): Long

    @Query("SELECT * FROM playlist_table WHERE name = :name AND userId = :userId LIMIT 1")
    suspend fun getPlaylistByNameAndUser(name: String, userId: Int): PlaylistEntity?

    @Insert
    suspend fun addSongsToPlaylist(list: List<PlaylistSongCrossRef>)



    // ⭐ 新增：清空歌单歌曲关系
    @Query("DELETE FROM playlist_song_cross_ref WHERE playlistId = :playlistId")
    suspend fun clearSongsFromPlaylist(playlistId: Int)

    // 联表查询（核心）

    @Query("SELECT COUNT(*) FROM playlist_table WHERE userId = :userId")
    fun countPlaylistsFlow(userId: Int): Flow<Int>
    @Update
    suspend fun updatePlaylist(playlist: PlaylistEntity)

    @Delete
    suspend fun deletePlaylist(playlist: PlaylistEntity)



    @Query("""
DELETE FROM playlist_song_cross_ref
WHERE playlistId = :playlistId 
AND songId = :songId
""")
    suspend fun deleteSongFromPlaylist(
        playlistId: Int,
        songId: Int
    )

    @Transaction
    @Query("SELECT * FROM playlist_table WHERE id = :playlistId")
    fun getPlaylistWithSongs(playlistId: Int): Flow<PlaylistWithSongs>

    @Query("""
SELECT s.* FROM song_table s
INNER JOIN playlist_song_cross_ref r
ON s.id = r.songId
WHERE r.playlistId = :playlistId
""")
    fun getSongs(playlistId: Int): Flow<List<SongEntity>>
}