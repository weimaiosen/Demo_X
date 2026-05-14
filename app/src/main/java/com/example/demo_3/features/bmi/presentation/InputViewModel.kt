package com.example.demo_3.features.bmi.presentation

import androidx.lifecycle.viewModelScope
import com.example.demo_3.core.base.BaseViewModel
import com.example.demo_3.domain.model.BmiRecord
import com.example.demo_3.domain.usecase.BmiUseCases
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class InputViewModel @Inject constructor(
    private val bmiUseCases: BmiUseCases
) : BaseViewModel<InputUiState, InputEvent, InputEffect>(InputUiState()) {

    override fun onEvent(event: InputEvent) {
        when (event) {
            is InputEvent.OnWeightChange -> handleWeightChange(event.value)
            is InputEvent.OnWeightUnitToggle -> handleWeightUnitToggle(event.unit)
            is InputEvent.OnHeightChange -> handleHeightChange(event.value)
            is InputEvent.OnHeightInchChange -> handleHeightInchChange(event.value)
            is InputEvent.OnHeightUnitToggle -> handleHeightUnitToggle(event.unit)
            is InputEvent.OnAgeChange -> handleAgeChange(event.value)
            is InputEvent.OnGenderChange -> updateState { it.copy(gender = event.gender) }
            is InputEvent.OnDateChange -> updateState { it.copy(selectedDate = event.date) }
            is InputEvent.OnPeriodChange -> updateState { it.copy(selectedPeriod = event.period) }
            InputEvent.OnCalculate -> calculateBmi()
            InputEvent.OnSave -> saveRecord()
        }
    }

    private fun handleWeightChange(value: String) {
        val filtered = value.filter { it.isDigit() || it == '.' }
        if (filtered.count { it == '.' } > 1) return
        updateState { it.copy(weight = filtered) }
    }

    private fun handleWeightUnitToggle(unit: String) {
        val currentWeight = uiState.value.weight.toFloatOrNull() ?: return
        val newWeight = if (unit == "lb" && uiState.value.weightUnit == "kg") {
            bmiUseCases.convertWeight.fromKg(currentWeight, "lb")
        } else if (unit == "kg" && uiState.value.weightUnit == "lb") {
            bmiUseCases.convertWeight.toKg(currentWeight, "lb")
        } else {
            currentWeight
        }
        updateState { 
            it.copy(
                weightUnit = unit, 
                weight = String.format(Locale.US, "%.1f", newWeight)
            ) 
        }
    }

    private fun handleHeightChange(value: String) {
        val filtered = value.filter { it.isDigit() || it == '.' }
        if (filtered.count { it == '.' } > 1) return
        updateState { it.copy(height = filtered) }
    }

    private fun handleHeightInchChange(value: String) {
        val filtered = value.filter { it.isDigit() }
        updateState { it.copy(heightInch = filtered) }
    }

    private fun handleHeightUnitToggle(unit: String) {
        updateState { it.copy(heightUnit = unit) }
    }

    private fun handleAgeChange(value: String) {
        val filtered = value.filter { it.isDigit() }
        updateState { it.copy(age = filtered) }
    }

    private fun calculateBmi() {
        var state = uiState.value
        
        val rawWeight = state.weight.toFloatOrNull() ?: (if (state.weightUnit == "kg") 60f else 132f)
        val rawHeight = state.height.toFloatOrNull() ?: (if (state.heightUnit == "cm") 170f else 5.5f)
        val rawAge = state.age.toIntOrNull() ?: 25
        
        val fixedWeight = String.format(Locale.US, "%.1f", rawWeight)
        val fixedHeight = String.format(Locale.US, "%.1f", rawHeight)
        
        updateState { it.copy(weight = fixedWeight, height = fixedHeight, age = rawAge.toString()) }
        state = uiState.value

        if (state.weightUnit == "kg" && rawWeight !in 1f..250f) {
            sendEffect(InputEffect.ShowToast("Weight must be 1-250 kg"))
            return
        }
        
        if (state.heightUnit == "cm" && rawHeight !in 1f..250f) {
            sendEffect(InputEffect.ShowToast("Height must be 1-250 cm"))
            return
        }
        
        if (rawAge !in 2..99) {
            sendEffect(InputEffect.ShowToast("Age must be 2-99"))
            return
        }

        val finalHeightCm = if (state.heightUnit == "ft") {
            val inch = state.heightInch.toFloatOrNull() ?: 0f
            bmiUseCases.convertHeight.ftInToCm(rawHeight.toInt(), inch)
        } else {
            rawHeight
        }

        val weightKg = if (state.weightUnit == "lb") {
            bmiUseCases.convertWeight.toKg(rawWeight, "lb")
        } else {
            rawWeight
        }

        val result = bmiUseCases.calculateBMI(
            weightKg = weightKg,
            heightCm = finalHeightCm,
            weightUnit = state.weightUnit
        )

        updateState { it.copy(bmiResult = result) }
        sendEffect(InputEffect.OnCalculateSuccess)
    }

    private fun saveRecord() {
        val state = uiState.value
        val result = state.bmiResult ?: return

        viewModelScope.launch {
            try {
                val record = BmiRecord(
                    weight = state.weight.toFloat(),
                    height = state.height.toFloat(),
                    weightUnit = state.weightUnit,
                    heightUnit = state.heightUnit,
                    gender = state.gender,
                    age = state.age.toInt(),
                    bmi = result.bmi,
                    bmiType = result.category.name,
                    selectedDate = state.selectedDate,
                    selectedPeriod = state.selectedPeriod,
                    createdAt = System.currentTimeMillis(),
                    updatedAt = System.currentTimeMillis()
                )
                bmiUseCases.insertRecord(record)
                sendEffect(InputEffect.OnSaveSuccess)
                sendEffect(InputEffect.ShowToast("Record saved successfully"))
            } catch (e: Exception) {
                sendEffect(InputEffect.ShowToast("Error: ${e.message}"))
            }
        }
    }
}
