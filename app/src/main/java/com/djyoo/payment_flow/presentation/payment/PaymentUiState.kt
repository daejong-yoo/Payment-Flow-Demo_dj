package com.djyoo.payment_flow.presentation.payment

import com.djyoo.payment_flow.model.PaymentHistory
import com.djyoo.payment_flow.model.PaymentLog
import com.djyoo.payment_flow.model.PaymentRequest
import com.djyoo.payment_flow.model.PaymentResult
import com.djyoo.payment_flow.model.PaymentStatus

data class PaymentUiState(
    val status: PaymentStatus = PaymentStatus.Idle,
    val isProcessing: Boolean = false,
    val selectedAmount: Int = 0,
    val selectedMethod: String = "NFC_MOCK",
    val currentRequest: PaymentRequest? = null,
    val currentResult: PaymentResult? = null,
    val lastFailedRequest: PaymentRequest? = null,
    val retryCount: Int = 0,
    val allowBackDuringProcessing: Boolean = false,
    val history: List<PaymentHistory> = emptyList(),
    val logs: List<PaymentLog> = emptyList(),
    val message: String? = null
)
