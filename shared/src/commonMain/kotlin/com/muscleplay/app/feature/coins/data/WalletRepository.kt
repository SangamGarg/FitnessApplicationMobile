package com.muscleplay.app.feature.coins.data

import com.muscleplay.app.core.network.ApiClient
import com.muscleplay.app.core.network.NetworkResult
import com.muscleplay.app.core.network.auth.TokenStorageManager
import com.muscleplay.app.core.network.dto.WalletBuyResponseDto
import com.muscleplay.app.core.network.dto.WalletCashoutRequestDto
import com.muscleplay.app.core.network.dto.WalletCashoutResponseDto
import com.muscleplay.app.core.network.dto.WalletEarnResponseDto
import com.muscleplay.app.core.network.dto.WalletHomeResponseDto
import com.muscleplay.app.core.network.dto.WalletRulesResponseDto
import com.muscleplay.app.core.network.dto.WalletTransactionPageResponse

interface WalletRepository {
    suspend fun fetchWalletHome(forceRefresh: Boolean = false): NetworkResult<WalletHomeResponseDto>
    suspend fun fetchWalletRules(forceRefresh: Boolean = false): NetworkResult<WalletRulesResponseDto>
    suspend fun fetchWalletBuy(forceRefresh: Boolean = false): NetworkResult<WalletBuyResponseDto>
    suspend fun initiatePurchase(packageId: Long, transactionId: String): NetworkResult<Boolean>
    suspend fun completePurchase(transactionId: String, success: Boolean): NetworkResult<Boolean>
    suspend fun fetchWalletEarn(forceRefresh: Boolean = false): NetworkResult<WalletEarnResponseDto>
    suspend fun fetchWalletCashout(forceRefresh: Boolean = false): NetworkResult<WalletCashoutResponseDto>
    suspend fun requestCashout(request: WalletCashoutRequestDto): NetworkResult<Boolean>
    suspend fun fetchWalletTransactions(
        page: Int = 0,
        size: Int = 20,
    ): NetworkResult<WalletTransactionPageResponse>

    fun clearCache()
    fun invalidateBalanceCache()
}

class WalletRepositoryImpl(
    private val apiClient: ApiClient,
    private val tokenStorageManager: TokenStorageManager,
) : WalletRepository {

    private var cachedHome: WalletHomeResponseDto? = null
    private var cachedRules: WalletRulesResponseDto? = null
    private var cachedBuy: WalletBuyResponseDto? = null
    private var cachedEarn: WalletEarnResponseDto? = null
    private var cachedCashout: WalletCashoutResponseDto? = null

    override suspend fun fetchWalletHome(forceRefresh: Boolean): NetworkResult<WalletHomeResponseDto> {
        if (!forceRefresh && cachedHome != null) {
            return NetworkResult.Success(cachedHome!!)
        }
        val accessToken = tokenStorageManager.accessToken ?: ""
        return when (val result = apiClient.fetchWalletHome(accessToken)) {
            is NetworkResult.Success -> {
                cachedHome = result.data
                result
            }

            else -> result
        }
    }

    override suspend fun fetchWalletRules(forceRefresh: Boolean): NetworkResult<WalletRulesResponseDto> {
        if (!forceRefresh && cachedRules != null) {
            return NetworkResult.Success(cachedRules!!)
        }
        val accessToken = tokenStorageManager.accessToken ?: ""
        return when (val result = apiClient.fetchWalletRules(accessToken)) {
            is NetworkResult.Success -> {
                cachedRules = result.data
                result
            }

            else -> result
        }
    }

    override suspend fun fetchWalletBuy(forceRefresh: Boolean): NetworkResult<WalletBuyResponseDto> {
        if (!forceRefresh && cachedBuy != null) {
            return NetworkResult.Success(cachedBuy!!)
        }
        val accessToken = tokenStorageManager.accessToken ?: ""
        return when (val result = apiClient.fetchWalletBuy(accessToken)) {
            is NetworkResult.Success -> {
                cachedBuy = result.data
                result
            }

            else -> result
        }
    }

    override suspend fun initiatePurchase(
        packageId: Long,
        transactionId: String,
    ): NetworkResult<Boolean> {
        val accessToken = tokenStorageManager.accessToken ?: ""
        return apiClient.initiatePurchase(accessToken, packageId, transactionId)
    }

    override suspend fun completePurchase(
        transactionId: String,
        success: Boolean,
    ): NetworkResult<Boolean> {
        val accessToken = tokenStorageManager.accessToken ?: ""
        val result = apiClient.completePurchase(accessToken, transactionId, success)
        if (result is NetworkResult.Success && success) {
            cachedHome = null
        }
        return result
    }

    override suspend fun fetchWalletEarn(forceRefresh: Boolean): NetworkResult<WalletEarnResponseDto> {
        if (!forceRefresh && cachedEarn != null) {
            return NetworkResult.Success(cachedEarn!!)
        }
        val accessToken = tokenStorageManager.accessToken ?: ""
        return when (val result = apiClient.fetchWalletEarn(accessToken)) {
            is NetworkResult.Success -> {
                cachedEarn = result.data
                result
            }

            else -> result
        }
    }

    override suspend fun fetchWalletCashout(forceRefresh: Boolean): NetworkResult<WalletCashoutResponseDto> {
        if (!forceRefresh && cachedCashout != null) {
            return NetworkResult.Success(cachedCashout!!)
        }
        val accessToken = tokenStorageManager.accessToken ?: ""
        return when (val result = apiClient.fetchWalletCashout(accessToken)) {
            is NetworkResult.Success -> {
                cachedCashout = result.data
                result
            }

            else -> result
        }
    }

    override suspend fun requestCashout(request: WalletCashoutRequestDto): NetworkResult<Boolean> {
        val accessToken = tokenStorageManager.accessToken ?: ""
        val result = apiClient.requestCashout(accessToken, request)
        if (result is NetworkResult.Success) {
            cachedHome = null
        }
        return result
    }

    override suspend fun fetchWalletTransactions(
        page: Int,
        size: Int,
    ): NetworkResult<WalletTransactionPageResponse> {
        val accessToken = tokenStorageManager.accessToken ?: ""
        return apiClient.fetchWalletTransactions(accessToken, page, size)
    }

    override fun clearCache() {
        cachedHome = null
        cachedRules = null
        cachedBuy = null
        cachedEarn = null
        cachedCashout = null
    }

    override fun invalidateBalanceCache() {
        cachedHome = null
        cachedHome = null
        cachedRules = null
        cachedBuy = null
        cachedEarn = null
        cachedCashout = null
    }
}
