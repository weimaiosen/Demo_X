package com.example.demo_3.features.bmi.presentation

import com.example.demo_3.domain.model.BmiResult

/**
 * UI State for BMI Input Screen
 */
data class InputUiState(
    val weight: String = "",
    val weightUnit: String = "kg", // kg, lb
    val height: String = "",
    val heightUnit: String = "cm", // cm, ft
    val heightInch: String = "",   // Used when heightUnit is ft
    val age: String = "25",
    val gender: Int = 1,           // 0: Female, 1: Male
    val selectedDate: Long = System.currentTimeMillis(),
    val selectedPeriod: String = "Morning", // Morning, Afternoon, Evening
    val bmiResult: BmiResult? = null,
    val isLoading: Boolean = false
)

/**
 * UI Events (Intents)
 */
sealed class InputEvent {
    data class OnWeightChange(val value: String) : InputEvent()
    data class OnWeightUnitToggle(val unit: String) : InputEvent()
    data class OnHeightChange(val value: String) : InputEvent()
    data class OnHeightInchChange(val value: String) : InputEvent()
    data class OnHeightUnitToggle(val unit: String) : InputEvent()
    data class OnAgeChange(val value: String) : InputEvent()
    data class OnGenderChange(val gender: Int) : InputEvent()
    data class OnDateChange(val date: Long) : InputEvent()
    data class OnPeriodChange(val period: String) : InputEvent()
    object OnCalculate : InputEvent()
    object OnSave : InputEvent()
}

/**
 * Side Effects (Actions)
 */
sealed class InputEffect {
    data class ShowToast(val message: String) : InputEffect()
    object OnCalculateSuccess : InputEffect()
    object OnSaveSuccess : InputEffect()
}
