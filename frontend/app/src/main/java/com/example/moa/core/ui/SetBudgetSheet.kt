package com.example.moa.core.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.moa.R
import com.example.moa.core.designsystem.component.MoaPrimaryButton
import com.example.moa.core.designsystem.theme.MoaTheme
import com.example.moa.core.model.Pocket
import com.example.moa.core.model.PocketCategory
import com.example.moa.core.network.ApiError
import com.example.moa.core.util.formatWon

/**
 * "Set budget" bottom sheet for one pocket: monthly budget input with live spent / remaining,
 * and the "Notify me" toggles.
 *
 * Meant to be the shared budget editor (same job as `feature.home.component.EditBudgetDialog`).
 *
 * TODO(backend): the 80% / 100% toggles are visual only. The backend alerts at 80% and 100% for
 * every pocket and has no per-pocket setting yet, so [onSave] only receives the budget.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SetBudgetSheet(
    pocket: Pocket,
    monthLabel: String,
    isSaving: Boolean,
    onSave: (Long) -> Unit,
    onDismiss: () -> Unit,
    /** Shown inside the sheet (the screen behind it is covered), e.g. when saving failed. */
    error: ApiError? = null,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MoaTheme.colors.surface,
    ) {
        SetBudgetSheetContent(
            pocket = pocket,
            monthLabel = monthLabel,
            isSaving = isSaving,
            onSave = onSave,
            error = error,
        )
    }
}

/** The sheet's body, separate from [ModalBottomSheet] so it can be previewed. */
@Composable
internal fun SetBudgetSheetContent(
    pocket: Pocket,
    monthLabel: String,
    isSaving: Boolean,
    onSave: (Long) -> Unit,
    modifier: Modifier = Modifier,
    error: ApiError? = null,
) {
    val colors = MoaTheme.colors
    val spacing = MoaTheme.spacing

    var input by rememberSaveable(pocket.id) {
        mutableStateOf(if (pocket.hasBudget) pocket.budget.toString() else "")
    }
    var notifyAt80 by rememberSaveable { mutableStateOf(true) }
    var notifyAt100 by rememberSaveable { mutableStateOf(true) }

    val budget = input.toLongOrNull()
    val save = { if (budget != null && !isSaving) onSave(budget) }

    Column(
        modifier = modifier
            // Keep the Save button above the keyboard; scroll if the screen is short.
            .imePadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = spacing.screenHorizontal)
            .padding(bottom = spacing.lg),
    ) {
        Text(
            text = stringResource(R.string.set_budget_title),
            style = MoaTheme.typography.headline,
            color = colors.textPrimary,
        )
        Text(
            text = stringResource(R.string.set_budget_subtitle, pocket.name, monthLabel),
            style = MoaTheme.typography.bodyMedium,
            color = colors.textSecondary,
        )

        Spacer(Modifier.height(spacing.lg))
        Text(
            text = stringResource(R.string.set_budget_label),
            style = MoaTheme.typography.label,
            color = colors.textPrimary,
        )
        Spacer(Modifier.height(spacing.xs))
        BudgetInput(
            value = input,
            onValueChange = { value -> input = value.filter(Char::isDigit).take(MAX_DIGITS) },
            onDone = save,
        )

        Spacer(Modifier.height(spacing.xs))
        SpentSummary(spent = pocket.spent, budget = budget ?: 0)

        Spacer(Modifier.height(spacing.lg))
        Text(
            text = stringResource(R.string.set_budget_notify_title),
            style = MoaTheme.typography.titleSmall,
            color = colors.textPrimary,
        )
        Spacer(Modifier.height(spacing.xs))
        NotifyRow(
            title = stringResource(R.string.set_budget_at_80),
            badge = stringResource(R.string.set_budget_warning),
            badgeBackground = colors.tintSky,
            dotColor = colors.secondary,
            description = stringResource(R.string.set_budget_almost_full, ((budget ?: 0) * 80 / 100).formatWon()),
            checked = notifyAt80,
            onCheckedChange = { notifyAt80 = it },
        )
        NotifyRow(
            title = stringResource(R.string.set_budget_at_100),
            badge = stringResource(R.string.set_budget_critical),
            badgeBackground = colors.tintRose,
            dotColor = colors.statusOverLimit,
            description = stringResource(R.string.set_budget_over_limit),
            checked = notifyAt100,
            onCheckedChange = { notifyAt100 = it },
        )

        Spacer(Modifier.height(spacing.lg))
        ApiErrorText(error = error)
        MoaPrimaryButton(
            text = stringResource(R.string.set_budget_save),
            onClick = save,
            enabled = budget != null,
            isLoading = isSaving,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

/** Big pill input showing "₩500,000"; holds digits only. */
@Composable
private fun BudgetInput(
    value: String,
    onValueChange: (String) -> Unit,
    onDone: () -> Unit,
) {
    val colors = MoaTheme.colors
    val textStyle = MoaTheme.typography.amountLarge.copy(fontSize = 22.sp, lineHeight = 30.sp, color = colors.textPrimary)

    Surface(
        shape = MoaTheme.shapes.pill,
        color = colors.surface,
        border = BorderStroke(1.dp, colors.border.copy(alpha = 0.5f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            textStyle = textStyle,
            cursorBrush = SolidColor(colors.primaryDark),
            visualTransformation = WonVisualTransformation,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { onDone() }),
            decorationBox = { innerTextField ->
                Box(
                    contentAlignment = Alignment.CenterStart,
                    modifier = Modifier
                        .height(56.dp)
                        .padding(horizontal = MoaTheme.spacing.lg),
                ) {
                    if (value.isEmpty()) {
                        Text(text = "₩0", style = textStyle, color = colors.textHint)
                    }
                    innerTextField()
                }
            },
        )
    }
}

/** "Spent so far: ₩420,000 (84%)" on the left, "Remaining: ₩80,000" (or "Over by") on the right. */
@Composable
private fun SpentSummary(spent: Long, budget: Long) {
    val colors = MoaTheme.colors
    val percent = if (budget > 0) (spent * 100 / budget).toInt() else 0
    val diff = budget - spent
    val spentText: AnnotatedString = buildAnnotatedString {
        append(stringResource(R.string.set_budget_spent_so_far))
        append(" ")
        withStyle(SpanStyle(fontWeight = FontWeight.SemiBold, color = colors.textPrimary)) {
            append(if (budget > 0) "${spent.formatWon()} ($percent%)" else spent.formatWon())
        }
    }
    Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = MoaTheme.spacing.xs),
    ) {
        Text(text = spentText, style = MoaTheme.typography.bodySmall, color = colors.textSecondary)
        if (budget > 0) {
            Text(
                text = if (diff >= 0) {
                    stringResource(R.string.set_budget_remaining, diff.formatWon())
                } else {
                    stringResource(R.string.set_budget_over_by, (-diff).formatWon())
                },
                style = MoaTheme.typography.labelSmall,
                color = if (diff >= 0) colors.primary else colors.statusOverLimit,
            )
        }
    }
}

