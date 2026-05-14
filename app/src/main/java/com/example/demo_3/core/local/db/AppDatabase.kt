package com.example.demo_3.core.local.db

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [BmiEntity::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun bmiDao(): BmiDao

    companion object {
        const val DATABASE_NAME = "bmi_db"
    }
}
