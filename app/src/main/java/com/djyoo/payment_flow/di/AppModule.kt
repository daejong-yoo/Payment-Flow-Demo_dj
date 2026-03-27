package com.djyoo.payment_flow.di

import android.content.Context
import androidx.room.Room
import com.djyoo.payment_flow.data.local.PaymentDao
import com.djyoo.payment_flow.data.local.PaymentDatabase
import com.djyoo.payment_flow.data.repository.PaymentRepository
import com.djyoo.payment_flow.data.repository.PaymentRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides
    @Singleton
    fun providePaymentDatabase(
        @ApplicationContext context: Context
    ): PaymentDatabase = Room.databaseBuilder(
        context,
        PaymentDatabase::class.java,
        "payment-demo.db"
    ).build()

    @Provides
    fun providePaymentDao(database: PaymentDatabase): PaymentDao = database.paymentDao()
}

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds
    @Singleton
    abstract fun bindPaymentRepository(impl: PaymentRepositoryImpl): PaymentRepository
}
