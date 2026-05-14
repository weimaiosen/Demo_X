package com.example.demo_3.domain.model

import com.example.demo_3.domain.model.BmiCategory

/**
 * BMI 计算结果详情
 */
data class BmiResult(
    val bmi: Float,
    val category: BmiCategory,
    val minNormalWeight: Float, // 当前身高对应的正常体重下限
    val maxNormalWeight: Float, // 当前身高对应的正常体重上限
    val weightUnit: String
)
