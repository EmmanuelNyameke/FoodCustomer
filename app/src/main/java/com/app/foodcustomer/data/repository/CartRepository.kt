package com.app.foodcustomer.data.repository

import com.app.foodcustomer.core.datastore.SessionDataStore
import com.app.foodcustomer.data.local.dao.CartDao
import com.app.foodcustomer.data.local.dao.MenuItemDao
import com.app.foodcustomer.data.local.entity.CartItemEntity
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import javax.inject.Inject
import javax.inject.Singleton

// Coordinates cart operations between Room, menu data and the customer session
@Singleton
class CartRepository @Inject constructor(
    // Provides the local cart database operations
    private val cartDao: CartDao,
    // Provides access to locally cached menu items
    private val menuItemDao: MenuItemDao,
    // Provides the identity of the currently logged-in customer
    private val sessionDataStore: SessionDataStore
) {
    // Observes the cart belonging to the currently authenticated customer
    @OptIn(ExperimentalCoroutinesApi::class)
    fun observeCart(): Flow<List<CartItemEntity>> {
        return sessionDataStore.session.flatMapLatest { session ->
            // A customer without an ID cannot own a cart
            if (session.customerId.isBlank()) {
                flowOf(emptyList())
            } else {
                // Observes the cart using the customer's ID as its owner key
                cartDao.observeCart(session.customerId)
            }
        }
    }

    // Adds a menu item to the current customer's cart
    suspend fun addItem(menuItemId: String) {
        // Retrieves the currently authenticated customer
        val session = sessionDataStore.session.first()

        // Prevents a cart operation without an authenticated customer
        require(session.customerId.isNotBlank()) {
            "Your session is unavailable. Please log in again."
        }

        // Retrieves the menu item from the local Room database
        val menuItem = menuItemDao.getById(menuItemId) ?: throw IllegalStateException("This menu item is not available locally. Refresh the restaurant menu.")

        // Prevents adding a food item that is no longer available
        require(menuItem.available) {
            "This food item is currently unavailable."
        }

        // Retrieves all existing items in the customer's cart
        val currentCart = cartDao.getCartItems(session.customerId)

        // A single order must belong to one restaurant
        val existingRestaurantId = currentCart.firstOrNull()?.restaurantId

        // Prevents mixing food from different restaurants in one order
        require(existingRestaurantId == null || existingRestaurantId == menuItem.restaurantId) {
            "Your cart contains items from another restaurant. Clear your cart before adding food from this restaurant."
        }

        // Checks whether the selected food is already in the cart
        val existingItem = cartDao.getItem(
            ownerKey = session.customerId,
            menuItemId = menuItem.id
        )

        // Adds one to the existing quantity or starts a new cart row
        val updatedItem = if (existingItem != null) {
            // Prevents unreasonable cart quantities
            require(existingItem.quantity < 99) {
                "You cannot add more than 99 units of one food item."
            }

            // Keeps the original item and increases its quantity
            existingItem.copy(quantity = existingItem.quantity + 1)
        } else {
            // Creates a new cart row using the current menu information
            CartItemEntity(
                ownerKey = session.customerId,
                menuItemId = menuItem.id,
                restaurantId = menuItem.restaurantId,
                name = menuItem.name,
                imageUrl = menuItem.imageUrl.orEmpty(),
                unitPriceAtAdd = menuItem.price,
                quantity = 1,
                addedAt = System.currentTimeMillis()
            )
        }

        // Saves the updated cart row to Room
        cartDao.upsert(updatedItem)
    }

    // Updates the quantity of a cart item
    suspend fun updateQuantity(menuItemId: String, quantity: Int) {
        // Retrieves the current customer session
        val session = sessionDataStore.session.first()

        // Requires an authenticated customer
        require(session.customerId.isNotBlank()) {
            "Your session is unavailable. Please log in again."
        }

        // Removes the item when its quantity reaches zero
        if (quantity <= 0) {
            cartDao.removeItem(ownerKey = session.customerId, menuItemId = menuItemId)
            return
        }

        // Restricts quantities to the supported range
        require(quantity <= 99) {
            "The maximum quantity for one food item is 99."
        }

        // Updates the locally stored quantity
        cartDao.updateQuantity(
            ownerKey = session.customerId,
            menuItemId = menuItemId,
            quantity = quantity
        )
    }

    // Retrieves the current customer's cart for checkout
    suspend fun getCartItemsForCurrentCustomer(): List<CartItemEntity> {
        // Retrieves the current session
        val session = sessionDataStore.session.first()
        // Requires an authenticated customer
        require(session.customerId.isNotBlank()) {
            "Your session is unavailable. Please log in again."
        }

        // Returns the customer's locally stored cart
        return cartDao.getCartItems(session.customerId)
    }

    // Removes one item from the customer's cart
    suspend fun removeItem(menuItemId: String) {
        // Retrieves the current customer session
        val session = sessionDataStore.session.first()

        // Requires a valid customer ID
        require(session.customerId.isNotBlank()) {
            "Your session is unavailable. Please log in again."
        }

        // Deletes the selected cart row
        cartDao.removeItem(ownerKey = session.customerId, menuItemId = menuItemId)
    }

    // Clears every item in the current customer's cart
    suspend fun clearCart() {
        // Retrieves the current customer session
        val session = sessionDataStore.session.first()

        // Requires a valid customer ID
        require(session.customerId.isNotBlank()) {
            "Your session is unavailable. Please log in again."
        }

        // Deletes only this customer's cart items
        cartDao.clearCart(session.customerId)
    }
}