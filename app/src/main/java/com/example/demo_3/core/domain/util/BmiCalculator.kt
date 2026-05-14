package com.example.demo_3.core.domain.util

import com.example.demo_3.core.domain.model.*
import kotlin.math.pow
import kotlin.math.roundToInt

/**
 * BMI 计算核心逻辑
 */
object BmiCalculator {

    // 严格遵循 PRD 换算常数
    const val LB_TO_KG = 0.45359237f
    const val FT_TO_CM = 30.48f
    const val IN_TO_CM = 2.54f

    /**
     * 计算 BMI
     * @param weightKg 体重 (kg)
     * @param heightCm 身高 (cm)
     */
    fun calculateBmi(weightKg: Float, heightCm: Float): Float {
        if (heightCm <= 0) return 0f
        val bmi = weightKg / (heightCm / 100f).pow(2)
        // 保留一位小数
        return (bmi * 10).roundToInt() / 10.0f
    }

    /**
     * 单位转换：英制转公制
     */
    fun imperialToMetric(
        weightLb: Float,
        heightFt: Int,
        heightIn: Float
    ): Pair<Float, Float> {
        val weightKg = weightLb * LB_TO_KG
        val heightCm = (heightFt * FT_TO_CM) + (heightIn * IN_TO_CM)
        return Pair(weightKg, heightCm)
    }

    /**
     * 计算维持健康体重的范围 (BMI 18.5 - 24.9)
     */
    fun getHealthyWeightRange(heightCm: Float): Pair<Float, Float> {
        val minWeight = 18.5f * (heightCm / 100f).pow(2)
        val maxWeight = 24.9f * (heightCm / 100f).pow(2)
        return Pair(
            (minWeight * 10).roundToInt() / 10f,
            (maxWeight * 10).roundToInt() / 10f
        )
    }
}
