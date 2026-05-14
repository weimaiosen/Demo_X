package com.example.demo_3.features.bmi.presentation

import androidx.lifecycle.viewModelScope
import com.example.demo_3.core.base.BaseViewModel
import com.example.demo_3.core.domain.model.*
import com.example.demo_3.core.domain.util.BmiCalculator
import com.example.demo_3.core.domain.util.BmiClassifier
import com.example.demo_3.domain.model.BmiRecord
import com.example.demo_3.domain.usecase.BmiUseCases
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class BmiViewModel @Inject constructor(
    private val bmiUseCases: BmiUseCases
) : BaseViewModel<BmiState, BmiEvent, BmiEffect>(BmiState()) {

    override fun onEvent(event: BmiEvent) {
        when (event) {
            is BmiEvent.OnWeightChange -> updateState { it.copy(weight = event.weight) }
            is BmiEvent.OnHeightFtChange -> updateState { it.copy(heightFt = event.ft) }
            is BmiEvent.OnHeightInChange -> updateState { it.copy(heightIn = event.inch) }
            is BmiEvent.OnHeightMetricChange -> updateState { it.copy(heightMetric = event.cm) }
            is BmiEvent.OnAgeChange -> updateState { it.copy(age = event.age) }
            is BmiEvent.OnGenderChange -> updateState { it.copy(gender = event.gender) }
            is BmiEvent.OnUnitSystemChange -> updateState { it.copy(unitSystem = event.unitSystem) }
            is BmiEvent.OnDateChange -> updateState { it.copy(selectedDate = event.date) }
            is BmiEvent.OnPeriodChange -> updateState { it.copy(selectedPeriod = event.period) }
            BmiEvent.OnCalculate -> calculate()
            BmiEvent.OnSave -> saveRecord()
        }
    }

    private fun saveRecord() {
        // Implementation for saving from BmiScreen if needed, 
        // though logic is currently inside calculate or could be separated.
    }

    private fun calculate() {
        val s = uiState.value
        val ageInt = s.age.toIntOrNull() ?: 0
        if (ageInt < 2 || ageInt > 120) {
            sendEffect(BmiEffect.ShowToast("Age must be between 2 and 120"))
            return
        }

        val weightValue = s.weight.toFloatOrNull() ?: 0f
        if (weightValue <= 0) {
            sendEffect(BmiEffect.ShowToast("Please enter a valid weight"))
            return
        }

        val heightCm: Float
        val weightKg: Float

        if (s.unitSystem == UnitSystem.METRIC) {
            heightCm = s.heightMetric.toFloatOrNull() ?: 0f
            weightKg = weightValue
        } else {
            val ft = s.heightFt.toIntOrNull() ?: 0
            val inch = s.heightIn.toFloatOrNull() ?: 0f
            val (kg, cm) = BmiCalculator.imperialToMetric(weightValue, ft, inch)
            heightCm = cm
            weightKg = kg
        }

        if (heightCm <= 0) {
            sendEffect(BmiEffect.ShowToast("Please enter a valid height"))
            return
        }

        val bmi = BmiCalculator.calculateBmi(weightKg, heightCm)
        val category = BmiClassifier.classify(bmi, ageInt, s.gender)

        viewModelScope.launch {
            // 保存记录
            val isNewUser = bmiUseCases.getHistoryList().first().isEmpty()
            
            val record = BmiRecord(
                weight = weightKg,
                height = heightCm,
                bmi = bmi,
                bmiType = category.label,
                gender = if (s.gender == Gender.MALE) 1 else 0,
                age = ageInt,
                weightUnit = if (s.unitSystem == UnitSystem.METRIC) "kg" else "lb",
                heightUnit = if (s.unitSystem == UnitSystem.METRIC) "cm" else "ft/in",
                selectedDate = s.selectedDate,
                selectedPeriod = s.selectedPeriod,
                createdAt = System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis()
            )
            bmiUseCases.insertRecord(record)

            sendEffect(BmiEffect.NavigateToResult(
                bmi = bmi,
                age = ageInt,
                gender = s.gender,
                heightCm = heightCm,
                weightKg = weightKg,
                isNewUser = isNewUser
            ))
        }
    }
}
