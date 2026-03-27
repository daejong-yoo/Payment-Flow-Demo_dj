package com.djyoo.payment_flow.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(
    entities = [PaymentHistoryEntity::class, PaymentLogEntity::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(PaymentTypeConverters::class)
abstract class PaymentDatabase : RoomDatabase() {
    abstract fun paymentDao(): PaymentDao
}
