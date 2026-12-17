package com.app.foodcustomer.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.app.foodcustomer.data.local.dao.CartDao
import com.app.foodcustomer.data.local.dao.MenuItemDao
import com.app.foodcustomer.data.local.dao.PendingOrderDao
import com.app.foodcustomer.data.local.dao.RestaurantDao
import com.app.foodcustomer.data.local.entity.CartItemEntity
import com.app.foodcustomer.data.local.entity.MenuItemEntity
import com.app.foodcustomer.data.local.entity.PendingOrderEntity
import com.app.foodcustomer.data.local.entity.RestaurantEntity

// Defines the local FoodCustomer database
@Database(entities = [
    RestaurantEntity::class,
    MenuItemEntity::class,
    CartItemEntity::class,
    PendingOrderEntity::class
], version = 3, exportSchema = false)
abstract class FoodCustomerDatabase : RoomDatabase() {
    // Provides access to restaurant database operations
    abstract fun restaurantDao(): RestaurantDao
    // Provides access to food menu database operations
    abstract fun menuItemDao(): MenuItemDao
    // Provides access to shopping cart database operations
    abstract fun cartDao(): CartDao
    // Provide access to locally queued orders
    abstract fun pendingOrderDao(): PendingOrderDao
}