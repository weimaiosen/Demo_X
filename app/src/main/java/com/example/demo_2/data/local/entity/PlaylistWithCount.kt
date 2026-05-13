package com.example.demo_2.data.local.entity

import androidx.room.Embedded

data class PlaylistWithCount(
    @Embedded val playlist: PlaylistEntity,
    val songCount: Long
)

