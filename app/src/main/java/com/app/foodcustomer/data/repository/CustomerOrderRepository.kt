package com.app.foodcustomer.data.repository

import android.content.Context
import androidx.room.withTransaction
import com.app.foodcustomer.core.datastore.SessionDataStore
import com.app.foodcustomer.data.local.dao.CartDao
import com.app.foodcustomer.data.local.dao.PendingOrderDao
import com.app.foodcustomer.data.local.database.FoodCustomerDatabase
import com.app.foodcustomer.data.local.entity.PendingOrderEntity
import com.app.foodcustomer.data.remote.CustomerOrderApi
import com.app.foodcustomer.data.remote.dto.request.PlaceCustomerOrderItemRequestDto
import com.app.foodcustomer.data.remote.dto.request.PlaceCustomerOrderRequestDto
import com.app.foodcustomer.data.remote.dto.response.OrderResponseDto
import com.app.foodcustomer.worker.OrderWorkScheduler
import com.google.gson.Gson
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

// Coordinates checkout, local order storage and backend order operations
@Singleton
class CustomerOrderRepository @Inject constructor(
    // Provides the local Room database and transaction support
    private val database: FoodCustomerDatabase,

    // Provides cart database operations
    private val cartDao: CartDao,

    // Provides pending order database operations
    private val pendingOrderDao: PendingOrderDao,

    // Provides the currently authenticated customer
    private val sessionDataStore: SessionDataStore,

    // Provides customer order API operations
    private val customerOrderApi: CustomerOrderApi,

    // Serialize the complete request for offline storage
    private val gson: Gson,

    // Provides application context for work manager
    @dagger.hilt.android.qualifiers.ApplicationContext
    private val context: Context
) {
    // Observes queued orders belonging to the authenticated customer
    fun observePendingOrders(): Flow<List<PendingOrderEntity>> {
        return flow {
            val session = sessionDataStore.session.first()
            if (session.customerId.isBlank()) {
                emit(emptyList())
            } else {
                pendingOrderDao.observePendingOrders(session.customerId).collect { orders -> emit(orders) }
            }
        }
    }

    // Retrieves the current customer's order history from the Backend
    suspend fun getOrderHistory(): List<OrderResponseDto> {
        return customerOrderApi.getOrders()
    }

    // Retrieves one order from backend
    suspend fun getOrder(orderPublicId: String): OrderResponseDto {
        return customerOrderApi.getOrder(orderPublicId)
    }

    // Saves the checkout request locally and schedules synchronization
    suspend fun submitOrder(deliveryAddress: String, contactPhone: String, customerNote: String?): String {
        // Retrieves the authenticated customer
        val session = sessionDataStore.session.first()

        // Requires a valid authenticated customer
        require(session.isAuthenticated && session.customerId.isNotBlank()) {
            "Your session has expired. Please log in again."
        }

        // Validates the delivery address
        require(deliveryAddress.isNotBlank()) {
            "Enter your delivery address."
        }

        require(deliveryAddress.length <= 1000) {
            "Your delivery address is too long."
        }

        // Validates the contact phone number
        require(contactPhone.isNotBlank()) {
            "Enter your contact phone number."
        }

        require(contactPhone.length <= 32) {
            "Your contact phone number is too long."
        }

        // Validates the optional customer note
        require((customerNote?.length ?: 0) <= 500) {
            "Your order note must not exceed 500 characters."
        }

        // Retrieves the customer's current cart
        val cartItems = cartDao.getCartItems(session.customerId)

        // Prevents checkout with an empty cart
        require(cartItems.isNotEmpty()) {
            "Your cart is empty."
        }

        // Retrieves the restaurant associated with the cart
        val restaurantId = cartItems.first().restaurantId

        // Ensures all cart items belong to one restaurant
        require(cartItems.all { it.restaurantId == restaurantId }) {
            "Your cart contains food from more than one restaurant."
        }

        // Validates the cart quantities
        require(cartItems.all { it.quantity in 1..99 }) {
            "One or more food quantities are invalid."
        }

        // Creates a unique request UUID for backend idempotency
        val clientRequestId = UUID.randomUUID().toString()

        // Builds the request using backend public UUIDs
        val request = PlaceCustomerOrderRequestDto(
            clientRequestId = clientRequestId,
            restaurantPublicId = restaurantId,
            deliveryAddress = deliveryAddress.trim(),
            contactPhone = contactPhone.trim(),
            customerNote = customerNote ?.trim() ?.takeIf { it.isNotBlank() },
            items = cartItems.map { item -> PlaceCustomerOrderItemRequestDto(foodPublicId = item.menuItemId, quantity = item.quantity) }
        )

        // Create a separate local ID for this pending order
        val pendingOrderId = UUID.randomUUID().toString()

        // Stores the complete request before attempting network
        val pendingOrder = PendingOrderEntity(
            id = pendingOrderId,
            ownerKey = session.customerId,
            restaurantId = restaurantId,
            requestJson = gson.toJson(request),
            createdAt = System.currentTimeMillis()
        )

        // Saves the pending order and clears the cart atomically
        database.withTransaction {
            // Persists the request so it is not lost if the app closes
            pendingOrderDao.insert(pendingOrder)

            // Clears only this customer's cart
            cartDao.clearCart(session.customerId)
        }

        // Schedules background submission when the network is available
        OrderWorkScheduler.schedule(
            context = context,
            pendingOrderId = pendingOrderId
        )

        // Returns the local order ID to the UI
        return pendingOrderId
    }
}