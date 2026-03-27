package com.djyoo.payment_flow.model

enum class PaymentStatus {
    Idle,
    Ready,
    Processing,
    Success,
    Fail,
    Cancelled,
    Timeout
}
