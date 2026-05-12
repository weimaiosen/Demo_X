package com.example.demo_2.ui.profile

data class ProfileState(

    val username: String = "",
    val userId: Int = -1,

    val favoriteCount: Int = 0,
    val playlistCount: Int = 0,
    val recentCount: Int = 0,

    val isLogin: Boolean = false
)