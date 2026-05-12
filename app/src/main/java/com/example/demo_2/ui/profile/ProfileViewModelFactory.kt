package com.example.demo_2.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.demo_2.data.repository.*
class ProfileViewModelFactory(
    private val userRepo: UserRepository,
    private val favoritePlaylistRepo: FavoritePlaylistRepository,
    private val playlistRepo: PlaylistRepository,
    private val recentRepo: RecentPlayRepository
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {

        if (modelClass.isAssignableFrom(ProfileViewModel::class.java)) {
            return ProfileViewModel(
                userRepo,
                favoritePlaylistRepo,
                playlistRepo,
                recentRepo
            ) as T
        }

        throw IllegalArgumentException("Unknown ViewModel class")
    }
}