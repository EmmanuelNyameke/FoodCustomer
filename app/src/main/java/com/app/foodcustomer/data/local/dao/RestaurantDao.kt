package com.app.foodcustomer.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.app.foodcustomer.data.local.entity.RestaurantEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface RestaurantDao {

    // Observes all locally stored restaurants.
    @Query("SELECT * FROM restaurants ORDER BY businessName ASC")
    fun observeAll(): Flow<List<RestaurantEntity>>

    // Observes one restaurant using its public UUID.
    @Query("SELECT * FROM restaurants WHERE id = :restaurantId LIMIT 1")
    fun observeById(restaurantId: String): Flow<RestaurantEntity?>

    // Inserts or updates one restaurant.
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(restaurant: RestaurantEntity)

    // Inserts or updates multiple restaurants.
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(restaurants: List<RestaurantEntity>)

    // Removes all locally stored restaurants.
    @Query("DELETE FROM restaurants")
    suspend fun deleteAll()

    // Replaces the local restaurant cache in one database transaction.
    @Transaction
    suspend fun replaceAll(restaurants: List<RestaurantEntity>) {
        deleteAll()
        upsertAll(restaurants)
    }
}