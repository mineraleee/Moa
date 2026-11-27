package com.example.moa.feature.auth.register

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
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
fun RegisterScreen(
    onBackClick: () -> Unit,
    onLoginClick: () -> Unit,
    onTermsClick: () -> Unit,
    onPrivacyClick: () -> Unit,
    onRegisterSuccess: () -> Unit,
    viewModel: RegisterViewModel = viewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(uiState.isRegistered) {
        if (uiState.isRegistered) onRegisterSuccess()
    }
    RegisterContent(
        uiState = uiState,
        onNameChange = viewModel::onNameChange,
        onEmailChange = viewModel::onEmailChange,
        onPasswordChange = viewModel::onPasswordChange,
        onCreateAccountClick = viewModel::onCreateAccountClick,
        onBackClick = onBackClick,
        onLoginClick = onLoginClick,
        onTermsClick = onTermsClick,
        onPrivacyClick = onPrivacyClick,
    )
}

@Composable
fun RegisterContent(
    uiState: RegisterUiState,
    onNameChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onCreateAccountClick: () -> Unit,
    onBackClick: () -> Unit,
    onLoginClick: () -> Unit,
    onTermsClick: () -> Unit,
    onPrivacyClick: () -> Unit,
) {
    val colors = MoaTheme.colors
    val spacing = MoaTheme.spacing
    val focusManager = LocalFocusManager.current

    AuthScaffold(
        backgroundAsset = MoaIllustrations.REGISTER_BACKGROUND,
        backgroundRatio = MoaIllustrations.REGISTER_BACKGROUND_RATIO,
        sheetTopOffset = 160.dp,
        title = stringResource(R.string.register_title),
        subtitle = stringResource(R.string.register_subtitle),
        subtitleEmphasis = stringResource(R.string.register_subtitle_emphasis),
        onBackClick = onBackClick,
        footer = {
            MoaLinkText(
                text = stringResource(R.string.register_have_account),
                links = listOf(TextLink(stringResource(R.string.register_have_account_link), onLoginClick)),
                style = MoaTheme.typography.bodyLarge,
                color = colors.textSecondary,
            )
        },
    ) {
        MoaTextField(
            value = uiState.name,
            onValueChange = onNameChange,
            label = stringResource(R.string.field_name),
            placeholder = stringResource(R.string.field_name_placeholder),
            leadingIcon = R.drawable.ic_person,
            isError = uiState.isNameError,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Words,
                imeAction = ImeAction.Next,
            ),
        )
        Spacer(Modifier.height(spacing.md))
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
                imeAction = ImeAction.Next,
            ),
        )
        Spacer(Modifier.height(spacing.md))
        MoaPasswordField(
            value = uiState.password,
            onValueChange = onPasswordChange,
            label = stringResource(R.string.field_password),
            placeholder = stringResource(R.string.register_password_placeholder),
            supportingText = stringResource(R.string.register_password_hint),
            isError = uiState.isPasswordError,
            keyboardActions = KeyboardActions(onDone = {
                focusManager.clearFocus()
                onCreateAccountClick()
            }),
        )
        Spacer(Modifier.height(spacing.lg))
        ApiErrorText(error = uiState.error)
        MoaPrimaryButton(
            text = stringResource(R.string.action_create_account),
            onClick = onCreateAccountClick,
            isLoading = uiState.isLoading,
        )
        Spacer(Modifier.height(spacing.sm))
        MoaLinkText(
            text = stringResource(R.string.register_terms),
            links = listOf(
                TextLink(stringResource(R.string.register_terms_link), onTermsClick),
                TextLink(stringResource(R.string.register_privacy_link), onPrivacyClick),
            ),
            style = MoaTheme.typography.bodySmall,
            color = colors.textSecondary,
            linkStyle = SpanStyle(fontWeight = FontWeight.Bold, textDecoration = TextDecoration.Underline),
        )
    }
}

@Preview(showBackground = true, widthDp = 402, heightDp = 874)
@Composable
private fun RegisterScreenPreview() {
    MoaTheme {
        RegisterContent(
            uiState = RegisterUiState(),
            onNameChange = {},
            onEmailChange = {},
            onPasswordChange = {},
            onCreateAccountClick = {},
            onBackClick = {},
            onLoginClick = {},
            onTermsClick = {},
            onPrivacyClick = {},
        )
    }
}
