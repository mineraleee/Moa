package com.example.moa.feature.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.moa.R
import com.example.moa.core.designsystem.component.MoaDashedButton
import com.example.moa.core.designsystem.component.MoaIllustrations
import com.example.moa.core.designsystem.component.MoaMessageDialog
import com.example.moa.core.model.BankAccount
import com.example.moa.core.designsystem.component.MoaSectionHeader
import com.example.moa.core.designsystem.component.MoaSvgImage
import com.example.moa.core.designsystem.theme.MoaTheme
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
    ProfileContent(
        uiState = uiState,
        onEditProfileClick = { /* TODO: edit profile */ },
        onConnectBankClick = onConnectBankClick,
        onDisconnectBankClick = viewModel::onDisconnectClick,
        onLogoutClick = {
            viewModel.onLogoutClick()
            onLoggedOut()
        },
    )

    uiState.bankToDisconnect?.let { bank ->
        MoaMessageDialog(
            title = stringResource(R.string.profile_disconnect_title, bank.bankName),
            message = stringResource(R.string.profile_disconnect_message),
            confirmText = stringResource(R.string.profile_disconnect_action),
            onConfirm = viewModel::onDisconnectConfirm,
            dismissText = stringResource(R.string.action_cancel),
            onDismissRequest = viewModel::onDisconnectDismiss,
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
) {
    val colors = MoaTheme.colors
    val spacing = MoaTheme.spacing

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.backgroundBlush)
            .verticalScroll(rememberScrollState()),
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
                    user = uiState.user,
                    bankCount = uiState.connectedBanks.size,
                    onEditClick = onEditProfileClick,
                )
            }
        }

        Column(Modifier.padding(horizontal = spacing.screenHorizontal)) {
            Spacer(Modifier.height(spacing.xl))
            MoaSectionHeader(title = stringResource(R.string.profile_connected_bank))
            Spacer(Modifier.height(spacing.sm))
            uiState.connectedBanks.forEach { account ->
                BankAccountCard(
                    account = account,
                    onDisconnectClick = { onDisconnectBankClick(account) },
                )
                Spacer(Modifier.height(spacing.md))
            }
            MoaDashedButton(
                text = stringResource(R.string.profile_connect_another_bank),
                onClick = onConnectBankClick,
            )
            Spacer(Modifier.height(spacing.lg))
            LogOutCard(onClick = onLogoutClick)
            Spacer(Modifier.height(spacing.xl))
        }
    }
}

@Preview(showBackground = true, widthDp = 402, heightDp = 874)
@Composable
private fun ProfileContentPreview() {
    MoaTheme {
        ProfileContent(
            uiState = MockProfile,
            onEditProfileClick = {},
            onConnectBankClick = {},
            onLogoutClick = {},
        )
    }
}
