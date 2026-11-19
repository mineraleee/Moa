package com.example.moa.feature.currency.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.example.moa.feature.currency.CurrencyScreen
import kotlinx.serialization.Serializable

@Serializable
data object CurrencyRoute

fun NavGraphBuilder.currencyScreen() {
    composable<CurrencyRoute> {
        CurrencyScreen()
    }
}
