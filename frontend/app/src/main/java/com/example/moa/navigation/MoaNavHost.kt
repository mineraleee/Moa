package com.example.moa.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.navOptions
import com.example.moa.feature.auth.navigation.LoginRoute
import com.example.moa.feature.auth.navigation.RegisterRoute
import com.example.moa.feature.auth.navigation.forgotPasswordScreen
import com.example.moa.feature.auth.navigation.loginScreen
import com.example.moa.feature.auth.navigation.navigateToForgotPassword
import com.example.moa.feature.auth.navigation.navigateToLogin
import com.example.moa.feature.auth.navigation.navigateToRegister
import com.example.moa.feature.auth.navigation.registerScreen
import com.example.moa.feature.bank.navigation.connectBankScreen
import com.example.moa.feature.bank.navigation.navigateToConnectBank
import com.example.moa.feature.currency.navigation.currencyScreen
import com.example.moa.feature.home.navigation.HomeRoute
import com.example.moa.feature.home.navigation.homeScreen
import com.example.moa.feature.notifications.navigation.navigateToNotifications
import com.example.moa.feature.notifications.navigation.notificationsScreen
import com.example.moa.feature.onboarding.navigation.OnboardingRoute
import com.example.moa.feature.onboarding.navigation.onboardingScreen
import com.example.moa.feature.pockets.detail.navigation.navigateToPocketDetail
import com.example.moa.feature.pockets.detail.navigation.pocketDetailScreen
import com.example.moa.feature.pockets.navigation.pocketsScreen
import com.example.moa.feature.transactions.navigation.navigateToTransactions
import com.example.moa.feature.transactions.navigation.transactionsScreen
import com.example.moa.feature.profile.navigation.profileGraph

@Composable
fun MoaNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier,
    /** [HomeRoute] when a saved session exists, otherwise [OnboardingRoute]. */
    startDestination: Any = OnboardingRoute,
) {
    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier,
    ) {
        // ── Auth ──
        onboardingScreen(
            onCreateAccountClick = { navController.navigateToRegister() },
            onLoginClick = { navController.navigateToLogin() },
        )
        loginScreen(
            onBackClick = { navController.popBackStack() },
            onSignUpClick = {
                navController.navigateToRegister(navOptions { popUpTo<LoginRoute> { inclusive = true } })
            },
            onForgotPasswordClick = { email -> navController.navigateToForgotPassword(email) },
            onLoginSuccess = { navController.navigateToMain() },
        )
        forgotPasswordScreen(
            onBackClick = { navController.popBackStack() },
            // After the reset (or "Log in"), go back to the Login screen underneath.
            onLoginClick = { navController.popBackStack() },
        )
        registerScreen(
            onBackClick = { navController.popBackStack() },
            onLoginClick = {
                navController.navigateToLogin(navOptions { popUpTo<RegisterRoute> { inclusive = true } })
            },
            onTermsClick = { /* TODO: open Terms */ },
            onPrivacyClick = { /* TODO: open Privacy Policy */ },
            onRegisterSuccess = {
                navController.navigateToMain()
                navController.navigateToConnectBank()
            },
        )

        // Main (bottom bar tabs)
        homeScreen(
            onAddCardClick = { navController.navigateToConnectBank() },
            onSeeAllPocketsClick = { navController.navigateToBottomNavTab(BottomNavTab.POCKETS) },
            onPocketClick = { pocketId -> navController.navigateToPocketDetail(pocketId) },
            onSeeAllTransactionsClick = { navController.navigateToTransactions() },
            onNotificationsClick = { navController.navigateToNotifications() },
        )
        transactionsScreen(onBackClick = { navController.popBackStack() })
        notificationsScreen(onBackClick = { navController.popBackStack() })
        pocketsScreen(onPocketClick = { navController.navigateToPocketDetail(it.id) })
        pocketDetailScreen(onBackClick = { navController.popBackStack() })
        currencyScreen()
        profileGraph(
            onConnectBankClick = { navController.navigateToConnectBank() },
            onLoggedOut = {
                navController.navigate(OnboardingRoute) {
                    popUpTo(navController.graph.id) { inclusive = true }
                }
            },
        ) {
            connectBankScreen(
                onBackClick = { navController.popBackStack() },
                // Plain pop (no saveState) so Connect Bank isn't restored next time Profile is opened.
                onGoHomeClick = { navController.popBackStack<HomeRoute>(inclusive = false) },
            )
        }
    }
}

/** Session could not be refreshed: clear everything and ask the user to log in again. */
fun NavHostController.navigateToLoginAfterSessionExpired() {
    navigate(OnboardingRoute) {
        popUpTo(graph.id) { inclusive = true }
    }
    navigateToLogin()
}

// Enter the main area, removing onboarding/auth screens from the back stack.
private fun NavHostController.navigateToMain() {
    navigate(HomeRoute) {
        popUpTo(graph.id) { inclusive = true }
    }
}

/**
 * Switch bottom-bar tab: keeps a single copy of each tab and saves/restores its inner stack.
 * Home is the root of the main area, so everything above it is popped (and saved).
 */
fun NavHostController.navigateToBottomNavTab(tab: BottomNavTab) {
    navigate(tab.route) {
        // Pop everything above Home (including other tabs' sub-screens)
        popUpTo<HomeRoute> {
            inclusive = false
            saveState = false // don't save sub-screen state
        }
        launchSingleTop = true
        restoreState = false // always land on the tab's root screen
    }
}
