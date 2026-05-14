package com.example.demo_3.features.charts.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.demo_3.data.local.dao.BmiRecordDao
import com.example.demo_3.data.local.entity.BmiRecordEntity
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class StatisticsViewModel @Inject constructor(
    private val dao: BmiRecordDao
) : ViewModel() {

    private val _period = MutableStateFlow(ChartPeriod.LAST_7_DAYS)
    val period: StateFlow<ChartPeriod> = _period

    val records: StateFlow<List<BmiRecordEntity>> = dao.getHistoryList()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun setPeriod(period: ChartPeriod) {
        _period.value = period
    }
}
