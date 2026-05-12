package com.example.demo_2.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "playlist_table")
data class PlaylistEntity(

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val name: String,

    val cover: String = "",

    val userId: Int,

    val createTime: Long = System.currentTimeMillis()
)