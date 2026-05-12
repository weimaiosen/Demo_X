package com.example.demo_2.ui.recent

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.demo_2.core.session.SessionManager
import com.example.demo_2.data.local.entity.SongEntity
import com.example.demo_2.data.repository.RecentPlayRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class RecentViewModel(
    private val repo: RecentPlayRepository
) : ViewModel() {

    private val _state = MutableStateFlow<List<SongEntity>>(emptyList())
    val state: StateFlow<List<SongEntity>> = _state.asStateFlow()

    fun load(context: android.content.Context) {
        val userId = SessionManager.getUserId(context)
        viewModelScope.launch {
            repo.getRecentSongs(userId).collect {
                _state.value = it
            }
        }
    }

    fun clear(context: android.content.Context) {
        val userId = SessionManager.getUserId(context)
        viewModelScope.launch {
            repo.clear(userId)
        }
    }
}