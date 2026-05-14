package com.example.demo_3.core.di

import android.content.Context
import androidx.room.Room
import com.example.demo_3.data.local.dao.BmiRecordDao
import com.example.demo_3.data.local.db.AppDatabase
import com.example.demo_3.data.repository.BmiRepositoryImpl
import com.example.demo_3.domain.repository.BmiRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "bmi_calculator_db"
        ).fallbackToDestructiveMigration() // 商业项目中建议使用正式 Migration，此处为了开发方便使用销毁重建
        .build()
    }

    @Provides
    fun provideBmiDao(db: AppDatabase): BmiRecordDao = db.bmiRecordDao
}
