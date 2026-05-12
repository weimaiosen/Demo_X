package com.example.demo_2.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "play_history_table")
data class PlayHistoryEntity(

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val songId: Int,

    val playTime: Long = System.currentTimeMillis()
)