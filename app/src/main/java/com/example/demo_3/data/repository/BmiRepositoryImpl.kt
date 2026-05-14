package com.example.demo_3.data.repository

import com.example.demo_3.data.local.dao.BmiRecordDao
import com.example.demo_3.data.mapper.toDomainModel
import com.example.demo_3.data.mapper.toEntity
import com.example.demo_3.domain.model.BmiRecord
import com.example.demo_3.domain.repository.BmiRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class BmiRepositoryImpl @Inject constructor(
    private val dao: BmiRecordDao
) : BmiRepository {

    override fun getHistoryList(): Flow<List<BmiRecord>> {
        return dao.getHistoryList().map { entities ->
            entities.map { it.toDomainModel() }
        }
    }

    override fun getLatestRecord(): Flow<BmiRecord?> {
        return dao.getLatestRecord().map { it?.toDomainModel() }
    }

    override fun getChartData(limit: Int): Flow<List<BmiRecord>> {
        // 在此处可以对 limit 进行逻辑处理，如果需要的话
        return dao.getChartData().map { entities ->
            entities.takeLast(limit).map { it.toDomainModel() }
        }
    }

    override suspend fun insertRecord(record: BmiRecord) {
        dao.insertRecord(record.toEntity())
    }

    override suspend fun updateRecord(record: BmiRecord) {
        dao.updateRecord(record.toEntity())
    }

    override suspend fun deleteRecord(record: BmiRecord) {
        dao.deleteRecord(record.toEntity())
    }

    override suspend fun clearAll() {
        dao.clearAll()
    }
}
