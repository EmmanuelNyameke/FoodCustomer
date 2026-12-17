package com.app.foodcustomer.domain.model

import com.app.foodcustomer.data.local.entity.CartItemEntity

// Holds the information displayed by the shopping cart screen
data class CartUiState(
    // Contains all cart items belonging to the current customer
    val items: List<CartItemEntity> = emptyList(),

    // Displays an operation message when one is available
    val message: String? = null,

    // Indicates whether a cart operation is being processed
    val isProcessing: Boolean = false
) {
    // Calculates the subtotal using the saved price and quantity of each item
    val subtotal: Double get() = items.sumOf { item -> item.unitPriceAtAdd * item.quantity }

    // Calculates the total number of individual food units in the cart
    val totalQuantity: Int get() = items.sumOf { item -> item.quantity }

    // Indicates whether the cart has no items
    val isEmpty: Boolean get() = items.isEmpty()
}
