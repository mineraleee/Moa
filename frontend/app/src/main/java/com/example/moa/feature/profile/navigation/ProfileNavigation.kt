package com.example.moa.feature.profile.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import com.example.moa.feature.profile.ProfileScreen
import kotlinx.serialization.Serializable

/** Profile tab graph: Profile → Connect bank (and future profile sub-pages). */
@Serializable
data object ProfileGraph

@Serializable
data object ProfileRoute

fun NavGraphBuilder.profileGraph(
    onConnectBankClick: () -> Unit,
    onLoggedOut: () -> Unit,
    nestedGraphs: NavGraphBuilder.() -> Unit,
) {
    navigation<ProfileGraph>(startDestination = ProfileRoute) {
        composable<ProfileRoute> {
            ProfileScreen(
                onConnectBankClick = onConnectBankClick,
                onLoggedOut = onLoggedOut,
            )
        }
        nestedGraphs()
    }
}
