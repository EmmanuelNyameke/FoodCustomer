package com.app.foodcustomer.presentation.restaurant

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.app.foodcustomer.data.repository.RestaurantRepository
import com.app.foodcustomer.domain.model.RestaurantMenuUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import okio.IOException
import retrofit2.HttpException
import javax.inject.Inject

// Handles restaurant details and menu operations
@HiltViewModel
class RestaurantMenuViewModel @Inject constructor(
    // Provides remote and locally cached restaurant data
    private val repository: RestaurantRepository
): ViewModel() {
    // Stores the current menu screen state
    private val _uiState = MutableStateFlow(RestaurantMenuUiState())

    // Exposes the menu state to Compose
    val uiState: StateFlow<RestaurantMenuUiState> = _uiState.asStateFlow()

    // Tracks the restaurant already loaded by this ViewModel
    private var loadedRestaurantId: String? = null

    // Loads the restaurant and its menu
    @RequiresApi(Build.VERSION_CODES.O)
    fun loadRestaurant(restaurantId: String) {
        // Avoids starting duplicate observers for the same restaurant
        if (loadedRestaurantId == restaurantId) {
            return
        }

        // Remembers the selected restaurant
        loadedRestaurantId = restaurantId

        // Updates the screen with the selected restaurant ID
        _uiState.value = RestaurantMenuUiState(restaurantId = restaurantId)

        // Observes both restaurant and menu data from Room
        viewModelScope.launch {
            combine(repository.observeRestaurant(restaurantId), repository.observeFoods(restaurantId)) {
                restaurant, foods ->
                // Produces a new state whenever cached data changes
                _uiState.value.copy(restaurant = restaurant, foods = foods)
            }.collect { newState ->
                // Publishes the latest local data to the UI
                _uiState.value = newState
            }
        }

        // Retrieves the latest restaurant details and menu
        refreshRestaurantMenu(restaurantId)
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun refreshRestaurantMenu(restaurantId: String) {
        viewModelScope.launch {
            // Shows the loading indicator
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            try {
                // Downloads restaurant information and available foods
                repository.refreshRestaurantMenu(restaurantId)
                // Stops the loading indicator
                _uiState.value = _uiState.value.copy(isLoading = false, errorMessage = null)
            } catch (exception: CancellationException) {
                // Preserves coroutine cancellation
                throw exception
            } catch (exception: Exception) {
                // Keeps cached menu data if the backend is unavailable
                _uiState.value = _uiState.value.copy(isLoading = false, errorMessage = errorMessageFor(exception))
            }
        }
    }

    // Converts failures into readable messages
    private fun errorMessageFor(exception: Exception): String {
        return when (exception) {
            is HttpException -> when (exception.code()) {
                401 -> "Your session has expired. Please log in again."
                403 -> "You cannot access this restaurant."
                404 -> "This restaurant or its menu is no longer available."
                else -> "The server could not load this menu."
            }
            is IOException -> "Unable to reach the backend. Showing saved menu data if available."
            else -> "Unable to load this restaurant's menu."
        }
    }
}