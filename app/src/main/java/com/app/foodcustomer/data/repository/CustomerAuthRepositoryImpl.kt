package com.app.foodcustomer.data.repository

import com.app.foodcustomer.core.datastore.CustomerSession
import com.app.foodcustomer.core.datastore.SessionDataStore
import com.app.foodcustomer.data.remote.CustomerAuthApi
import com.app.foodcustomer.data.remote.dto.request.CustomerLoginRequestDto
import com.app.foodcustomer.data.remote.dto.request.CustomerRegisterRequestDto
import com.app.foodcustomer.domain.repository.CustomerAuthRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CustomerAuthRepositoryImpl @Inject constructor(
    private val authApi: CustomerAuthApi,
    private val sessionDataStore: SessionDataStore
): CustomerAuthRepository {
    // Exposes the persistent session to the rest of the application
    override val session: Flow<CustomerSession> = sessionDataStore.session

    // Sends registration data to the backend
    override suspend fun register(
        firstName: String,
        lastName: String,
        email: String,
        phoneNumber: String,
        password: String
    ) {
        val response = authApi.register(
            CustomerRegisterRequestDto(
                firstName = firstName.trim(),
                lastName = lastName.trim(),
                email = email.trim(),
                phoneNumber = phoneNumber.trim().ifBlank { null },
                password = password
            )
        )

        // Save the authenticated session only after a successful response
        sessionDataStore.saveSession(
            CustomerSession(
                accessToken = response.accessToken,
                customerId = response.customer.publicId,
                fullName = response.customer.fullName,
                email = response.customer.email,
                phoneNumber = response.customer.phoneNumber.orEmpty()
            )
        )
    }

    // Authenticates an existing customer
    override suspend fun login(email: String, password: String) {
       val response = authApi.login(
           CustomerLoginRequestDto(
               email = email.trim(),
               password = password
           )
       )

        // Persist the session after the backend authenticates the customer
        sessionDataStore.saveSession(
            CustomerSession(
                accessToken = response.accessToken,
                customerId = response.customer.publicId,
                fullName = response.customer.fullName,
                email = response.customer.email,
                phoneNumber = response.customer.phoneNumber.orEmpty()
            )
        )
    }

    // Logs out logically by deleting the stored session
    override suspend fun logout() {
        sessionDataStore.clearSession()
    }
}