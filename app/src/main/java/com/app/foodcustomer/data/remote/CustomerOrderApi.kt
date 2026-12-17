package com.app.foodcustomer.data.remote

import com.app.foodcustomer.data.remote.dto.request.PlaceCustomerOrderRequestDto
import com.app.foodcustomer.data.remote.dto.response.OrderResponseDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

// Defines customer order endpoints exposed by the backend
interface CustomerOrderApi {
    // Places an order for the authenticated customer
    @POST("api/v1/customers/orders")
    suspend fun placeOrder(@Body request: PlaceCustomerOrderRequestDto): OrderResponseDto

    // Retrieves the authenticated customer's order history
    @GET("api/v1/customers/orders")
    suspend fun getOrders(): List<OrderResponseDto>

    // Retrieves one order belonging to the authenticated customer
    @GET("api/v1/customers/orders/{orderPublicId}")
    suspend fun getOrder(@Path("orderPublicId") orderPublicId: String): OrderResponseDto
}