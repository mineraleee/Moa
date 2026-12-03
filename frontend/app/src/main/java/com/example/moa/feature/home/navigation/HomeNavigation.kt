package com.example.moa.feature.home.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.example.moa.feature.home.HomeScreen
import kotlinx.serialization.Serializable

@Serializable
data object HomeRoute

fun NavGraphBuilder.homeScreen(
    onAddCardClick: () -> Unit,
    onSeeAllPocketsClick: () -> Unit,
    onPocketClick: (pocketId: String) -> Unit,
    onSeeAllTransactionsClick: () -> Unit,
    onNotificationsClick: () -> Unit = {},
) {
    composable<HomeRoute> {
        HomeScreen(
            onAddCardClick = onAddCardClick,
            onSeeAllPocketsClick = onSeeAllPocketsClick,
            onPocketClick = onPocketClick,
            onSeeAllTransactionsClick = onSeeAllTransactionsClick,
            onNotificationsClick = onNotificationsClick,
        )
    }
}
