package com.example.moa.feature.bank.connect

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.moa.R
import com.example.moa.core.designsystem.component.MoaDropdownField
import com.example.moa.core.designsystem.component.MoaMessageDialog
import com.example.moa.core.designsystem.component.MoaPasswordField
import com.example.moa.core.designsystem.component.MoaPrimaryButton
import com.example.moa.core.designsystem.component.MoaTextField
import com.example.moa.core.designsystem.component.MoaTopBar
import com.example.moa.core.designsystem.theme.MoaTheme
import com.example.moa.core.model.Bank
import com.example.moa.core.ui.message

@Composable
fun ConnectBankScreen(
    onBackClick: () -> Unit,
    onGoHomeClick: () -> Unit,
    viewModel: ConnectBankViewModel = viewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    ConnectBankContent(
        uiState = uiState,
        onBankSelected = viewModel::onBankSelected,
        onAccountNameChange = viewModel::onAccountNameChange,
        onPasswordChange = viewModel::onPasswordChange,
        onConnectClick = viewModel::onConnectClick,
        onBackClick = onBackClick,
        onSuccessDismiss = viewModel::onSuccessDialogDismiss,
        onGoHomeClick = onGoHomeClick,
    )
}
@Composable
fun ConnectBankContent(
    uiState: ConnectBankUiState,
    onBankSelected: (Bank) -> Unit,
    onAccountNameChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onConnectClick: () -> Unit,
    onBackClick: () -> Unit,
    onSuccessDismiss: () -> Unit,
    onGoHomeClick: () -> Unit,
) {
    val spacing = MoaTheme.spacing
    val focusManager = LocalFocusManager.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MoaTheme.colors.backgroundBlush)
            .imePadding()
            .verticalScroll(rememberScrollState()),
    ) {
        MoaTopBar(
            title = stringResource(R.string.connect_bank_title),
            subtitle = stringResource(R.string.connect_bank_subtitle),
            onBackClick = onBackClick,
        )
        Column(Modifier.padding(horizontal = spacing.screenHorizontal)) {
            Spacer(Modifier.height(spacing.xl))
            MoaDropdownField(
                label = stringResource(R.string.field_bank),
                placeholder = stringResource(R.string.field_bank_placeholder),
                options = uiState.banks,
                selected = uiState.selectedBank,
                onSelect = onBankSelected,
                optionText = { it.nameEn },
                optionSupportingText = { "${it.nameKo} · ${it.code}" },
                leadingIcon = R.drawable.ic_credit_card,
                isError = uiState.showEmptyFieldsError && uiState.selectedBank == null,
            )
            Spacer(Modifier.height(spacing.md))
            MoaTextField(
                value = uiState.accountName,
                onValueChange = onAccountNameChange,
                label = stringResource(R.string.field_name),
                placeholder = stringResource(R.string.connect_bank_name_placeholder),
                leadingIcon = R.drawable.ic_person,
                // It's a bank login ID (e.g. "minji.demo"): no auto-correct / auto-capitalisation.
                keyboardOptions = KeyboardOptions(
                    autoCorrectEnabled = false,
                    keyboardType = KeyboardType.Ascii,
                    imeAction = ImeAction.Next,
                ),
            )
            Spacer(Modifier.height(spacing.md))
            MoaPasswordField(
                value = uiState.password,
                onValueChange = onPasswordChange,
                label = stringResource(R.string.field_password),
                placeholder = stringResource(R.string.connect_bank_password_placeholder),
                keyboardActions = KeyboardActions(onDone = {
                    focusManager.clearFocus()
                    onConnectClick()
                }),
            )
            Spacer(Modifier.height(spacing.lg))
            WhatHappensNextCard()
            Spacer(Modifier.height(spacing.lg))
            val errorText = when {
                uiState.showEmptyFieldsError -> stringResource(R.string.connect_bank_error_empty)
                else -> uiState.error?.message()
            }
            if (errorText != null) {
                Text(
                    text = errorText,
                    style = MoaTheme.typography.bodySmall,
                    color = MoaTheme.colors.statusOverLimit,
                )
                Spacer(Modifier.height(spacing.sm))
            }
            MoaPrimaryButton(
                text = stringResource(R.string.connect_bank_action),
                onClick = {
                    focusManager.clearFocus()
                    onConnectClick()
                },
                isLoading = uiState.isLoading,
            )
            Spacer(Modifier.height(spacing.xl))
        }
    }

    if (uiState.importedTransactions != null) {
        MoaMessageDialog(
            title = stringResource(R.string.connect_bank_success_title),
            message = stringResource(
                R.string.connect_bank_success_body,
                uiState.selectedBank?.nameEn ?: stringResource(R.string.connect_bank_bank_name),
            ),
            confirmText = stringResource(R.string.connect_bank_success_action),
            onConfirm = {
                onSuccessDismiss()
                onGoHomeClick()
            },
            onDismissRequest = onSuccessDismiss,
        )
    }
}

@Composable
private fun WhatHappensNextCard() {
    val colors = MoaTheme.colors
    val spacing = MoaTheme.spacing
    Surface(
        shape = MoaTheme.shapes.large,
        color = colors.surface,
        border = BorderStroke(1.dp, colors.divider),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(horizontal = spacing.md, vertical = spacing.lg)) {
            Text(
                text = stringResource(R.string.connect_bank_next_title),
                style = MoaTheme.typography.titleSmall,
                color = colors.textPrimary,
            )
            Spacer(Modifier.height(spacing.sm))
            ChecklistItem(
                text = stringResource(R.string.connect_bank_next_token),
                icon = R.drawable.ic_check,
                tint = colors.statusSafe,
                background = colors.tintMint,
            )
            Spacer(Modifier.height(spacing.xs))
            ChecklistItem(
                text = stringResource(R.string.connect_bank_next_transactions),
                icon = R.drawable.ic_check,
                tint = colors.statusSafe,
                background = colors.tintMint,
            )
            Spacer(Modifier.height(spacing.xs))
            ChecklistItem(
                text = stringResource(R.string.connect_bank_next_no_move),
                icon = R.drawable.ic_close,
                tint = colors.statusOverLimit,
                background = colors.tintRose,
            )
        }
    }
}

@Composable
private fun ChecklistItem(
    text: String,
    @DrawableRes icon: Int,
    tint: Color,
    background: Color,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(24.dp)
                .clip(CircleShape)
                .background(background),
        ) {
            Icon(
                painter = painterResource(icon),
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(14.dp),
            )
        }
        Spacer(Modifier.width(MoaTheme.spacing.sm))
        Text(text = text, style = MoaTheme.typography.bodySmall, color = MoaTheme.colors.textSecondary)
    }
}

@Preview(showBackground = true, widthDp = 402, heightDp = 874)
@Composable
private fun ConnectBankContentPreview() {
    MoaTheme {
        ConnectBankContent(
            uiState = ConnectBankUiState(),
            onBankSelected = {},
            onAccountNameChange = {},
            onPasswordChange = {},
            onConnectClick = {},
            onBackClick = {},
            onSuccessDismiss = {},
            onGoHomeClick = {},
        )
    }
}
