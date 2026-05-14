package com.example.demo_3.data.mapper

import com.example.demo_3.data.local.entity.BmiRecordEntity
import com.example.demo_3.domain.model.BmiRecord

/**
 * 将数据库实体转换为领域模型
 */
fun BmiRecordEntity.toDomainModel(): BmiRecord {
    return BmiRecord(
        id = id,
        weight = weight,
        height = height,
        weightUnit = weightUnit,
        heightUnit = heightUnit,
        gender = gender,
        age = age,
        bmi = bmi,
        bmiType = bmiType,
        selectedDate = selectedDate,
        selectedPeriod = selectedPeriod,
        createdAt = createdAt,
        updatedAt = updatedAt
    )
}

/**
 * 将领域模型转换为数据库实体
 */
fun BmiRecord.toEntity(): BmiRecordEntity {
    return BmiRecordEntity(
        id = id,
        weight = weight,
        height = height,
        weightUnit = weightUnit,
        heightUnit = heightUnit,
        gender = gender,
        age = age,
        bmi = bmi,
        bmiType = bmiType,
        selectedDate = selectedDate,
        selectedPeriod = selectedPeriod,
        createdAt = createdAt,
        updatedAt = updatedAt
    )
}
