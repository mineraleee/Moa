package com.example.moa.feature.auth.forgotpassword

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

/** Forgot password is a two-step flow on one screen. */
enum class ForgotPasswordStep {
    /** Enter the email → POST /auth/forgot-password. */
    EMAIL,
    /** Enter the 6-digit code + a new password → POST /auth/reset-password. */
    RESET,
}

data class ForgotPasswordUiState(
    val step: ForgotPasswordStep = ForgotPasswordStep.EMAIL,
    val email: String = "",
    val code: String = "",
    val newPassword: String = "",
    val isLoading: Boolean = false,
    /** Set after a submit attempt so field errors only appear once the user tried. */
    val showErrors: Boolean = false,
    /** Backend/network error, e.g. 400 "Wrong or expired code". */
    val error: ApiError? = null,
    /** "We sent a new code" after tapping Resend. */
    val codeResent: Boolean = false,
    /** Password changed → success dialog, then back to Login. */
    val isPasswordReset: Boolean = false,
) {
    val isEmailValid: Boolean get() = Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()
    val isCodeValid: Boolean get() = code.length == CODE_LENGTH
    /** Same rule as sign up: "Use 8 or more characters with a number." */
    val isPasswordValid: Boolean get() = newPassword.length >= 8 && newPassword.any(Char::isDigit)

    val isEmailError: Boolean get() = showErrors && !isEmailValid
    val isCodeError: Boolean get() = showErrors && !isCodeValid
    val isPasswordError: Boolean get() = showErrors && !isPasswordValid

    companion object {
        const val CODE_LENGTH = 6
    }
}

class ForgotPasswordViewModel(
    private val authRepository: AuthRepository = AppContainer.authRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ForgotPasswordUiState())
    val uiState: StateFlow<ForgotPasswordUiState> = _uiState.asStateFlow()

    /** Pre-fill the email typed on the Login screen (only once, only if still empty). */
    fun prefillEmail(email: String) = _uiState.update {
        if (it.email.isBlank() && email.isNotBlank()) it.copy(email = email.trim()) else it
    }

    fun onEmailChange(value: String) = _uiState.update { it.copy(email = value, error = null) }

    fun onCodeChange(value: String) = _uiState.update {
        it.copy(code = value.filter(Char::isDigit).take(ForgotPasswordUiState.CODE_LENGTH), error = null)
    }

    fun onNewPasswordChange(value: String) = _uiState.update { it.copy(newPassword = value, error = null) }

    // Step 1: send the code

    fun onSendCodeClick() {
        val state = _uiState.value
        if (state.isLoading) return
        if (!state.isEmailValid) {
            _uiState.update { it.copy(showErrors = true) }
            return
        }
        requestCode(onSent = {
            // Fresh step 2: no leftover field errors from step 1.
            it.copy(step = ForgotPasswordStep.RESET, showErrors = false, code = "", newPassword = "")
        })
    }

//    case: resend code
    fun onResendCodeClick() {
        if (_uiState.value.isLoading) return
        requestCode(onSent = { it.copy(codeResent = true, code = "") })
    }

    private fun requestCode(onSent: (ForgotPasswordUiState) -> ForgotPasswordUiState) {
        val email = _uiState.value.email
        _uiState.update { it.copy(isLoading = true, error = null, codeResent = false) }
        viewModelScope.launch {
            authRepository.requestPasswordReset(email)
                .onSuccess { _uiState.update { onSent(it.copy(isLoading = false)) } }
                .onFailure { e -> _uiState.update { it.copy(isLoading = false, error = e.apiError) } }
        }
    }

    // Step 2: reset the password

    fun onResetPasswordClick() {
        val state = _uiState.value
        if (state.isLoading) return
        if (!state.isCodeValid || !state.isPasswordValid) {
            _uiState.update { it.copy(showErrors = true) }
            return
        }
        _uiState.update { it.copy(isLoading = true, error = null, codeResent = false) }
        viewModelScope.launch {
            authRepository.resetPassword(state.email, state.code, state.newPassword)
                .onSuccess { _uiState.update { it.copy(isLoading = false, isPasswordReset = true) } }
                .onFailure { e -> _uiState.update { it.copy(isLoading = false, error = e.apiError) } }
        }
    }

    /** Back on step 2 returns to step 1 (e.g. to fix a typo in the email). */
    fun onBackToEmailStep() = _uiState.update {
        it.copy(step = ForgotPasswordStep.EMAIL, showErrors = false, error = null, codeResent = false)
    }
}
