package com.app.foodcustomer.presentation.auth

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.app.foodcustomer.presentation.navigation.AppNavigation

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun CustomerSessionRoot(viewModel: AuthViewModel) {
    // Observe the initial session and later login/logout changes
    val session by viewModel.session.collectAsStateWithLifecycle()

    // A null session means the initial DataStore value has not arrived yet
    if (session == null) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
        return
    }

    // Show authentication until a non-empty access token is restored
    if (session?.isAuthenticated != true) {
        AuthScreen(viewModel = viewModel)
        return
    }

    // Keep the existing customer navigation available after login
    Column(modifier = Modifier.fillMaxSize()) {

        // Existing Home, Orders and Profile navigation remains in place
        Box(modifier = Modifier.fillMaxSize().weight(1f)) {
            AppNavigation()
        }
    }
}