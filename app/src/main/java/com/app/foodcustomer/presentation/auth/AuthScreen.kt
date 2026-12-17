package com.app.foodcustomer.presentation.auth

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.app.foodcustomer.ui.components.GradientButton
import com.app.foodcustomer.ui.theme.GreenPrimaryLight
import com.app.foodcustomer.ui.theme.GreenPrimary

@Composable
fun AuthScreen(viewModel: AuthViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var passwordVisible by rememberSaveable { mutableStateOf(false) }
    var confirmPasswordVisible by rememberSaveable { mutableStateOf(false) }

    // Animate the hero area in on first composition
    val heroAlpha = remember { Animatable(0f) }
    val heroOffset = remember { Animatable(40f) }
    LaunchedEffect(Unit) {
        heroAlpha.animateTo(1f, tween(500))
        heroOffset.animateTo(0f, spring(dampingRatio = 0.7f))
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(GreenPrimaryLight, MaterialTheme.colorScheme.background)
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 32.dp),
            verticalArrangement = Arrangement.Center
        ) {
            // Hero
            Column(modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 24.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(
                            Brush.linearGradient(listOf(GreenPrimary, GreenPrimary))
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Restaurant, null, tint = androidx.compose.ui.graphics.Color.White)
                }
                Spacer(Modifier.height(16.dp))
                Text(
                    "FoodCustomer",
                    style = MaterialTheme.typography.displaySmall,
                    color = GreenPrimary,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(4.dp))
                AnimatedContent(
                    targetState = state.isRegisterMode,
                    transitionSpec = {
                        (fadeIn(tween(250)) + slideInVertically(tween(250)) { it / 5 })
                            .togetherWith(fadeOut(tween(150)) + slideOutVertically(tween(150)) { -it / 5 })
                    },
                    label = "subtitle"
                ) { register ->
                    Text(
                        if (register) "Create your customer account." else "Log in to order your favourite meals.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Form card
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {

                    // Registration-only fields, animated in/out
                    AnimatedVisibility(
                        visible = state.isRegisterMode,
                        enter = expandVertically(spring()) + fadeIn(tween(250)),
                        exit = shrinkVertically(spring()) + fadeOut(tween(150))
                    ) {
                        Column {
                            OutlinedTextField(
                                value = state.fullName,
                                onValueChange = { v -> viewModel.updateForm { copy(fullName = v) } },
                                modifier = Modifier.fillMaxWidth(),
                                label = { Text("Full name") },
                                leadingIcon = { Icon(Icons.Default.Person, null) },
                                singleLine = true,
                                enabled = !state.isLoading,
                                shape = RoundedCornerShape(14.dp)
                            )
                            Spacer(Modifier.height(12.dp))
                            OutlinedTextField(
                                value = state.phoneNumber,
                                onValueChange = { v -> viewModel.updateForm { copy(phoneNumber = v) } },
                                modifier = Modifier.fillMaxWidth(),
                                label = { Text("Phone Number") },
                                leadingIcon = { Icon(Icons.Default.Phone, null) },
                                singleLine = true,
                                enabled = !state.isLoading,
                                shape = RoundedCornerShape(14.dp),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
                            )
                            Spacer(Modifier.height(12.dp))
                        }
                    }

                    OutlinedTextField(
                        value = state.email,
                        onValueChange = { v -> viewModel.updateForm { copy(email = v) } },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Email address") },
                        leadingIcon = { Icon(Icons.Default.Email, null) },
                        singleLine = true,
                        enabled = !state.isLoading,
                        shape = RoundedCornerShape(14.dp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
                    )

                    Spacer(Modifier.height(12.dp))

                    OutlinedTextField(
                        value = state.password,
                        onValueChange = { v -> viewModel.updateForm { copy(password = v) } },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Password") },
                        leadingIcon = { Icon(Icons.Default.Lock, null) },
                        singleLine = true,
                        enabled = !state.isLoading,
                        shape = RoundedCornerShape(14.dp),
                        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        trailingIcon = {
                            IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                Icon(
                                    if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = "Toggle password"
                                )
                            }
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
                    )

                    AnimatedVisibility(
                        visible = state.isRegisterMode,
                        enter = expandVertically(spring()) + fadeIn(tween(250)),
                        exit = shrinkVertically(spring()) + fadeOut(tween(150))
                    ) {
                        Column {
                            Spacer(Modifier.height(12.dp))
                            OutlinedTextField(
                                value = state.confirmPassword,
                                onValueChange = { v -> viewModel.updateForm { copy(confirmPassword = v) } },
                                modifier = Modifier.fillMaxWidth(),
                                label = { Text("Confirm Password") },
                                leadingIcon = { Icon(Icons.Default.Lock, null) },
                                singleLine = true,
                                enabled = !state.isLoading,
                                shape = RoundedCornerShape(14.dp),
                                visualTransformation = if (confirmPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                                trailingIcon = {
                                    IconButton(onClick = { confirmPasswordVisible = !confirmPasswordVisible }) {
                                        Icon(
                                            if (confirmPasswordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                            contentDescription = "Toggle confirm password"
                                        )
                                    }
                                },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
                            )
                        }
                    }

                    // Error banner
                    AnimatedVisibility(
                        visible = state.errorMessage != null,
                        enter = expandVertically() + fadeIn(),
                        exit = shrinkVertically() + fadeOut()
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 12.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.errorContainer)
                                .padding(12.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.ErrorOutline, null, tint = MaterialTheme.colorScheme.onErrorContainer)
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    state.errorMessage.orEmpty(),
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(20.dp))

                    GradientButton(
                        text = if (state.isRegisterMode) "Create account" else "Log in",
                        onClick = viewModel::submit,
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !state.isLoading,
                        loading = state.isLoading
                    )

                    Spacer(Modifier.height(4.dp))

                    TextButton(
                        onClick = viewModel::toggleAuthMode,
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !state.isLoading
                    ) {
                        Text(
                            if (state.isRegisterMode) "Already have an account? Log in"
                            else "New to FoodCustomer? Create an account"
                        )
                    }
                }
            }
        }
    }
}