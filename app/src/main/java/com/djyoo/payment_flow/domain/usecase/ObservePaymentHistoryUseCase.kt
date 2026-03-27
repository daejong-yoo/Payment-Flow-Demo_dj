package com.djyoo.payment_flow.domain.usecase

import com.djyoo.payment_flow.data.repository.PaymentRepository
import com.djyoo.payment_flow.model.PaymentHistory
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObservePaymentHistoryUseCase @Inject constructor(
    private val repository: PaymentRepository
) {
    operator fun invoke(): Flow<List<PaymentHistory>> = repository.observePaymentHistory()
}
