package com.app.foodcustomer.domain.model

import com.app.foodcustomer.data.local.entity.MenuItemEntity
import com.app.foodcustomer.data.local.entity.RestaurantEntity

data class RestaurantMenuUiState(
    // Public ID of the selected restaurant
    val restaurantId: String = "",

    // Selected restaurant information
    val restaurant: RestaurantEntity? = null,

    // Foods cached for the selected restaurant
    val foods: List<MenuItemEntity> = emptyList(),

    // Indicates whether the backend menu request is running
    val isLoading: Boolean = true,

    // Holds an error message if the request fails
    val errorMessage: String? = null
)
