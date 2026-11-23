package com.example.moa.core.di

import com.example.moa.core.data.repository.AuthRepository
import com.example.moa.core.data.repository.BankRepository
import com.example.moa.core.data.repository.FirebaseAuthRepository
import com.example.moa.core.data.repository.NetworkBankRepository
import com.example.moa.core.data.repository.NetworkPocketRepository
import com.example.moa.core.data.repository.NetworkTransactionRepository
import com.example.moa.core.data.repository.PocketRepository
import com.example.moa.core.data.repository.TransactionRepository
import com.example.moa.core.network.MoaApi
import com.example.moa.core.network.NetworkModule
import com.google.firebase.auth.FirebaseAuth

object AppContainer {
    private val firebaseAuth: FirebaseAuth by lazy { FirebaseAuth.getInstance() }

    private val moaApi: MoaApi by lazy { NetworkModule.createMoaApi(firebaseAuth) }

    val authRepository: AuthRepository by lazy { FirebaseAuthRepository(firebaseAuth) }

    val bankRepository: BankRepository by lazy { NetworkBankRepository(moaApi, authRepository) }

    val pocketRepository: PocketRepository by lazy { NetworkPocketRepository(moaApi) }

    val transactionRepository: TransactionRepository by lazy { NetworkTransactionRepository(moaApi) }
}
