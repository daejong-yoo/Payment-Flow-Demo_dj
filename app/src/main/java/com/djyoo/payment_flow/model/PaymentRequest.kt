package com.djyoo.payment_flow.model

data class PaymentRequest(
    val requestId: String,
    val amount: Int,
    val method: String,
    val requestedAt: Long,
    val allowBackDuringProcessing: Boolean
)
