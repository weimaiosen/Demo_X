package com.example.demo_2.data.repository

import com.example.demo_2.data.local.dao.PlaylistDao
import com.example.demo_2.data.local.entity.PlaylistEntity
import com.example.demo_2.data.local.entity.PlaylistSongCrossRef
import kotlinx.coroutines.flow.Flow

class PlaylistRepository(
    private val dao: PlaylistDao
) {

    fun getAllPlaylists(userId: Int) = dao.getAllPlaylistsWithCount(userId)

    suspend fun insertPlaylist(playlist: PlaylistEntity) {
        dao.insertPlaylist(playlist)
    }

    fun countPlaylistsFlow(userId: Int): Flow<Int> {
        return dao.countPlaylistsFlow(userId)
    }

    suspend fun updatePlaylist(playlist: PlaylistEntity) {
        dao.updatePlaylist(playlist)
    }

    suspend fun deletePlaylist(playlist: PlaylistEntity) {
        dao.deletePlaylist(playlist)
    }

    suspend fun addSongToPlaylists(
        songId: Int,
        playlistIds: List<Int>
    ) {
        val list = playlistIds.map {
            PlaylistSongCrossRef(
                playlistId = it,
                songId = songId
            )
        }
        dao.addSongsToPlaylist(list)
    }

    suspend fun removeSongFromPlaylist(playlistId: Int, songId: Int) {
        dao.deleteSongFromPlaylist(playlistId, songId)
    }

    fun getPlaylistWithSongs(playlistId: Int) = dao.getPlaylistWithSongs(playlistId)
}