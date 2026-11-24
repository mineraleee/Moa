package com.example.moa.feature.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.moa.R
import com.example.moa.core.data.repository.AuthRepository
import com.example.moa.core.data.repository.PocketRepository
import com.example.moa.core.data.repository.TransactionRepository
import com.example.moa.core.di.AppContainer
import com.example.moa.core.model.BankAccount
import com.example.moa.core.model.UserProfile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ProfileUiState(
    val user: UserProfile,
    val connectedBanks: List<BankAccount>,
    val bankToDisconnect: BankAccount? = null,
)

class ProfileViewModel(
    private val authRepository: AuthRepository = AppContainer.authRepository,
    private val pocketRepository: PocketRepository = AppContainer.pocketRepository,
    private val transactionRepository: TransactionRepository = AppContainer.transactionRepository,
) : ViewModel() {

    // TODO: name, email and connected banks are still mock — moa-backend has no profile/accounts endpoint yet.
    private val _uiState = MutableStateFlow(MockProfile)
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

//  Called each time Profile becomes visible: refresh the pocket / transaction counts.
    fun onScreenShown() {
        viewModelScope.launch {
            pocketRepository.getPockets().onSuccess { pockets ->
                _uiState.update { it.copy(user = it.user.copy(pocketCount = pockets.size)) }
            }
            transactionRepository.getTransactions().onSuccess { transactions ->
                _uiState.update { it.copy(user = it.user.copy(transactionCount = transactions.size)) }
            }
        }
    }

    // Disconnect a bank

    fun onDisconnectClick(bank: BankAccount) = _uiState.update { it.copy(bankToDisconnect = bank) }

    fun onDisconnectDismiss() = _uiState.update { it.copy(bankToDisconnect = null) }

    fun onDisconnectConfirm() {
        val bank = _uiState.value.bankToDisconnect ?: return
        // TODO: call the backend once moa-backend exposes a disconnect endpoint (e.g. DELETE /bank).
        //  For now only the local list changes; existing transactions are untouched, as the dialog says.
        _uiState.update { state ->
            state.copy(
                bankToDisconnect = null,
                connectedBanks = state.connectedBanks.filterNot { it.id == bank.id },
            )
        }
    }

    /**
     * Signs out of Firebase. Note: with the temporary anonymous login, signing back in creates
     * a NEW anonymous user, so the bank has to be connected again.
     */
    fun onLogoutClick() = authRepository.signOut()
}

internal val MockProfile = ProfileUiState(
    user = UserProfile(
        name = "CAUde Kim",
        email = "caude.kim@gmail.com",
        pocketCount = 4,
        transactionCount = 126,
    ),
    connectedBanks = listOf(
        BankAccount(id = "hana-1", bankName = "Hana Bank", cardLast4 = "1234", logo = R.drawable.img_bank_hana),
    ),
)
