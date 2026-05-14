package com.example.demo_3.features.history.presentation

import com.example.demo_3.domain.model.BmiRecord

data class HistoryState(
    val records: List<BmiRecord> = emptyList(),
    val isLoading: Boolean = false
)

sealed class HistoryEvent {
    object LoadRecords : HistoryEvent()
    data class DeleteRecord(val id: Long) : HistoryEvent()
}

sealed class HistoryEffect {
    data class ShowError(val message: String) : HistoryEffect()
}
