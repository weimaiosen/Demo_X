package com.example.demo_2.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "favorite_table")
data class FavoriteEntity(

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val userId: Int,

    val favoritePlaylistId: Int,

    val songId: Int,

    val createTime: Long = System.currentTimeMillis()
)