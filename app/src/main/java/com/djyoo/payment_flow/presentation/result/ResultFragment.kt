package com.djyoo.payment_flow.presentation.result

import android.os.Bundle
import android.view.View
import android.view.animation.AnimationUtils
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.djyoo.payment_flow.R
import com.djyoo.payment_flow.model.PaymentStatus
import com.djyoo.payment_flow.presentation.payment.PaymentViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class ResultFragment : Fragment(R.layout.fragment_result) {
    private val viewModel: PaymentViewModel by activityViewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val resultStatusText: TextView = view.findViewById(R.id.resultStatusText)
        val resultMessageText: TextView = view.findViewById(R.id.resultMessageText)
        val resultStatusIcon: ImageView = view.findViewById(R.id.resultStatusIcon)
        val retryButton: Button = view.findViewById(R.id.retryButton)
        val homeButton: Button = view.findViewById(R.id.homeButton)
        val logButton: Button = view.findViewById(R.id.resultLogButton)

        retryButton.setOnClickListener {
            viewModel.retryPayment()
            findNavController().navigate(R.id.action_result_to_processing)
        }
        homeButton.setOnClickListener {
            viewModel.goHome()
            findNavController().navigate(R.id.action_result_to_home)
        }
        logButton.setOnClickListener {
            findNavController().navigate(R.id.action_result_to_log)
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    val status = state.currentResult?.status ?: PaymentStatus.Idle
                    val (label, colorRes, iconRes) = statusUi(status)
                    resultStatusText.text = getString(R.string.status_format, label)
                    resultStatusText.setTextColor(ContextCompat.getColor(requireContext(), colorRes))
                    resultStatusIcon.setImageResource(iconRes)
                    resultStatusIcon.setColorFilter(ContextCompat.getColor(requireContext(), colorRes))
                    resultStatusIcon.startAnimation(
                        AnimationUtils.loadAnimation(requireContext(), R.anim.result_pop)
                    )
                    resultMessageText.text = state.currentResult?.failureReason
                        ?: if (status == PaymentStatus.Success) "결제가 승인되었습니다." else ""
                    retryButton.isEnabled = status == PaymentStatus.Fail || status == PaymentStatus.Timeout
                }
            }
        }
    }

    private fun statusUi(status: PaymentStatus): Triple<String, Int, Int> {
        return when (status) {
            PaymentStatus.Success -> Triple("승인", R.color.status_success, android.R.drawable.checkbox_on_background)
            PaymentStatus.Fail -> Triple("실패", R.color.status_fail, android.R.drawable.ic_delete)
            PaymentStatus.Cancelled -> Triple("취소", R.color.status_cancelled, android.R.drawable.ic_menu_close_clear_cancel)
            PaymentStatus.Timeout -> Triple("타임아웃", R.color.status_timeout, android.R.drawable.ic_dialog_alert)
            PaymentStatus.Processing -> Triple("처리중", R.color.status_processing, android.R.drawable.ic_popup_sync)
            PaymentStatus.Ready -> Triple("준비", R.color.status_processing, android.R.drawable.ic_media_play)
            PaymentStatus.Idle -> Triple("대기", R.color.status_cancelled, android.R.drawable.ic_dialog_info)
        }
    }
}
