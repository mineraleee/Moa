package com.example.moa.feature.notifications.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.example.moa.feature.notifications.NotificationsScreen
import kotlinx.serialization.Serializable

/** Notifications list (opened from the Home bell; part of the Home tab). */
@Serializable
data object NotificationsRoute

fun NavController.navigateToNotifications() = navigate(NotificationsRoute) { launchSingleTop = true }

fun NavGraphBuilder.notificationsScreen(onBackClick: () -> Unit) {
    composable<NotificationsRoute> {
        NotificationsScreen(onBackClick = onBackClick)
    }
}
