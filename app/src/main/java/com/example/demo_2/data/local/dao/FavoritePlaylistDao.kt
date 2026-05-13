package com.example.demo_2.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.demo_2.data.local.entity.FavoritePlaylistEntity
import com.example.demo_2.data.local.entity.FavoritePlaylistSongCrossRef
import com.example.demo_2.data.local.entity.FavoritePlaylistWithCount
import com.example.demo_2.data.local.entity.SongEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoritePlaylistDao {

    @Query("""
        SELECT p.*, (SELECT COUNT(*) FROM favorite_playlist_song_cross_ref WHERE playlistId = p.id) as songCount
        FROM favorite_playlist_table p 
        WHERE p.userId = :userId 
        ORDER BY p.createTime DESC
    """)
    fun getAllWithCount(userId: Int): Flow<List<FavoritePlaylistWithCount>>

    @Insert
    suspend fun insert(entity: FavoritePlaylistEntity): Long

    @Update
    suspend fun update(entity: FavoritePlaylistEntity)

    @Delete
    suspend fun delete(entity: FavoritePlaylistEntity)

    //  加入歌曲歌曲
    @Insert
    suspend fun addSongToPlaylists(list: List<FavoritePlaylistSongCrossRef>)

    //  防重复
    @Query("""
        SELECT EXISTS(
            SELECT 1 FROM favorite_playlist_song_cross_ref 
            WHERE playlistId = :playlistId AND songId = :songId
        )
    """)
    suspend fun containsSong(playlistId: Int, songId: Int): Boolean

    @Query("""
        DELETE FROM favorite_playlist_song_cross_ref 
        WHERE playlistId = :playlistId AND songId = :songId
    """)
    suspend fun deleteSongFromPlaylist(playlistId: Int, songId: Int)

    @Query("""
        SELECT s.* 
        FROM song_table s
        INNER JOIN favorite_playlist_song_cross_ref c ON s.id = c.songId
        WHERE c.playlistId = :playlistId
    """)
    fun getSongsByPlaylist(playlistId: Int): Flow<List<SongEntity>>

    // 检查歌曲是否被收藏
    @Query("""
        SELECT EXISTS(
            SELECT 1 FROM favorite_playlist_song_cross_ref c
            INNER JOIN favorite_playlist_table p ON c.playlistId = p.id
            WHERE p.userId = :userId AND c.songId = :songId
        )
    """)
    suspend fun isSongFavoritedByUser(userId: Int, songId: Int): Boolean

    // 统计用户收藏的总歌曲数
    @Query("""
        SELECT COUNT(DISTINCT c.songId) FROM favorite_playlist_song_cross_ref c
        INNER JOIN favorite_playlist_table p ON c.playlistId = p.id
        WHERE p.userId = :userId
    """)
    fun countTotalFavoritesByUserFlow(userId: Int): Flow<Int>

    @Query("""
        SELECT DISTINCT c.songId FROM favorite_playlist_song_cross_ref c
        INNER JOIN favorite_playlist_table p ON c.playlistId = p.id
        WHERE p.userId = :userId
    """)
    fun getAllFavoriteSongIdsByUser(userId: Int): Flow<List<Int>>

    @Query("""
        SELECT EXISTS(
            SELECT 1 FROM favorite_playlist_song_cross_ref 
            WHERE songId = :songId
        )
    """)
    fun isSongFavorite(songId: Int): Flow<Boolean>
}