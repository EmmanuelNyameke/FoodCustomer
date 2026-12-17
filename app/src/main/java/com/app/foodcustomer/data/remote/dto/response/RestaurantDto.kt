package com.app.foodcustomer.data.remote.dto.response

data class RestaurantDto(
    val publicId: String,
    val businessName: String,
    val open: Boolean,
    val createdAt: String,
    val updatedAt: String
)
