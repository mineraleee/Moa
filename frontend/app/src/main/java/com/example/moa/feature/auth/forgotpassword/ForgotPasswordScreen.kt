package com.example.moa.feature.auth.forgotpassword

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.moa.BuildConfig
import com.example.moa.R
import com.example.moa.core.designsystem.component.MoaIllustrations
import com.example.moa.core.designsystem.component.MoaLinkText
import com.example.moa.core.designsystem.component.MoaMessageDialog
import com.example.moa.core.designsystem.component.MoaPasswordField
import com.example.moa.core.designsystem.component.MoaPrimaryButton
import com.example.moa.core.designsystem.component.MoaTextField
import com.example.moa.core.designsystem.component.TextLink
import com.example.moa.core.designsystem.theme.MoaTheme
import com.example.moa.core.ui.ApiErrorText
import com.example.moa.feature.auth.component.AuthScaffold

@Composable
fun ForgotPasswordScreen(
    /** Email typed on Login, used to pre-fill the field. */
    initialEmail: String,
    onBackClick: () -> Unit,
    /** Back to Login (after a successful reset, or via "Log in"). */
    onLoginClick: () -> Unit,
    viewModel: ForgotPasswordViewModel = viewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(initialEmail) { viewModel.prefillEmail(initialEmail) }

    // System back on step 2 returns to step 1 instead of leaving the screen.
    BackHandler(enabled = uiState.step == ForgotPasswordStep.RESET && !uiState.isPasswordReset) {
        viewModel.onBackToEmailStep()
    }

    ForgotPasswordContent(
        uiState = uiState,
        onEmailChange = viewModel::onEmailChange,
        onCodeChange = viewModel::onCodeChange,
        onNewPasswordChange = viewModel::onNewPasswordChange,
        onSendCodeClick = viewModel::onSendCodeClick,
        onResendCodeClick = viewModel::onResendCodeClick,
        onResetPasswordClick = viewModel::onResetPasswordClick,
        onBackClick = {
            if (uiState.step == ForgotPasswordStep.RESET) viewModel.onBackToEmailStep() else onBackClick()
        },
        onLoginClick = onLoginClick,
    )
}

@Composable
fun ForgotPasswordContent(
    uiState: ForgotPasswordUiState,
    onEmailChange: (String) -> Unit,
    onCodeChange: (String) -> Unit,
    onNewPasswordChange: (String) -> Unit,
    onSendCodeClick: () -> Unit,
    onResendCodeClick: () -> Unit,
    onResetPasswordClick: () -> Unit,
    onBackClick: () -> Unit,
    onLoginClick: () -> Unit,
) {
    val colors = MoaTheme.colors
    val isEmailStep = uiState.step == ForgotPasswordStep.EMAIL

    AuthScaffold(
        backgroundAsset = MoaIllustrations.LOGIN_BACKGROUND,
        backgroundRatio = MoaIllustrations.LOGIN_BACKGROUND_RATIO,
        sheetTopOffset = 200.dp,
        title = stringResource(if (isEmailStep) R.string.forgot_title else R.string.forgot_reset_title),
        subtitle = if (isEmailStep) {
            stringResource(R.string.forgot_subtitle)
        } else {
            stringResource(R.string.forgot_reset_subtitle, uiState.email.trim())
        },
        // Bold part of the subtitle: "6-digit code" on step 1, the email address on step 2.
        subtitleEmphasis = if (isEmailStep) stringResource(R.string.forgot_subtitle_emphasis) else uiState.email.trim(),
        onBackClick = onBackClick,
        footer = {
            MoaLinkText(
                text = stringResource(R.string.forgot_remember_password),
                links = listOf(TextLink(stringResource(R.string.forgot_remember_password_link), onLoginClick)),
                style = MoaTheme.typography.bodyLarge,
                color = colors.textSecondary,
            )
        },
    ) {
        if (isEmailStep) {
            EmailStep(uiState = uiState, onEmailChange = onEmailChange, onSendCodeClick = onSendCodeClick)
        } else {
            ResetStep(
                uiState = uiState,
                onCodeChange = onCodeChange,
                onNewPasswordChange = onNewPasswordChange,
                onResendCodeClick = onResendCodeClick,
                onResetPasswordClick = onResetPasswordClick,
            )
        }
    }

    if (uiState.isPasswordReset) {
        MoaMessageDialog(
            title = stringResource(R.string.forgot_success_title),
            message = stringResource(R.string.forgot_success_body),
            confirmText = stringResource(R.string.action_log_in),
            onConfirm = onLoginClick,
            onDismissRequest = onLoginClick,
        )
    }
}

