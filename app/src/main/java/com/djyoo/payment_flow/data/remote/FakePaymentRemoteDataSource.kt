package com.djyoo.payment_flow.data.remote

import com.djyoo.payment_flow.model.PaymentErrorType
import com.djyoo.payment_flow.model.PaymentRequest
import com.djyoo.payment_flow.model.PaymentResult
import com.djyoo.payment_flow.model.PaymentStatus
import kotlinx.coroutines.delay
import javax.inject.Inject
import kotlin.random.Random

class FakePaymentRemoteDataSource @Inject constructor() {
    suspend fun requestPayment(request: PaymentRequest): PaymentResult {
        delay(1800L)
        return when (Random.nextInt(from = 0, until = 100)) {
            in 0..44 -> PaymentResult(
                requestId = request.requestId,
                status = PaymentStatus.Success,
                responseAt = System.currentTimeMillis()
            )

            in 45..59 -> PaymentResult(
                requestId = request.requestId,
                status = PaymentStatus.Fail,
                responseAt = System.currentTimeMillis(),
                errorType = PaymentErrorType.ServerError,
                failureReason = "SERVER_ERROR"
            )

            in 60..72 -> PaymentResult(
                requestId = request.requestId,
                status = PaymentStatus.Cancelled,
                responseAt = System.currentTimeMillis(),
                failureReason = "USER_CANCELLED"
            )

            in 73..85 -> PaymentResult(
                requestId = request.requestId,
                status = PaymentStatus.Timeout,
                responseAt = System.currentTimeMillis(),
                errorType = PaymentErrorType.Timeout,
                failureReason = "REQUEST_TIMEOUT"
            )

            in 86..94 -> PaymentResult(
                requestId = request.requestId,
                status = PaymentStatus.Fail,
                responseAt = System.currentTimeMillis(),
                errorType = PaymentErrorType.NetworkDisconnected,
                failureReason = "NETWORK_DISCONNECTED"
            )

            else -> PaymentResult(
                requestId = request.requestId,
                status = PaymentStatus.Fail,
                responseAt = System.currentTimeMillis(),
                errorType = PaymentErrorType.UnknownError,
                failureReason = "UNKNOWN_ERROR"
            )
        }
    }
}
