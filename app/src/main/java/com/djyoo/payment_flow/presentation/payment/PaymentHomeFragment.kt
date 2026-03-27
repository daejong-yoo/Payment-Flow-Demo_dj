package com.djyoo.payment_flow.presentation.payment

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.RadioGroup
import android.widget.Toast
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.djyoo.payment_flow.R
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class PaymentHomeFragment : Fragment(R.layout.fragment_payment_home) {
    private val viewModel: PaymentViewModel by activityViewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val amountEditText: EditText = view.findViewById(R.id.amountEditText)
        val methodRadioGroup: RadioGroup = view.findViewById(R.id.methodRadioGroup)
        val allowBackCheckBox: CheckBox = view.findViewById(R.id.allowBackCheckBox)
        val requestButton: Button = view.findViewById(R.id.requestPaymentButton)
        val historyButton: Button = view.findViewById(R.id.historyButton)
        val logButton: Button = view.findViewById(R.id.logButton)

        amountEditText.doAfterTextChanged { editable ->
            viewModel.updateAmount(editable?.toString()?.toIntOrNull() ?: 0)
        }
        methodRadioGroup.setOnCheckedChangeListener { _, checkedId ->
            val method = when (checkedId) {
                R.id.qrMethodButton -> "QR_MOCK"
                R.id.cardMethodButton -> "CARD_MOCK"
                else -> "NFC_MOCK"
            }
            viewModel.updateMethod(method)
        }
        allowBackCheckBox.setOnCheckedChangeListener { _, isChecked ->
            viewModel.updateAllowBackDuringProcessing(isChecked)
        }
        requestButton.setOnClickListener { viewModel.requestPayment() }
        historyButton.setOnClickListener {
            findNavController().navigate(R.id.action_home_to_history)
        }
        logButton.setOnClickListener {
            findNavController().navigate(R.id.action_home_to_log)
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.uiState.collect { state ->
                        requestButton.isEnabled = !state.isProcessing
                        allowBackCheckBox.isChecked = state.allowBackDuringProcessing
                    }
                }
                launch {
                    viewModel.uiEvent.collect { event ->
                        when (event) {
                            PaymentUiEvent.NavigateToProcessing -> {
                                findNavController().navigate(R.id.action_home_to_processing)
                            }

                            is PaymentUiEvent.ShowToast -> {
                                Toast.makeText(requireContext(), event.message, Toast.LENGTH_SHORT).show()
                            }

                            else -> Unit
                        }
                    }
                }
            }
        }
    }
}
