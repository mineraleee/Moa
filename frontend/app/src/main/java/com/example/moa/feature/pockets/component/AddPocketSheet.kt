package com.example.moa.feature.pockets.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import com.example.moa.R
import com.example.moa.core.designsystem.component.MoaPrimaryButton
import com.example.moa.core.designsystem.component.MoaSecondaryButton
import com.example.moa.core.designsystem.component.MoaTextField
import com.example.moa.core.designsystem.theme.MoaTheme
import com.example.moa.core.network.ApiError
import com.example.moa.core.ui.ApiErrorText
import com.example.moa.core.util.formatWon

/**
 * "Create New Pocket" sheet: a free-text name and an optional monthly budget.
 * [onCreate] gets the trimmed name and the budget (0 = not set). The category is not asked:
 * the ViewModel creates every custom pocket as `OTHERS`.
 * Closing the sheet discards the form.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddPocketSheet(
    isCreating: Boolean,
    error: ApiError?,
    onCreate: (name: String, budget: Long) -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MoaTheme.colors.surface,
    ) {
        AddPocketSheetContent(
            isCreating = isCreating,
            error = error,
            onCreate = onCreate,
            onCancel = onDismiss,
        )
    }
}

/** The sheet's body, separate from [ModalBottomSheet] so it can be previewed. */
@Composable
internal fun AddPocketSheetContent(
    isCreating: Boolean,
    error: ApiError?,
    onCreate: (name: String, budget: Long) -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
    /** Pre-filled values, for previews. */
    initialName: String = "",
    initialBudget: String = "",
) {
    val colors = MoaTheme.colors
    val spacing = MoaTheme.spacing

    var name by rememberSaveable { mutableStateOf(initialName) }
    var budgetInput by rememberSaveable { mutableStateOf(initialBudget) }

    val trimmedName = name.trim()
    val canCreate = trimmedName.isNotEmpty() && !isCreating
    val create = { if (canCreate) onCreate(trimmedName, budgetInput.toLongOrNull() ?: 0L) }

    Column(
        modifier = modifier
            // Keep the buttons above the keyboard; scroll if the screen is short.
            .imePadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = spacing.screenHorizontal)
            .padding(bottom = spacing.lg),
    ) {
        Text(
            text = stringResource(R.string.add_pocket_title),
            style = MoaTheme.typography.headline,
            color = colors.textPrimary,
        )
        Text(
            text = stringResource(R.string.add_pocket_subtitle),
            style = MoaTheme.typography.bodyMedium,
            color = colors.textSecondary,
        )

        Spacer(Modifier.height(spacing.lg))
        MoaTextField(
            value = name,
            onValueChange = { name = it.take(MAX_NAME_LENGTH) },
            label = stringResource(R.string.add_pocket_name_label),
            placeholder = stringResource(R.string.add_pocket_name_placeholder),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
        )

        Spacer(Modifier.height(spacing.md))
        MoaTextField(
            value = budgetInput,
            // Digits only, no leading zeros: "0050" → "50".
            onValueChange = { budgetInput = it.filter(Char::isDigit).trimStart('0').take(MAX_BUDGET_DIGITS) },
            label = stringResource(R.string.add_pocket_budget_label),
            placeholder = stringResource(R.string.add_pocket_budget_placeholder),
            supportingText = stringResource(R.string.add_pocket_budget_hint),
            visualTransformation = WonTransformation,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
        )

        Spacer(Modifier.height(spacing.lg))
        ApiErrorText(error = error)
        Row(horizontalArrangement = Arrangement.spacedBy(spacing.sm)) {
            MoaSecondaryButton(
                text = stringResource(R.string.action_cancel),
                onClick = onCancel,
                enabled = !isCreating,
                modifier = Modifier.weight(1f),
            )
            MoaPrimaryButton(
                text = stringResource(R.string.add_pocket_create),
                onClick = create,
                enabled = canCreate,
                isLoading = isCreating,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

/** Shows digits as "₩500,000" (via `formatWon`) while the field stores "500000". */
private object WonTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val digits = text.text
        val value = digits.toLongOrNull() ?: return TransformedText(text, OffsetMapping.Identity)
        val formatted = value.formatWon()
        val n = digits.length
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

private const val MAX_NAME_LENGTH = 30
private const val MAX_BUDGET_DIGITS = 10

/** Filled with sample data. */
@Preview(showBackground = true, widthDp = 402)
@Composable
private fun AddPocketSheetPreview() {
    MoaTheme {
        AddPocketSheetContent(
            isCreating = false,
            error = null,
            onCreate = { _, _ -> },
            onCancel = {},
            initialName = "Date Night",
            initialBudget = "150000",
        )
    }
}

/** Empty form with an error from the backend. */
@Preview(showBackground = true, widthDp = 402)
@Composable
private fun AddPocketSheetErrorPreview() {
    MoaTheme {
        AddPocketSheetContent(
            isCreating = false,
            error = ApiError.Server(400, "Name is required"),
            onCreate = { _, _ -> },
            onCancel = {},
        )
    }
}
