package com.example.demo_2.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.demo_2.data.local.entity.UserEntity

@Dao
interface UserDao {

    @Insert
    suspend fun insert(user: UserEntity)

    @Query("SELECT * FROM user_table")
    suspend fun getAllUsers(): List<UserEntity>

    @Query(
        "SELECT * FROM user_table " +
                "WHERE username = :username " +
                "AND password = :password " +
                "LIMIT 1"
    )
    suspend fun login(
        username: String,
        password: String
    ): UserEntity?
}