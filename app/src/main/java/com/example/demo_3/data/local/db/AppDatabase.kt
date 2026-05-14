package com.example.demo_3.data.local.db

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.demo_3.data.local.dao.BmiRecordDao
import com.example.demo_3.data.local.entity.BmiRecordEntity

@Database(
    entities = [BmiRecordEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract val bmiRecordDao: BmiRecordDao

    companion object {
        const val DATABASE_NAME = "bmi_db"
    }
}
