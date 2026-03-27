package com.djyoo.payment_flow.presentation.payment

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.djyoo.payment_flow.data.repository.PaymentRepository
import com.djyoo.payment_flow.domain.usecase.ObservePaymentHistoryUseCase
import com.djyoo.payment_flow.domain.usecase.ObservePaymentLogsUseCase
import com.djyoo.payment_flow.domain.usecase.RequestPaymentUseCase
import com.djyoo.payment_flow.domain.usecase.RestoreLastPaymentStateUseCase
import com.djyoo.payment_flow.domain.usecase.RetryPaymentUseCase
import com.djyoo.payment_flow.model.PaymentErrorType
import com.djyoo.payment_flow.model.PaymentRequest
import com.djyoo.payment_flow.model.PaymentResult
import com.djyoo.payment_flow.model.PaymentStatus
import dagger.hilt.android.lifecycle.HiltViewModel
import java.util.UUID
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class PaymentViewModel @Inject constructor(
    private val requestPaymentUseCase: RequestPaymentUseCase,
    private val retryPaymentUseCase: RetryPaymentUseCase,
    observePaymentHistoryUseCase: ObservePaymentHistoryUseCase,
    observePaymentLogsUseCase: ObservePaymentLogsUseCase,
    private val restoreLastPaymentStateUseCase: RestoreLastPaymentStateUseCase,
    private val repository: PaymentRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(PaymentUiState())
    val uiState: StateFlow<PaymentUiState> = _uiState.asStateFlow()

    private val _uiEvent = MutableSharedFlow<PaymentUiEvent>()
    val uiEvent: SharedFlow<PaymentUiEvent> = _uiEvent.asSharedFlow()

    init {
        viewModelScope.launch {
            observePaymentHistoryUseCase().collect { history ->
                _uiState.update { it.copy(history = history) }
            }
        }
        viewModelScope.launch {
            observePaymentLogsUseCase().collect { logs ->
                _uiState.update { it.copy(logs = logs) }
            }
        }
        restoreLastState()
    }

    private fun restoreLastState() {
        viewModelScope.launch {
            val last = restoreLastPaymentStateUseCase() ?: return@launch
            if (last.status == PaymentStatus.Processing) {
                val interrupted = PaymentResult(
                    requestId = last.requestId,
                    status = PaymentStatus.Fail,
                    responseAt = System.currentTimeMillis(),
                    errorType = PaymentErrorType.Interrupted,
                    failureReason = "APP_RESTART_INTERRUPTED"
                )
                _uiState.update {
                    it.copy(
                        status = PaymentStatus.Fail,
                        isProcessing = false,
                        currentResult = interrupted,
                        message = "앱 재실행으로 처리 중 결제가 중단되었습니다."
                    )
                }
                repository.logStateChange(last.requestId, "RESTORE_INTERRUPTED", interrupted.failureReason)
            } else {
                _uiState.update {
                    it.copy(
                        status = last.status,
                        currentResult = PaymentResult(
                            requestId = last.requestId,
                            status = last.status,
                            responseAt = last.responseAt ?: last.requestAt,
                            failureReason = last.failureReason
                        ),
                        message = "마지막 결제 상태를 복원했습니다."
                    )
                }
            }
        }
    }

    fun updateAmount(amount: Int) {
        _uiState.update { it.copy(selectedAmount = amount, status = PaymentStatus.Ready) }
    }

    fun updateMethod(method: String) {
        _uiState.update { it.copy(selectedMethod = method) }
    }

    fun updateAllowBackDuringProcessing(allow: Boolean) {
        _uiState.update { it.copy(allowBackDuringProcessing = allow) }
    }

    fun requestPayment() {
        val current = _uiState.value
        if (current.isProcessing) {
            viewModelScope.launch { _uiEvent.emit(PaymentUiEvent.ShowToast("이미 처리 중입니다.")) }
            return
        }
        if (current.selectedAmount <= 0) {
            viewModelScope.launch { _uiEvent.emit(PaymentUiEvent.ShowToast("결제 금액을 입력하세요.")) }
            return
        }
        val request = PaymentRequest(
            requestId = UUID.randomUUID().toString(),
            amount = current.selectedAmount,
            method = current.selectedMethod,
            requestedAt = System.currentTimeMillis(),
            allowBackDuringProcessing = current.allowBackDuringProcessing
        )
        executePaymentRequest(request = request, retryCount = 0, isRetry = false)
    }

    fun retryPayment() {
        val failedRequest = _uiState.value.lastFailedRequest
        if (failedRequest == null) {
            viewModelScope.launch { _uiEvent.emit(PaymentUiEvent.ShowToast("재시도할 결제가 없습니다.")) }
            return
        }
        val retryCount = _uiState.value.retryCount + 1
        executePaymentRequest(request = failedRequest, retryCount = retryCount, isRetry = true)
    }

    private fun executePaymentRequest(request: PaymentRequest, retryCount: Int, isRetry: Boolean) {
        _uiState.update {
            it.copy(
                status = PaymentStatus.Processing,
                isProcessing = true,
                currentRequest = request,
                currentResult = null,
                retryCount = retryCount,
                message = null
            )
        }
        viewModelScope.launch {
            _uiEvent.emit(PaymentUiEvent.NavigateToProcessing)
            repository.logStateChange(request.requestId, "STATE_PROCESSING", "retry=$retryCount")
            val result = if (isRetry) {
                retryPaymentUseCase(request = request, retryCount = retryCount)
            } else {
                requestPaymentUseCase(request)
            }
            onPaymentResult(request, result, retryCount)
        }
    }

    private suspend fun onPaymentResult(
        request: PaymentRequest,
        result: PaymentResult,
        retryCount: Int
    ) {
        _uiState.update {
            it.copy(
                status = result.status,
                isProcessing = false,
                currentResult = result,
                lastFailedRequest = if (result.status == PaymentStatus.Fail || result.status == PaymentStatus.Timeout) request else null,
                retryCount = retryCount,
                message = result.failureReason
            )
        }
        repository.logStateChange(
            result.requestId,
            event = "STATE_${result.status.name}",
            detail = result.failureReason
        )
        _uiEvent.emit(PaymentUiEvent.NavigateToResult)
    }

    fun clearMessage() {
        _uiState.update { it.copy(message = null) }
    }

    fun goHome() {
        _uiState.update {
            it.copy(
                status = PaymentStatus.Idle,
                currentRequest = null
            )
        }
        viewModelScope.launch { _uiEvent.emit(PaymentUiEvent.NavigateToHome) }
    }
}
