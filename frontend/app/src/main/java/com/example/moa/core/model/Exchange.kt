package com.example.moa.core.model

import java.time.LocalDate
import java.util.Locale
import java.util.Currency as JavaCurrency

/** A currency Moa can convert to/from KRW (GET /currencies). */
data class Currency(
    val code: String,
    val name: String,
    val symbol: String,
    /** Decimal places for small amounts (large amounts are shown without decimals). */
    val decimals: Int,
) {
    companion object {
        /** The fixed side of every conversion: money is always sent from / to Korean won. */
        val KRW = Currency(code = "KRW", name = "South Korean Won", symbol = "₩", decimals = 0)

        /** Builds a [Currency] from an ISO code + display name, filling in symbol and decimals. */
        fun of(code: String, name: String): Currency {
            val upper = code.uppercase(Locale.US)
            val javaCurrency = runCatching { JavaCurrency.getInstance(upper) }.getOrNull()
            return Currency(
                code = upper,
                name = name,
                symbol = KNOWN_SYMBOLS[upper]
                    ?: javaCurrency?.getSymbol(Locale.US)?.takeIf { it.length <= 3 }
                    ?: upper,
                decimals = javaCurrency?.defaultFractionDigits?.coerceIn(0, 2) ?: 2,
            )
        }

        private val KNOWN_SYMBOLS = mapOf(
            "KRW" to "₩", "USD" to "$", "EUR" to "€", "JPY" to "¥", "CNY" to "¥", "GBP" to "£",
            "IDR" to "Rp", "VND" to "₫", "PHP" to "₱", "THB" to "฿", "INR" to "₹", "MYR" to "RM",
            "SGD" to "S$", "AUD" to "A$", "CAD" to "C$", "HKD" to "HK$", "TWD" to "NT$",
        )
    }
}

/** One official source's rate (a central bank, the ECB, …). */
data class RateSource(
    /** e.g. "BI". */
    val code: String,
    /** e.g. "Bank Indonesia"; the code when the name is unknown. */
    val name: String,
    /** 1 KRW = [rate] units of the foreign currency. */
    val rate: Double,
    /** Day the source published this rate. */
    val date: LocalDate?,
)

/** GET /rates/{currency}: what 1 KRW is worth in [currencyCode]. */
data class ExchangeRate(
    val currencyCode: String,
    /** Frankfurter's blend of the official sources: 1 KRW = [rate] units. */
    val rate: Double,
    val date: LocalDate?,
    val sources: List<RateSource>,
)
