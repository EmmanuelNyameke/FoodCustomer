package com.app.foodcustomer.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

// Stores an order request locally until the backend confirms receipt
@Entity(tableName = "pending_orders", indices = [
    Index(value = ["ownerKey"]),
    Index(value = ["createdAt"])
])
data class PendingOrderEntity(
    // Local identifier for this queued order
    @PrimaryKey
    val id: String,

    // UUID of the customer who owns this order
    val ownerKey: String,

    // UUID of the restaurant receiving the order
    val restaurantId: String,

    // Complete JSON request, including its original idempotency UUID
    val requestJson: String,

    // Time the order was saved locally
    val createdAt: Long,

    // Last synchronization error, if any
    val lastError: String? = null
)
