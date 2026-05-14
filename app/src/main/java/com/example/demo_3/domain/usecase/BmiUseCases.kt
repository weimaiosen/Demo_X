package com.example.demo_3.domain.usecase

import com.example.demo_3.domain.model.BmiRecord
import com.example.demo_3.domain.repository.BmiRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 * 聚合所有 BMI 相关的 UseCase
 * 使用 @Inject constructor 让 Hilt 自动接管，消除 Module 中的冗余代码
 */
data class BmiUseCases @Inject constructor(
    val calculateBMI: CalculateBMIUseCase,
    val calculateHealthyWeightRange: CalculateHealthyWeightRangeUseCase,
    val getHistoryList: GetHistoryListUseCase,
    val getLatestRecord: GetLatestRecordUseCase,
    val getChartData: GetChartDataUseCase,
    val insertRecord: InsertRecordUseCase,
    val deleteRecord: DeleteRecordUseCase,
    val classifyBMI: ClassifyBMIUseCase,
    val convertWeight: ConvertWeightUseCase,
    val convertHeight: ConvertHeightUseCase
)

class GetHistoryListUseCase @Inject constructor(
    private val repository: BmiRepository
) {
    operator fun invoke(): Flow<List<BmiRecord>> = repository.getHistoryList()
}

class GetLatestRecordUseCase @Inject constructor(
    private val repository: BmiRepository
) {
    operator fun invoke(): Flow<BmiRecord?> = repository.getLatestRecord()
}

class GetChartDataUseCase @Inject constructor(
    private val repository: BmiRepository
) {
    operator fun invoke(limit: Int): Flow<List<BmiRecord>> = repository.getChartData(limit)
}

class InsertRecordUseCase @Inject constructor(
    private val repository: BmiRepository
) {
    suspend operator fun invoke(record: BmiRecord) = repository.insertRecord(record)
}

class DeleteRecordUseCase @Inject constructor(
    private val repository: BmiRepository
) {
    suspend operator fun invoke(record: BmiRecord) = repository.deleteRecord(record)
}
