package com.app.foodcustomer.data.remote.dto.request
// Represents one food item in a customer order request
data class PlaceCustomerOrderItemRequestDto(
    // Backend public UUID of the food
    val foodPublicId: String,
    // Number of units requested
    val quantity: Int
)
