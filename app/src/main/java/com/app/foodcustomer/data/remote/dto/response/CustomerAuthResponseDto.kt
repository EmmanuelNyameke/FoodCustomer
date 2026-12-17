package com.app.foodcustomer.data.remote.dto.response

// Expected response body for successful registration or login
data class CustomerAuthResponseDto(
    val accessToken: String,
    val tokenType: String = "Bearer",
    val customer: CustomerResponseDto
)
