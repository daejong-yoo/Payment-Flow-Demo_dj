package com.djyoo.payment_flow.model

data class PaymentResult(
    val requestId: String,
    val status: PaymentStatus,
    val responseAt: Long,
    val errorType: PaymentErrorType? = null,
    val failureReason: String? = null
)
