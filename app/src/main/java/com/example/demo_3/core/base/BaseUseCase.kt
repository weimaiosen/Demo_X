package com.example.demo_3.core.base

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * 业务逻辑基类
 * I: 输入参数类型
 * O: 输出结果类型
 */
abstract class BaseUseCase<in I, out O>(
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO
) {
    suspend operator fun invoke(input: I): Result<O> {
        return try {
            withContext(dispatcher) {
                Result.success(execute(input))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    protected abstract suspend fun execute(input: I): O
}