@Composable
private fun NotifyRow(
    title: String,
    badge: String,
    badgeBackground: Color,
    dotColor: Color,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    val colors = MoaTheme.colors
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = MoaTheme.spacing.xs),
    ) {
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text = title, style = MoaTheme.typography.titleSmall, color = colors.textPrimary)
                Spacer(Modifier.width(MoaTheme.spacing.xs))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(MoaTheme.shapes.pill)
                        .background(badgeBackground)
                        .padding(horizontal = MoaTheme.spacing.xs, vertical = 2.dp),
                ) {
                    Box(
                        Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(dotColor),
                    )
                    Spacer(Modifier.width(MoaTheme.spacing.xxs))
                    Text(text = badge, style = MoaTheme.typography.caption, color = colors.textPrimary)
                }
            }
            Text(text = description, style = MoaTheme.typography.bodySmall, color = colors.textSecondary)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = colors.surface,
                checkedTrackColor = colors.primary,
                checkedBorderColor = colors.primary,
                uncheckedThumbColor = colors.surface,
                uncheckedTrackColor = colors.border,
                uncheckedBorderColor = colors.border,
            ),
        )
    }
}

/** Shows digits like "₩1,248,000" while the field itself stores "1248000". */
private object WonVisualTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val digits = text.text
        val n = digits.length
        if (n == 0) return TransformedText(text, OffsetMapping.Identity)

        val formatted = buildString {
            append('₩')
            digits.forEachIndexed { index, char ->
                if (index > 0 && (n - index) % 3 == 0) append(',')
                append(char)
            }
        }
        val mapping = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int {
                var commas = 0
                for (index in 1 until offset) if ((n - index) % 3 == 0) commas++
                return 1 + offset + commas
            }

            override fun transformedToOriginal(offset: Int): Int =
                formatted.take(offset).count { it.isDigit() }
        }
        return TransformedText(AnnotatedString(formatted), mapping)
    }
}

private const val MAX_DIGITS = 10

@Preview(showBackground = true, widthDp = 402)
@Composable
private fun SetBudgetSheetPreview() {
    MoaTheme {
        SetBudgetSheetContent(
            pocket = Pocket("food", "Food", PocketCategory.FOOD, budget = 500_000, spent = 420_000),
            monthLabel = "November 2026",
            isSaving = false,
            onSave = {},
        )
    }
}

/** No budget yet: empty input ("₩0" placeholder), Save disabled. */
@Preview(showBackground = true, widthDp = 402)
@Composable
private fun SetBudgetSheetEmptyPreview() {
    MoaTheme {
        SetBudgetSheetContent(
            pocket = Pocket("fun", "Fun", PocketCategory.FUN, budget = 0, spent = 12_000),
            monthLabel = "November 2026",
            isSaving = false,
            onSave = {},
        )
    }
}

/** Spent is above the budget → "Over by". */
@Preview(showBackground = true, widthDp = 402)
@Composable
private fun SetBudgetSheetOverPreview() {
    MoaTheme {
        SetBudgetSheetContent(
            pocket = Pocket("shopping", "Shopping", PocketCategory.SHOPPING, budget = 300_000, spent = 310_000),
            monthLabel = "November 2026",
            isSaving = false,
            onSave = {},
        )
    }
}
