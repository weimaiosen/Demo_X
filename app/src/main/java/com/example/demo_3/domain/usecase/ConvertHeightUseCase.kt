package com.example.demo_3.domain.usecase

import javax.inject.Inject

/**
 * 高度单位换算器
 * 1ft = 30.48cm
 * 1in = 2.54cm
 */
class ConvertHeightUseCase @Inject constructor() {

    fun toCm(height: Float, unit: String): Float {
        return when (unit.lowercase()) {
            "cm" -> height
            "ft" -> height * BmiConstants.FT_TO_CM
            "in" -> height * BmiConstants.IN_TO_CM
            else -> height
        }
    }

    /**
     * 支持英尺和英寸组合转换
     */
    fun ftInToCm(ft: Int, inch: Float): Float {
        return (ft * BmiConstants.FT_TO_CM) + (inch * BmiConstants.IN_TO_CM)
    }

    fun fromCm(cm: Float, targetUnit: String): Float {
        return when (targetUnit.lowercase()) {
            "cm" -> cm
            "ft" -> cm / BmiConstants.FT_TO_CM
            "in" -> cm / BmiConstants.IN_TO_CM
            else -> cm
        }
    }
}
