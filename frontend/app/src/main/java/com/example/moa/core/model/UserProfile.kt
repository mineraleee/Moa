package com.example.moa.core.model

import androidx.annotation.DrawableRes

data class UserProfile(
    val name: String,
    val email: String,
    val pocketCount: Int,
    val transactionCount: Int,
) {
    val initial: String get() = name.trim().firstOrNull()?.uppercase() ?: "?"
}

data class BankAccount(
    val id: String,
    val bankName: String,
    val cardLast4: String,
    /** Local logo for the mock. Will become a URL once the API provides it. */
    @param:DrawableRes val logo: Int,
)
