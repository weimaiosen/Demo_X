package com.example.demo_3.domain.repository

import com.example.demo_3.domain.model.BmiRecord
import kotlinx.coroutines.flow.Flow

/**
 * 领域层接口，定义数据访问契约
 */
interface BmiRepository {
    fun getHistoryList(): Flow<List<BmiRecord>>
    fun getLatestRecord(): Flow<BmiRecord?>
    fun getChartData(limit: Int): Flow<List<BmiRecord>>
    
    suspend fun insertRecord(record: BmiRecord)
    suspend fun updateRecord(record: BmiRecord)
    suspend fun deleteRecord(record: BmiRecord)
    suspend fun clearAll()
}
