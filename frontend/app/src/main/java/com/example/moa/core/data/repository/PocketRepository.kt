package com.example.moa.core.data.repository

import com.example.moa.core.data.mapper.toDomain
import com.example.moa.core.model.MonthlySpending
import com.example.moa.core.model.Pocket
import com.example.moa.core.model.PocketCategory
import com.example.moa.core.network.MoaApi
import com.example.moa.core.network.apiCall
import com.example.moa.core.network.model.CreatePocketRequest
import com.example.moa.core.network.model.UpdatePocketRequest
import java.time.YearMonth

interface PocketRepository {
    /** This month's pockets (the backend creates the 5 defaults on first call). */
    suspend fun getPockets(): Result<List<Pocket>>

    suspend fun createPocket(name: String, budget: Long, category: PocketCategory): Result<Pocket>

    /** Rename and/or set the monthly budget; pass null to leave a field unchanged. */
    suspend fun updatePocket(pocketId: String, name: String? = null, budget: Long? = null): Result<Pocket>

    /** What was spent per pocket in [month] (any month, from its payments). */
    suspend fun getMonthlySpending(month: YearMonth): Result<MonthlySpending>
}

class NetworkPocketRepository(
    private val api: MoaApi,
) : PocketRepository {

    override suspend fun getPockets(): Result<List<Pocket>> =
        apiCall { api.getPockets().map { it.toDomain() } }

    override suspend fun createPocket(name: String, budget: Long, category: PocketCategory): Result<Pocket> =
        apiCall { api.createPocket(CreatePocketRequest(name.trim(), budget, category.key)).toDomain() }

    override suspend fun updatePocket(pocketId: String, name: String?, budget: Long?): Result<Pocket> =
        apiCall { api.updatePocket(pocketId, UpdatePocketRequest(name?.trim(), budget)).toDomain() }

    override suspend fun getMonthlySpending(month: YearMonth): Result<MonthlySpending> =
        apiCall { api.getSummary(month.toString()).toDomain() }
}
