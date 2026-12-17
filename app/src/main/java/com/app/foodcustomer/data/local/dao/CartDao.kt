package com.app.foodcustomer.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.app.foodcustomer.data.local.entity.CartItemEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CartDao {
    // Observes the logged-in customer's cart and orders items by when they were added
    @Query("""SELECT * FROM cart_items WHERE ownerKey = :ownerKey ORDER BY addedAt ASC""")
    fun observeCart(ownerKey: String): Flow<List<CartItemEntity>>

    // Retrieves the current cart contents for validation before adding an item
    @Query("SELECT * FROM cart_items WHERE ownerKey = :ownerKey ORDER BY addedAt ASC")
    suspend fun getCartItems(ownerKey: String): List<CartItemEntity>

    // Retrieves one item from a customer's cart
    @Query("""SELECT * FROM cart_items WHERE ownerKey = :ownerKey AND menuItemId = :menuItemId LIMIT 1""")
    suspend fun getItem(ownerKey: String, menuItemId: String): CartItemEntity?

    // Inserts a cart item or replace the existing row with the same primary key
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: CartItemEntity)

    // Changes the quantity of an existing cart item
    @Query("""UPDATE cart_items SET quantity = :quantity WHERE ownerKey = :ownerKey AND menuItemId = :menuItemId""")
    suspend fun updateQuantity(ownerKey: String, menuItemId: String, quantity: Int)

    // Removes one item from a customer's cart
    @Query("""DELETE FROM cart_items WHERE ownerKey = :ownerKey AND menuItemId = :menuItemId""")
    suspend fun removeItem(ownerKey: String, menuItemId: String)

    // Removes all items belonging to one customer
    @Query("DELETE FROM cart_items WHERE ownerKey = :ownerKey")
    suspend fun clearCart(ownerKey: String)
}