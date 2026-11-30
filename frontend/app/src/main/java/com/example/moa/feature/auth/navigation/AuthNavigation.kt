package com.example.moa.feature.auth.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.example.moa.feature.auth.forgotpassword.ForgotPasswordScreen
import com.example.moa.feature.auth.login.LoginScreen
import com.example.moa.feature.auth.register.RegisterScreen
import kotlinx.serialization.Serializable

@Serializable
data object LoginRoute

@Serializable
data object RegisterRoute

/** Forgot password (2 steps on one screen). [email] pre-fills the field with what was typed on Login. */
@Serializable
data class ForgotPasswordRoute(val email: String = "")

fun NavController.navigateToLogin(navOptions: NavOptions? = null) = navigate(LoginRoute, navOptions)

fun NavController.navigateToRegister(navOptions: NavOptions? = null) = navigate(RegisterRoute, navOptions)

fun NavController.navigateToForgotPassword(email: String = "", navOptions: NavOptions? = null) =
    navigate(ForgotPasswordRoute(email), navOptions)

fun NavGraphBuilder.forgotPasswordScreen(
    onBackClick: () -> Unit,
    onLoginClick: () -> Unit,
) {
    composable<ForgotPasswordRoute> { backStackEntry ->
        ForgotPasswordScreen(
            initialEmail = backStackEntry.toRoute<ForgotPasswordRoute>().email,
            onBackClick = onBackClick,
            onLoginClick = onLoginClick,
        )
    }
}

fun NavGraphBuilder.loginScreen(
    onBackClick: () -> Unit,
    onSignUpClick: () -> Unit,
    onForgotPasswordClick: (email: String) -> Unit,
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
