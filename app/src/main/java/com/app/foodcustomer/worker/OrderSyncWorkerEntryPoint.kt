package com.app.foodcustomer.worker

import com.app.foodcustomer.data.repository.OrderSyncRepository
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

// Allows WorkManager workers to access Hilt-managed dependencies
@EntryPoint
@InstallIn(SingletonComponent::class)
interface OrderSyncWorkerEntryPoint {
    // Provides the repository responsible for order synchronization
    fun orderSyncRepository(): OrderSyncRepository
}