package com.app.foodcustomer.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "menu_items", indices = [Index(value = ["restaurantId"])])
data class MenuItemEntity(
    @PrimaryKey
    val id: String,
    val restaurantId: String,
    val name: String,
    val description: String,
    val category: String,
    val imageUrl: String?,
    val price: Double,
    val available: Boolean,
    val preparationTimeMinutes: Int?,
    val createdAt: Long,
    val updatedAt: Long
)
