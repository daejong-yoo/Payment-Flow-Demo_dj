package com.djyoo.payment_flow.model

data class PaymentLog(
    val id: Long,
    val requestId: String,
    val event: String,
    val timestamp: Long,
    val detail: String?
)
