package com.example.moa.ui

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.moa.core.designsystem.component.MoaNavigationBar
import com.example.moa.core.designsystem.component.MoaNavigationBarItem
import com.example.moa.core.designsystem.theme.MoaTheme
import com.example.moa.feature.notifications.navigation.NotificationsRoute
import com.example.moa.feature.pockets.detail.navigation.PocketDetailRoute
import com.example.moa.feature.transactions.navigation.TransactionsRoute
import com.example.moa.navigation.MoaNavHost
import com.example.moa.navigation.BottomNavTab
import com.example.moa.navigation.navigateToBottomNavTab
import com.example.moa.navigation.navigateToLoginAfterSessionExpired
import com.example.moa.core.di.AppContainer
import com.example.moa.core.push.PushNotifications
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import com.example.moa.feature.home.navigation.HomeRoute
import com.example.moa.feature.onboarding.navigation.OnboardingRoute

@Composable
fun MoaApp(navController: NavHostController = rememberNavController()) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination
    val currentTab = BottomNavTab.entries.firstOrNull { currentDestination.isInTab(it) }

    // Logged in from a previous run → open Home directly (decided once, at start).
    val sessionStore = AppContainer.sessionStore
    val startDestination: Any = remember { if (sessionStore.isLoggedIn) HomeRoute else OnboardingRoute }

    // Refresh token rejected (TokenAuthenticator) → back to Login.
    LaunchedEffect(sessionStore) {
        sessionStore.expired.collect { navController.navigateToLoginAfterSessionExpired() }
    }

    // Push notifications: whenever someone is logged in (login, sign up, or app start with a saved
    // session), save this phone's FCM token on the backend so it can send payment / budget alerts.
    LaunchedEffect(sessionStore) {
        sessionStore.session
            .map { it?.user?.uid }
            .distinctUntilChanged()
            .collect { uid -> if (uid != null) AppContainer.pushRepository.registerThisDevice() }
    }

    val context = LocalContext.current
    val notificationPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
    var askedForNotifications by rememberSaveable { mutableStateOf(false) }
    val inMainArea = currentTab != null
    LaunchedEffect(inMainArea) {
        if (inMainArea && !askedForNotifications && !PushNotifications.hasPermission(context)) {
            askedForNotifications = true
            notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    Scaffold(
        // Matches the main tabs' blush background (visible behind the bar's rounded corners).
        containerColor = MoaTheme.colors.backgroundBlush,
        // Each screen handles its own status-bar insets (edge-to-edge headers).
        contentWindowInsets = WindowInsets(0),
        bottomBar = {
            if (currentTab != null) {
                MoaNavigationBar {
                    BottomNavTab.entries.forEach { tab ->
                        MoaNavigationBarItem(
                            selected = tab == currentTab,
                            onClick = { navController.navigateToBottomNavTab(tab) },
                            icon = tab.icon,
                            label = stringResource(tab.label),
                        )
                    }
                }
            }
        },
    ) { innerPadding ->
        MoaNavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier
                .padding(innerPadding)
                // Mark the bottom-bar space as already used, so screens using imePadding()
                // only add (keyboard − bottom bar) instead of the full keyboard height.
                // Without this an empty gap appears above the keyboard.
                .consumeWindowInsets(innerPadding),
        )
    }
}

private fun NavDestination?.isInTab(tab: BottomNavTab): Boolean {
    if (this?.hierarchy?.any { it.hasRoute(tab.routeClass) } == true) return true
    // Sub-pages that are top-level destinations but belong to a tab: keep the bottom bar
    // visible and that tab highlighted (Pocket Detail → Pockets, All Transactions / Notifications → Home).
    val subPages = when (tab) {
        BottomNavTab.POCKETS -> listOf(PocketDetailRoute::class)
        BottomNavTab.HOME -> listOf(TransactionsRoute::class, NotificationsRoute::class)
        else -> return false
    }
    return this?.hierarchy?.any { destination -> subPages.any { destination.hasRoute(it) } } == true
}
