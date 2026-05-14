package com.example.demo_3.features.bmi.presentation

import androidx.lifecycle.viewModelScope
import com.example.demo_3.core.base.BaseViewModel
import com.example.demo_3.domain.model.BmiRecord
import com.example.demo_3.domain.usecase.BmiUseCases
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class BmiViewModel @Inject constructor(
    private val bmiUseCases: BmiUseCases
) : BaseViewModel<BmiState, BmiEvent, BmiEffect>(BmiState()) {

    override fun onEvent(event: BmiEvent) {
        when (event) {
            is BmiEvent.OnWeightChange -> updateState { it.copy(weight = event.weight) }
            is BmiEvent.OnHeightChange -> updateState { it.copy(height = event.height) }
            BmiEvent.OnCalculate -> calculate()
            BmiEvent.OnSave -> saveRecord()
        }
    }

    private fun calculate() {
        val weightStr = uiState.value.weight
        val heightStr = uiState.value.height

        val weight = weightStr.toFloatOrNull()
        val height = heightStr.toFloatOrNull()

        if (weight != null && height != null) {
            // 这里暂用默认单位，实际应从 Settings 获取
            val result = bmiUseCases.calculateBMI(
                weightKg = weight,
                heightCm = height,
                weightUnit = "kg"
            )
            updateState { it.copy(bmi = result.bmi, error = null) }
        } else {
            sendEffect(BmiEffect.ShowError("Please enter valid numbers"))
        }
    }

    private fun saveRecord() {
        val state = uiState.value
        if (state.bmi <= 0f) {
            sendEffect(BmiEffect.ShowError("Calculate BMI first"))
            return
        }

        viewModelScope.launch {
            try {
                val weightValue = state.weight.toFloatOrNull() ?: 0f
                val heightValue = state.height.toFloatOrNull() ?: 0f
                
                val record = BmiRecord(
                    weight = weightValue,
                    height = heightValue,
                    weightUnit = "kg",
                    heightUnit = "cm",
                    gender = 1,
                    age = 25,
                    bmi = state.bmi,
                    bmiType = bmiUseCases.classifyBMI(state.bmi).name,
                    selectedDate = System.currentTimeMillis(),
                    selectedPeriod = "Morning",
                    createdAt = System.currentTimeMillis(),
                    updatedAt = System.currentTimeMillis()
                )
                bmiUseCases.insertRecord(record)
                sendEffect(BmiEffect.OnSaveSuccess)
            } catch (e: Exception) {
                sendEffect(BmiEffect.ShowError(e.message ?: "Failed to save"))
            }
        }
    }
}
