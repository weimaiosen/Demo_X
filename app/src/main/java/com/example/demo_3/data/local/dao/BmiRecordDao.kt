package com.example.demo_3.data.local.dao

import androidx.room.*
import com.example.demo_3.data.local.entity.BmiRecordEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BmiRecordDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecord(record: BmiRecordEntity): Long

    @Query("SELECT * FROM bmi_records ORDER BY selected_date DESC, selected_period DESC, created_at DESC")
    fun getHistoryList(): Flow<List<BmiRecordEntity>>

    @Update
    suspend fun updateRecord(record: BmiRecordEntity)

    @Query("DELETE FROM bmi_records")
    suspend fun clearAll()

    @Query("SELECT * FROM bmi_records ORDER BY selected_date DESC, selected_period DESC, created_at DESC LIMIT 1")
    fun getLatestRecord(): Flow<BmiRecordEntity?>

    @Delete
    suspend fun deleteRecord(record: BmiRecordEntity)

    @Query("DELETE FROM bmi_records WHERE id = :id")
    suspend fun deleteRecordById(id: Long)

    @Query("SELECT * FROM bmi_records ORDER BY selected_date ASC")
    fun getChartData(): Flow<List<BmiRecordEntity>>
}
