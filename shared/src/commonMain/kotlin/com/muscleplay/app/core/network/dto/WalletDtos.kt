package com.muscleplay.app.core.network.dto

import kotlinx.serialization.Serializable

@Serializable
data class WalletHomeResponseDto(
    val title: String? = null,
    val subtitle: String? = null,
    val description: String? = null,
    val balanceBox: BalanceBoxDto? = null,
)

@Serializable
data class BalanceBoxDto(
    val title: String? = null,
    val threshouldReqString: String? = null,
    val eligibleString: String? = null,
    val currentBalance: Long = 0L,
    val thresholdProgress: Double = 0.0,
    val currencyValue: Double = 0.0,
)

@Serializable
data class WalletRulesResponseDto(
    val header: String? = null,
    val subheader: String? = null,
    val rules: List<WalletRuleDto> = emptyList(),
)

@Serializable
data class WalletRuleDto(
    val title: String? = null,
    val description: String? = null,
)

@Serializable
data class WalletBuyResponseDto(
    val title: String? = null,
    val subtitle: String? = null,
    val description: String? = null,
    val packages: List<WalletPackageDto> = emptyList(),
)

@Serializable
data class WalletPackageDto(
    val id: Long = 0L,
    val name: String = "",
    val amountCoins: Long = 0L,
    val bonusCoins: Long = 0L,
    val price: Double = 0.0,
    val currency: String? = null,
    val tag: String? = null,
    val description: String? = null,
)

@Serializable
data class WalletEarnResponseDto(
    val title: String? = null,
    val subtitle: String? = null,
    val description: String? = null,
    val referralBox: ReferralBoxDto? = null,
    val referredFriends: List<ReferralFriendDto> = emptyList(),
)

@Serializable
data class ReferralBoxDto(
    val header: String? = null,
    val referralCode: String? = null,
    val totalEarnedMpCoins: Long = 0L,
    val friendInvitedText: String? = null,
    val totalFriendsInvited: Int = 0,
)

@Serializable
data class ReferralFriendDto(
    val name: String? = null,
    val status: String? = null,
    val earnedCoins: Long = 0L,
)

@Serializable
data class WalletCashoutResponseDto(
    val title: String? = null,
    val subtitle: String? = null,
    val description: String? = null,
    val minCoinsRequired: Long = 1000L,
    val conversionRate: Double = 100.0,
    val methods: List<CashoutMethodDto> = emptyList(),
)

@Serializable
data class CashoutMethodDto(
    val type: String = "UPI",
    val name: String = "UPI",
    val icon: String? = null,
    val placeholder: String? = null,
)

@Serializable
data class WalletCashoutRequestDto(
    val amountCoins: Long,
    val type: String,
    val details: String,
    val transactionId: String,
)

@Serializable
data class WalletTransactionResponseDto(
    val id: Long? = 0L,
    val type: String? = "CREDIT",
    val amountCoins: Long? = 0L,
    val balanceAfter: Long? = 0L,
    val reason: String? = null,
    val reference: String? = null,
    val idempotencyKey: String? = null,
    val createdAt: String? = null,
)

@Serializable
data class WalletTransactionPageResponse(
    val content: List<WalletTransactionResponseDto> = emptyList(),
    val page: PageMetadata = PageMetadata(),
)
