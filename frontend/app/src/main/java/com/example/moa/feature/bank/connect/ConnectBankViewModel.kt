package com.example.moa.feature.bank.connect

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.moa.core.data.repository.BankRepository
import com.example.moa.core.network.ApiError
import com.example.moa.core.network.ApiException
import com.example.moa.core.network.toApiError
import com.example.moa.core.di.AppContainer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ConnectBankUiState(
//  Bank login ID, e.g. "minji.demo"
    val accountName: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
//  Set when the user taps Connect with an empty field
    val showEmptyFieldsError: Boolean = false,
    val error: ApiError? = null,
//  Non-null once the bank is linked → shows the success dialog
    val importedTransactions: Int? = null,
) {
    val canSubmit: Boolean get() = accountName.isNotBlank() && password.isNotBlank() && !isLoading
}

class ConnectBankViewModel(
    private val bankRepository: BankRepository = AppContainer.bankRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ConnectBankUiState())
    val uiState: StateFlow<ConnectBankUiState> = _uiState.asStateFlow()

    fun onAccountNameChange(value: String) =
        _uiState.update { it.copy(accountName = value, showEmptyFieldsError = false, error = null) }

    fun onPasswordChange(value: String) =
        _uiState.update { it.copy(password = value, showEmptyFieldsError = false, error = null) }

    fun onConnectClick() {
        val state = _uiState.value
        if (state.isLoading) return
        if (!state.canSubmit) {
            _uiState.update { it.copy(showEmptyFieldsError = true) }
            return
        }

        _uiState.update { it.copy(isLoading = true, error = null) }
        viewModelScope.launch {
            bankRepository.connect(state.accountName, state.password)
                .onSuccess { connection ->
                    _uiState.update {
                        it.copy(isLoading = false, password = "", importedTransactions = connection.newTransactions)
                    }
                }
                .onFailure { e ->
                    val error = (e as? ApiException)?.error ?: e.toApiError()
                    _uiState.update { it.copy(isLoading = false, error = error) }
                }
        }
    }

    fun onSuccessDialogDismiss() = _uiState.update { it.copy(importedTransactions = null) }
}
