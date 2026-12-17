package com.app.foodcustomer.presentation.navigation

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.app.foodcustomer.presentation.cart.CartScreen
import com.app.foodcustomer.presentation.cart.CartViewModel
import com.app.foodcustomer.presentation.checkout.CheckoutScreen
import com.app.foodcustomer.presentation.orders.OrderHistoryScreen
import com.app.foodcustomer.presentation.restaurant.RestaurantDiscoveryScreen
import com.app.foodcustomer.presentation.restaurant.RestaurantMenuScreen
import com.app.foodcustomer.ui.components.AnimatedBottomBar
import com.app.foodcustomer.ui.components.BarItem

private object CustomerRoutes {
    const val HOME = "home"
    const val CART = "cart"
    const val CHECKOUT = "checkout"
    const val ORDERS = "orders"
    const val PROFILE = "profile"
    const val RESTAURANT_MENU = "restaurant/{restaurantId}"

    fun restaurantMenu(restaurantId: String): String = "restaurant/$restaurantId"
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination

    // Shared cart state so the badge on the Cart tab stays live
    val cartViewModel: CartViewModel = hiltViewModel()
    val cartState by cartViewModel.uiState.collectAsStateWithLifecycle()

    val barItems = listOf(
        BarItem(
            route = CustomerRoutes.HOME,
            label = "Home",
            selectedIcon = Icons.Filled.Home,
            unselectedIcon = Icons.Outlined.Home
        ),
        BarItem(
            route = CustomerRoutes.CART,
            label = "Cart",
            selectedIcon = Icons.Filled.ShoppingCart,
            unselectedIcon = Icons.Outlined.ShoppingCart,
            badgeCount = cartState.totalQuantity
        ),
        BarItem(
            route = CustomerRoutes.ORDERS,
            label = "Orders",
            selectedIcon = Icons.AutoMirrored.Filled.ReceiptLong,
            unselectedIcon = Icons.AutoMirrored.Outlined.ReceiptLong
        ),
        BarItem(
            route = CustomerRoutes.PROFILE,
            label = "Profile",
            selectedIcon = Icons.Filled.Person,
            unselectedIcon = Icons.Outlined.Person
        )
    )

    Scaffold(
        containerColor = Color.Transparent,
        bottomBar = {
            AnimatedBottomBar(
                items = barItems,
                currentRoute = currentDestination?.route,
                onItemClick = { route ->
                    navController.navigate(route) {
                        popUpTo(navController.graph.findStartDestination().id) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            )
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = CustomerRoutes.HOME,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(CustomerRoutes.HOME) {
                RestaurantDiscoveryScreen(
                    onRestaurantClick = { restaurantId ->
                        navController.navigate(CustomerRoutes.restaurantMenu(restaurantId))
                    }
                )
            }

            composable(
                route = CustomerRoutes.RESTAURANT_MENU,
                arguments = listOf(navArgument("restaurantId") { type = NavType.StringType })
            ) { entry ->
                val restaurantId = entry.arguments?.getString("restaurantId").orEmpty()
                RestaurantMenuScreen(
                    restaurantId = restaurantId,
                    onBackClick = { navController.popBackStack() }
                )
            }

            composable(CustomerRoutes.CART) {
                CartScreen(
                    onCheckoutClick = { navController.navigate(CustomerRoutes.CHECKOUT) },
                    onBrowseRestaurants = {
                        navController.navigate(CustomerRoutes.HOME) {
                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }

            composable(CustomerRoutes.CHECKOUT) {
                // Note: reuse the shared cartViewModel above so the bottom
                // bar badge and the checkout summary stay in sync.
                CheckoutScreen(
                    cartState = cartState,
                    onOrderSubmitted = {
                        navController.navigate(CustomerRoutes.ORDERS) {
                            popUpTo(CustomerRoutes.CART)
                        }
                    }
                )
            }

            composable(CustomerRoutes.ORDERS) {
                OrderHistoryScreen(
                    onBrowseRestaurants = {
                        navController.navigate(CustomerRoutes.HOME) {
                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }

            composable(CustomerRoutes.PROFILE) {
                EmptyStateScreen(
                    title = "Your Profile",
                    message = "Your personal details, delivery addresses and account settings will appear here."
                )
            }
        }
    }
}

@Composable
private fun EmptyStateScreen(title: String, message: String) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(message, style = MaterialTheme.typography.bodyLarge)
    }
}