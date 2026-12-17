package com.app.foodcustomer.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

// Stores restaurant information received from FoodVendor.
@Entity(tableName = "restaurants")
data class RestaurantEntity(

    // Uses the backend's public UUID as the local primary key.
    @PrimaryKey
    val id: String,

    // Restaurant's registered business name.
    val businessName: String,

    // Indicates whether the restaurant is currently open.
    val open: Boolean,

    // Restaurant creation time in milliseconds.
    val createdAt: Long,

    // Restaurant last-update time in milliseconds.
    val updatedAt: Long
)