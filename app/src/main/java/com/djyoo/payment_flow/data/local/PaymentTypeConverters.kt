package com.djyoo.payment_flow.data.local

import androidx.room.TypeConverter
import com.djyoo.payment_flow.model.PaymentStatus

class PaymentTypeConverters {
    @TypeConverter
    fun fromPaymentStatus(status: PaymentStatus): String = status.name

    @TypeConverter
    fun toPaymentStatus(value: String): PaymentStatus = PaymentStatus.valueOf(value)
}
