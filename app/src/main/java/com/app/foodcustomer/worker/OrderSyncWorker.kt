package com.app.foodcustomer.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.app.foodcustomer.data.repository.OrderSyncResult
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

// Executes a queued customer order when a network connection is available
class OrderSyncWorker(appContext: Context, workerParameters: WorkerParameters): CoroutineWorker(appContext, workerParameters) {
    override suspend fun doWork(): Result {
        // Retrieves the local pending order identifier
        val pendingOrderId = inputData.getString(KEY_PENDING_ORDER_ID) ?: return Result.failure()

        // Obtains the Hilt-managed synchronization repository
        val entryPoint = EntryPointAccessors.fromApplication(applicationContext,
            OrderSyncWorkerEntryPoint::class.java)

        val repository = entryPoint.orderSyncRepository()

        // Performs the network operation away from the main thread
        return withContext(Dispatchers.IO) {
            when (repository.synchronizedOrder(pendingOrderId)) {
                // The backend accepted the order
                OrderSyncResult.SUCCESS -> Result.success()

                // WorkManager will retry when the network/server is available
                OrderSyncResult.RETRY -> Result.retry()

                // The backend rejected the request permanently
                OrderSyncResult.PERMANENT_FAILURE -> Result.failure()
            }
        }
    }

    companion object {
        // Input key used to identify the pending order
        const val KEY_PENDING_ORDER_ID = "pending_order_id"
    }

}