package com.example.moa.core.util

import java.math.RoundingMode
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

private val Symbols = DecimalFormatSymbols(Locale.US)

// 1248000 → "1,248,000"
fun Long.formatGrouped(): String = DecimalFormat("#,##0", Symbols).format(this)

// 1248000 → "₩1,248,000"
fun Long.formatWon(): String = "₩" + formatGrouped()

//Amount with grouping and a fixed number of decimals: (11492250.0, 0) → "11,492,250"
fun Double.formatGrouped(decimals: Int): String {
    val pattern = if (decimals > 0) "#,##0." + "0".repeat(decimals) else "#,##0"
    return DecimalFormat(pattern, Symbols).apply { roundingMode = RoundingMode.HALF_UP }.format(this)
}

fun Double.formatRate(): String {
    val decimals = when {
        this >= 1 -> 2
        this >= 0.01 -> 4
        else -> 6
    }
    return DecimalFormat("0." + "#".repeat(decimals), Symbols).format(this)
}
