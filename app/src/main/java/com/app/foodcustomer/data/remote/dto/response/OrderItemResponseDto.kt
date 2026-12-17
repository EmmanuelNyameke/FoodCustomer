package com.app.foodcustomer.data.remote.dto.response
// Represents one item returned inside an order
data class OrderItemResponseDto(
    // Public UUID of the order item
    val publicId: String,

    // Public UUID of the food
    val foodPublicId: String,

    // Food name captured when the order was placed
    val foodName: String,

    // Food category captured when the order was placed
    val category: String,

    // Number of unit ordered
    val quantity: Int,

    // Server-confirmed unit price
    val unitPrice: Double,

    // Server-calculated item subtotal
    val subtotal: Double
)
