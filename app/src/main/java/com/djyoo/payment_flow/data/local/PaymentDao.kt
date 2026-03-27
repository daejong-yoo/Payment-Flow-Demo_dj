package com.djyoo.payment_flow.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface PaymentDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHistory(entity: PaymentHistoryEntity): Long

    @Update
    suspend fun updateHistory(entity: PaymentHistoryEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(entity: PaymentLogEntity): Long

    @Query("SELECT * FROM payment_history ORDER BY requestAt DESC")
    fun observeHistory(): Flow<List<PaymentHistoryEntity>>

    @Query("SELECT * FROM payment_log ORDER BY timestamp DESC")
    fun observeLogs(): Flow<List<PaymentLogEntity>>

    @Query("SELECT * FROM payment_history ORDER BY requestAt DESC LIMIT 1")
    suspend fun getLatestHistory(): PaymentHistoryEntity?

    @Query("SELECT * FROM payment_history WHERE requestId = :requestId LIMIT 1")
    suspend fun getHistoryByRequestId(requestId: String): PaymentHistoryEntity?
}
