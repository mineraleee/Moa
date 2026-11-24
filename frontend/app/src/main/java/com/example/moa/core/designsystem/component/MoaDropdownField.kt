package com.example.moa.core.designsystem.component

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.moa.R
import com.example.moa.core.designsystem.theme.MoaTheme

//@param optionText main text of an option, also shown in the field once selected.
//@param optionSupportingText optional second line in the list (e.g. the Korean bank name).

@Composable
fun <T> MoaDropdownField(
    label: String,
    placeholder: String,
    options: List<T>,
    selected: T?,
    onSelect: (T) -> Unit,
    optionText: (T) -> String,
    modifier: Modifier = Modifier,
    @DrawableRes leadingIcon: Int? = null,
    optionSupportingText: ((T) -> String)? = null,
    isError: Boolean = false,
) {
    val colors = MoaTheme.colors
    var expanded by remember { mutableStateOf(false) }
    var fieldWidthPx by remember { mutableIntStateOf(0) }
    val chevronRotation by animateFloatAsState(targetValue = if (expanded) 180f else 0f, label = "chevron")

    Box(
        modifier
            .fillMaxWidth()
            .onSizeChanged { fieldWidthPx = it.width },
    ) {
        MoaTextField(
            value = selected?.let(optionText).orEmpty(),
            onValueChange = {},
            label = label,
            placeholder = placeholder,
            leadingIcon = leadingIcon,
            isError = isError,
            readOnly = true,
            trailingIcon = {
                Icon(
                    painter = painterResource(R.drawable.ic_chevron_down),
                    contentDescription = null,
                    modifier = Modifier
                        .size(MoaTheme.sizes.iconMedium)
                        .rotate(chevronRotation),
                )
            },
        )
        // Transparent layer on top: the whole field opens the list (no keyboard, no text cursor).
        Box(
            Modifier
                .matchParentSize()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    role = Role.DropdownList,
                    onClick = { expanded = true },
                ),
        )
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            containerColor = colors.surface,
            modifier = Modifier
                .width(with(LocalDensity.current) { fieldWidthPx.toDp() })
                .heightIn(max = 320.dp),
        ) {
            options.forEach { option ->
                val isSelected = option == selected
                DropdownMenuItem(
                    text = {
                        Column {
                            Text(
                                text = optionText(option),
                                style = MoaTheme.typography.bodyMedium,
                                color = colors.textPrimary,
                            )
                            optionSupportingText?.let { supporting ->
                                Text(
                                    text = supporting(option),
                                    style = MoaTheme.typography.caption,
                                    color = colors.textSecondary,
                                )
                            }
                        }
                    },
                    trailingIcon = if (isSelected) {
                        {
                            Icon(
                                painter = painterResource(R.drawable.ic_check),
                                contentDescription = null,
                                tint = colors.statusSafe,
                                modifier = Modifier.size(MoaTheme.sizes.iconSmall),
                            )
                        }
                    } else {
                        null
                    },
                    onClick = {
                        expanded = false
                        onSelect(option)
                    },
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun MoaDropdownFieldPreview() {
    MoaTheme {
        MoaDropdownField(
            label = "Bank",
            placeholder = "Bank",
            options = listOf("Hana Bank", "Shinhan Bank"),
            selected = null,
            onSelect = {},
            optionText = { it },
            leadingIcon = R.drawable.ic_credit_card,
        )
    }
}
