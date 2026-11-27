package com.example.moa.feature.bank.connect

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.moa.core.data.repository.BankConnection
import com.example.moa.core.data.repository.BankRepository
import com.example.moa.core.di.AppContainer
import com.example.moa.core.model.Bank
import com.example.moa.core.network.ApiError
import com.example.moa.core.network.apiError
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ConnectBankUiState(
//  From GET /banks; the bundled list is shown until (or if) that call fails
    val banks: List<Bank> = Bank.SUPPORTED,
    val selectedBank: Bank? = null,
    val accountName: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
//  Set when the user taps Connect with an empty field
    val showEmptyFieldsError: Boolean = false,
    val error: ApiError? = null,
//  Non-null once the bank is linked → shows the success dialog
    val connection: BankConnection? = null,
) {
    val canSubmit: Boolean
        get() = selectedBank != null && accountName.isNotBlank() && password.isNotBlank() && !isLoading
}

class ConnectBankViewModel(
    private val bankRepository: BankRepository = AppContainer.bankRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ConnectBankUiState())
    val uiState: StateFlow<ConnectBankUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            bankRepository.getBanks().onSuccess { banks ->
                if (banks.isNotEmpty()) {
                    _uiState.update { state ->
                        // Keep the selection if the user already picked a bank from the bundled list.
                        val selected = state.selectedBank?.let { picked -> banks.firstOrNull { it.code == picked.code } }
                        state.copy(banks = banks, selectedBank = selected)
                    }
                }
            }
        }
    }

    fun onBankSelected(bank: Bank) =
        _uiState.update { it.copy(selectedBank = bank, showEmptyFieldsError = false, error = null) }

    fun onAccountNameChange(value: String) =
        _uiState.update { it.copy(accountName = value, showEmptyFieldsError = false, error = null) }

    fun onPasswordChange(value: String) =
        _uiState.update { it.copy(password = value, showEmptyFieldsError = false, error = null) }

    fun onConnectClick() {
        val state = _uiState.value
        if (state.isLoading) return
        val bank = state.selectedBank
        if (!state.canSubmit || bank == null) {
            _uiState.update { it.copy(showEmptyFieldsError = true) }
            return
        }

        _uiState.update { it.copy(isLoading = true, error = null) }
        viewModelScope.launch {
            bankRepository.connect(bank.code, state.accountName, state.password)
                .onSuccess { connection ->
                    _uiState.update { it.copy(isLoading = false, password = "", connection = connection) }
                }
                .onFailure { e -> _uiState.update { it.copy(isLoading = false, error = e.apiError) } }
        }
    }

    fun onSuccessDialogDismiss() = _uiState.update { it.copy(connection = null) }
}
