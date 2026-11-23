package com.example.moa.feature.auth.register

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.moa.core.data.repository.AuthRepository
import com.example.moa.core.network.ApiError
import com.example.moa.core.network.ApiException
import com.example.moa.core.network.toApiError
import com.example.moa.core.di.AppContainer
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
    val showErrors: Boolean = false,
    val error: ApiError? = null,
    val isRegistered: Boolean = false,
) {
    val isPasswordValid: Boolean get() = password.length >= 8 && password.any(Char::isDigit)
    val isPasswordError: Boolean get() = showErrors && !isPasswordValid
    val canSubmit: Boolean
        get() = name.isNotBlank() && email.isNotBlank() && isPasswordValid && !isLoading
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
        if (!_uiState.value.canSubmit) return

        _uiState.update { it.copy(isLoading = true, error = null) }
        viewModelScope.launch {
            // TEMPORARY: account creation isn't built yet. Sign in anonymously so the next
            // screen (Connect Bank) can call moa-backend with a Firebase ID token.
            authRepository.ensureSignedIn()
                .onSuccess { _uiState.update { it.copy(isLoading = false, isRegistered = true) } }
                .onFailure { e ->
                    val error = (e as? ApiException)?.error ?: e.toApiError()
                    _uiState.update { it.copy(isLoading = false, error = error) }
                }
        }
    }
}
