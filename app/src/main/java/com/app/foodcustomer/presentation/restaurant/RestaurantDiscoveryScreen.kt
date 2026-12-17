
package com.app.foodcustomer.presentation.restaurant

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.app.foodcustomer.presentation.cart.CartViewModel
import com.app.foodcustomer.presentation.restaurant.utils.FoodMenuCard
import com.app.foodcustomer.ui.theme.GreenPrimary
import com.app.foodcustomer.ui.theme.GreenPrimaryDark

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun RestaurantDiscoveryScreen(
    onRestaurantClick: (String) -> Unit,
    viewModel: RestaurantDiscoveryViewModel = hiltViewModel(),
    cartViewModel: CartViewModel = hiltViewModel()
) {

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val cartState by cartViewModel.uiState.collectAsStateWithLifecycle()

    var searchQuery by rememberSaveable {
        mutableStateOf("")
    }

    // Only display restaurants containing available foods.
    // Search checks both restaurant names and food names.
    val filteredRestaurants = uiState.restaurants.filter { restaurant ->

        val foods = uiState.foodsByRestaurant[restaurant.id]
            .orEmpty()
            .filter { it.available }

        val matchesSearch = searchQuery.isBlank() ||
                restaurant.businessName.contains(
                    searchQuery.trim(),
                    ignoreCase = true
                ) ||
                foods.any { food ->
                    food.name.contains(
                        searchQuery.trim(),
                        ignoreCase = true
                    )
                }

        foods.isNotEmpty() && matchesSearch
    }

    // Header animation.
    val heroAlpha = remember { Animatable(0f) }
    val heroRise = remember { Animatable(30f) }

    LaunchedEffect(Unit) {
        heroAlpha.animateTo(1f, tween(500))

        heroRise.animateTo(
            0f,
            spring(
                dampingRatio = 0.7f,
                stiffness = Spring.StiffnessLow
            )
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        // HEADER
        item(key = "hero") {

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                GreenPrimary,
                                GreenPrimaryDark
                            )
                        )
                    )
                    .statusBarsPadding()
                    .padding(
                        horizontal = 20.dp,
                        vertical = 20.dp
                    )
            ) {

                Column(
                    modifier = Modifier.graphicsLayer {
                        alpha = heroAlpha.value
                        translationY = heroRise.value
                    }
                ) {

                    Text(
                        text = greeting(),
                        color = Color.White.copy(alpha = 0.85f),
                        style = MaterialTheme.typography.bodyMedium
                    )

                    Text(
                        text = "What are you craving today?",
                        color = Color.White,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(Modifier.height(16.dp))

                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = {
                            searchQuery = it
                        },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = {
                            Text("Search restaurants or foods")
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        leadingIcon = {
                            Icon(
                                Icons.Default.Search,
                                contentDescription = null,
                                tint = GreenPrimary
                            )
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White,
                            focusedBorderColor = Color.Transparent,
                            unfocusedBorderColor = Color.Transparent,
                            focusedTextColor = MaterialTheme.colorScheme.onSurface,
                            unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                        )
                    )
                }
            }
        }

        // SECTION HEADER
        item(key = "section-title") {

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        start = 20.dp,
                        end = 8.dp,
                        top = 8.dp
                    ),
                verticalAlignment = Alignment.CenterVertically
            ) {

                Column(
                    modifier = Modifier.weight(1f)
                ) {

                    Text(
                        text = "Discover delicious foods",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = "Explore meals from available restaurants",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                IconButton(
                    onClick = {
                        viewModel.refreshRestaurants()
                    }
                ) {
                    Icon(
                        Icons.Default.Refresh,
                        contentDescription = "Refresh foods",
                        tint = GreenPrimary
                    )
                }
            }
        }

        // ERROR MESSAGE
        uiState.errorMessage?.let { message ->

            item(key = "error") {

                Text(
                    text = message,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(horizontal = 20.dp),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        // LOADING
        if (uiState.isLoading && uiState.restaurants.isEmpty()) {

            item(key = "loading") {

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 48.dp),
                    contentAlignment = Alignment.Center
                ) {

                    CircularProgressIndicator(
                        color = GreenPrimary
                    )
                }
            }
        }

        // EMPTY STATE
        else if (!uiState.isLoading && filteredRestaurants.isEmpty()) {

            item(key = "empty") {

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            horizontal = 32.dp,
                            vertical = 48.dp
                        ),
                    contentAlignment = Alignment.Center
                ) {

                    Text(
                        text = if (searchQuery.isBlank()) {
                            "No foods are currently available."
                        } else {
                            "No foods or restaurants match your search."
                        },
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // RESTAURANTS WITH THEIR FOODS
        items(
            items = filteredRestaurants,
            key = { restaurant -> restaurant.id }
        ) { restaurant ->

            val restaurantFoods = uiState.foodsByRestaurant[
                restaurant.id
            ].orEmpty().filter { it.available }

            AnimatedVisibility(
                visible = true,
                enter = fadeIn(tween(300)) +
                        slideInVertically(tween(300)) { it / 8 }
            ) {

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {

                    // RESTAURANT NAME
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onRestaurantClick(restaurant.id)
                            },
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ) {

                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {

                            Icon(
                                imageVector = Icons.Default.Storefront,
                                contentDescription = null,
                                tint = GreenPrimary
                            )

                            Spacer(Modifier.width(8.dp))

                            Column(
                                modifier = Modifier.weight(1f)
                            ) {

                                Text(
                                    text = restaurant.businessName,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )

                                Text(
                                    text = if (restaurant.open) {
                                        "Open now"
                                    } else {
                                        "Currently closed"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (restaurant.open) {
                                        GreenPrimary
                                    } else {
                                        MaterialTheme.colorScheme.error
                                    }
                                )
                            }

                            Text(
                                text = "${restaurantFoods.size} foods",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    // FOODS BELONGING TO THIS RESTAURANT
                    restaurantFoods.forEach { food ->

                        FoodMenuCard(
                            food = food,
                            onAddToCart = { menuItemId ->

                                cartViewModel.addItem(menuItemId)

                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }

        // CART FEEDBACK
        cartState.message?.let { message ->

            item(key = "cart-message") {

                Text(
                    text = message,
                    color = GreenPrimary,
                    modifier = Modifier.padding(horizontal = 20.dp),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
private fun greeting(): String {

    val hour = java.time.LocalTime.now().hour

    return when (hour) {

        in 5..11 -> "Good morning"

        in 12..16 -> "Good afternoon"

        in 17..21 -> "Good evening"

        else -> "Welcome back"
    }
}