@Composable
private fun EmailStep(
    uiState: ForgotPasswordUiState,
    onEmailChange: (String) -> Unit,
    onSendCodeClick: () -> Unit,
) {
    val spacing = MoaTheme.spacing
    val focusManager = LocalFocusManager.current

    MoaTextField(
        value = uiState.email,
        onValueChange = onEmailChange,
        label = stringResource(R.string.field_email),
        placeholder = stringResource(R.string.field_email_placeholder),
        leadingIcon = R.drawable.ic_mail,
        isError = uiState.isEmailError,
        supportingText = if (uiState.isEmailError) stringResource(R.string.register_email_invalid) else null,
        keyboardOptions = KeyboardOptions(
            autoCorrectEnabled = false,
            keyboardType = KeyboardType.Email,
            imeAction = ImeAction.Send,
        ),
        keyboardActions = KeyboardActions(onSend = {
            focusManager.clearFocus()
            onSendCodeClick()
        }),
    )
    Spacer(Modifier.height(spacing.xl))
    ApiErrorText(error = uiState.error)
    MoaPrimaryButton(
        text = stringResource(R.string.forgot_send_code),
        onClick = {
            focusManager.clearFocus()
            onSendCodeClick()
        },
        isLoading = uiState.isLoading,
    )
}

@Composable
private fun ResetStep(
    uiState: ForgotPasswordUiState,
    onCodeChange: (String) -> Unit,
    onNewPasswordChange: (String) -> Unit,
    onResendCodeClick: () -> Unit,
    onResetPasswordClick: () -> Unit,
) {
    val colors = MoaTheme.colors
    val spacing = MoaTheme.spacing
    val focusManager = LocalFocusManager.current

    MoaTextField(
        value = uiState.code,
        onValueChange = onCodeChange,
        label = stringResource(R.string.forgot_code_label),
        placeholder = stringResource(R.string.forgot_code_placeholder),
        leadingIcon = R.drawable.ic_key_round,
        isError = uiState.isCodeError,
        supportingText = if (uiState.isCodeError) stringResource(R.string.forgot_code_invalid) else null,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword, imeAction = ImeAction.Next),
    )
    Spacer(Modifier.height(spacing.xs))
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
        MoaLinkText(
            text = stringResource(R.string.forgot_resend_code),
            links = listOf(TextLink(stringResource(R.string.forgot_resend_code_link), onResendCodeClick)),
            style = MoaTheme.typography.labelSmall,
            color = colors.textSecondary,
            linkStyle = SpanStyle(color = colors.textLink, fontWeight = FontWeight.SemiBold),
        )
    }
    Spacer(Modifier.height(spacing.md))
    MoaPasswordField(
        value = uiState.newPassword,
        onValueChange = onNewPasswordChange,
        label = stringResource(R.string.forgot_new_password_label),
        placeholder = stringResource(R.string.register_password_placeholder),
        supportingText = stringResource(R.string.register_password_hint),
        isError = uiState.isPasswordError,
        keyboardActions = KeyboardActions(onDone = {
            focusManager.clearFocus()
            onResetPasswordClick()
        }),
    )
    Spacer(Modifier.height(spacing.lg))

    if (uiState.codeResent) {
        Text(
            text = stringResource(R.string.forgot_code_resent),
            style = MoaTheme.typography.bodySmall,
            color = colors.statusSafe,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = spacing.sm),
        )
    }
    if (BuildConfig.DEBUG) {
        // The backend mock doesn't send emails: the code is printed in its console.
        Text(
            text = stringResource(R.string.forgot_debug_hint),
            style = MoaTheme.typography.caption,
            color = colors.textSecondary,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = spacing.sm),
        )
    }
    ApiErrorText(error = uiState.error)
    MoaPrimaryButton(
        text = stringResource(R.string.forgot_reset_action),
        onClick = {
            focusManager.clearFocus()
            onResetPasswordClick()
        },
        isLoading = uiState.isLoading,
    )
}

@Preview(showBackground = true, widthDp = 402, heightDp = 874)
@Composable
private fun ForgotPasswordEmailPreview() {
    MoaTheme {
        ForgotPasswordContent(
            uiState = ForgotPasswordUiState(email = "minji@example.com"),
            onEmailChange = {}, onCodeChange = {}, onNewPasswordChange = {},
            onSendCodeClick = {}, onResendCodeClick = {}, onResetPasswordClick = {},
            onBackClick = {}, onLoginClick = {},
        )
    }
}

@Preview(showBackground = true, widthDp = 402, heightDp = 874)
@Composable
private fun ForgotPasswordResetPreview() {
    MoaTheme {
        ForgotPasswordContent(
            uiState = ForgotPasswordUiState(step = ForgotPasswordStep.RESET, email = "minji@example.com"),
            onEmailChange = {}, onCodeChange = {}, onNewPasswordChange = {},
            onSendCodeClick = {}, onResendCodeClick = {}, onResetPasswordClick = {},
            onBackClick = {}, onLoginClick = {},
        )
    }
}
