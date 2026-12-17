package com.app.foodcustomer.domain.repository

import com.app.foodcustomer.core.datastore.CustomerSession
import kotlinx.coroutines.flow.Flow

// Defines authentication operations without exposing Retrofit to the UI
interface CustomerAuthRepository {
    // Emits the current session and subsequent login/logout changes
    val session: Flow<CustomerSession>

    // Registers a customer and saves the returned session
    suspend fun register(firstName: String, lastName: String, email: String, phoneNumber: String, password: String)

    // Authenticates a customer and saves the returned session
    suspend fun login(email: String, password: String)

    // Clears local authentication state
    suspend fun logout()
}