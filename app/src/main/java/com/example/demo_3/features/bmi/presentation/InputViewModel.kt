package com.example.demo_3.features.bmi.presentation

import androidx.lifecycle.viewModelScope
import com.example.demo_3.core.base.BaseViewModel
import com.example.demo_3.core.common.BmiCalculatorUtils
import com.example.demo_3.core.local.pref.DataStoreManager
import com.example.demo_3.domain.model.BmiRecord
import com.example.demo_3.domain.usecase.BmiUseCases
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class InputViewModel @Inject constructor(
    private val bmiUseCases: BmiUseCases,
    private val dataStoreManager: DataStoreManager
) : BaseViewModel<InputUiState, InputEvent, InputEffect>(InputUiState()) {

    init {
        checkUserStatus()
        observeUnitPreference()
        setDefaultPeriod()
    }

    private fun checkUserStatus() {
        viewModelScope.launch {
            val history = bmiUseCases.getHistoryList().first()
            updateState { it.copy(isOldUser = history.isNotEmpty()) }
        }
    }

    private fun observeUnitPreference() {
        viewModelScope.launch {
            dataStoreManager.unitSystem.collect { unit ->
                val isImperial = unit == "imperial"
                val newWeightUnit = if (isImperial) "lb" else "kg"
                val newHeightUnit = if (isImperial) "ft" else "cm"
                
                if (newWeightUnit != uiState.value.weightUnit || newHeightUnit != uiState.value.heightUnit) {
                    handleUnitSystemToggle(newWeightUnit, newHeightUnit)
                }
            }
        }
    }

    private fun setDefaultPeriod() {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        val period = when (hour) {
            in 8..13 -> "Morning"
            in 14..18 -> "Afternoon"
            in 19..22 -> "Evening"
            else -> "Night"
        }
        updateState { it.copy(selectedPeriod = period) }
    }

    override fun onEvent(event: InputEvent) {
        when (event) {
            is InputEvent.OnWeightChange -> handleWeightChange(event.value)
            is InputEvent.OnWeightUnitToggle -> {} // Controlled by DataStore now
            is InputEvent.OnHeightChange -> handleHeightChange(event.value)
            is InputEvent.OnHeightFtChange -> handleHeightFtChange(event.value)
            is InputEvent.OnHeightInChange -> handleHeightInChange(event.value)
            is InputEvent.OnHeightUnitToggle -> {} // Controlled by DataStore now
            is InputEvent.OnAgeChange -> updateState { it.copy(age = event.age) }
            is InputEvent.OnGenderChange -> updateState { it.copy(gender = event.gender) }
            is InputEvent.OnDateChange -> handleDateChange(event.date)
            is InputEvent.OnPeriodChange -> updateState { it.copy(selectedPeriod = event.period) }
            InputEvent.OnCalculate -> calculateBmi()
            InputEvent.OnSave -> saveRecord()
            InputEvent.OnWeightBlur -> validateWeight()
            InputEvent.OnHeightBlur -> validateHeight()
        }
    }

    private fun handleWeightChange(value: String) {
        val filtered = value.filter { it.isDigit() || it == '.' }
        if (filtered.count { it == '.' } > 1) return
        if (filtered.length > 6) return
        updateState { it.copy(weightDisplay = filtered, isWeightModified = true) }
    }

    private fun handleHeightChange(value: String) {
        val filtered = value.filter { it.isDigit() || it == '.' }
        if (filtered.count { it == '.' } > 1) return
        if (filtered.length > 5) return
        updateState { it.copy(heightDisplay = filtered, isHeightModified = true) }
    }

    private fun handleHeightFtChange(value: String) {
        val filtered = value.filter { it.isDigit() }
        if (filtered.length > 1) return
        updateState { it.copy(heightFtDisplay = filtered, isHeightModified = true) }
    }

    private fun handleHeightInChange(value: String) {
        val filtered = value.filter { it.isDigit() || it == '.' }
        if (filtered.count { it == '.' } > 1) return
        if (filtered.length > 2) return
        updateState { it.copy(heightInDisplay = filtered, isHeightModified = true) }
    }

    private fun handleUnitSystemToggle(weightUnit: String, heightUnit: String) {
        val state = uiState.value
        
        val nextWeightKg: Float
        val nextWeightDisplay: String
        
        if (!state.isWeightModified) {
            nextWeightKg = if (weightUnit == "kg") 65f else BmiCalculatorUtils.lbToKg(140f)
            nextWeightDisplay = if (weightUnit == "kg") "65.00" else "140.00"
        } else {
            // Convert current precise value
            nextWeightKg = state.weightKg
            nextWeightDisplay = if (weightUnit == "kg") {
                BmiCalculatorUtils.formatWeight(nextWeightKg)
            } else {
                BmiCalculatorUtils.formatWeight(BmiCalculatorUtils.kgToLb(nextWeightKg))
            }
        }

        val nextHeightCm: Float
        val nextHeightDisplay: String
        val nextFt: String
        val nextIn: String

        if (!state.isHeightModified) {
            nextHeightCm = if (heightUnit == "cm") 170.0f else BmiCalculatorUtils.ftInToCm(5, 7f)
            nextHeightDisplay = "170.0"
            nextFt = "5"
            nextIn = "7"
        } else {
            nextHeightCm = state.heightCm
            nextHeightDisplay = BmiCalculatorUtils.formatHeightCm(nextHeightCm)
            val (ft, inch) = BmiCalculatorUtils.cmToFtIn(nextHeightCm)
            nextFt = ft.toString()
            nextIn = String.format(Locale.US, "%.0f", inch)
        }

        updateState { it.copy(
            weightUnit = weightUnit,
            heightUnit = heightUnit,
            weightKg = nextWeightKg,
            weightDisplay = nextWeightDisplay,
            heightCm = nextHeightCm,
            heightDisplay = nextHeightDisplay,
            heightFtDisplay = nextFt,
            heightInDisplay = nextIn
        ) }
    }

    private fun validateWeight() {
        val state = uiState.value
        val value = state.weightDisplay.toFloatOrNull() ?: 0f
        
        if (state.weightUnit == "kg") {
            if (value < 1f || value > 250f) {
                val corrected = value.coerceIn(1f, 250f)
                updateState { it.copy(weightDisplay = BmiCalculatorUtils.formatWeight(corrected), weightKg = corrected) }
                sendEffect(InputEffect.ShowToast("Weight range: 1 - 250 kg"))
            } else {
                updateState { it.copy(weightKg = value) }
            }
        } else {
            if (value < 2f || value > 551f) {
                val corrected = value.coerceIn(2f, 551f)
                updateState { it.copy(weightDisplay = BmiCalculatorUtils.formatWeight(corrected), weightKg = BmiCalculatorUtils.lbToKg(corrected)) }
                sendEffect(InputEffect.ShowToast("Weight range: 2 - 551 lb"))
            } else {
                updateState { it.copy(weightKg = BmiCalculatorUtils.lbToKg(value)) }
            }
        }
    }

    private fun validateHeight() {
        val state = uiState.value
        if (state.heightUnit == "cm") {
            val value = state.heightDisplay.toFloatOrNull() ?: 0f
            if (value < 1f || value > 250f) {
                val corrected = value.coerceIn(1f, 250f)
                updateState { it.copy(heightDisplay = BmiCalculatorUtils.formatHeightCm(corrected), heightCm = corrected) }
                sendEffect(InputEffect.ShowToast("Height range: 1 - 250 cm"))
            } else {
                updateState { it.copy(heightCm = value) }
            }
        } else {
            var ft = state.heightFtDisplay.toIntOrNull() ?: 0
            var inch = state.heightInDisplay.toFloatOrNull() ?: 0f
            
            var modified = false
            if (ft < 1 || ft > 8) {
                ft = ft.coerceIn(1, 8)
                modified = true
            }
            if (inch < 0f || inch >= 12f) {
                inch = inch.coerceIn(0f, 11f)
                modified = true
            }
            
            if (modified) {
                updateState { it.copy(heightFtDisplay = ft.toString(), heightInDisplay = String.format(Locale.US, "%.0f", inch)) }
                sendEffect(InputEffect.ShowToast("Height range: 1'0\" - 8'11\""))
            }
            updateState { it.copy(heightCm = BmiCalculatorUtils.ftInToCm(ft, inch)) }
        }
    }

    private fun handleDateChange(date: Long) {
        val today = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 23)
            set(Calendar.MINUTE, 59)
            set(Calendar.SECOND, 59)
        }.timeInMillis
        
        if (date > today) {
            sendEffect(InputEffect.ShowToast("Please select a date that is earlier than today"))
        } else {
            updateState { it.copy(selectedDate = date) }
        }
    }

    private fun calculateBmi() {
        validateWeight()
        validateHeight()
        
        val state = uiState.value
        val result = if (state.heightUnit == "ft") {
             val ft = state.heightFtDisplay.toIntOrNull() ?: 5
             val inch = state.heightInDisplay.toFloatOrNull() ?: 7f
             val weightLb = if (state.weightUnit == "lb") state.weightDisplay.toFloatOrNull() ?: 140f else BmiCalculatorUtils.kgToLb(state.weightKg)
             
             val bmi = BmiCalculatorUtils.calculateBmiImperial(weightLb, ft, inch)
             bmiUseCases.calculateBMI(state.weightKg, state.heightCm, state.weightUnit)
        } else {
             bmiUseCases.calculateBMI(state.weightKg, state.heightCm, state.weightUnit)
        }

        updateState { it.copy(bmiResult = result) }
        sendEffect(InputEffect.OnCalculateSuccess)
    }

    private fun saveRecord() {
        val state = uiState.value
        val result = state.bmiResult ?: return

        viewModelScope.launch {
            try {
                val record = BmiRecord(
                    weight = if (state.weightUnit == "kg") state.weightKg else state.weightDisplay.toFloat(),
                    height = if (state.heightUnit == "cm") state.heightCm else state.heightFtDisplay.toFloat(), // This logic might need refinement for ft-in storage
                    weightUnit = state.weightUnit,
                    heightUnit = state.heightUnit,
                    gender = state.gender,
                    age = state.age,
                    bmi = result.bmi,
                    bmiType = result.category.name,
                    selectedDate = state.selectedDate,
                    selectedPeriod = state.selectedPeriod,
                    createdAt = System.currentTimeMillis(),
                    updatedAt = System.currentTimeMillis()
                )
                bmiUseCases.insertRecord(record)
                updateState { it.copy(isOldUser = true) }
                sendEffect(InputEffect.OnSaveSuccess)
                sendEffect(InputEffect.ShowToast("Record saved successfully"))
            } catch (e: Exception) {
                sendEffect(InputEffect.ShowToast("Error: ${e.message}"))
            }
        }
    }
}
