package com.example.demo_3.domain.usecase

import com.example.demo_3.domain.model.BmiCategory
import com.example.demo_3.domain.model.BmiResult
import javax.inject.Inject
import kotlin.math.pow
import kotlin.math.roundToInt

/**
 * 核心 BMI 计算用例
 */
class CalculateBMIUseCase @Inject constructor(
    private val classifyBMI: ClassifyBMIUseCase,
    private val calculateRange: CalculateHealthyWeightRangeUseCase
) {
    operator fun invoke(
        weightKg: Float,
        heightCm: Float,
        weightUnit: String
    ): BmiResult {
        if (heightCm <= 0f) {
            return BmiResult(0f, BmiCategory.NORMAL, 0f, 0f, weightUnit)
        }

        val heightMeter = heightCm / 100f
        val bmiValue = weightKg / heightMeter.pow(2)
        val roundedBmi = (bmiValue * 100).roundToInt() / 100f

        val category = classifyBMI.invoke(roundedBmi)
        val range = calculateRange.invoke(heightCm, weightUnit)

        return BmiResult(
            bmi = roundedBmi,
            category = category,
            minNormalWeight = range.minWeight,
            maxNormalWeight = range.maxWeight,
            weightUnit = weightUnit
        )
    }
}
