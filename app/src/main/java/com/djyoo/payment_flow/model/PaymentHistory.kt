package com.djyoo.payment_flow.model

data class PaymentHistory(
    val id: Long,
    val requestId: String,
    val amount: Int,
    val method: String,
    val status: PaymentStatus,
    val requestAt: Long,
    val responseAt: Long?,
    val failureReason: String?,
    val retryCount: Int
)
