package com.app.foodcustomer.presentation.orders

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.app.foodcustomer.data.repository.CustomerOrderRepository
import com.app.foodcustomer.domain.model.OrderHistoryUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

// Handles customer order history and pending orders
@HiltViewModel
class OrderHistoryViewModel @Inject constructor(private val customerOrderRepository: CustomerOrderRepository): ViewModel() {
    // Stores the current order history state to compose
    private val _uiState = MutableStateFlow(OrderHistoryUiState())
    // Exposes order history state to compose
    val uiState: StateFlow<OrderHistoryUiState> = _uiState.asStateFlow()

    init {
        // Observes pending order stored locally
        observePendingOrders()
        // Retrieves confirmed orders from the backend
        refreshOrders()
    }

    // Observes the customer's locally queued orders
    private fun observePendingOrders() {
        viewModelScope.launch {
            customerOrderRepository.observePendingOrders().collect { pending ->
                _uiState.value = _uiState.value.copy(pendingOrders = pending)
            }
        }
    }

    // Retrieves the customer's confirmed orders
    fun refreshOrders() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            try {
                // Retrieves order history from the authenticated backend
                val orders = customerOrderRepository.getOrderHistory()
                _uiState.value = _uiState.value.copy(orders = orders, isLoading = false, errorMessage = null)
            } catch (exception: CancellationException) {
                // Preserves coroutine cancellation
                throw exception
            } catch (exception: Exception) {
                // Retains local pending orders if the network is unavailable
                _uiState.value = _uiState.value.copy(isLoading = false, errorMessage = exception.message ?: "Unable to retrieve your order history.")
            }
        }
    }
}