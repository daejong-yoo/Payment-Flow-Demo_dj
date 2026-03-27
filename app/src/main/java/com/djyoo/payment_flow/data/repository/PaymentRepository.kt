package com.djyoo.payment_flow.data.repository

import com.djyoo.payment_flow.model.PaymentHistory
import com.djyoo.payment_flow.model.PaymentLog
import com.djyoo.payment_flow.model.PaymentRequest
import com.djyoo.payment_flow.model.PaymentResult
import kotlinx.coroutines.flow.Flow

interface PaymentRepository {
    suspend fun requestPayment(request: PaymentRequest, retryCount: Int = 0): PaymentResult
    fun observePaymentHistory(): Flow<List<PaymentHistory>>
    fun observePaymentLogs(): Flow<List<PaymentLog>>
    suspend fun getLastPayment(): PaymentHistory?
    suspend fun logStateChange(requestId: String, event: String, detail: String? = null)
}
