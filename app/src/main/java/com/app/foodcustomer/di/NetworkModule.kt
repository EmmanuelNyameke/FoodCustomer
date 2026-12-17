package com.app.foodcustomer.di

import com.app.foodcustomer.data.remote.ApiConfig
import com.app.foodcustomer.data.remote.CustomerAuthApi
import com.app.foodcustomer.data.remote.CustomerAuthInterceptor
import com.app.foodcustomer.data.remote.CustomerDiscoveryApi
import com.app.foodcustomer.data.remote.CustomerOrderApi
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.create
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {
    // Provides the GSON JSON serializer used by Retrofit
    @Provides
    @Singleton
    fun provideGson(): Gson {
        return GsonBuilder().create()
    }

    // Creates an OKHttp client with customer token authentication
    @Provides
    @Singleton
    fun provideOkHttpClient(authInterceptor: CustomerAuthInterceptor): OkHttpClient {
        return OkHttpClient.Builder()
            .addInterceptor(authInterceptor)
            .build()
    }

    // Creates the shared Retrofit instance
    @Provides
    @Singleton
    fun provideRetrofit(okHttpClient: OkHttpClient, gson: Gson): Retrofit {
        return Retrofit.Builder()
            .baseUrl(ApiConfig.BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
    }

    // Creates the customer authentication API implementation
    @Provides
    @Singleton
    fun provideCustomerAuthApi(retrofit: Retrofit): CustomerAuthApi {
        return retrofit.create(CustomerAuthApi::class.java)
    }

    // Creates the Retrofit implementation for customer discovery
    @Provides
    @Singleton
    fun provideCustomerDiscoveryApi(retrofit: Retrofit): CustomerDiscoveryApi {
        // Uses the existing Retrofit instance and its customer JWT interceptor
        return retrofit.create(CustomerDiscoveryApi::class.java)
    }

    // Creates the Retrofit implementation for customer order operations
    @Provides
    @Singleton
    fun provideCustomerOrderApi(retrofit: Retrofit): CustomerOrderApi {
        return retrofit.create(CustomerOrderApi::class.java)
    }
}