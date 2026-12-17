package com.app.foodcustomer

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.app.foodcustomer.presentation.auth.AuthViewModel
import com.app.foodcustomer.presentation.auth.CustomerSessionRoot
import com.app.foodcustomer.ui.theme.FoodCustomerTheme
import dagger.hilt.android.AndroidEntryPoint

// Main android activity which starts the Compose interface and provides the Hilt activity entry point
@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    // Hilt creates the ViewModel and supplies its repository dependencies
    private val authViewModel: AuthViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Edge-to-edge with a transparent status bar and light (white) icons.
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(
                Color.TRANSPARENT,
                Color.TRANSPARENT
            )
        )

        // Creates the compose interface
        setContent {
            FoodCustomerTheme {
                // Transparent Surface so it doesn't paint a solid background
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = androidx.compose.ui.graphics.Color.Transparent
                ) {
                    CustomerSessionRoot(viewModel = authViewModel)
                }
            }
        }
    }
}