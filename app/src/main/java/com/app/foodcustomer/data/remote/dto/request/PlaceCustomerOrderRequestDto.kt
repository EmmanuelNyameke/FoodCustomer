package com.app.foodcustomer.data.remote.dto.request

// Represents the complete customer checkout request
data class PlaceCustomerOrderRequestDto(
    // Unique request UUID used to prevent duplicate orders on retries
    val clientRequestId: String,

    // Public UUID of the selected restaurant
    val restaurantPublicId: String,

    // Customer's delivery location
    val deliveryAddress: String,

    // Phone number the restaurant or rider can contact
    val contactPhone: String,

    // Optional instructions from the customer
    val customerNote: String?,

    // Optional instructions from the customer
    val items: List<PlaceCustomerOrderItemRequestDto>
)
