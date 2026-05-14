package com.example.demo_3.features.settings.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.demo_3.core.local.pref.DataStoreManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val dataStoreManager: DataStoreManager
) : ViewModel() {

    val unitSystem = dataStoreManager.unitSystem.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        "metric"
    )

    fun updateUnitSystem(unit: String) {
        viewModelScope.launch {
            dataStoreManager.updateUnitSystem(unit)
        }
    }
}
