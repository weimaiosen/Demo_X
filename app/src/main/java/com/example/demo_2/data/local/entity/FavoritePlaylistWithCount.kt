package com.example.demo_2.data.local.entity

import androidx.room.Embedded

data class FavoritePlaylistWithCount(
    @Embedded val playlist: FavoritePlaylistEntity,
    val songCount: Long
)
