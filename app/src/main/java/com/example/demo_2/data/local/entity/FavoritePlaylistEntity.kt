package com.example.demo_2.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
@Entity(tableName = "favorite_playlist_table")
data class FavoritePlaylistEntity(

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val userId: Int,

    val name: String,

    val createTime: Long = System.currentTimeMillis()
)