package com.example.moa.feature.auth.login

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

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    /** Set when Log in is tapped with an empty field. */
    val showMissingFields: Boolean = false,
    /** Backend/network error, e.g. 401 "Wrong email or password". */
    val error: ApiError? = null,
    /** Becomes true once login succeeds → the screen navigates to Home. */
    val isLoggedIn: Boolean = false,
) {
    val canSubmit: Boolean get() = email.isNotBlank() && password.isNotEmpty() && !isLoading
}

class LoginViewModel(
    private val authRepository: AuthRepository = AppContainer.authRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onEmailChange(value: String) =
        _uiState.update { it.copy(email = value, error = null, showMissingFields = false) }

    fun onPasswordChange(value: String) =
        _uiState.update { it.copy(password = value, error = null, showMissingFields = false) }

    fun onLoginClick() {
        val state = _uiState.value
        if (state.isLoading) return
        if (!state.canSubmit) {
            _uiState.update { it.copy(showMissingFields = true) }
            return
        }

        _uiState.update { it.copy(isLoading = true, error = null) }
        viewModelScope.launch {
            authRepository.logIn(state.email, state.password)
                .onSuccess { _uiState.update { it.copy(isLoading = false, isLoggedIn = true) } }
                .onFailure { e -> _uiState.update { it.copy(isLoading = false, error = e.apiError) } }
        }
    }
}
