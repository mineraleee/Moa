package com.example.moa.feature.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.moa.R
import com.example.moa.core.designsystem.component.MoaDashedButton
import com.example.moa.core.designsystem.component.MoaIllustrations
import com.example.moa.core.designsystem.component.MoaMessageDialog
import com.example.moa.core.designsystem.component.MoaPrimaryButton
import com.example.moa.core.designsystem.component.MoaSectionHeader
import com.example.moa.core.designsystem.component.MoaSvgImage
import com.example.moa.core.designsystem.theme.MoaTheme
import com.example.moa.core.model.BankAccount
import com.example.moa.core.model.BankAccountType
import com.example.moa.core.model.User
import com.example.moa.core.model.UserProfile
import com.example.moa.core.network.ApiError
import com.example.moa.core.ui.ApiErrorText
import com.example.moa.core.ui.rememberScrollStateFromTop
import com.example.moa.core.ui.message
import com.example.moa.feature.profile.component.BankAccountCard
import com.example.moa.feature.profile.component.LogOutCard
import com.example.moa.feature.profile.component.ProfileHeaderCard

@Composable
fun ProfileScreen(
    onConnectBankClick: () -> Unit,
    onLoggedOut: () -> Unit,
    viewModel: ProfileViewModel = viewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { viewModel.onScreenShown() }
    LaunchedEffect(uiState.isLoggedOut) {
        if (uiState.isLoggedOut) onLoggedOut()
    }

    ProfileContent(
        uiState = uiState,
        onEditProfileClick = { /* TODO: edit profile */ },
        onConnectBankClick = onConnectBankClick,
        onDisconnectBankClick = viewModel::onDisconnectClick,
        onLogoutClick = viewModel::onLogoutClick,
        onRetry = viewModel::onRetry,
        onDismissActionError = viewModel::onDismissActionError,
    )

    uiState.bankToDisconnect?.let { account ->
        MoaMessageDialog(
            title = stringResource(R.string.profile_disconnect_title, account.bankNameEn),
            message = stringResource(R.string.profile_disconnect_message),
            confirmText = stringResource(R.string.profile_disconnect_action),
            onConfirm = viewModel::onDisconnectConfirm,
            dismissText = stringResource(R.string.action_cancel),
            onDismissRequest = viewModel::onDisconnectDismiss,
            isConfirmLoading = uiState.isDisconnecting,
        )
    }
}

@Composable
fun ProfileContent(
    uiState: ProfileUiState,
    onEditProfileClick: () -> Unit,
    onConnectBankClick: () -> Unit,
    onLogoutClick: () -> Unit,
    modifier: Modifier = Modifier,
    onDisconnectBankClick: (BankAccount) -> Unit = {},
    onRetry: () -> Unit = {},
    onDismissActionError: () -> Unit = {},
) {
    val colors = MoaTheme.colors
    val profile = uiState.profile

    Box(
        modifier
            .fillMaxSize()
            .background(colors.backgroundBlush),
    ) {
        when {
            profile != null -> ProfileBody(
                profile = profile,
                actionError = uiState.actionError,
                onEditProfileClick = onEditProfileClick,
                onConnectBankClick = onConnectBankClick,
                onDisconnectBankClick = onDisconnectBankClick,
                onLogoutClick = onLogoutClick,
                onDismissActionError = onDismissActionError,
            )

            uiState.loadError != null -> ProfileLoadError(
                error = uiState.loadError,
                onRetry = onRetry,
                onLogoutClick = onLogoutClick,
                modifier = Modifier.align(Alignment.Center),
            )

            else -> CircularProgressIndicator(color = colors.primary, modifier = Modifier.align(Alignment.Center))
        }
    }
}

