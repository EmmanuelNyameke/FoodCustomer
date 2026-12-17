package com.app.foodcustomer.data.remote.dto.response
// Represents an order returned by the backend
data class OrderResponseDto(
    // Public UUID of the order
    val publicId: String,

    // Public UUID of the restaurant/vendor
    val vendorPublicId: String,

    // Original client-generated request UUID
    val clientRequestId: String?,

    // Delivery destination
    val deliveryAddress: String?,

    // Contact phone number
    val contactPhone: String?,

    // Optional customer instructions
    val customerNote: String?,

    // Customer name recorded by the backend
    val customerName: String,

    // Total calculated using backend food prices
    val amount: Double,

    // Current backend order status
    val status: String,

    // Order creation timestamp
    val createdAt: String,

    // Last order update timestamp
    val updatedAt: String,

    // Items belonging to the order
    val items: List<OrderItemResponseDto>
)
