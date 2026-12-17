package com.app.foodcustomer.data.remote.dto.request

// Request body for customer registration
data class CustomerRegisterRequestDto(
    val firstName: String,
    val lastName: String,
    val email: String,
    val password: String,
    val phoneNumber: String?
)
