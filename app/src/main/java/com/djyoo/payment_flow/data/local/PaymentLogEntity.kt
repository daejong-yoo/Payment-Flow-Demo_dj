package com.djyoo.payment_flow.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "payment_log")
data class PaymentLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val requestId: String,
    val event: String,
    val timestamp: Long,
    val detail: String? = null
)
