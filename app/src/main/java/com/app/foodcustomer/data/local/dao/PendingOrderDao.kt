package com.app.foodcustomer.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.app.foodcustomer.data.local.entity.PendingOrderEntity
import kotlinx.coroutines.flow.Flow

// Provides database operations for locally queued customer orders
@Dao
interface PendingOrderDao {
    // Observes the queued orders belonging to one customer
    @Query("""SELECT * FROM pending_orders WHERE ownerKey = :ownerKey ORDER BY createdAt DESC""")
    fun observePendingOrders(ownerKey: String): Flow<List<PendingOrderEntity>>

    // Retrieves one pending order for synchronization
    @Query("""SELECT * FROM pending_orders WHERE id = :id LIMIT 1""")
    suspend fun getById(id: String): PendingOrderEntity?

    // Saves an order request locally
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(order: PendingOrderEntity)

    // Updates the last synchronization error
    @Query("""UPDATE pending_orders SET lastError = :error WHERE id = :id""")
    suspend fun updateError(id: String, error: String?)

    // Removes an order after the backend confirms it
    @Query("DELETE FROM pending_orders WHERE id = :id")
    suspend fun deleteById(id: String)
}
