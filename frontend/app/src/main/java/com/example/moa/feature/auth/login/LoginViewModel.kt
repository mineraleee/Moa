package com.example.moa.feature.auth.login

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

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val error: ApiError? = null,
    val isLoggedIn: Boolean = false,
) {
    val canSubmit: Boolean get() = email.isNotBlank() && password.isNotBlank() && !isLoading
}

class LoginViewModel(
    private val authRepository: AuthRepository = AppContainer.authRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onEmailChange(value: String) = _uiState.update { it.copy(email = value, error = null) }

    fun onPasswordChange(value: String) = _uiState.update { it.copy(password = value, error = null) }

    fun onLoginClick() {
        if (_uiState.value.isLoading) return
        _uiState.update { it.copy(isLoading = true, error = null) }
        viewModelScope.launch {
            // TEMPORARY: email/password login isn't built yet. Sign in anonymously so the
            // app gets a Firebase ID token for moa-backend; the typed email/password are ignored.
            authRepository.ensureSignedIn()
                .onSuccess { _uiState.update { it.copy(isLoading = false, isLoggedIn = true) } }
                .onFailure { e ->
                    val error = (e as? ApiException)?.error ?: e.toApiError()
                    _uiState.update { it.copy(isLoading = false, error = error) }
                }
        }
    }
}
