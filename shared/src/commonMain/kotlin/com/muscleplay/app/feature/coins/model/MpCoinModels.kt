package com.muscleplay.app.feature.coins.model

enum class CoinsHubTab(val label: String) {
    BUY("Buy"),
    REFERRAL("Earn"),
    CASHOUT("Cashout"),
    HISTORY("History")
}

enum class PayoutChannel(val label: String) {
    UPI("UPI (Instant)"),
    BANK_TRANSFER("Bank Transfer")
}

enum class TransactionStatus(val label: String) {
    PROCESSING("Processing"),
    PENDING("Pending"),
    COMPLETED("Completed"),
    UNDER_REVIEW("Under Review"),
    FAILED("Failed")
}

data class TransactionRecord(
    val id: String,
    val dateIso: String,
    val coinsRedeemed: Int,
    val grossAmount: String,
    val netAmount: String,
    val payoutChannel: PayoutChannel,
    val destinationMasked: String,
    val status: TransactionStatus,
    val estimatedArrival: String
)

data class CoinPackItem(
    val id: String,
    val coinsAmount: Int,
    val bonusCoins: Int,
    val priceText: String,
    val tagText: String? = null,
    val isPopular: Boolean = false
)

data class ReferralItem(
    val id: String,
    val friendName: String,
    val dateIso: String,
    val rewardCoins: Int,
    val isCompleted: Boolean,
    val statusText: String
)

data class UpiFormData(
    val upiId: String = "",
    val fullName: String = "",
    val confirmUpiId: String = "",
    val accountHolderName: String = "",
    val upiProvider: String = ""
)

data class BankFormData(
    val accountHolderName: String = "",
    val accountNumber: String = "",
    val confirmAccountNumber: String = "",
    val ifscCode: String = "",
    val bankName: String = "",
    val accountType: String = ""
)

data class PaypalFormData(
    val fullName: String = "",
    val paypalEmail: String = "",
    val confirmEmail: String = ""
)

data class StripeFormData(
    val isConnected: Boolean = false,
    val accountId: String = ""
)

val sampleCoinPacks: List<CoinPackItem> = emptyList()
val sampleReferrals: List<ReferralItem> = emptyList()
val sampleTransactionHistory: List<TransactionRecord> = emptyList()
