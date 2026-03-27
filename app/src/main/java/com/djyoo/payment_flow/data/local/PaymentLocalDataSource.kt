package com.djyoo.payment_flow.data.local

import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class PaymentLocalDataSource @Inject constructor(
    private val paymentDao: PaymentDao
) {
    suspend fun insertHistory(entity: PaymentHistoryEntity): Long = paymentDao.insertHistory(entity)

    suspend fun updateHistory(entity: PaymentHistoryEntity) = paymentDao.updateHistory(entity)

    suspend fun insertLog(entity: PaymentLogEntity): Long = paymentDao.insertLog(entity)

    fun observeHistory(): Flow<List<PaymentHistoryEntity>> = paymentDao.observeHistory()

    fun observeLogs(): Flow<List<PaymentLogEntity>> = paymentDao.observeLogs()

    suspend fun getLatestHistory(): PaymentHistoryEntity? = paymentDao.getLatestHistory()

    suspend fun getHistoryByRequestId(requestId: String): PaymentHistoryEntity? =
        paymentDao.getHistoryByRequestId(requestId)
}
