package com.example.demo_3.features.bmi.presentation

import com.example.demo_3.domain.model.BmiResult

/**
 * UI State for BMI Input Screen
 */
data class InputUiState(
    // Precise values for internal storage
    val weightKg: Float = 65.00f,
    val heightCm: Float = 170.0f,
    
    // Display values
    val weightDisplay: String = "65.00",
    val heightDisplay: String = "170.0",
    val heightFtDisplay: String = "5",
    val heightInDisplay: String = "7",
    
    val weightUnit: String = "kg", // kg, lb
    val heightUnit: String = "cm", // cm, ft
    
    val age: Int = 25,
    val gender: Int = 1,           // 0: Female, 1: Male
    val selectedDate: Long = System.currentTimeMillis(),
    val selectedPeriod: String = "Morning", // Morning, Afternoon, Evening, Night
    
    val bmiResult: BmiResult? = null,
    val isLoading: Boolean = false,
    val isOldUser: Boolean = false,
    val isWeightModified: Boolean = false,
    val isHeightModified: Boolean = false
)

/**
 * UI Events (Intents)
 */
sealed class InputEvent {
    data class OnWeightChange(val value: String) : InputEvent()
    data class OnWeightUnitToggle(val unit: String) : InputEvent()
    data class OnHeightChange(val value: String) : InputEvent()
    data class OnHeightFtChange(val value: String) : InputEvent()
    data class OnHeightInChange(val value: String) : InputEvent()
    data class OnHeightUnitToggle(val unit: String) : InputEvent()
    data class OnAgeChange(val age: Int) : InputEvent()
    data class OnGenderChange(val gender: Int) : InputEvent()
    data class OnDateChange(val date: Long) : InputEvent()
    data class OnPeriodChange(val period: String) : InputEvent()
    object OnCalculate : InputEvent()
    object OnSave : InputEvent()
    
    // Validation events
    object OnWeightBlur : InputEvent()
    object OnHeightBlur : InputEvent()
}

/**
 * Side Effects (Actions)
 */
sealed class InputEffect {
    data class ShowToast(val message: String) : InputEffect()
    object OnCalculateSuccess : InputEffect()
    object OnSaveSuccess : InputEffect()
}
