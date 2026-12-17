package com.app.foodcustomer.data.remote

import com.app.foodcustomer.data.remote.dto.request.CustomerLoginRequestDto
import com.app.foodcustomer.data.remote.dto.request.CustomerRegisterRequestDto
import com.app.foodcustomer.data.remote.dto.response.CustomerAuthResponseDto
import retrofit2.http.Body
import retrofit2.http.POST

// Defines the customer authentication endpoints expected from the backend
interface CustomerAuthApi {
    @POST("api/v1/customers/auth/register")
    suspend fun register(@Body request: CustomerRegisterRequestDto): CustomerAuthResponseDto

    @POST("api/v1/customers/auth/login")
    suspend fun login(@Body request: CustomerLoginRequestDto): CustomerAuthResponseDto
}