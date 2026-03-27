package com.djyoo.payment_flow.model

enum class PaymentErrorType {
    Timeout,
    NetworkDisconnected,
    ServerError,
    UnknownError,
    Interrupted
}
