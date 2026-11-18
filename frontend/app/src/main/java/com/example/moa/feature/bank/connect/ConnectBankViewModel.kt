package com.example.moa.feature.bank.connect

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class ConnectBankUiState(
    val accountName: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    /** Non-null once the bank is linked → shows the success dialog. */
    val connectedBankName: String? = null,
)

class ConnectBankViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(ConnectBankUiState())
    val uiState: StateFlow<ConnectBankUiState> = _uiState.asStateFlow()

    fun onAccountNameChange(value: String) = _uiState.update { it.copy(accountName = value) }

    fun onPasswordChange(value: String) = _uiState.update { it.copy(password = value) }

    fun onConnectClick() {
        // TODO: call the bank-link API. Mock: always succeeds with a fake bank.
        _uiState.update { it.copy(connectedBankName = MOCK_BANK_NAME) }
    }

    fun onSuccessDialogDismiss() = _uiState.update { it.copy(connectedBankName = null) }

    private companion object {
        const val MOCK_BANK_NAME = "Mock Bank"
    }
}
