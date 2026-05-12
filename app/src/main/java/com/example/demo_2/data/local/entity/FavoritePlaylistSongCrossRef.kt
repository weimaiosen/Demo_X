package com.example.demo_2.data.local.entity

import androidx.room.Entity

@Entity(
    tableName = "favorite_playlist_song_cross_ref",
    primaryKeys = ["playlistId", "songId"]
)
data class FavoritePlaylistSongCrossRef(
    val playlistId: Int,
    val songId: Int
)