package com.example.moa.feature.pockets.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.moa.R
import com.example.moa.core.designsystem.component.MoaSvgImage
import com.example.moa.core.designsystem.theme.MoaTheme
import com.example.moa.core.model.Pocket
import com.example.moa.core.ui.budgetStatusColor
import com.example.moa.core.ui.illustration
import com.example.moa.core.ui.tint
import com.example.moa.core.util.formatWon
import com.example.moa.feature.pockets.PocketsMockData

/** "Choose a pocket" — the first step of Set Budget: pick which pocket to edit. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PocketPickerSheet(
    pockets: List<Pocket>,
    onPocketSelected: (Pocket) -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MoaTheme.colors.surface,
    ) {
        PocketPickerSheetContent(pockets = pockets, onPocketSelected = onPocketSelected)
    }
}

/** The sheet's body, separate from [ModalBottomSheet] so it can be previewed. */
@Composable
internal fun PocketPickerSheetContent(
    pockets: List<Pocket>,
    onPocketSelected: (Pocket) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MoaTheme.colors
    val spacing = MoaTheme.spacing

    Column(
        modifier = modifier
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = spacing.screenHorizontal)
            .padding(bottom = spacing.lg),
    ) {
        Text(
            text = stringResource(R.string.pockets_picker_title),
            style = MoaTheme.typography.headline,
            color = colors.textPrimary,
        )
        Text(
            text = stringResource(R.string.pockets_picker_subtitle),
            style = MoaTheme.typography.bodyMedium,
            color = colors.textSecondary,
        )
        Spacer(Modifier.height(spacing.md))

        if (pockets.isEmpty()) {
            // TODO(Add Pocket): add a button here once the Add Pocket screen exists.
            Text(
                text = stringResource(R.string.pockets_picker_empty),
                style = MoaTheme.typography.bodyMedium,
                color = colors.textSecondary,
                modifier = Modifier.padding(vertical = spacing.lg),
            )
        } else {
            pockets.forEach { pocket ->
                PocketPickerRow(pocket = pocket, onClick = { onPocketSelected(pocket) })
            }
        }
    }
}

@Composable
private fun PocketPickerRow(
    pocket: Pocket,
    onClick: () -> Unit,
) {
    val colors = MoaTheme.colors
    val spacing = MoaTheme.spacing
    val isOver = pocket.hasBudget && pocket.progress >= 1f

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clip(MoaTheme.shapes.medium)
            .clickable(onClick = onClick)
            .padding(horizontal = spacing.xs, vertical = spacing.sm),
    ) {
        MoaSvgImage(
            assetPath = pocket.category.illustration,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(48.dp)
                .clip(MoaTheme.shapes.medium)
                .background(pocket.category.tint),
        )
        Spacer(Modifier.width(spacing.sm))
        Column(Modifier.weight(1f)) {
            Text(
                text = pocket.name,
                style = MoaTheme.typography.titleSmall,
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = if (pocket.hasBudget) pocket.budget.formatWon() else stringResource(R.string.pockets_budget_not_set),
                style = MoaTheme.typography.bodySmall,
                color = colors.textSecondary,
            )
        }
        if (isOver) {
            StatusBadge(
                text = pocketStatusLabel(pocket.progress),
                color = budgetStatusColor(pocket.progress),
                modifier = Modifier.padding(start = spacing.xs),
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 402)
@Composable
private fun PocketPickerSheetPreview() {
    MoaTheme {
        PocketPickerSheetContent(
            pockets = PocketsMockData.pockets + PocketsMockData.noBudgetPocket,
            onPocketSelected = {},
        )
    }
}

@Preview(showBackground = true, widthDp = 402)
@Composable
private fun PocketPickerSheetEmptyPreview() {
    MoaTheme { PocketPickerSheetContent(pockets = emptyList(), onPocketSelected = {}) }
}
