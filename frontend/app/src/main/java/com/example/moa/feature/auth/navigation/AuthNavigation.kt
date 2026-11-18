package com.example.moa.feature.auth.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import androidx.navigation.compose.composable
import com.example.moa.feature.auth.login.LoginScreen
import com.example.moa.feature.auth.register.RegisterScreen
import kotlinx.serialization.Serializable

@Serializable
data object LoginRoute

@Serializable
data object RegisterRoute

fun NavController.navigateToLogin(navOptions: NavOptions? = null) = navigate(LoginRoute, navOptions)

fun NavController.navigateToRegister(navOptions: NavOptions? = null) = navigate(RegisterRoute, navOptions)

fun NavGraphBuilder.loginScreen(
    onBackClick: () -> Unit,
    onSignUpClick: () -> Unit,
    onForgotPasswordClick: () -> Unit,
    onLoginSuccess: () -> Unit,
) {
    composable<LoginRoute> {
        LoginScreen(
            onBackClick = onBackClick,
            onSignUpClick = onSignUpClick,
            onForgotPasswordClick = onForgotPasswordClick,
            onLoginSuccess = onLoginSuccess,
        )
    }
}

fun NavGraphBuilder.registerScreen(
    onBackClick: () -> Unit,
    onLoginClick: () -> Unit,
    onTermsClick: () -> Unit,
    onPrivacyClick: () -> Unit,
    onRegisterSuccess: () -> Unit,
) {
    composable<RegisterRoute> {
        RegisterScreen(
            onBackClick = onBackClick,
            onLoginClick = onLoginClick,
            onTermsClick = onTermsClick,
            onPrivacyClick = onPrivacyClick,
            onRegisterSuccess = onRegisterSuccess,
        )
    }
}
