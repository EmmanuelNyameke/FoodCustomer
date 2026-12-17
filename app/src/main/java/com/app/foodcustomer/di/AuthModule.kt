package com.app.foodcustomer.di

import com.app.foodcustomer.data.repository.CustomerAuthRepositoryImpl
import com.app.foodcustomer.domain.repository.CustomerAuthRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class AuthModule {
    // Tells Hilt to use this implementation whenever the interface is requested
    @Binds
    @Singleton
    abstract fun bindCustomerAuthRepository(implementation: CustomerAuthRepositoryImpl): CustomerAuthRepository
}