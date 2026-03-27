package com.djyoo.payment_flow.presentation.payment

sealed interface PaymentUiEvent {
    data object NavigateToProcessing : PaymentUiEvent
    data object NavigateToResult : PaymentUiEvent
    data object NavigateToHome : PaymentUiEvent
    data class ShowToast(val message: String) : PaymentUiEvent
}
