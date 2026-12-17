package com.app.foodcustomer.data.remote.dto.request

// Request body for customer login
data class CustomerLoginRequestDto(
    val email: String,
    val password: String
)
