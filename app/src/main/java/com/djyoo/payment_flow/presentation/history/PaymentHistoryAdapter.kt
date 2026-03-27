package com.djyoo.payment_flow.presentation.history

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.djyoo.payment_flow.R
import com.djyoo.payment_flow.model.PaymentHistory
import com.djyoo.payment_flow.model.PaymentStatus
import com.djyoo.payment_flow.presentation.util.TimeFormatter

class PaymentHistoryAdapter : RecyclerView.Adapter<PaymentHistoryAdapter.HistoryViewHolder>() {
    private val items: MutableList<PaymentHistory> = mutableListOf()

    fun submitList(newItems: List<PaymentHistory>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HistoryViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_payment_history, parent, false)
        return HistoryViewHolder(view)
    }

    override fun onBindViewHolder(holder: HistoryViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    class HistoryViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val statusText: TextView = itemView.findViewById(R.id.statusText)
        private val amountText: TextView = itemView.findViewById(R.id.amountText)
        private val timeText: TextView = itemView.findViewById(R.id.timeText)

        fun bind(item: PaymentHistory) {
            statusText.text = itemView.context.getString(R.string.status_format, item.status.name)
            val colorRes = when (item.status) {
                PaymentStatus.Success -> R.color.status_success
                PaymentStatus.Fail -> R.color.status_fail
                PaymentStatus.Timeout -> R.color.status_timeout
                PaymentStatus.Cancelled -> R.color.status_cancelled
                PaymentStatus.Processing, PaymentStatus.Ready -> R.color.status_processing
                PaymentStatus.Idle -> R.color.status_cancelled
            }
            statusText.setTextColor(ContextCompat.getColor(itemView.context, colorRes))
            amountText.text = itemView.context.getString(R.string.amount_format, item.amount)
            val displayedTime = item.responseAt ?: item.requestAt
            timeText.text = itemView.context.getString(R.string.time_format, TimeFormatter.format(displayedTime))
        }
    }
}
