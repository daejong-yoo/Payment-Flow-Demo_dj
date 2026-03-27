package com.djyoo.payment_flow.domain.usecase

import com.djyoo.payment_flow.data.repository.PaymentRepository
import com.djyoo.payment_flow.model.PaymentHistory
import javax.inject.Inject

class RestoreLastPaymentStateUseCase @Inject constructor(
    private val repository: PaymentRepository
) {
    suspend operator fun invoke(): PaymentHistory? = repository.getLastPayment()
}
