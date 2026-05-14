package com.example.demo_3.features.charts.presentation

import androidx.lifecycle.viewModelScope
import com.example.demo_3.core.base.BaseViewModel
import com.example.demo_3.domain.usecase.BmiUseCases
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ChartsViewModel @Inject constructor(
    private val bmiUseCases: BmiUseCases
) : BaseViewModel<ChartsUiState, ChartsEvent, ChartsEffect>(ChartsUiState()) {

    init {
        loadData()
    }

    override fun onEvent(event: ChartsEvent) {
        when (event) {
            is ChartsEvent.OnPeriodSelected -> {
                updateState { it.copy(selectedPeriod = event.period) }
                loadData()
            }
        }
    }

    private fun loadData() {
        viewModelScope.launch {
            updateState { it.copy(isLoading = true) }
            bmiUseCases.getChartData(uiState.value.selectedPeriod.limit)
                .collectLatest { records ->
                    updateState { it.copy(records = records, isLoading = false) }
                }
        }
    }
}
