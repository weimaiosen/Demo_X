package com.example.demo_3.features.history.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.demo_3.data.local.dao.BmiRecordDao
import com.example.demo_3.data.local.entity.BmiRecordEntity
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HistoryViewModel @Inject constructor(
    private val dao: BmiRecordDao
) : ViewModel() {

    val records: StateFlow<List<BmiRecordEntity>> = dao.getHistoryList()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun deleteRecord(record: BmiRecordEntity) {
        viewModelScope.launch {
            dao.deleteRecord(record)
        }
    }
}
