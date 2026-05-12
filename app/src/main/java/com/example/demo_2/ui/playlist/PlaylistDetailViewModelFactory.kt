package com.example.demo_2.ui.playlist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.demo_2.data.repository.FavoritePlaylistRepository
import com.example.demo_2.data.repository.PlaylistRepository

class PlaylistDetailViewModelFactory(
    private val repo: PlaylistRepository,
    private val favoriteRepo: FavoritePlaylistRepository
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {

        if (modelClass.isAssignableFrom(PlaylistDetailViewModel::class.java)) {
            return PlaylistDetailViewModel(repo, favoriteRepo) as T
        }

        throw IllegalArgumentException("Unknown ViewModel")
    }
}