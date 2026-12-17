package com.app.foodcustomer.domain.model

import com.app.foodcustomer.data.local.entity.MenuItemEntity
import com.app.foodcustomer.data.local.entity.RestaurantEntity

data class RestaurantDiscoveryUiState(
    // Restaurants currently available in the local database
    val restaurants: List<RestaurantEntity> = emptyList(),

    // Foods grouped by restaurant ID
    val foodsByRestaurant: Map<String, List<MenuItemEntity>> = emptyMap(),

    // Indicates whether a backend refresh is running
    val isLoading: Boolean = true,

    // Holds an error message when restaurant loading fails
    val errorMessage: String? = null
)
