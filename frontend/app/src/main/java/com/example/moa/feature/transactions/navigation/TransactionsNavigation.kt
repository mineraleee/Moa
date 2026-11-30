package com.example.moa.feature.transactions.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.example.moa.feature.transactions.TransactionsScreen
import kotlinx.serialization.Serializable

/** "See all" transactions (opened from Home; part of the Home tab). */
@Serializable
data object TransactionsRoute

fun NavController.navigateToTransactions() = navigate(TransactionsRoute)

fun NavGraphBuilder.transactionsScreen(onBackClick: () -> Unit) {
    composable<TransactionsRoute> {
        TransactionsScreen(onBackClick = onBackClick)
    }
}
