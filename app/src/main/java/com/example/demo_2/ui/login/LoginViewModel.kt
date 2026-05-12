package com.example.demo_2.ui.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.demo_2.data.repository.UserRepository
import com.example.demo_2.core.session.SessionManager
import com.example.demo_2.data.local.entity.UserEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class LoginViewModel(
    private val repository: UserRepository
) : ViewModel() {
    private val _state = MutableStateFlow(LoginState())
    val state: StateFlow<LoginState> = _state

    // 登录
    fun login(context: android.content.Context, username: String, password: String) {

        if (username.isBlank() || password.isBlank()) {
            _state.value = LoginState(error = "账号或密码不能为空")
            return
        }

        viewModelScope.launch {

            _state.value = LoginState(isLoading = true)

            val user = repository.login(username, password)

            if (user != null) {

                SessionManager.saveLogin(
                    context,
                    user.id,
                    user.username
                )

                _state.value = LoginState(
                    isSuccess = true,
                    user = user
                )

            } else {
                _state.value = LoginState(error = "账号或密码错误")
            }
        }
    }

    // =====================
    // 注册
    // =====================
    fun register(username: String, password: String) {

        if (username.length < 3) {
            _state.value = LoginState(error = "用户名至少3位")
            return
        }

        if (password.length < 6) {
            _state.value = LoginState(error = "密码至少6位")
            return
        }

        viewModelScope.launch {

            _state.value = LoginState(isLoading = true)

            repository.register(
                UserEntity(
                    username = username,
                    password = password
                )
            )
            _state.value = LoginState(isSuccess = true)
        }
    }
}