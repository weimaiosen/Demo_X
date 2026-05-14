package com.example.demo_3.features.bmi.presentation

/**
 * MVI Contract for BMI Calculator
 */
data class BmiState(
    val weight: String = "",
    val height: String = "",
    val bmi: Float = 0f,
    val isLoading: Boolean = false,
    val error: String? = null
)

sealed class BmiEvent {
    data class OnWeightChange(val weight: String) : BmiEvent()
    data class OnHeightChange(val height: String) : BmiEvent()
    object OnCalculate : BmiEvent()
    object OnSave : BmiEvent()
}

sealed class BmiEffect {
    object OnSaveSuccess : BmiEffect()
    data class ShowError(val message: String) : BmiEffect()
}
