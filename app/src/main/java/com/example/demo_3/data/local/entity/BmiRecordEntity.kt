package com.example.demo_3.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Room 数据库实体类
 * 仅用于 Data 层持久化，不对外暴露
 */
@Entity(tableName = "bmi_records")
data class BmiRecordEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    
    @ColumnInfo(name = "weight")
    val weight: Float,
    
    @ColumnInfo(name = "height")
    val height: Float,
    
    @ColumnInfo(name = "weight_unit")
    val weightUnit: String,
    
    @ColumnInfo(name = "height_unit")
    val heightUnit: String,
    
    @ColumnInfo(name = "gender")
    val gender: Int,
    
    @ColumnInfo(name = "age")
    val age: Int,
    
    @ColumnInfo(name = "bmi")
    val bmi: Float,
    
    @ColumnInfo(name = "bmi_type")
    val bmiType: String,
    
    @ColumnInfo(name = "selected_date")
    val selectedDate: Long,
    
    @ColumnInfo(name = "selected_period")
    val selectedPeriod: String,
    
    @ColumnInfo(name = "created_at")
    val createdAt: Long,
    
    @ColumnInfo(name = "updated_at")
    val updatedAt: Long
)
