package com.app.foodcustomer.domain.model

data class CheckoutUiState(
    // Customer's delivery address
    val deliveryAddress: String = "",

    // Customer's contact phone number
    val contactPhone: String = "",

    // Optional delivery instructions
    val customerNote: String = "",

    // Indicates that an order is being saved locally
    val isSubmitting: Boolean = false,

    // Displays validation or submission messages
    val message: String? = null,

    // Contains the local ID of a successfully queued order
    val submittedOrderId: String? = null
)
