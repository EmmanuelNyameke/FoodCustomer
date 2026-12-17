package com.app.foodcustomer.data.remote

import com.app.foodcustomer.core.datastore.SessionDataStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CustomerAuthInterceptor @Inject constructor(private val sessionDataStore: SessionDataStore): Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()
        val path = originalRequest.url.encodedPath

        // Public endpoints must not depend on a previous session
        val isPublicAuthEndpoint = path == "/api/v1/customers/auth/login" || path == "/api/v1/customers/auth/register"

        if (isPublicAuthEndpoint) {
            return chain.proceed(originalRequest)
        }

        // OKHttp interceptors are synchronous, so read the DataStore flow here
        val token = runBlocking(Dispatchers.IO) {
            sessionDataStore.session.first().accessToken
        }

        // Add the Authorization header only when a token exists
        val authenticatedRequest = originalRequest.newBuilder().apply {
            if (token.isNotBlank()) {
                header("Authorization", "Bearer $token")
            }
        }.build()
        return chain.proceed(authenticatedRequest)
    }
}