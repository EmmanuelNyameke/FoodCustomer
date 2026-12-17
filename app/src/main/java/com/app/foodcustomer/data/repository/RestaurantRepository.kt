package com.app.foodcustomer.data.repository

import android.os.Build
import androidx.annotation.RequiresApi
import com.app.foodcustomer.data.local.dao.MenuItemDao
import com.app.foodcustomer.data.local.dao.RestaurantDao
import com.app.foodcustomer.data.local.entity.MenuItemEntity
import com.app.foodcustomer.data.local.entity.RestaurantEntity
import com.app.foodcustomer.data.remote.CustomerDiscoveryApi
import com.app.foodcustomer.data.remote.dto.response.FoodDto
import com.app.foodcustomer.data.remote.dto.response.RestaurantDto
import kotlinx.coroutines.flow.Flow
import java.time.Instant
import javax.inject.Inject
import javax.inject.Singleton

// Coordinates remote restaurant data and local Room storage
@Singleton
class RestaurantRepository @Inject constructor(
    // Provides access to the customer discovery backend
    private val discoveryApi: CustomerDiscoveryApi,
    // Provides access to cached restaurants
    private val restaurantDao: RestaurantDao,
    // Provides access to cached menu items
    private val menuItemDao: MenuItemDao
) {
    // Observes the local restaurant list
    fun observeRestaurants(): Flow<List<RestaurantEntity>> {
        return restaurantDao.observeAll()
    }

    // Observe all cached foods across every restaurant
    fun observeAllFoods(): Flow<List<MenuItemEntity>> {
        return menuItemDao.observeAll()
    }

    // Observes one restaurant from the local database
    fun observeRestaurant(restaurantId: String): Flow<RestaurantEntity?> {
        return restaurantDao.observeById(restaurantId)
    }

    // Observes the locally cached menu of a restaurant
    fun observeFoods(restaurantId: String): Flow<List<MenuItemEntity>> {
        return menuItemDao.observeByRestaurant(restaurantId)
    }

    // Retrieves restaurants from the backend and updates Room
    @RequiresApi(Build.VERSION_CODES.O)
    suspend fun refreshRestaurants() {
        // Requests the restaurant list using the saved customer JWT
        val remoteRestaurants = discoveryApi.getRestaurants()

        // Converts the API response into Room entities
        val localRestaurants = remoteRestaurants.map { it.toEntity() }

        // Replaces the local restaurant cache
        restaurantDao.replaceAll(localRestaurants)
    }

    // Retrieves one restaurant and its available menu from the backend
    @RequiresApi(Build.VERSION_CODES.O)
    suspend fun refreshRestaurantMenu(restaurantId: String) {
        // Retrieves the restaurant's current details
        val remoteRestaurant = discoveryApi.getRestaurant(restaurantPublicId = restaurantId)

        // Saves the restaurant's information locally
        restaurantDao.upsert(remoteRestaurant.toEntity())

        // Retrieves available foods for this restaurant
        val remoteFoods = discoveryApi.getRestaurantFoods(restaurantPublicId = restaurantId)

        // Converts the food responses into Room entities
        val localFoods = remoteFoods.map { food ->
            food.toEntity(restaurantId)
        }

        // Replaces this restaurant's cached menu
        menuItemDao.replaceForRestaurant(restaurantId = restaurantId, menuItems = localFoods)
    }

    // Converts a restaurant API response into Room entity
    @RequiresApi(Build.VERSION_CODES.O)
    private fun RestaurantDto.toEntity(): RestaurantEntity {
        return RestaurantEntity(
            id = publicId,
            businessName = businessName,
            open = open,
            createdAt = createdAt.toEpochMillis(),
            updatedAt = updatedAt.toEpochMillis()
        )
    }

    // Converts a food API response into a Room entity
    @RequiresApi(Build.VERSION_CODES.O)
    private fun FoodDto.toEntity(restaurantId: String): MenuItemEntity {
        return MenuItemEntity(
            id = publicId,
            restaurantId = restaurantId,
            name = name,
            description = description,
            category = category,
            imageUrl = imageUrl,
            price = price,
            available = available,
            preparationTimeMinutes = preparationTimeMinutes,
            createdAt = createdAt.toEpochMillis(),
            updatedAt = updatedAt.toEpochMillis()
        )
    }

    // Converts the backend ISO-8601 timestamp into milliseconds
    @RequiresApi(Build.VERSION_CODES.O)
    private fun String.toEpochMillis(): Long {
        return Instant.parse(this).toEpochMilli()
    }
}