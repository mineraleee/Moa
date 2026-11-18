package com.example.moa.feature.auth.register

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class RegisterUiState(
    val name: String = "",
    val email: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val showErrors: Boolean = false,
    val isRegistered: Boolean = false,
) {
    val isPasswordValid: Boolean get() = password.length >= 8 && password.any(Char::isDigit)
    val isPasswordError: Boolean get() = showErrors && !isPasswordValid
    val canSubmit: Boolean
        get() = name.isNotBlank() && email.isNotBlank() && isPasswordValid && !isLoading
}

class RegisterViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    fun onNameChange(value: String) = _uiState.update { it.copy(name = value) }

    fun onEmailChange(value: String) = _uiState.update { it.copy(email = value) }

    fun onPasswordChange(value: String) = _uiState.update { it.copy(password = value) }

    fun onCreateAccountClick() {
        _uiState.update { it.copy(showErrors = true) }
        if (!_uiState.value.canSubmit) return
        // TODO: call the register API once the backend endpoint is available. Mock: always succeeds.
        _uiState.update { it.copy(isRegistered = true) }
    }
}
