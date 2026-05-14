package com.example.demo_3.data.local.dao

import androidx.room.*
import com.example.demo_3.data.local.entity.BmiRecordEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BmiRecordDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecord(record: BmiRecordEntity)

    @Update
    suspend fun updateRecord(record: BmiRecordEntity)

    @Delete
    suspend fun deleteRecord(record: BmiRecordEntity)

    @Query("SELECT * FROM bmi_records ORDER BY selected_date DESC LIMIT 1")
    fun getLatestRecord(): Flow<BmiRecordEntity?>

    @Query("SELECT * FROM bmi_records ORDER BY selected_date DESC")
    fun getHistoryList(): Flow<List<BmiRecordEntity>>

    @Query("SELECT * FROM bmi_records ORDER BY selected_date ASC")
    fun getChartData(): Flow<List<BmiRecordEntity>>

    @Query("DELETE FROM bmi_records")
    suspend fun clearAll()
}
