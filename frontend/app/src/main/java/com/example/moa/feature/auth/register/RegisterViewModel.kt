package com.example.moa.feature.auth.register

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.moa.core.data.repository.AuthRepository
import com.example.moa.core.di.AppContainer
import com.example.moa.core.network.ApiError
import com.example.moa.core.network.apiError
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RegisterUiState(
    val name: String = "",
    val email: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    /** Set after the first submit attempt so field errors only appear once the user tried. */
    val showErrors: Boolean = false,
    /** Backend/network error, e.g. 409 "This email is already registered". */
    val error: ApiError? = null,
    /** Becomes true once the account is created → the screen moves on to Connect Bank. */
    val isRegistered: Boolean = false,
) {
    val isPasswordValid: Boolean get() = password.length >= 6
    val isEmailValid: Boolean get() = Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()

    val isPasswordError: Boolean get() = showErrors && !isPasswordValid
    val isEmailError: Boolean get() = showErrors && !isEmailValid
    val isNameError: Boolean get() = showErrors && name.isBlank()

    val canSubmit: Boolean
        get() = name.isNotBlank() && isEmailValid && isPasswordValid && !isLoading
}

class RegisterViewModel(
    private val authRepository: AuthRepository = AppContainer.authRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    fun onNameChange(value: String) = _uiState.update { it.copy(name = value, error = null) }

    fun onEmailChange(value: String) = _uiState.update { it.copy(email = value, error = null) }

    fun onPasswordChange(value: String) = _uiState.update { it.copy(password = value, error = null) }

    fun onCreateAccountClick() {
        _uiState.update { it.copy(showErrors = true) }
        val state = _uiState.value
        if (!state.canSubmit) return

        _uiState.update { it.copy(isLoading = true, error = null) }
        viewModelScope.launch {
            authRepository.signUp(state.name, state.email, state.password)
                .onSuccess { _uiState.update { it.copy(isLoading = false, isRegistered = true) } }
                .onFailure { e -> _uiState.update { it.copy(isLoading = false, error = e.apiError) } }
        }
    }
}
