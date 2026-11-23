package com.example.moa.feature.home.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.moa.R
import com.example.moa.core.designsystem.component.MoaPrimaryButton
import com.example.moa.core.designsystem.component.MoaSecondaryButton
import com.example.moa.core.designsystem.component.MoaTextField
import com.example.moa.core.designsystem.theme.MoaTheme
import com.example.moa.core.model.Pocket

// PATCH /pockets/{id})
@Composable
fun EditBudgetDialog(
    pocket: Pocket,
    isSaving: Boolean,
    onSave: (Long) -> Unit,
    onDismiss: () -> Unit,
) {
    val spacing = MoaTheme.spacing
    var input by rememberSaveable(pocket.id) {
        mutableStateOf(if (pocket.hasBudget) pocket.budget.toString() else "")
    }
    val budget = input.toLongOrNull()
    val save = { if (budget != null && !isSaving) onSave(budget) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            shape = MoaTheme.shapes.large,
            color = MoaTheme.colors.surface,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = spacing.xl),
        ) {
            Column(Modifier.padding(spacing.xl)) {
                Text(
                    text = stringResource(R.string.home_edit_budget_title, pocket.name),
                    style = MoaTheme.typography.titleLarge,
                    color = MoaTheme.colors.textPrimary,
                )
                Spacer(Modifier.height(spacing.md))
                MoaTextField(
                    value = input,
                    onValueChange = { value -> input = value.filter(Char::isDigit).take(MAX_DIGITS) },
                    label = stringResource(R.string.home_edit_budget_label),
                    placeholder = "500000",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { save() }),
                )
                Spacer(Modifier.height(spacing.lg))
                MoaPrimaryButton(
                    text = stringResource(R.string.action_save),
                    onClick = save,
                    enabled = budget != null,
                    isLoading = isSaving,
                )
                Spacer(Modifier.height(spacing.sm))
                MoaSecondaryButton(
                    text = stringResource(R.string.action_cancel),
                    onClick = onDismiss,
                    enabled = !isSaving,
                )
            }
        }
    }
}

private const val MAX_DIGITS = 10
