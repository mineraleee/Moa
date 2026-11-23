package com.example.moa.feature.home.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.moa.R
import com.example.moa.core.designsystem.theme.MoaTheme
import com.example.moa.core.model.Pocket
import com.example.moa.core.model.Transaction
import com.example.moa.core.ui.tint
import com.example.moa.core.util.formatWon

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MovePocketSheet(
    transaction: Transaction,
    pockets: List<Pocket>,
    isSaving: Boolean,
    onPocketSelected: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = MoaTheme.colors
    val spacing = MoaTheme.spacing

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = colors.surface,
    ) {
        Column(
            Modifier
                .padding(horizontal = spacing.screenHorizontal)
                .navigationBarsPadding()
                .padding(bottom = spacing.lg),
        ) {
            Text(
                text = stringResource(R.string.home_move_title),
                style = MoaTheme.typography.titleLarge,
                color = colors.textPrimary,
            )
            Text(
                text = stringResource(R.string.home_move_subtitle, transaction.merchant, transaction.amount.formatWon()),
                style = MoaTheme.typography.bodySmall,
                color = colors.textSecondary,
            )
            Spacer(Modifier.height(spacing.md))
            pockets.forEach { pocket ->
                val isCurrent = pocket.id == transaction.pocketId
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(MoaTheme.shapes.medium)
                        .background(if (isCurrent) colors.backgroundBlush else colors.surface)
                        .clickable(enabled = !isSaving) { onPocketSelected(pocket.id) }
                        .padding(horizontal = spacing.sm, vertical = spacing.sm),
                ) {
                    Box(
                        Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(pocket.category.tint),
                    )
                    Spacer(Modifier.width(spacing.sm))
                    Text(
                        text = pocket.name,
                        style = MoaTheme.typography.titleSmall,
                        color = colors.textPrimary,
                        modifier = Modifier.weight(1f),
                    )
                    if (isCurrent) {
                        Icon(
                            painter = painterResource(R.drawable.ic_check),
                            contentDescription = null,
                            tint = colors.statusSafe,
                            modifier = Modifier.size(MoaTheme.sizes.iconMedium),
                        )
                    }
                }
            }
            if (isSaving) {
                Spacer(Modifier.height(spacing.sm))
                CircularProgressIndicator(
                    color = colors.primary,
                    strokeWidth = 2.dp,
                    modifier = Modifier
                        .size(MoaTheme.sizes.iconMedium)
                        .align(Alignment.CenterHorizontally),
                )
            }
        }
    }
}
