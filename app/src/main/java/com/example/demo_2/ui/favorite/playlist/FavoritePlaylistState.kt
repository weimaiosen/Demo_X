package com.example.demo_2.ui.favorite.playlist

import com.example.demo_2.data.local.entity.FavoritePlaylistEntity
import com.example.demo_2.data.local.entity.SongEntity

data class FavoritePlaylistState(
    val list: List<FavoritePlaylistEntity> = emptyList(),
    val songs: List<SongEntity> = emptyList()
)