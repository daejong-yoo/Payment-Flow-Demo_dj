package com.djyoo.payment_flow.domain.usecase

import com.djyoo.payment_flow.data.repository.PaymentRepository
import com.djyoo.payment_flow.model.PaymentLog
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObservePaymentLogsUseCase @Inject constructor(
    private val repository: PaymentRepository
) {
    operator fun invoke(): Flow<List<PaymentLog>> = repository.observePaymentLogs()
}
