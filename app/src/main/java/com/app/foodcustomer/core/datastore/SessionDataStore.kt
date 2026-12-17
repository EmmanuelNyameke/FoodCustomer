package com.app.foodcustomer.core.datastore

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import okio.IOException
import javax.inject.Inject
import javax.inject.Singleton

// Creates one app-wide Preferences DataStore for customer session information
private val Context.customerSessionDataStore by preferencesDataStore(name = "food_customer_session")

@Singleton
class SessionDataStore @Inject constructor(@ApplicationContext private val context: Context) {
    private companion object {
        val ACCESS_TOKEN = stringPreferencesKey("encrypted_access_token")
        val CUSTOMER_ID = stringPreferencesKey("customer_id")
        val FULL_NAME = stringPreferencesKey("customer_full_name")
        val EMAIL = stringPreferencesKey("customer_email")
        val PHONE_NUMBER = stringPreferencesKey("customer_phone_number")
    }

    // Emits the restored customer session whenever stored values change
    val session: Flow<CustomerSession> = context.customerSessionDataStore.data.catch { exception ->
        if (exception is IOException) {
            emit(emptyPreferences())
        } else {
            throw exception
        }
    }.map { preferences ->
        CustomerSession(
            accessToken = CustomerTokenCipher.decrypt(preferences[ACCESS_TOKEN].orEmpty()),
            customerId = preferences[CUSTOMER_ID].orEmpty(),
            fullName = preferences[FULL_NAME].orEmpty(),
            email = preferences[EMAIL].orEmpty(),
            phoneNumber = preferences[PHONE_NUMBER].orEmpty()
        )
    }

    // Encrypts the token before writing it to persistent storage
    suspend fun saveSession(session: CustomerSession) {
        val encryptedToken = CustomerTokenCipher.encrypt(session.accessToken)
        context.customerSessionDataStore.edit { preferences ->
            preferences[ACCESS_TOKEN] = encryptedToken
            preferences[CUSTOMER_ID] = session.customerId
            preferences[FULL_NAME] = session.fullName
            preferences[EMAIL] = session.email
            preferences[PHONE_NUMBER] = session.phoneNumber
        }
    }

    // Removes the token and customer information on logout
    suspend fun clearSession() {
        context.customerSessionDataStore.edit { preferences -> preferences.clear() }
    }
}