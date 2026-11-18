package com.example.moa.feature.bank.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import androidx.navigation.compose.composable
import com.example.moa.feature.bank.connect.ConnectBankScreen
import kotlinx.serialization.Serializable

@Serializable
data object ConnectBankRoute

fun NavController.navigateToConnectBank(navOptions: NavOptions? = null) = navigate(ConnectBankRoute, navOptions)

fun NavGraphBuilder.connectBankScreen(
    onBackClick: () -> Unit,
    onGoHomeClick: () -> Unit,
) {
    composable<ConnectBankRoute> {
        ConnectBankScreen(
            onBackClick = onBackClick,
            onGoHomeClick = onGoHomeClick,
        )
    }
}
