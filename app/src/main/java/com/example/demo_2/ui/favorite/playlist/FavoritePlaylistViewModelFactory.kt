package com.example.demo_2.ui.favorite.playlist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.demo_2.data.repository.FavoritePlaylistRepository

class FavoritePlaylistViewModelFactory(
    private val repo: FavoritePlaylistRepository
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return FavoritePlaylistViewModel(repo) as T
    }
}