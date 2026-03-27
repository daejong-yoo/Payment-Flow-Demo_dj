package com.djyoo.payment_flow.data.repository

import com.djyoo.payment_flow.data.local.PaymentHistoryEntity
import com.djyoo.payment_flow.data.local.PaymentLocalDataSource
import com.djyoo.payment_flow.data.local.PaymentLogEntity
import com.djyoo.payment_flow.data.remote.FakePaymentRemoteDataSource
import com.djyoo.payment_flow.model.PaymentHistory
import com.djyoo.payment_flow.model.PaymentLog
import com.djyoo.payment_flow.model.PaymentRequest
import com.djyoo.payment_flow.model.PaymentResult
import com.djyoo.payment_flow.model.PaymentStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import timber.log.Timber
import javax.inject.Inject

class PaymentRepositoryImpl @Inject constructor(
    private val remoteDataSource: FakePaymentRemoteDataSource,
    private val localDataSource: PaymentLocalDataSource
) : PaymentRepository {
    override suspend fun requestPayment(request: PaymentRequest, retryCount: Int): PaymentResult {
        val processingRecordId = localDataSource.insertHistory(
            PaymentHistoryEntity(
                requestId = request.requestId,
                amount = request.amount,
                method = request.method,
                status = PaymentStatus.Processing,
                requestAt = request.requestedAt,
                retryCount = retryCount
            )
        )
        localDataSource.insertLog(
            PaymentLogEntity(
                requestId = request.requestId,
                event = "REQUESTED",
                timestamp = request.requestedAt,
                detail = "amount=${request.amount}, method=${request.method}, retry=$retryCount"
            )
        )

        val result = remoteDataSource.requestPayment(request)
        localDataSource.updateHistory(
            PaymentHistoryEntity(
                id = processingRecordId,
                requestId = request.requestId,
                amount = request.amount,
                method = request.method,
                status = result.status,
                requestAt = request.requestedAt,
                responseAt = result.responseAt,
                failureReason = result.failureReason,
                retryCount = retryCount
            )
        )
        localDataSource.insertLog(
            PaymentLogEntity(
                requestId = request.requestId,
                event = "RESULT_${result.status.name}",
                timestamp = result.responseAt,
                detail = result.failureReason
            )
        )
        Timber.d("Payment result requestId=${request.requestId}, status=${result.status}")
        return result
    }

    override fun observePaymentHistory(): Flow<List<PaymentHistory>> =
        localDataSource.observeHistory().map { entities ->
            entities.map { entity ->
                PaymentHistory(
                    id = entity.id,
                    requestId = entity.requestId,
                    amount = entity.amount,
                    method = entity.method,
                    status = entity.status,
                    requestAt = entity.requestAt,
                    responseAt = entity.responseAt,
                    failureReason = entity.failureReason,
                    retryCount = entity.retryCount
                )
            }
        }

    override fun observePaymentLogs(): Flow<List<PaymentLog>> =
        localDataSource.observeLogs().map { entities ->
            entities.map { entity ->
                PaymentLog(
                    id = entity.id,
                    requestId = entity.requestId,
                    event = entity.event,
                    timestamp = entity.timestamp,
                    detail = entity.detail
                )
            }
        }

    override suspend fun getLastPayment(): PaymentHistory? =
        localDataSource.getLatestHistory()?.let { entity ->
            PaymentHistory(
                id = entity.id,
                requestId = entity.requestId,
                amount = entity.amount,
                method = entity.method,
                status = entity.status,
                requestAt = entity.requestAt,
                responseAt = entity.responseAt,
                failureReason = entity.failureReason,
                retryCount = entity.retryCount
            )
        }

    override suspend fun logStateChange(requestId: String, event: String, detail: String?) {
        localDataSource.insertLog(
            PaymentLogEntity(
                requestId = requestId,
                event = event,
                timestamp = System.currentTimeMillis(),
                detail = detail
            )
        )
    }
}
