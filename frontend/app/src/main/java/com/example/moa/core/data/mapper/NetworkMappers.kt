package com.example.moa.core.data.mapper

import com.example.moa.core.model.AssignedBy
import com.example.moa.core.model.Bank
import com.example.moa.core.model.BankAccount
import com.example.moa.core.model.BankAccountType
import com.example.moa.core.model.Currency
import com.example.moa.core.model.ExchangeRate
import com.example.moa.core.model.MonthlySpending
import com.example.moa.core.model.Pocket
import com.example.moa.core.model.RateSource
import com.example.moa.core.model.PocketCategory
import com.example.moa.core.model.Transaction
import com.example.moa.core.model.User
import com.example.moa.core.model.UserProfile
import com.example.moa.core.network.model.NetworkBank
import com.example.moa.core.network.model.NetworkBankAccount
import com.example.moa.core.network.model.NetworkCurrency
import com.example.moa.core.network.model.NetworkExchangeRate
import com.example.moa.core.network.model.NetworkMonthlySummary
import com.example.moa.core.network.model.NetworkPocket
import com.example.moa.core.network.model.NetworkProfile
import com.example.moa.core.network.model.NetworkTransaction
import com.example.moa.core.network.model.NetworkUser
import java.time.LocalDate
import java.time.OffsetDateTime
import java.time.YearMonth
import java.time.format.DateTimeParseException

//Network DTO → domain model. The UI only ever sees domain models.

fun NetworkMonthlySummary.toDomain() = MonthlySpending(
    month = YearMonth.parse(month),
    totalSpent = totalSpent,
    transactionCount = transactionCount,
    spentByPocket = pockets.associate { it.pocketId to it.spent },
    percentOfTotalByPocket = pockets.associate { it.pocketId to it.percentOfTotal },
)

fun NetworkPocket.toDomain() = Pocket(
    id = id,
    name = name,
    category = PocketCategory.fromKey(category),
    budget = budget,
    spent = spent,
)

fun NetworkTransaction.toDomain() = Transaction(
    id = id,
    accountId = accountId,
    merchant = merchantName,
    amount = amount,
    isDebit = type.equals("debit", ignoreCase = true),
    approvedAt = approvedAt.toOffsetDateTimeOrNull(),
    pocketId = pocketId,
    assignedBy = AssignedBy.entries.firstOrNull { it.name == assignedBy } ?: AssignedBy.UNKNOWN,
)

fun NetworkUser.toDomain() = User(uid = uid, name = name, email = email)

fun NetworkBank.toDomain() = Bank(code = code, nameKo = name, nameEn = nameEn)

fun NetworkBankAccount.toDomain() = BankAccount(
    id = id,
    bankCode = bankCode,
    bankName = bankName,
    bankNameEn = bankNameEn,
    type = if (type.equals("card", ignoreCase = true)) BankAccountType.CARD else BankAccountType.BANK_ACCOUNT,
    name = name,
    accountNumber = accountNumber,
    last4 = last4,
    needsReconnect = needsReconnect,
)

fun NetworkProfile.toDomain() = UserProfile(
    user = user.toDomain(),
    pocketCount = summary.pockets,
    transactionCount = summary.transactions,
    bankAccountCount = summary.bankAccounts,
    bankAccounts = bankAccounts.map { it.toDomain() },
)

fun NetworkCurrency.toDomain() = Currency.of(code = code, name = name)

fun NetworkExchangeRate.toDomain(providerNames: Map<String, String>) = ExchangeRate(
    currencyCode = to,
    rate = rate,
    date = date.toLocalDateOrNull(),
    sources = providers.map {
        RateSource(
            code = it.providerCode,
            name = providerNames[it.providerCode] ?: it.providerCode,
            rate = it.rate,
            date = it.date.toLocalDateOrNull(),
        )
    },
)

private fun String.toLocalDateOrNull(): LocalDate? =
    try {
        LocalDate.parse(this)
    } catch (e: DateTimeParseException) {
        null
    }

private fun String.toOffsetDateTimeOrNull(): OffsetDateTime? =
    try {
        OffsetDateTime.parse(this)
    } catch (e: DateTimeParseException) {
        null
    }