@Composable
private fun ProfileBody(
    profile: UserProfile,
    actionError: ApiError?,
    onEditProfileClick: () -> Unit,
    onConnectBankClick: () -> Unit,
    onDisconnectBankClick: (BankAccount) -> Unit,
    onLogoutClick: () -> Unit,
    onDismissActionError: () -> Unit,
) {
    val colors = MoaTheme.colors
    val spacing = MoaTheme.spacing

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollStateFromTop()),
    ) {
        Box {
            // Gradient header scrolls together with the content.
            MoaSvgImage(
                assetPath = MoaIllustrations.PROFILE_BACKGROUND,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(MoaIllustrations.PROFILE_BACKGROUND_RATIO),
            )
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .statusBarsPadding()
                    .padding(horizontal = spacing.screenHorizontal),
            ) {
                Spacer(Modifier.height(spacing.md))
                Text(
                    text = stringResource(R.string.profile_title),
                    style = MoaTheme.typography.titleLarge,
                    color = colors.textPrimary,
                )
                Spacer(Modifier.height(spacing.xl))
                ProfileHeaderCard(
                    user = profile,
                    onEditClick = onEditProfileClick,
                )
            }
        }

        Column(Modifier.padding(horizontal = spacing.screenHorizontal)) {
            Spacer(Modifier.height(spacing.xl))
            MoaSectionHeader(title = stringResource(R.string.profile_connected_bank))
            Spacer(Modifier.height(spacing.sm))
            ApiErrorText(error = actionError, modifier = Modifier.clickable(onClick = onDismissActionError))
            if (profile.bankAccounts.isEmpty()) {
                Text(
                    text = stringResource(R.string.profile_no_banks),
                    style = MoaTheme.typography.bodySmall,
                    color = colors.textSecondary,
                )
                Spacer(Modifier.height(spacing.md))
            }
            profile.bankAccounts.forEach { account ->
                BankAccountCard(
                    account = account,
                    // Needs reconnect → tapping the card opens Connect Bank to log in again.
                    onClick = if (account.needsReconnect) onConnectBankClick else null,
                    onDisconnectClick = { onDisconnectBankClick(account) },
                )
                Spacer(Modifier.height(spacing.md))
            }
            MoaDashedButton(
                text = stringResource(
                    if (profile.bankAccounts.isEmpty()) R.string.home_connect_bank else R.string.profile_connect_another_bank
                ),
                onClick = onConnectBankClick,
            )
            Spacer(Modifier.height(spacing.lg))
            LogOutCard(onClick = onLogoutClick)
            Spacer(Modifier.height(spacing.xl))
        }
    }
}

@Composable
private fun ProfileLoadError(
    error: ApiError,
    onRetry: () -> Unit,
    onLogoutClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = MoaTheme.spacing
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier.padding(spacing.xl),
    ) {
        Text(
            text = error.message(),
            style = MoaTheme.typography.bodyMedium,
            color = MoaTheme.colors.textSecondary,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(spacing.lg))
        MoaPrimaryButton(text = stringResource(R.string.action_retry), onClick = onRetry)
        Spacer(Modifier.height(spacing.md))
        // Always offer a way out, e.g. if the session can't be restored.
        LogOutCard(onClick = onLogoutClick)
    }
}

@Preview(showBackground = true, widthDp = 402, heightDp = 874)
@Composable
private fun ProfileContentPreview() {
    MoaTheme {
        ProfileContent(
            uiState = ProfileUiState(
                isLoading = false,
                profile = UserProfile(
                    user = User(uid = "uid", name = "CAUde Kim", email = "caude.kim@gmail.com"),
                    pocketCount = 5,
                    transactionCount = 42,
                    bankAccountCount = 1,
                    bankAccounts = listOf(
                        BankAccount(
                            id = "acc_002", bankCode = "081", bankName = "하나은행", bankNameEn = "Hana Bank",
                            type = BankAccountType.CARD, name = "Hana Check Card",
                            accountNumber = "4518-****-****-1234", last4 = "1234", needsReconnect = false,
                        ),
                    ),
                ),
            ),
            onEditProfileClick = {},
            onConnectBankClick = {},
            onLogoutClick = {},
        )
    }
}
