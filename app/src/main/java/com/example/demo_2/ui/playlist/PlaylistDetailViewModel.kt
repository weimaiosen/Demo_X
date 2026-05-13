package com.example.demo_2.ui.playlist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.demo_2.data.local.entity.SongEntity
import com.example.demo_2.data.local.relation.PlaylistWithSongs
import com.example.demo_2.data.repository.PlaylistRepository
import com.example.demo_2.core.player.PlayerManager
import com.example.demo_2.data.repository.FavoritePlaylistRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class PlaylistDetailViewModel(
    private val repo: PlaylistRepository,
    private val favoriteRepo: FavoritePlaylistRepository
) : ViewModel() {

    private val _state = MutableStateFlow(PlaylistState())
    val state: StateFlow<PlaylistState> = _state.asStateFlow()

    private val _favorites = MutableStateFlow<Set<Int>>(emptySet())
    val favorites: StateFlow<Set<Int>> = _favorites.asStateFlow()

    fun load(playlistId: Int, userId: Int) {
        // 1. 监听歌单内容变化
        viewModelScope.launch {
            repo.getPlaylistWithSongs(playlistId).collect {
                _state.value = PlaylistState(
                    playlist = it.playlist,
                    songs = it.songs
                )
            }
        }

        // 2. 实时监测该用户的所有收藏歌曲 ID 集合
        // 这样无论在哪个页面操作收藏，详情页的星星都会实时变色
        viewModelScope.launch {
            favoriteRepo.getAllFavoriteSongIds(userId).collect { ids ->
                _favorites.value = ids.toSet()
            }
        }
    }

    fun toggleFavorite(userId: Int, songId: Int) {
        viewModelScope.launch {
            val isFav = favoriteRepo.isSongFavoritedByUser(userId, songId)
            if (isFav) {
                // 如果已收藏，目前逻辑是显示弹窗让用户去收藏页删，或者这里直接找该用户所有包含此歌的收藏夹删
            } else {
            }
        }
    }


    // 删除歌曲

    fun removeSong(playlistId: Int, songId: Int) {
        viewModelScope.launch {
            repo.removeSongFromPlaylist(playlistId, songId)
        }
    }
}