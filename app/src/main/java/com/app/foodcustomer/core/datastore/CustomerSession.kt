package com.app.foodcustomer.core.datastore

// Holds the customer identity and authentication token restored from storage
data class CustomerSession(
    val accessToken: String = "",
    val customerId: String = "",
    val fullName: String = "",
    val email: String = "",
    val phoneNumber: String = ""
) {
    // A customer is signed in only when a non-empty token is available
    val isAuthenticated: Boolean get() = accessToken.isNotBlank()
}
