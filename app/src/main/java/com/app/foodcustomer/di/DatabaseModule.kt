package com.app.foodcustomer.di

import android.content.Context
import androidx.room.Room
import com.app.foodcustomer.data.local.dao.CartDao
import com.app.foodcustomer.data.local.dao.MenuItemDao
import com.app.foodcustomer.data.local.dao.PendingOrderDao
import com.app.foodcustomer.data.local.dao.RestaurantDao
import com.app.foodcustomer.data.local.database.FoodCustomerDatabase
import com.app.foodcustomer.data.local.database.MIGRATION_1_2
import com.app.foodcustomer.data.local.database.MIGRATION_2_3
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    // Creates the application-wide Room database
    @Provides
    @Singleton
    fun provideFoodCustomerDatabase(@ApplicationContext context: Context) : FoodCustomerDatabase {
        return Room.databaseBuilder(context, FoodCustomerDatabase::class.java, "food_customer_database").addMigrations(MIGRATION_1_2).addMigrations(MIGRATION_2_3).build()
    }

    @Provides
    fun provideRestaurantDao(database: FoodCustomerDatabase): RestaurantDao {
        return database.restaurantDao()
    }

    @Provides
    fun provideMenuItemDao(database: FoodCustomerDatabase): MenuItemDao {
        return database.menuItemDao()
    }

    @Provides
    fun provideCartDao(database: FoodCustomerDatabase): CartDao {
        return database.cartDao()
    }

    @Provides
    fun providePendingOrderDao(database: FoodCustomerDatabase): PendingOrderDao {
        return database.pendingOrderDao()
    }
}