package com.example.moa.feature.currency.component

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.moa.R
import com.example.moa.core.designsystem.component.MoaCard
import com.example.moa.core.designsystem.theme.MoaTheme
import com.example.moa.core.model.Currency
import com.example.moa.core.util.formatGrouped

private val SwapButtonSize = 40.dp

/**
 * "You send" + "Receiver gets in" cards with the round swap button
 * sitting exactly on the gap between them.
 *
 * One side is always KRW (fixed chip); only the foreign side opens the currency picker.
 */
@Composable
fun CurrencyConverter(
    amountInput: String,
    sendCurrency: Currency,
    receiveCurrency: Currency,
    foreignCurrencies: List<Currency>,
    onAmountChange: (String) -> Unit,
    onForeignCurrencyChange: (Currency) -> Unit,
    onSwapClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    fun optionsFor(currency: Currency) = if (currency.code == KRW_CODE) null else foreignCurrencies

    val gap = MoaTheme.spacing.xs
    var sendCardHeight by remember { mutableIntStateOf(0) }
    var swapTurns by remember { mutableFloatStateOf(0f) }
    val rotation by animateFloatAsState(targetValue = swapTurns * 180f, label = "swap")

    Box(modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(gap)) {
            ConverterCard(
                label = stringResource(R.string.currency_you_send),
                modifier = Modifier.onSizeChanged { sendCardHeight = it.height },
            ) {
                CurrencyPicker(
                    selected = sendCurrency,
                    options = optionsFor(sendCurrency),
                    onSelect = onForeignCurrencyChange,
                )
                Spacer(Modifier.width(MoaTheme.spacing.md))
                AmountField(
                    digits = amountInput,
                    onDigitsChange = onAmountChange,
                    modifier = Modifier.weight(1f),
                )
            }
            ConverterCard(label = stringResource(R.string.currency_receiver_gets_in)) {
                CurrencyPicker(
                    selected = receiveCurrency,
                    options = optionsFor(receiveCurrency),
                    onSelect = onForeignCurrencyChange,
                )
                Spacer(Modifier.width(MoaTheme.spacing.sm))
                // Long names ("Indonesian Rupiah") wrap instead of squeezing the currency chip.
                Text(
                    text = receiveCurrency.name,
                    style = MoaTheme.typography.bodyMedium,
                    color = MoaTheme.colors.textSecondary,
                    textAlign = TextAlign.End,
                    maxLines = 2,
                    modifier = Modifier.weight(1f),
                )
            }
        }

        // Centre the button on the gap: top = send card height + gap/2 − button/2.
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset { IntOffset(0, sendCardHeight + (gap / 2 - SwapButtonSize / 2).roundToPx()) }
                .size(SwapButtonSize)
                .clip(CircleShape)
                .background(MoaTheme.colors.primary)
                .border(3.dp, MoaTheme.colors.surface, CircleShape)
                .clickable {
                    swapTurns += 1f
                    onSwapClick()
                },
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_arrow_up_down),
                contentDescription = stringResource(R.string.currency_swap),
                tint = MoaTheme.colors.textPrimary,
                modifier = Modifier
                    .size(MoaTheme.sizes.iconMedium)
                    .rotate(rotation),
            )
        }
    }
}

@Composable
private fun ConverterCard(
    label: String,
    modifier: Modifier = Modifier,
    content: @Composable androidx.compose.foundation.layout.RowScope.() -> Unit,
) {
    MoaCard(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = MoaTheme.spacing.lg, vertical = MoaTheme.spacing.lg),
    ) {
        Column {
            Text(text = label, style = MoaTheme.typography.bodyMedium, color = MoaTheme.colors.textSecondary)
            Spacer(Modifier.height(MoaTheme.spacing.sm))
            Row(verticalAlignment = Alignment.CenterVertically, content = content)
        }
    }
}

/** Big right-aligned amount input; shows thousands separators while storing raw digits. */
@Composable
private fun AmountField(
    digits: String,
    onDigitsChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val formatted = digits.toLongOrNull()?.formatGrouped() ?: ""
    BasicTextField(
        // Caret is kept at the end, which is how amount inputs are typically edited.
        value = TextFieldValue(formatted, selection = TextRange(formatted.length)),
        onValueChange = { onDigitsChange(it.text) },
        singleLine = true,
        textStyle = MoaTheme.typography.amountLarge.copy(
            fontSize = 30.sp,
            textAlign = TextAlign.End,
            color = MoaTheme.colors.textPrimary,
        ),
        cursorBrush = SolidColor(MoaTheme.colors.primaryDark),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        decorationBox = { inner ->
            Box(contentAlignment = Alignment.CenterEnd) {
                if (formatted.isEmpty()) {
                    Text(
                        text = "0",
                        style = MoaTheme.typography.amountLarge.copy(fontSize = 30.sp),
                        color = MoaTheme.colors.textHint,
                    )
                }
                inner()
            }
        },
        modifier = modifier,
    )
}

private val KRW_CODE = Currency.KRW.code

/**
 * Pill with the currency symbol + code.
 * With [options] it opens a dropdown (foreign side); with `null` it's a fixed label (KRW side).
 */
@Composable
private fun CurrencyPicker(
    selected: Currency,
    options: List<Currency>?,
    onSelect: (Currency) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    val colors = MoaTheme.colors
    val selectable = options != null

    Box {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .clip(MoaTheme.shapes.pill)
                .background(colors.primaryLight.copy(alpha = 0.55f))
                .clickable(enabled = selectable) { expanded = true }
                .padding(start = 6.dp, end = MoaTheme.spacing.md, top = 6.dp, bottom = 6.dp),
        ) {
            CurrencySymbol(selected)
            Spacer(Modifier.width(MoaTheme.spacing.xs))
            Text(text = selected.code, style = MoaTheme.typography.bodyMedium, color = colors.textPrimary)
            if (selectable) {
                Spacer(Modifier.width(MoaTheme.spacing.xxs))
                Icon(
                    painter = painterResource(R.drawable.ic_chevron_down),
                    contentDescription = null,
                    tint = colors.textPrimary,
                    modifier = Modifier.size(MoaTheme.sizes.iconSmall),
                )
            }
        }
        if (options != null) DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            containerColor = colors.surface,
            modifier = Modifier.heightIn(max = 360.dp),
        ) {
            options.forEach { currency ->
                DropdownMenuItem(
                    leadingIcon = { CurrencySymbol(currency) },
                    text = {
                        Text(
                            text = "${currency.code} · ${currency.name}",
                            style = MoaTheme.typography.bodyMedium,
                            color = colors.textPrimary,
                        )
                    },
                    onClick = {
                        expanded = false
                        onSelect(currency)
                    },
                )
            }
        }
    }
}

@Composable
private fun CurrencySymbol(currency: Currency) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(28.dp)
            .clip(CircleShape)
            .background(currencyTint(currency.code)),
    ) {
        Text(text = currency.symbol, style = MoaTheme.typography.labelSmall, color = MoaTheme.colors.textPrimary)
    }
}

@Composable
private fun currencyTint(code: String): Color = when (code) {
    "KRW", "JPY" -> MoaTheme.colors.tintRose
    "VND" -> MoaTheme.colors.tintMint
    "PHP" -> MoaTheme.colors.tintPeach
    else -> MoaTheme.colors.tintSky
}
