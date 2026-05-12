package com.example.demo_2.ui.favorite.playlist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.demo_2.data.local.entity.FavoritePlaylistEntity
import com.example.demo_2.data.repository.FavoritePlaylistRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class FavoritePlaylistViewModel(
    private val repo: FavoritePlaylistRepository
) : ViewModel() {

    private val _state = MutableStateFlow(FavoritePlaylistState())
    val state: StateFlow<FavoritePlaylistState> = _state.asStateFlow()

    // 监听特定歌单的歌曲
    fun observe(playlistId: Int) {
        viewModelScope.launch {
            repo.getSongs(playlistId).collect { songs ->
                _state.value = _state.value.copy(songs = songs)
            }
        }
    }

    // 收藏/取消收藏 切换逻辑
    fun toggle(songId: Int, playlistId: Int) {
        viewModelScope.launch {
            val exists = repo.containsSong(playlistId, songId)
            if (exists) {
                repo.removeSong(songId, playlistId)
            } else {
                repo.addSong(songId, playlistId)
            }
        }
    }

    fun load(userId: Int) {
        viewModelScope.launch {
            repo.getAll(userId).collect {
                _state.value = _state.value.copy(list = it)
            }
        }
    }

    fun create(userId: Int, name: String) {
        viewModelScope.launch {
            repo.create(userId, name)
        }
    }

    fun rename(entity: FavoritePlaylistEntity, newName: String) {
        viewModelScope.launch {
            repo.rename(entity, newName)
        }
    }

    fun delete(entity: FavoritePlaylistEntity) {
        viewModelScope.launch {
            repo.delete(entity)
        }
    }
}