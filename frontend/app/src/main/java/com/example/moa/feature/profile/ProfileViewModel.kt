package com.example.moa.feature.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.moa.core.data.repository.AuthRepository
import com.example.moa.core.data.repository.BankRepository
import com.example.moa.core.data.repository.ProfileRepository
import com.example.moa.core.di.AppContainer
import com.example.moa.core.model.BankAccount
import com.example.moa.core.model.UserProfile
import com.example.moa.core.network.ApiError
import com.example.moa.core.network.apiError
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ProfileUiState(
    /** Null until GET /me/profile answers the first time. */
    val profile: UserProfile? = null,
    val isLoading: Boolean = true,
    /** First load failed → full-screen error with "Try again". */
    val loadError: ApiError? = null,
    /** Disconnect / refresh failed → inline message, data stays visible. */
    val actionError: ApiError? = null,
    /** Non-null → "Disconnect <bank>?" confirmation dialog is open. */
    val bankToDisconnect: BankAccount? = null,
    val isDisconnecting: Boolean = false,
    val isLoggingOut: Boolean = false,
    /** Becomes true after logout → the screen navigates back to Onboarding. */
    val isLoggedOut: Boolean = false,
)

class ProfileViewModel(
    private val profileRepository: ProfileRepository = AppContainer.profileRepository,
    private val bankRepository: BankRepository = AppContainer.bankRepository,
    private val authRepository: AuthRepository = AppContainer.authRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    /** Called each time Profile becomes visible (e.g. back from Connect Bank) → fresh data. */
    fun onScreenShown() = loadProfile()

    fun onRetry() {
        _uiState.update { it.copy(loadError = null) }
        loadProfile()
    }

    private fun loadProfile() {
        viewModelScope.launch {
            val firstLoad = _uiState.value.profile == null
            if (firstLoad) _uiState.update { it.copy(isLoading = true, loadError = null) }
            profileRepository.getProfile()
                .onSuccess { profile -> _uiState.update { it.copy(profile = profile, isLoading = false) } }
                .onFailure { e ->
                    _uiState.update {
                        if (firstLoad) it.copy(isLoading = false, loadError = e.apiError)
                        else it.copy(isLoading = false, actionError = e.apiError)
                    }
                }
        }
    }

    // ---- Disconnect a bank account (DELETE /bank/accounts/{id}) ----

    fun onDisconnectClick(account: BankAccount) =
        _uiState.update { it.copy(bankToDisconnect = account, actionError = null) }

    fun onDisconnectDismiss() = _uiState.update { if (it.isDisconnecting) it else it.copy(bankToDisconnect = null) }

    fun onDisconnectConfirm() {
        val account = _uiState.value.bankToDisconnect ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isDisconnecting = true) }
            bankRepository.disconnect(account.id)
                .onSuccess {
                    _uiState.update { it.copy(isDisconnecting = false, bankToDisconnect = null) }
                    loadProfile() // counts and the account list change on the server
                }
                .onFailure { e ->
                    _uiState.update {
                        it.copy(isDisconnecting = false, bankToDisconnect = null, actionError = e.apiError)
                    }
                }
        }
    }

    fun onDismissActionError() = _uiState.update { it.copy(actionError = null) }

    // ---- Log out ----

    /** POST /auth/logout, then forget the saved tokens (even if the call failed). */
    fun onLogoutClick() {
        if (_uiState.value.isLoggingOut) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoggingOut = true) }
            authRepository.logOut()
            _uiState.update { it.copy(isLoggingOut = false, isLoggedOut = true) }
        }
    }
}
