package com.djyoo.payment_flow.presentation.log

import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.djyoo.payment_flow.R
import com.djyoo.payment_flow.presentation.payment.PaymentViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class LogFragment : Fragment(R.layout.fragment_log) {
    private val viewModel: PaymentViewModel by activityViewModels()
    private val adapter = PaymentLogAdapter()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val recyclerView: RecyclerView = view.findViewById(R.id.logRecyclerView)
        val emptyText: TextView = view.findViewById(R.id.emptyLogText)
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = adapter

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    adapter.submitList(state.logs)
                    emptyText.visibility = if (state.logs.isEmpty()) View.VISIBLE else View.GONE
                }
            }
        }
    }
}
