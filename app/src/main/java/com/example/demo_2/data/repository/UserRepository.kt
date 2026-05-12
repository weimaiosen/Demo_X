package com.example.demo_2.data.repository

import com.example.demo_2.data.local.dao.UserDao
import com.example.demo_2.data.local.entity.UserEntity

class UserRepository(
    private val dao: UserDao
) {

    suspend fun register(user: UserEntity) {
        dao.insert(user)
    }

    suspend fun login(username: String, password: String): UserEntity? {
        return dao.login(username, password)
    }

    suspend fun getAllUsers() = dao.getAllUsers()

    // 新增：判断用户是否存在（注册用）
    suspend fun isUserExist(username: String): Boolean {
        return dao.getAllUsers().any { it.username == username }
    }
}