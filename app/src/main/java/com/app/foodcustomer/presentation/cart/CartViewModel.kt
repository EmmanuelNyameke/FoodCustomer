package com.app.foodcustomer.presentation.cart

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.app.foodcustomer.data.repository.CartRepository
import com.app.foodcustomer.domain.model.CartUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

// Handles shopping cart operations for the customer interface
@HiltViewModel
class CartViewModel @Inject constructor(
    // Provides access to cart operations and local storage
    private val cartRepository: CartRepository
): ViewModel() {
    // Stores the current shopping cart UI state
    private val _uiState = MutableStateFlow(CartUiState())

    // Exposes the cart state to Compose without allowing direct modification
    val uiState: StateFlow<CartUiState> = _uiState.asStateFlow()

    init {
        // Starts observing the cart stored in Room
        observeCart()
    }

    // Observes cart changes and updates the screen automatically
    private fun observeCart() {
        viewModelScope.launch {
            // Room emits a new list whenever the cart changes
            cartRepository.observeCart().collect { cartItems ->
                // Updates the displayed cart items
                _uiState.value = _uiState.value.copy(items = cartItems)
            }
        }
    }

    // Adds a food item to the customer's cart
    fun addItem(menuItemId: String) {
        viewModelScope.launch {
            // Shows that the add operation is being processed
            _uiState.value = _uiState.value.copy(isProcessing = true, message = null)
            try {
                // Adds the selected menu item to Room
                cartRepository.addItem(menuItemId)

                // Displays a successful operation message
                _uiState.value = _uiState.value.copy(isProcessing = false, message = "Item added to your cart.")
            } catch (exception: Exception) {
                // Displays the reason the operation could not be completed
                _uiState.value = _uiState.value.copy(isProcessing = false, message = exception.message ?: "Unable to add this item.")
            }
        }
    }

    // Increases or decreases a cart item's quantity
    fun updateQuantity(menuItemId: String, quantity: Int) {
        viewModelScope.launch {
            try {
                // Saves the new quantity in Room
                cartRepository.updateQuantity(menuItemId = menuItemId, quantity = quantity)
                // Clears any previous operation message
                _uiState.value = _uiState.value.copy(message = null)
            } catch (exception: Exception) {
                // Displays any quantity validation error
                _uiState.value = _uiState.value.copy(message = exception.message ?: "Unable to update quantity.")
            }
        }
    }

    // Removes a food item from the cart
    fun removeItem(menuItemId: String) {
        viewModelScope.launch {
            try {
                // Deletes the selected item from Room
                cartRepository.removeItem(menuItemId)
                // Displays confirmation
                _uiState.value = _uiState.value.copy(message = "Item removed from your cart.")
            } catch (exception: Exception) {
                // Displays any deletion error
                _uiState.value = _uiState.value.copy(message = exception.message ?: "Unable to remove this item.")
            }
        }
    }

    // Removes every item from the customer's cart
    fun clearCart() {
        viewModelScope.launch {
            try {
                // Clears the local cart
                cartRepository.clearCart()
                // Displays confirmation
                _uiState.value = _uiState.value.copy(message = "Your cart has been cleared.")
            } catch (exception: Exception) {
                // Displays any clearing error
                _uiState.value = _uiState.value.copy(message = exception.message ?: "Unable to clear your cart.")
            }
        }
    }

    // Clears the current message after it has been displayed
    fun clearMessage() {
        _uiState.value = _uiState.value.copy(message = null)
    }
}