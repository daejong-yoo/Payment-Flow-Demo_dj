package com.djyoo.payment_flow.domain.usecase

import com.djyoo.payment_flow.data.repository.PaymentRepository
import com.djyoo.payment_flow.model.PaymentRequest
import com.djyoo.payment_flow.model.PaymentResult
import javax.inject.Inject

class RequestPaymentUseCase @Inject constructor(
    private val repository: PaymentRepository
) {
    suspend operator fun invoke(request: PaymentRequest): PaymentResult {
        return repository.requestPayment(request = request, retryCount = 0)
    }
}
