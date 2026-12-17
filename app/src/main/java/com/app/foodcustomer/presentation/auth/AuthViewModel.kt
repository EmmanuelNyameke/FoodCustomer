
package com.app.foodcustomer.presentation.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.app.foodcustomer.core.datastore.CustomerSession
import com.app.foodcustomer.domain.repository.CustomerAuthRepository
import com.app.foodcustomer.presentation.auth.model.AuthUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import java.io.IOException
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import retrofit2.HttpException

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val repository: CustomerAuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState

    // Restores the saved customer session from DataStore.
    val session: StateFlow<CustomerSession?> = repository.session.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = null
    )

    // Updates form fields and clears previous errors.
    fun updateForm(update: AuthUiState.() -> AuthUiState) {
        _uiState.update { current ->
            update(current).copy(errorMessage = null)
        }
    }

    // Switches between registration and login.
    fun toggleAuthMode() {
        _uiState.update { current ->
            current.copy(
                isRegisterMode = !current.isRegisterMode,
                errorMessage = null
            )
        }
    }

    // Validates the form before making a request.
    fun submit() {
        val form = _uiState.value

        if (form.isLoading) return

        val validationError = validate(form)

        if (validationError != null) {
            _uiState.update {
                it.copy(errorMessage = validationError)
            }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    errorMessage = null
                )
            }

            try {
                if (form.isRegisterMode) {
                    // Split the full name into the first name and remaining last name
                    val nameParts = form.fullName.trim()
                        .split(Regex("\\s+"), limit = 2)
                    // Submit the separate names
                    repository.register(
                        firstName = nameParts[0],
                        lastName = nameParts[1],
                        email = form.email.trim(),
                        phoneNumber = form.phoneNumber.trim(),
                        password = form.password
                    )
                } else {
                    repository.login(
                        email = form.email.trim(),
                        password = form.password
                    )
                }
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                // Display the actual user-friendly failure message.
                _uiState.update {
                    it.copy(
                        errorMessage = errorMessageFor(exception)
                    )
                }
            } finally {
                // Always stop loading when the request finishes.
                _uiState.update {
                    it.copy(isLoading = false)
                }
            }
        }
    }

    // Checks registration and login fields.
    private fun validate(form: AuthUiState): String? {
        if (form.isRegisterMode) {
            // Separate the entered full name into its first and last name
            val nameParts = form.fullName.trim().split(Regex("\\s+"), limit = 2)
            if (nameParts.size < 2 || nameParts[0].isBlank() || nameParts[1].isBlank()) {
                return "Enter your first and last name."
            }
        }

        if (form.isRegisterMode && form.phoneNumber.isBlank()) {
            return "Enter your phone number."
        }

        val emailPattern =
            Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

        if (!emailPattern.matches(form.email.trim())) {
            return "Enter a valid email address."
        }

        if (form.password.length < 8) {
            return "Password must contain at least 8 characters."
        }

        if (form.isRegisterMode &&
            form.password != form.confirmPassword
        ) {
            return "Passwords do not match."
        }

        return null
    }

    // Clears the saved session.
    fun logout() {
        viewModelScope.launch {
            try {
                repository.logout()
                _uiState.update {
                    it.copy(errorMessage = null)
                }
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                _uiState.update {
                    it.copy(
                        errorMessage =
                            "Could not log out. Please try again."
                    )
                }
            }
        }
    }

    // Converts failures into useful messages.
    private fun errorMessageFor(exception: Exception): String {
        return when (exception) {
            is HttpException -> when (exception.code()) {
                400 ->
                    "Some information is invalid. Check the form and try again."

                401 ->
                    "The email or password is incorrect."

                409 ->
                    "An account with these details may already exist."

                else ->
                    "The server could not complete the request. Try again."
            }

            is IOException ->
                "Cannot reach the server. Please try again later."

            else ->
                "Authentication failed. Please try again."
        }
    }
}
