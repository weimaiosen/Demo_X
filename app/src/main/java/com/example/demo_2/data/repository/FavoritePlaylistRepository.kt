package com.example.demo_2.data.repository

import com.example.demo_2.data.local.dao.FavoritePlaylistDao
import com.example.demo_2.data.local.entity.FavoritePlaylistEntity
import com.example.demo_2.data.local.entity.FavoritePlaylistSongCrossRef
import kotlinx.coroutines.flow.Flow

class FavoritePlaylistRepository(
    private val dao: FavoritePlaylistDao
) {

    fun getAll(userId: Int) =
        dao.getAllWithCount(userId)

    fun getSongs(playlistId: Int) =
        dao.getSongsByPlaylist(playlistId)

    suspend fun create(userId: Int, name: String) {
        dao.insert(FavoritePlaylistEntity(userId = userId, name = name))
    }

    suspend fun rename(entity: FavoritePlaylistEntity, newName: String) {
        dao.update(entity.copy(name = newName))
    }

    suspend fun delete(entity: FavoritePlaylistEntity) {
        dao.delete(entity)
    }

    suspend fun addSong(songId: Int, playlistId: Int) {
        dao.addSongToPlaylists(
            listOf(FavoritePlaylistSongCrossRef(playlistId, songId))
        )
    }

    suspend fun removeSong(songId: Int, playlistId: Int) {
        dao.deleteSongFromPlaylist(playlistId, songId)
    }

    suspend fun containsSong(playlistId: Int, songId: Int): Boolean {
        return dao.containsSong(playlistId, songId)
    }

    fun getSongsByPlaylist(playlistId: Int) =
        dao.getSongsByPlaylist(playlistId)

    // 检查歌曲是否被用户收藏（存在于任何一个收藏歌单中）
    suspend fun isSongFavoritedByUser(userId: Int, songId: Int): Boolean {
        return dao.isSongFavoritedByUser(userId, songId)
    }

    fun countTotalFavoritesByUserFlow(userId: Int): Flow<Int> {
        return dao.countTotalFavoritesByUserFlow(userId)
    }

    fun getAllFavoriteSongIds(userId: Int): Flow<List<Int>> {
        return dao.getAllFavoriteSongIdsByUser(userId)
    }

    // 适配 PlaylistDetailFragment 的调用
    suspend fun addSongToFavoritePlaylists(songId: Int, playlistIds: List<Int>) {
        val refs = playlistIds.map { FavoritePlaylistSongCrossRef(it, songId) }
        dao.addSongToPlaylists(refs)
    }

    suspend fun removeSongFromFavoritePlaylist(playlistId: Int, songId: Int) {
        dao.deleteSongFromPlaylist(playlistId, songId)
    }
}