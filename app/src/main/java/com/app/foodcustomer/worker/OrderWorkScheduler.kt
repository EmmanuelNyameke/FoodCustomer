package com.app.foodcustomer.worker

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import java.util.concurrent.TimeUnit

// Schedules pending order synchronization
object OrderWorkScheduler {
    // Schedules one unique synchronization task per pending order
    fun schedule(context: Context, pendingOrderId: String) {
        // Requires an active network connection
        val constraints = Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build()

        // Creates the synchronization request
        val request = OneTimeWorkRequestBuilder<OrderSyncWorker>().setInputData(
            workDataOf(OrderSyncWorker.KEY_PENDING_ORDER_ID to pendingOrderId)
        ).setConstraints(constraints).setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.SECONDS).build()

        // Prevents duplicate worker scheduling for the same local order
        WorkManager.getInstance(context).enqueueUniqueWork(
            "customer_order_$pendingOrderId",
            ExistingWorkPolicy.KEEP,
            request
        )
    }
}