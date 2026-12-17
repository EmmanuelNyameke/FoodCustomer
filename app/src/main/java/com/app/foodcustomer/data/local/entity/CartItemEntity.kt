package com.app.foodcustomer.data.local.entity

import androidx.room.Entity
import androidx.room.Index

@Entity(tableName = "cart_items", primaryKeys = ["ownerKey", "menuItemId"], indices = [Index(value = ["ownerKey"]), Index(value = ["restaurantId"])])
data class CartItemEntity(
    val ownerKey: String,
    val menuItemId: String,
    val restaurantId: String,
    val name: String,
    val imageUrl: String,
    val unitPriceAtAdd: Double,
    val quantity: Int,
    val addedAt: Long
)
