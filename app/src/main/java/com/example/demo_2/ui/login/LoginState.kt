package com.example.demo_2.ui.login

import com.example.demo_2.data.local.entity.UserEntity

data class LoginState(
    val isLoading: Boolean = false,
    val isSuccess: Boolean = false,
    val user: UserEntity? = null,   //
    val error: String? = null
)