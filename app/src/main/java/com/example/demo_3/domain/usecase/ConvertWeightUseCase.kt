package com.example.demo_3.domain.usecase

import javax.inject.Inject

class ConvertWeightUseCase @Inject constructor() {
    fun toKg(weight: Float, unit: String): Float {
        return if (unit.lowercase() == "lb") weight * BmiConstants.LB_TO_KG else weight
    }

    fun fromKg(weightKg: Float, targetUnit: String): Float {
        return if (targetUnit.lowercase() == "lb") weightKg / BmiConstants.LB_TO_KG else weightKg
    }
}
