package com.app.foodcustomer

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

// Initializes Hilt for the entire FoodCustomer application
@HiltAndroidApp
class FoodCustomerApplication : Application()