package com.app.foodcustomer.domain.model

import com.app.foodcustomer.data.local.entity.PendingOrderEntity
import com.app.foodcustomer.data.remote.dto.response.OrderResponseDto

data class OrderHistoryUiState(
    // Orders confirmed by the backend
    val orders: List<OrderResponseDto> = emptyList(),
    // Orders waiting for backend synchronization
    val pendingOrders: List<PendingOrderEntity> = emptyList(),
    // Indicates whether order history is loading
    val isLoading: Boolean = false,
    // Displays a network or server error
    val errorMessage: String? = null
)
