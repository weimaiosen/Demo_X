package com.example.demo_2.ui.profile

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.demo_2.core.session.SessionManager
import com.example.demo_2.data.repository.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class ProfileViewModel(
    private val userRepo: UserRepository,
    private val favoritePlaylistRepo: FavoritePlaylistRepository,
    private val playlistRepo: PlaylistRepository,
    private val recentRepo: RecentPlayRepository
) : ViewModel() {

    private val _state = MutableStateFlow(ProfileState())
    val state: StateFlow<ProfileState> = _state.asStateFlow()

    fun load(context: Context) {
        val isLogin = SessionManager.isLogin(context)
        if (!isLogin) {
            _state.value = ProfileState(isLogin = false)
            return
        }

        val userId = SessionManager.getUserId(context)
        val username = SessionManager.getUsername(context)

        viewModelScope.launch {
            // 使用 combine 实时监听三个数量的变化
            combine(
                favoritePlaylistRepo.countTotalFavoritesByUserFlow(userId),
                playlistRepo.countPlaylistsFlow(userId),
                recentRepo.getRecentCountFlow(userId)
            ) { favCount, playlistCount, recentCount ->
                ProfileState(
                    username = username,
                    userId = userId,
                    favoriteCount = favCount,
                    playlistCount = playlistCount,
                    recentCount = recentCount,
                    isLogin = true
                )
            }.collect { newState ->
                _state.value = newState
            }
        }
    }

    fun logout(context: Context) {
        SessionManager.logout(context)
        _state.value = ProfileState(isLogin = false)
    }
}