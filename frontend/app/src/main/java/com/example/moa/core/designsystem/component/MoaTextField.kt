package com.example.moa.core.designsystem.component

import androidx.annotation.DrawableRes
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.moa.R
import com.example.moa.core.designsystem.theme.MoaTheme
@Composable
fun MoaTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    modifier: Modifier = Modifier,
    @DrawableRes leadingIcon: Int? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    supportingText: String? = null,
    isError: Boolean = false,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
//    true → no keyboard/editing; used by [MoaDropdownField].
    readOnly: Boolean = false,
) {
    val colors = MoaTheme.colors
    val typography = MoaTheme.typography

    Column(modifier = modifier.fillMaxWidth()) {
        Text(text = label, style = typography.label, color = colors.textPrimary)
        Spacer(Modifier.height(MoaTheme.spacing.xs))
        val interactionSource = remember { MutableInteractionSource() }
        val shape = MoaTheme.shapes.medium
        val fieldColors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = colors.surface,
            unfocusedContainerColor = colors.surface,
            errorContainerColor = colors.surface,
            focusedBorderColor = colors.borderFocused,
            unfocusedBorderColor = colors.border,
            errorBorderColor = colors.statusOverLimit,
            cursorColor = colors.primaryDark,
            focusedLeadingIconColor = colors.textSecondary,
            unfocusedLeadingIconColor = colors.textSecondary,
            errorLeadingIconColor = colors.textSecondary,
            focusedTrailingIconColor = colors.textSecondary,
            unfocusedTrailingIconColor = colors.textSecondary,
            errorTrailingIconColor = colors.textSecondary,
        )

        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            readOnly = readOnly,
            textStyle = typography.bodyMedium.copy(color = colors.textPrimary),
            cursorBrush = SolidColor(colors.primaryDark),
            visualTransformation = visualTransformation,
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            interactionSource = interactionSource,
            modifier = Modifier
                .fillMaxWidth()
                .height(MoaTheme.sizes.textFieldHeight),
        ) { innerTextField ->
            OutlinedTextFieldDefaults.DecorationBox(
                value = value,
                innerTextField = innerTextField,
                enabled = true,
                singleLine = true,
                visualTransformation = visualTransformation,
                interactionSource = interactionSource,
                isError = isError,
                placeholder = {
                    Text(text = placeholder, style = typography.bodyMedium, color = colors.textHint)
                },
                leadingIcon = leadingIcon?.let { icon ->
                    {
                        Icon(
                            painter = painterResource(icon),
                            contentDescription = null,
                            modifier = Modifier.size(MoaTheme.sizes.iconMedium),
                        )
                    }
                },
                trailingIcon = trailingIcon,
                colors = fieldColors,
                contentPadding = PaddingValues(horizontal = MoaTheme.spacing.sm),
                container = {
                    OutlinedTextFieldDefaults.Container(
                        enabled = true,
                        isError = isError,
                        interactionSource = interactionSource,
                        colors = fieldColors,
                        shape = shape,
                        focusedBorderThickness = 1.5.dp,
                        unfocusedBorderThickness = 1.dp,
                    )
                },
            )
        }
        if (supportingText != null) {
            Spacer(Modifier.height(MoaTheme.spacing.xs))
            Text(
                text = supportingText,
                style = typography.bodySmall,
                color = if (isError) colors.statusOverLimit else colors.textSecondary,
            )
        }
    }
}

@Composable
fun MoaPasswordField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    modifier: Modifier = Modifier,
    supportingText: String? = null,
    isError: Boolean = false,
    imeAction: ImeAction = ImeAction.Done,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
) {
    var isVisible by rememberSaveable { mutableStateOf(false) }

    MoaTextField(
        value = value,
        onValueChange = onValueChange,
        label = label,
        placeholder = placeholder,
        modifier = modifier,
        leadingIcon = R.drawable.ic_lock,
        trailingIcon = {
            IconButton(onClick = { isVisible = !isVisible }) {
                Icon(
                    painter = painterResource(
                        if (isVisible) R.drawable.ic_visibility_off else R.drawable.ic_visibility
                    ),
                    contentDescription = stringResource(
                        if (isVisible) R.string.cd_hide_password else R.string.cd_show_password
                    ),
                    modifier = Modifier.size(MoaTheme.sizes.iconMedium),
                )
            }
        },
        supportingText = supportingText,
        isError = isError,
        visualTransformation = if (isVisible) VisualTransformation.None else PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = imeAction),
        keyboardActions = keyboardActions,
    )
}

@Preview(showBackground = true)
@Composable
private fun MoaTextFieldPreview() {
    MoaTheme {
        Column(Modifier.padding(24.dp)) {
            MoaTextField(
                value = "",
                onValueChange = {},
                label = "Email",
                placeholder = "name@email.com",
                leadingIcon = R.drawable.ic_mail,
            )
            Spacer(Modifier.height(16.dp))
            MoaPasswordField(
                value = "",
                onValueChange = {},
                label = "Password",
                placeholder = "At least 8 characters",
                supportingText = "Use 8 or more characters with a number.",
            )
        }
    }
}
