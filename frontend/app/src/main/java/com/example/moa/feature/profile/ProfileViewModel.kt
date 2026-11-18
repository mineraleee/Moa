package com.example.moa.feature.profile

import androidx.lifecycle.ViewModel
import com.example.moa.R
import com.example.moa.core.model.BankAccount
import com.example.moa.core.model.UserProfile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class ProfileUiState(
    val user: UserProfile,
    val connectedBanks: List<BankAccount>,
)

class ProfileViewModel : ViewModel() {

    // TODO: replace the mock with data from the user / bank repositories once the API is ready.
    private val _uiState = MutableStateFlow(MockProfile)
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    fun onLogoutClick() {
        // TODO: clear the session/token once auth is wired to the backend.
    }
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
