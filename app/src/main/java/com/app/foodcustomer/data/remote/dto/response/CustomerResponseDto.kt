package com.app.foodcustomer.data.remote.dto.response

// Customer information returned by the backend
data class CustomerResponseDto(
    val publicId: String,
    val firstName: String,
    val lastName: String,
    val email: String,
    val phoneNumber: String,
    val createdAt: String
) {
    // Combines the first and last names for display in the Android application
    val fullName: String get() = listOf(firstName, lastName)
        .filter { it.isNotBlank() }
        .joinToString(" ")
}
