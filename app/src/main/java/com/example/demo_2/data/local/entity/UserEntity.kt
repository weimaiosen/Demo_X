package com.example.demo_2.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_table")
data class UserEntity(

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val username: String,

    val password: String,

    val avatar: String = "",

    val createTime: Long = System.currentTimeMillis()
)