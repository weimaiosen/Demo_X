package com.example.demo_3.features.charts.presentation

import com.example.demo_3.domain.model.BmiRecord

data class ChartsUiState(
    val records: List<BmiRecord> = emptyList(),
    val isLoading: Boolean = false,
    val selectedPeriod: ChartPeriod = ChartPeriod.LAST_7_DAYS
)

enum class ChartPeriod(val label: String, val limit: Int) {
    LAST_7_DAYS("7 Days", 7),
    LAST_30_DAYS("30 Days", 30),
    ALL_TIME("All", 100)
}

sealed class ChartsEvent {
    data class OnPeriodSelected(val period: ChartPeriod) : ChartsEvent()
}

sealed class ChartsEffect {
    data class ShowError(val message: String) : ChartsEffect()
}
