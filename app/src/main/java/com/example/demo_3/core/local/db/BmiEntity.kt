package com.example.demo_3.core.local.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "bmi_records")
data class BmiEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val weight: Float,
    val height: Float,
    val bmi: Float,
    val timestamp: Long = System.currentTimeMillis()
)
