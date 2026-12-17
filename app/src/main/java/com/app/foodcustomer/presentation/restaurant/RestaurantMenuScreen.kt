package com.app.foodcustomer.presentation.restaurant

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.app.foodcustomer.presentation.cart.CartViewModel
import com.app.foodcustomer.presentation.restaurant.utils.FoodMenuCard

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun RestaurantMenuScreen(
    // Public UUID of the selected restaurant
    restaurantId: String,
    // Returns the customer to restaurant discovery
    onBackClick: () -> Unit,
    // Provides the menu ViewModel through Hilt
    viewModel: RestaurantMenuViewModel = hiltViewModel(),
    // Provides the shopping cart ViewModel through Hilt
    cartViewModel: CartViewModel = hiltViewModel()

) {
    // Observes the restaurant and menu state
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    // Observes cart messages after add-to-cart operations
    val cartState by cartViewModel.uiState.collectAsStateWithLifecycle()
    // Loads the selected restaurant when its ID changes
    LaunchedEffect(restaurantId) { viewModel.loadRestaurant(restaurantId) }
    Column(modifier = Modifier.fillMaxSize()) {
        // Top navigation row
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Navigates back to restaurant discovery
            IconButton(onClick = onBackClick) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back"
                )
            }

            // Displays the restaurant name
            Text(
                text = uiState.restaurant?.businessName ?: "Restaurant menu",
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            // Refreshes the selected restaurant's menu
            IconButton(onClick = { viewModel.refreshRestaurantMenu(restaurantId) }) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = "Refresh Menu"
                )
            }
        }

        // Displays the restaurant's open/closed status
        uiState.restaurant?.let { restaurant ->
            Text(
                text = if (restaurant.open) {
                    "Currently open"
                } else {
                    "Currently closed"
                },
                modifier = Modifier.padding(horizontal = 20.dp),
                color = if (restaurant.open) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.error
                },
                style = MaterialTheme.typography.bodyMedium
            )
        }

        // Displays cart operation feedback
        cartState.message?.let { message ->
            Text(
                text = message,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.bodyMedium,

            )
        }

        // Displays any backend or network error
        uiState.errorMessage?.let { message ->
            Text(
                text = message,
                modifier = Modifier.padding(horizontal = 20.dp),
                color = MaterialTheme.colorScheme.error
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Shows loading only when no cached menu is available
        if (uiState.isLoading && uiState.foods.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize().weight(1f),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else if (uiState.foods.isEmpty()) {
            // Shows an empty state when the restaurant has no available food
            Box(
                modifier = Modifier.fillMaxSize().weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "This restaurant has no available menu items.",
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        } else {
            // Displays the restaurant's cached menu
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(
                    items = uiState.foods,
                    key = { food -> food.id }
                ) { food ->
                    FoodMenuCard(
                        food = food,
                        onAddToCart = { menuItemId -> cartViewModel.addItem(menuItemId) }
                    )
                }
            }
        }
    }
}