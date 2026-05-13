package com.example.demo_2.ui.favorite.playlist

import com.example.demo_2.data.local.entity.FavoritePlaylistWithCount
import com.example.demo_2.data.local.entity.SongEntity

data class FavoritePlaylistState(
    val list: List<FavoritePlaylistWithCount> = emptyList(),
    val songs: List<SongEntity> = emptyList()
)