package com.example.demo_3.features.history.presentation

import androidx.lifecycle.viewModelScope
import com.example.demo_3.core.base.BaseViewModel
import com.example.demo_3.domain.usecase.BmiUseCases
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HistoryViewModel @Inject constructor(
    private val bmiUseCases: BmiUseCases
) : BaseViewModel<HistoryState, HistoryEvent, HistoryEffect>(HistoryState()) {

    init {
        onEvent(HistoryEvent.LoadRecords)
    }

    override fun onEvent(event: HistoryEvent) {
        when (event) {
            is HistoryEvent.LoadRecords -> loadRecords()
            is HistoryEvent.DeleteRecord -> deleteRecord(event.id)
        }
    }

    private fun loadRecords() {
        viewModelScope.launch {
            updateState { it.copy(isLoading = true) }
            // 使用重构后的 getHistoryList()
            bmiUseCases.getHistoryList().collectLatest { records ->
                updateState { it.copy(records = records, isLoading = false) }
            }
        }
    }

    private fun deleteRecord(id: Long) {
        viewModelScope.launch {
            try {
                // 使用 uiState.value 访问当前状态
                uiState.value.records.find { it.id == id }?.let { record ->
                    bmiUseCases.deleteRecord(record)
                }
            } catch (e: Exception) {
                sendEffect(HistoryEffect.ShowError(e.message ?: "Failed to delete"))
            }
        }
    }
}
