package com.example.moa.feature.pockets.detail.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.example.moa.feature.pockets.detail.PocketDetailScreen
import kotlinx.serialization.Serializable

@Serializable
data class PocketDetailRoute(val pocketId: String)

fun NavController.navigateToPocketDetail(pocketId: String) = navigate(PocketDetailRoute(pocketId))

fun NavGraphBuilder.pocketDetailScreen(onBackClick: () -> Unit) {
    composable<PocketDetailRoute> { backStackEntry ->
        val route = backStackEntry.toRoute<PocketDetailRoute>()
        PocketDetailScreen(pocketId = route.pocketId, onBackClick = onBackClick)
    }
}
