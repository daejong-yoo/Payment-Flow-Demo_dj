package com.djyoo.payment_flow.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.djyoo.payment_flow.model.PaymentStatus

@Entity(tableName = "payment_history")
data class PaymentHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val requestId: String,
    val amount: Int,
    val method: String,
    val status: PaymentStatus,
    val requestAt: Long,
    val responseAt: Long? = null,
    val failureReason: String? = null,
    val retryCount: Int = 0
)
