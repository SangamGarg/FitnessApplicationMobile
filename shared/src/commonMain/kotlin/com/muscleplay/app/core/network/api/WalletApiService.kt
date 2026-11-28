package com.muscleplay.app.core.network.api

import com.muscleplay.app.core.network.NetworkResult
import com.muscleplay.app.core.network.dto.WalletBuyResponseDto
import com.muscleplay.app.core.network.dto.WalletCashoutRequestDto
import com.muscleplay.app.core.network.dto.WalletCashoutResponseDto
import com.muscleplay.app.core.network.dto.WalletEarnResponseDto
import com.muscleplay.app.core.network.dto.WalletHomeResponseDto
import com.muscleplay.app.core.network.dto.WalletRulesResponseDto
import com.muscleplay.app.core.network.dto.WalletTransactionPageResponse

interface WalletApiService {
    suspend fun fetchWalletHome(accessToken: String): NetworkResult<WalletHomeResponseDto>
    suspend fun fetchWalletRules(accessToken: String): NetworkResult<WalletRulesResponseDto>
    suspend fun fetchWalletBuy(accessToken: String): NetworkResult<WalletBuyResponseDto>
    suspend fun initiatePurchase(accessToken: String, packageId: Long, transactionId: String): NetworkResult<Boolean>
    suspend fun completePurchase(accessToken: String, transactionId: String, success: Boolean): NetworkResult<Boolean>
    suspend fun fetchWalletEarn(accessToken: String): NetworkResult<WalletEarnResponseDto>
    suspend fun fetchWalletCashout(accessToken: String): NetworkResult<WalletCashoutResponseDto>
    suspend fun requestCashout(accessToken: String, request: WalletCashoutRequestDto): NetworkResult<Boolean>
    suspend fun fetchWalletTransactions(accessToken: String, page: Int = 0, size: Int = 20): NetworkResult<WalletTransactionPageResponse>
}
