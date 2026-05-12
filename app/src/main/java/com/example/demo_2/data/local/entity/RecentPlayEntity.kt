package com.example.demo_2.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "recent_play_table")
data class RecentPlayEntity(

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val userId: Int = -1,

    val songId: Int,

    val playTime: Long = System.currentTimeMillis()
)