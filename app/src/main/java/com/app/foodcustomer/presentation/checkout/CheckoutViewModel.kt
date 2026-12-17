package com.app.foodcustomer.presentation.checkout

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.app.foodcustomer.data.repository.CustomerOrderRepository
import com.app.foodcustomer.domain.model.CheckoutUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

// Handles checkout and order operations
@HiltViewModel
class CheckoutViewModel @Inject constructor(
    // Provides checkout and order operations
    private val customerOrderRepository: CustomerOrderRepository
): ViewModel() {
    // Stores the current checkout state
    private val _uiState = MutableStateFlow(CheckoutUiState())

    // Exposes the checkout state to compose
    val uiState: StateFlow<CheckoutUiState> = _uiState.asStateFlow()

    // Updates the delivery address
    fun updateDeliveryAddress(value: String){
        _uiState.value = _uiState.value.copy(deliveryAddress = value, message = null)
    }

    // Updates the contact phone number
    fun updateContactPhone(value: String) {
        _uiState.value = _uiState.value.copy(contactPhone = value, message = null)
    }

    // Updates the optional customer note
    fun updateCustomerNote(value: String) {
        _uiState.value = _uiState.value.copy(customerNote = value, message = null)
    }

    // Saves the order locally and schedules backend synchronization
    fun submitOrder() {
        // Prevents duplicate button submissions
        if (_uiState.value.isSubmitting) return
        viewModelScope.launch {  
            // Reads the current form values
            val currentState = _uiState.value

            // Displays the processing state
            _uiState.value = currentState.copy(isSubmitting = true, message = null)
            try {
                // Saves the order request in Room
                val pendingOrderId = customerOrderRepository.submitOrder(
                    deliveryAddress = currentState.deliveryAddress,
                    contactPhone = currentState.contactPhone,
                    customerNote = currentState.customerNote
                )

                // Confirm that the current request has been safely saved locally
                _uiState.value = _uiState.value.copy(isSubmitting = false, submittedOrderId = pendingOrderId, message = "Your order has been saved and queued for submission.")
            } catch (exception: CancellationException) {
                // Preserves coroutine cancellation
                throw exception
            } catch (exception: Exception) {
                // Displays the reason checkout could not be completed
                _uiState.value = _uiState.value.copy(isSubmitting = false, message = exception.message ?: "Unable to submit your order.")
            }
        }
    }
}