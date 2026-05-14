package com.example.demo_3.domain.model

/**
 * 领域层 BMI 记录模型 (纯 Kotlin)
 */
data class BmiRecord(
    val id: Long = 0,
    val weight: Float,
    val height: Float,
    val bmi: Float,
    val bmiType: String,
    val gender: Int,
    val age: Int,
    val weightUnit: String,
    val heightUnit: String,
    val selectedDate: Long,
    val selectedPeriod: String,
    val createdAt: Long,
    val updatedAt: Long
)
