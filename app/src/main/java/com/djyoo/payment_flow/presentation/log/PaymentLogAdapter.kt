package com.djyoo.payment_flow.presentation.log

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.djyoo.payment_flow.R
import com.djyoo.payment_flow.model.PaymentLog
import com.djyoo.payment_flow.presentation.util.TimeFormatter

class PaymentLogAdapter : RecyclerView.Adapter<PaymentLogAdapter.LogViewHolder>() {
    private val items: MutableList<PaymentLog> = mutableListOf()

    fun submitList(newItems: List<PaymentLog>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LogViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_payment_log, parent, false)
        return LogViewHolder(view)
    }

    override fun onBindViewHolder(holder: LogViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    class LogViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val eventText: TextView = itemView.findViewById(R.id.eventText)
        private val timeText: TextView = itemView.findViewById(R.id.logTimeText)
        private val detailText: TextView = itemView.findViewById(R.id.detailText)

        fun bind(item: PaymentLog) {
            eventText.text = item.event
            timeText.text = itemView.context.getString(R.string.time_format, TimeFormatter.format(item.timestamp))
            detailText.text = item.detail.orEmpty()
        }
    }
}
