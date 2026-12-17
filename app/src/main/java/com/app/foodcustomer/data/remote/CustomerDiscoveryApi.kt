package com.app.foodcustomer.data.remote

import com.app.foodcustomer.data.remote.dto.response.FoodDto
import com.app.foodcustomer.data.remote.dto.response.RestaurantDto
import retrofit2.http.GET
import retrofit2.http.Path

interface CustomerDiscoveryApi {
    // Retrieves every active restaurant
    @GET("api/v1/customers/restaurants")
    suspend fun getRestaurants(): List<RestaurantDto>

    // Retrieves one restaurant using its public UUID
    @GET("api/v1/customers/restaurants/{restaurantPublicId}")
    suspend fun getRestaurant(@Path("restaurantPublicId") restaurantPublicId: String): RestaurantDto

    // Retrieves available foods belonging to one restaurant
    @GET("api/v1/customers/restaurants/{restaurantPublicId}/foods")
    suspend fun getRestaurantFoods(@Path("restaurantPublicId") restaurantPublicId: String): List<FoodDto>

    // Retrieves one food item using its public UUID
    @GET("api/v1/customers/foods/{foodPublicId}")
    suspend fun getFood(@Path("foodPublicId") foodPublicId: String): FoodDto
}