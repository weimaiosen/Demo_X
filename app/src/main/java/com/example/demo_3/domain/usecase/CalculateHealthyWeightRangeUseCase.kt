package com.example.demo_3.domain.usecase

import javax.inject.Inject
import kotlin.math.pow
import kotlin.math.roundToInt

data class HealthyWeightRange(
    val minWeight: Float,
    val maxWeight: Float
)

/**
 * 计算理想体重范围 UseCase
 * 公式: Weight = BMI * Height(m)^2
 */
class CalculateHealthyWeightRangeUseCase @Inject constructor(
    private val convertWeight: ConvertWeightUseCase
) {
    operator fun invoke(
        heightCm: Float,
        targetWeightUnit: String
    ): HealthyWeightRange {
        val heightMeter = heightCm / 100f
        if (heightMeter <= 0) return HealthyWeightRange(0f, 0f)

        val minKg = BmiConstants.HEALTHY_BMI_MIN * heightMeter.pow(2)
        val maxKg = BmiConstants.HEALTHY_BMI_MAX * heightMeter.pow(2)

        val minWeight = convertWeight.fromKg(minKg, targetWeightUnit)
        val maxWeight = convertWeight.fromKg(maxKg, targetWeightUnit)

        return HealthyWeightRange(
            minWeight = roundToOneDecimal(minWeight),
            maxWeight = roundToOneDecimal(maxWeight)
        )
    }

    private fun roundToOneDecimal(value: Float): Float {
        return (value * 10).roundToInt() / 10f
    }
}
