
package com.app.foodcustomer.presentation.restaurant

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.app.foodcustomer.data.repository.RestaurantRepository
import com.app.foodcustomer.domain.model.RestaurantDiscoveryUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import okio.IOException
import retrofit2.HttpException
import javax.inject.Inject

@RequiresApi(Build.VERSION_CODES.O)
@HiltViewModel
class RestaurantDiscoveryViewModel @Inject constructor(
    private val repository: RestaurantRepository
) : ViewModel() {

    private val _uiState =
        MutableStateFlow(RestaurantDiscoveryUiState())

    val uiState: StateFlow<RestaurantDiscoveryUiState> =
        _uiState.asStateFlow()

    init {
        observeRestaurants()
        observeFoods()
        refreshRestaurants()
    }

    // Observes restaurants from Room.
    private fun observeRestaurants() {
        viewModelScope.launch {
            repository.observeRestaurants().collect { restaurants ->

                _uiState.value = _uiState.value.copy(
                    restaurants = restaurants
                )
            }
        }
    }

    // Observes all foods and groups them by restaurant.
    private fun observeFoods() {
        viewModelScope.launch {
            repository.observeAllFoods().collect { foods ->

                val groupedFoods = foods.groupBy { food ->
                    food.restaurantId
                }

                _uiState.value = _uiState.value.copy(
                    foodsByRestaurant = groupedFoods
                )
            }
        }
    }

    // Downloads restaurants and their menus.
    @RequiresApi(Build.VERSION_CODES.O)
    fun refreshRestaurants() {

        viewModelScope.launch {

            _uiState.value = _uiState.value.copy(
                isLoading = true,
                errorMessage = null
            )

            try {

                // First retrieve all restaurants.
                repository.refreshRestaurants()

                // Read the latest restaurant list.
                val restaurants = repository.observeRestaurants().first()

                // Download each restaurant's menu.
                var menuFailure: Exception? = null

                for (restaurant in restaurants) {

                    try {

                        repository.refreshRestaurantMenu(
                            restaurantId = restaurant.id
                        )

                    } catch (exception: CancellationException) {

                        throw exception

                    } catch (exception: Exception) {

                        // Keep other restaurants loading even if
                        // one restaurant's menu request fails.
                        if (menuFailure == null) {
                            menuFailure = exception
                        }
                    }
                }

                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = if (
                        menuFailure != null && restaurants.isNotEmpty()
                    ) {
                        "Some restaurant menus could not be refreshed. Showing saved foods where available."
                    } else {
                        null
                    }
                )

            } catch (exception: CancellationException) {

                throw exception

            } catch (exception: Exception) {

                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = errorMessageFor(exception)
                )
            }
        }
    }

    // Converts exceptions into readable messages.
    private fun errorMessageFor(exception: Exception): String {

        return when (exception) {

            is HttpException -> when (exception.code()) {

                401 -> "Your session has expired. Please log in again."

                403 -> "Your account cannot access restaurant listings."

                404 -> "The restaurant service was not found."

                else -> "The server could not load restaurants."
            }

            is IOException ->
                "Unable to reach the server. Check your internet connection and try again."

            else ->
                "Unable to load restaurants. Please try again."
        }
    }
}
