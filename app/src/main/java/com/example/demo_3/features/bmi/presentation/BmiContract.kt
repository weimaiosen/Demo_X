package com.example.demo_3.features.bmi.presentation

import com.example.demo_3.core.domain.model.Gender
import com.example.demo_3.core.domain.model.UnitSystem

data class BmiState(
    val weight: String = "",
    val heightFt: String = "",
    val heightIn: String = "",
    val heightMetric: String = "",
    val age: String = "25",
    val gender: Gender = Gender.MALE,
    val unitSystem: UnitSystem = UnitSystem.METRIC,
    val selectedDate: Long = System.currentTimeMillis(),
    val selectedPeriod: String = "Morning",
    val isLoading: Boolean = false,
    val error: String? = null
)

sealed class BmiEvent {
    data class OnWeightChange(val weight: String) : BmiEvent()
    data class OnHeightFtChange(val ft: String) : BmiEvent()
    data class OnHeightInChange(val inch: String) : BmiEvent()
    data class OnHeightMetricChange(val cm: String) : BmiEvent()
    data class OnAgeChange(val age: String) : BmiEvent()
    data class OnGenderChange(val gender: Gender) : BmiEvent()
    data class OnUnitSystemChange(val unitSystem: UnitSystem) : BmiEvent()
    data class OnDateChange(val date: Long) : BmiEvent()
    data class OnPeriodChange(val period: String) : BmiEvent()
    object OnCalculate : BmiEvent()
    object OnSave : BmiEvent()
}

sealed class BmiEffect {
    data class NavigateToResult(
        val bmi: Float,
        val age: Int,
        val gender: Gender,
        val heightCm: Float,
        val weightKg: Float,
        val isNewUser: Boolean
    ) : BmiEffect()
    data class ShowToast(val message: String) : BmiEffect()
    object OnSaveSuccess : BmiEffect()
    data class ShowError(val message: String) : BmiEffect()
}
