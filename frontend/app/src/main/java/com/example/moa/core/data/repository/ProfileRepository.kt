package com.example.moa.core.data.repository

import com.example.moa.core.data.mapper.toDomain
import com.example.moa.core.model.UserProfile
import com.example.moa.core.network.MoaApi
import com.example.moa.core.network.apiCall

interface ProfileRepository {
    /** User, counts and connected bank accounts in one call (GET /me/profile). */
    suspend fun getProfile(): Result<UserProfile>
}

class NetworkProfileRepository(
    private val api: MoaApi,
) : ProfileRepository {

    override suspend fun getProfile(): Result<UserProfile> = apiCall { api.getProfile().toDomain() }
}
