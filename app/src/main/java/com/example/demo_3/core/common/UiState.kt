package com.example.demo_3.core.common

import androidx.compose.runtime.Immutable

/**
 * 商业级 UI 状态包装
 * 使用 @Immutable 优化 Compose 重组性能
 */
@Immutable
data class UiState<out T>(
    val isLoading: Boolean = false,
    val data: T? = null,
    val error: String? = null
) {
    companion object {
        fun <T> idle() = UiState<T>()
        fun <T> loading() = UiState<T>(isLoading = true)
        fun <T> success(data: T) = UiState(data = data)
        fun <T> error(message: String) = UiState<T>(error = message)
    }
}
