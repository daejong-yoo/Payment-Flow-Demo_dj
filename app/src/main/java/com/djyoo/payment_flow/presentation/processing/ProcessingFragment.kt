package com.djyoo.payment_flow.presentation.processing

import android.os.Bundle
import android.view.View
import android.view.animation.AnimationUtils
import android.widget.TextView
import androidx.activity.OnBackPressedCallback
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.NavOptions
import androidx.navigation.fragment.findNavController
import com.djyoo.payment_flow.R
import com.djyoo.payment_flow.presentation.payment.PaymentUiEvent
import com.djyoo.payment_flow.presentation.payment.PaymentViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class ProcessingFragment : Fragment(R.layout.fragment_processing) {
    private val viewModel: PaymentViewModel by activityViewModels()
    private lateinit var backCallback: OnBackPressedCallback

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val processingTitle: TextView = view.findViewById(R.id.processingTitle)
        processingTitle.startAnimation(AnimationUtils.loadAnimation(requireContext(), R.anim.pulse_soft))

        backCallback = object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() = Unit
        }
        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner, backCallback)

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.uiState.collect { state ->
                        backCallback.isEnabled = !state.allowBackDuringProcessing
                    }
                }
                launch {
                    viewModel.uiEvent.collect { event ->
                        if (event == PaymentUiEvent.NavigateToResult &&
                            findNavController().currentDestination?.id == R.id.processingFragment
                        ) {
                            findNavController().navigate(
                                R.id.action_processing_to_result,
                                null,
                                NavOptions.Builder()
                                    .setPopUpTo(R.id.processingFragment, true)
                                    .build()
                            )
                        }
                    }
                }
            }
        }
    }
}
