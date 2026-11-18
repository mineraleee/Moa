package com.example.moa.feature.onboarding.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.example.moa.feature.onboarding.OnboardingScreen
import kotlinx.serialization.Serializable

/** Landing pages 1–3 (pager). */
@Serializable
data object OnboardingRoute

fun NavGraphBuilder.onboardingScreen(
    onCreateAccountClick: () -> Unit,
    onLoginClick: () -> Unit,
) {
    composable<OnboardingRoute> {
        OnboardingScreen(
            onCreateAccountClick = onCreateAccountClick,
            onLoginClick = onLoginClick,
        )
    }
}
