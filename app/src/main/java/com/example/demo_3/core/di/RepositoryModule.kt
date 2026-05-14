package com.example.demo_3.core.di

import com.example.demo_3.data.repository.BmiRepositoryImpl
import com.example.demo_3.domain.repository.BmiRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindBmiRepository(
        bmiRepositoryImpl: BmiRepositoryImpl
    ): BmiRepository
}
