package com.example.demo_3.core.di

import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

/**
 * 核心 UseCase 模块
 * 
 * 注意：由于项目中的所有 UseCase (包括聚合类 BmiUseCases) 
 * 均已使用 @Inject constructor 标注，Hilt 会通过构造函数自动注入它们。
 * 此处不需要手动编写 @Provides 方法。
 */
@Module
@InstallIn(SingletonComponent::class)
object UseCaseModule {
    // 逻辑已移除，由 Hilt 构造函数注入接管
}
