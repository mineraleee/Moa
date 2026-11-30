package com.example.moa.feature.auth.login

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.moa.R
import com.example.moa.core.designsystem.component.MoaIllustrations
import com.example.moa.core.designsystem.component.MoaLinkText
import com.example.moa.core.designsystem.component.MoaPasswordField
import com.example.moa.core.designsystem.component.MoaPrimaryButton
import com.example.moa.core.designsystem.component.MoaTextField
import com.example.moa.core.designsystem.component.TextLink
import com.example.moa.core.designsystem.theme.MoaTheme
import com.example.moa.core.ui.ApiErrorText
import com.example.moa.feature.auth.component.AuthScaffold
@Composable
fun LoginScreen(
    onBackClick: () -> Unit,
    onSignUpClick: () -> Unit,
    /** Receives the email typed so far, to pre-fill Forgot Password. */
    onForgotPasswordClick: (email: String) -> Unit,
    onLoginSuccess: () -> Unit,
    viewModel: LoginViewModel = viewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(uiState.isLoggedIn) {
        if (uiState.isLoggedIn) onLoginSuccess()
    }
    LoginContent(
        uiState = uiState,
        onEmailChange = viewModel::onEmailChange,
        onPasswordChange = viewModel::onPasswordChange,
        onLoginClick = viewModel::onLoginClick,
        onBackClick = onBackClick,
        onSignUpClick = onSignUpClick,
        onForgotPasswordClick = { onForgotPasswordClick(uiState.email) },
    )
}

@Composable
fun LoginContent(
    uiState: LoginUiState,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onLoginClick: () -> Unit,
    onBackClick: () -> Unit,
    onSignUpClick: () -> Unit,
    onForgotPasswordClick: () -> Unit,
) {
    val colors = MoaTheme.colors
    val spacing = MoaTheme.spacing
    val focusManager = LocalFocusManager.current

    AuthScaffold(
        backgroundAsset = MoaIllustrations.LOGIN_BACKGROUND,
        backgroundRatio = MoaIllustrations.LOGIN_BACKGROUND_RATIO,
        sheetTopOffset = 200.dp,
        title = stringResource(R.string.login_title),
        subtitle = stringResource(R.string.login_subtitle),
        subtitleEmphasis = stringResource(R.string.login_subtitle_emphasis),
        onBackClick = onBackClick,
        footer = {
            MoaLinkText(
                text = stringResource(R.string.login_no_account),
                links = listOf(TextLink(stringResource(R.string.login_no_account_link), onSignUpClick)),
                style = MoaTheme.typography.bodyLarge,
                color = colors.textSecondary,
            )
        },
    ) {
        MoaTextField(
            value = uiState.email,
            onValueChange = onEmailChange,
            label = stringResource(R.string.field_email),
            placeholder = stringResource(R.string.field_email_placeholder),
            leadingIcon = R.drawable.ic_mail,
            isError = uiState.showMissingFields && uiState.email.isBlank(),
            keyboardOptions = KeyboardOptions(
                autoCorrectEnabled = false,
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Next,
            ),
        )
        Spacer(Modifier.height(spacing.md))
        MoaPasswordField(
            value = uiState.password,
            onValueChange = onPasswordChange,
            label = stringResource(R.string.field_password),
            placeholder = stringResource(R.string.login_password_placeholder),
            isError = uiState.showMissingFields && uiState.password.isEmpty(),
            keyboardActions = KeyboardActions(onDone = {
                focusManager.clearFocus()
                onLoginClick()
            }),
        )
        Spacer(Modifier.height(spacing.xs))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            MoaLinkText(
                text = stringResource(R.string.login_forgot_password),
                links = listOf(TextLink(stringResource(R.string.login_forgot_password), onForgotPasswordClick)),
                style = MoaTheme.typography.labelSmall,
                color = colors.textLink,
            )
        }
        Spacer(Modifier.height(spacing.md))
        if (uiState.showMissingFields) {
            Text(
                text = stringResource(R.string.login_error_missing_fields),
                style = MoaTheme.typography.bodySmall,
                color = colors.statusOverLimit,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = spacing.sm),
            )
        }
        ApiErrorText(error = uiState.error)
        MoaPrimaryButton(
            text = stringResource(R.string.action_log_in),
            onClick = onLoginClick,
            isLoading = uiState.isLoading,
        )
    }
}

@Preview(showBackground = true, widthDp = 402, heightDp = 874)
@Composable
private fun LoginScreenPreview() {
    MoaTheme {
        LoginContent(
            uiState = LoginUiState(),
            onEmailChange = {},
            onPasswordChange = {},
            onLoginClick = {},
            onBackClick = {},
            onSignUpClick = {},
            onForgotPasswordClick = {},
        )
    }
}
