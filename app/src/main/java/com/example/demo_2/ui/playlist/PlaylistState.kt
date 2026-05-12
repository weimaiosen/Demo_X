package com.example.demo_2.ui.playlist

import com.example.demo_2.data.local.entity.PlaylistEntity
import com.example.demo_2.data.local.entity.SongEntity

data class PlaylistState(
    val playlist: PlaylistEntity? = null,
    val songs: List<SongEntity> = emptyList()
)