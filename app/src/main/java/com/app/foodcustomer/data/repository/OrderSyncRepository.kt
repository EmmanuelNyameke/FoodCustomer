package com.app.foodcustomer.data.repository

import com.app.foodcustomer.core.datastore.SessionDataStore
import com.app.foodcustomer.data.local.dao.PendingOrderDao
import com.app.foodcustomer.data.remote.CustomerOrderApi
import com.app.foodcustomer.data.remote.dto.request.PlaceCustomerOrderRequestDto
import com.google.gson.Gson
import kotlinx.coroutines.flow.first
import okio.IOException
import javax.inject.Inject
import javax.inject.Singleton

// Represents the result of synchronizing a queued order
enum class OrderSyncResult {
    SUCCESS, RETRY, PERMANENT_FAILURE
}

// Sends locally queued orders to the backend
@Singleton
class OrderSyncRepository @Inject constructor(
    // Provides access to pending orders stored in Room
    private val pendingOrderDao: PendingOrderDao,
    // Provides the authenticated customer order API
    private val customerOrderApi: CustomerOrderApi,
    // Provides the currently authenticated customer
    private val sessionDataStore: SessionDataStore,
    // Converts the saved JSON request back into its Dto
    private val gson: Gson
) {
    // Synchronizes one queued order
    suspend fun synchronizedOrder(pendingOrderId: String): OrderSyncResult {
        // Retrieves the pending order
        val pendingOrder = pendingOrderDao.getById(pendingOrderId) ?: return OrderSyncResult.SUCCESS

        // Retrieves the currently authenticated session
        val session = sessionDataStore.session.first()

        // Prevents sending one customer's order using another customer's token
        if (session.customerId != pendingOrder.ownerKey) {
            return OrderSyncResult.RETRY
        }

        // Prevents sending requests without an authenticated token
        if (!session.isAuthenticated) {
            return OrderSyncResult.RETRY
        }

        return try {
            // Restores the exact original request, including client request ID
            val request = gson.fromJson(
                pendingOrder.requestJson,
                PlaceCustomerOrderRequestDto::class.java
            )

            // Sends the request to the backend
            customerOrderApi.placeOrder(request)

            // Deletes the local pending record after backend confirmation
            pendingOrderDao.deleteById(pendingOrderId)

            OrderSyncResult.SUCCESS
        } catch (exception: IOException) {
            // Network failures should be retried by the WorkManager
            pendingOrderDao.updateError(pendingOrderId, "Network connection unavailable.")
            OrderSyncResult.RETRY
        } catch (exception: retrofit2.HttpException) {
            // Server errors may be temporary
            if (exception.code() >= 500) {
                pendingOrderDao.updateError(pendingOrderId, "The server is temporarily unavailable.")

                OrderSyncResult.RETRY
            } else {
                // Client errors require attention rather than endless retries
                pendingOrderDao.updateError(
                    pendingOrderId,
                    exception.response()?.errorBody()?.string() ?: "The backend rejected this order."
                )
                OrderSyncResult.PERMANENT_FAILURE
            }
        } catch (exception: Exception) {
            // Records unexpected failures for later inspection
            pendingOrderDao.updateError(
                pendingOrderId,
                exception.message ?: "Unable to synchronize this order."
            )

            OrderSyncResult.PERMANENT_FAILURE
        }
    }
}