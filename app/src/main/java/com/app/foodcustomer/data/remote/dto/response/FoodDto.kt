package com.app.foodcustomer.data.remote.dto.response

data class FoodDto(
    val publicId: String,
    val name: String,
    val description: String,
    val category: String,
    val price: Double,
    val imageUrl: String?,
    val available: Boolean,
    val preparationTimeMinutes: Int?,
    val createdAt: String,
    val updatedAt: String
)
