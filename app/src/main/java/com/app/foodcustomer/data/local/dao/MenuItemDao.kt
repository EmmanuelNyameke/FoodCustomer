package com.app.foodcustomer.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.app.foodcustomer.data.local.entity.MenuItemEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MenuItemDao {
    // Observes every cached fod item
    @Query("""SELECT * FROM menu_items ORDER BY name ASC""")
    fun observeAll(): Flow<List<MenuItemEntity>>

    // Observes the menu belonging to one restaurant.
    @Query("""SELECT * FROM menu_items WHERE restaurantId = :restaurantId ORDER BY name ASC""")
    fun observeByRestaurant(restaurantId: String): Flow<List<MenuItemEntity>>

    // Retrieves one food item by its public UUID.
    @Query("SELECT * FROM menu_items WHERE id = :menuItemId LIMIT 1")
    suspend fun getById(menuItemId: String): MenuItemEntity?

    // Inserts or updates multiple menu items.
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(menuItems: List<MenuItemEntity>)

    // Inserts or updates one menu item.
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(menuItem: MenuItemEntity)

    // Removes menu items belonging to one restaurant.
    @Query("DELETE FROM menu_items WHERE restaurantId = :restaurantId")
    suspend fun deleteByRestaurant(restaurantId: String)

    // Replaces one restaurant's cached menu atomically.
    @Transaction
    suspend fun replaceForRestaurant(restaurantId: String, menuItems: List<MenuItemEntity>
    ) {
        deleteByRestaurant(restaurantId)
        upsertAll(menuItems)
    }

    // Removes all cached menu items.
    @Query("DELETE FROM menu_items")
    suspend fun deleteAll()
}