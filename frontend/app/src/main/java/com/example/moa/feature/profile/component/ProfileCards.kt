package com.example.moa.feature.profile.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.moa.R
import com.example.moa.core.designsystem.component.MoaCard
import com.example.moa.core.designsystem.theme.MoaTheme
import com.example.moa.core.model.BankAccount
import com.example.moa.core.model.BankAccountType
import com.example.moa.core.ui.BankLogo

@Composable
fun BankAccountCard(
    account: BankAccount,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    onDisconnectClick: (() -> Unit)? = null,
) {
    val spacing = MoaTheme.spacing
    MoaCard(
        modifier = modifier.fillMaxWidth(),
        onClick = onClick,
        contentPadding = PaddingValues(start = spacing.lg, end = spacing.xs, top = spacing.md, bottom = spacing.md),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            BankLogo(bankCode = account.bankCode, contentDescription = account.bankNameEn)
            Spacer(Modifier.width(spacing.md))
            Column(Modifier.weight(1f)) {
                Text(
                    text = account.bankNameEn,
                    style = MoaTheme.typography.titleMedium,
                    color = MoaTheme.colors.textPrimary,
                )
                if (account.needsReconnect) {
                    // The bank stopped accepting its token: tapping the card reconnects it.
                    Text(
                        text = stringResource(R.string.profile_needs_reconnect),
                        style = MoaTheme.typography.bodySmall,
                        color = MoaTheme.colors.statusOverLimit,
                    )
                } else {
                    Text(
                        text = stringResource(
                            when (account.type) {
                                BankAccountType.CARD -> R.string.profile_card_masked
                                BankAccountType.BANK_ACCOUNT -> R.string.profile_account_masked
                            },
                            account.last4,
                        ),
                        style = MoaTheme.typography.bodySmall,
                        color = MoaTheme.colors.textSecondary,
                    )
                }
            }
            if (onDisconnectClick != null) {
                IconButton(onClick = onDisconnectClick) {
                    Icon(
                        painter = painterResource(R.drawable.ic_circle_minus),
                        contentDescription = stringResource(R.string.cd_disconnect_bank, account.bankNameEn),
                        tint = MoaTheme.colors.statusOverLimit,
                        modifier = Modifier.size(MoaTheme.sizes.iconMedium + 4.dp),
                    )
                }
            }
        }
    }
}

@Composable
fun LogOutCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val danger = MoaTheme.colors.statusOverLimit
    val spacing = MoaTheme.spacing
    MoaCard(
        modifier = modifier.fillMaxWidth(),
        onClick = onClick,
        contentPadding = PaddingValues(horizontal = spacing.xl, vertical = spacing.lg),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                painter = painterResource(R.drawable.ic_log_out),
                contentDescription = null,
                tint = danger,
                modifier = Modifier.size(MoaTheme.sizes.iconMedium + 2.dp),
            )
            Spacer(Modifier.width(spacing.md))
            Text(
                text = stringResource(R.string.profile_log_out),
                style = MoaTheme.typography.titleMedium,
                color = danger,
            )
        }
    }
}
