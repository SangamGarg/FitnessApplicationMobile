package com.muscleplay.app.feature.coins

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.muscleplay.app.core.network.NetworkResult
import com.muscleplay.app.core.network.dto.WalletBuyResponseDto
import com.muscleplay.app.core.network.dto.WalletCashoutRequestDto
import com.muscleplay.app.core.network.dto.WalletCashoutResponseDto
import com.muscleplay.app.core.network.dto.WalletEarnResponseDto
import com.muscleplay.app.core.network.dto.WalletHomeResponseDto
import com.muscleplay.app.core.network.dto.WalletPackageDto
import com.muscleplay.app.core.network.dto.WalletRulesResponseDto
import com.muscleplay.app.core.network.dto.WalletTransactionResponseDto
import com.muscleplay.app.feature.coins.data.WalletRepository
import com.muscleplay.app.feature.coins.model.BankFormData
import com.muscleplay.app.feature.coins.model.CoinPackItem
import com.muscleplay.app.feature.coins.model.CoinsHubTab
import com.muscleplay.app.feature.coins.model.PaypalFormData
import com.muscleplay.app.feature.coins.model.PayoutChannel
import com.muscleplay.app.feature.coins.model.ReferralItem
import com.muscleplay.app.feature.coins.model.StripeFormData
import com.muscleplay.app.feature.coins.model.TransactionRecord
import com.muscleplay.app.feature.coins.model.TransactionStatus
import com.muscleplay.app.feature.coins.model.UpiFormData
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.random.Random

sealed interface WalletHomeUiState {
    data object Loading : WalletHomeUiState
    data class Success(val homeData: WalletHomeResponseDto) : WalletHomeUiState
    data class Error(val message: String) : WalletHomeUiState
}

sealed interface WalletRulesUiState {
    data object Idle : WalletRulesUiState
    data object Loading : WalletRulesUiState
    data class Success(val rulesData: WalletRulesResponseDto) : WalletRulesUiState
    data class Error(val message: String) : WalletRulesUiState
}

sealed interface WalletBuyUiState {
    data object Loading : WalletBuyUiState
    data class Success(val buyData: WalletBuyResponseDto) : WalletBuyUiState
    data class Error(val message: String) : WalletBuyUiState
}

sealed interface WalletEarnUiState {
    data object Loading : WalletEarnUiState
    data class Success(val earnData: WalletEarnResponseDto) : WalletEarnUiState
    data class Error(val message: String) : WalletEarnUiState
}

sealed interface WalletCashoutUiState {
    data object Loading : WalletCashoutUiState
    data class Success(val cashoutData: WalletCashoutResponseDto) : WalletCashoutUiState
    data class Error(val message: String) : WalletCashoutUiState
}

sealed interface WalletHistoryUiState {
    data object Loading : WalletHistoryUiState
    data class Success(
        val items: List<WalletTransactionResponseDto>,
        val currentPage: Int,
        val totalPages: Int,
        val hasMorePages: Boolean,
    ) : WalletHistoryUiState

    data class Error(val message: String) : WalletHistoryUiState
    data object Empty : WalletHistoryUiState
}

sealed interface PurchaseTestState {
    data object Idle : PurchaseTestState
    data object Initiating : PurchaseTestState
    data class Initiated(val packageDto: WalletPackageDto, val transactionId: String) :
        PurchaseTestState

    data object Completing : PurchaseTestState
    data class Success(val message: String) : PurchaseTestState
    data class Error(val message: String) : PurchaseTestState
}

sealed interface CashoutRequestUiState {
    data object Idle : CashoutRequestUiState
    data object Submitting : CashoutRequestUiState
    data class Success(val message: String) : CashoutRequestUiState
    data class Error(val message: String) : CashoutRequestUiState
}

data class MpCoinsHubUiState(
    val activeTab: CoinsHubTab = CoinsHubTab.REFERRAL,
    val homeState: WalletHomeUiState = WalletHomeUiState.Loading,
    val rulesState: WalletRulesUiState = WalletRulesUiState.Idle,
    val buyState: WalletBuyUiState = WalletBuyUiState.Loading,
    val earnState: WalletEarnUiState = WalletEarnUiState.Loading,
    val cashoutState: WalletCashoutUiState = WalletCashoutUiState.Loading,
    val historyState: WalletHistoryUiState = WalletHistoryUiState.Loading,
    val purchaseTestState: PurchaseTestState = PurchaseTestState.Idle,
    val cashoutRequestState: CashoutRequestUiState = CashoutRequestUiState.Idle,
    val availableCoins: Int = 999,
    val selectedCoins: Int = 1000,
    val userReferralCode: String = "FIT-ALEX-99",
    val totalFriendsInvited: Int = 5,
    val referralCoinsEarned: Int = 750,
    val selectedChannel: PayoutChannel = PayoutChannel.UPI,
    val upiForm: UpiFormData = UpiFormData(
        fullName = "Alex Fitness",
        upiId = "alex.fitness@okaxis",
        confirmUpiId = "alex.fitness@okaxis"
    ),
    val bankForm: BankFormData = BankFormData(),
    val saveAsDefault: Boolean = true,
    val is24HourLimitReached: Boolean = false,
    val isBiometricModalShowing: Boolean = false,
    val isSuccessModalShowing: Boolean = false,
    val purchaseSuccessMessage: String? = null,
    val recentTransaction: TransactionRecord? = null,
    val coinPacks: List<CoinPackItem> = emptyList(),
    val referrals: List<ReferralItem> = emptyList(),
    val transactions: List<TransactionRecord> = emptyList(),
) {
    // UPI Regex as requested by prompt
    val upiRegex =
        Regex("^(?=.{3,255}\$)(?=[^@]*@[^@]*\$)[A-Za-z0-9](?:[A-Za-z0-9._-]*[A-Za-z0-9])?@[A-Za-z0-9](?:[A-Za-z0-9.-]*[A-Za-z0-9])?\$")

    // Bank Regexes as requested
    val accountNameRegex = Regex("^[\\p{L}][\\p{L}\\p{M} .'-]{1,99}\$")
    val accountNumberRegex = Regex("^[0-9]{8,18}\$")
    val ifscRegex = Regex("^[A-Z]{4}0[A-Z0-9]{6}\$")
    val emailRegex = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,6}\$")

    val referralShareText: String
        get() = "Join me on MusclePlay to track workouts and earn real cash rewards! Use my code $userReferralCode for bonus MP Coins: https://muscleplay.app/ref/$userReferralCode"

    val isUpiValid: Boolean
        get() {
            val trimmedUpi = upiForm.upiId.trim()
            return trimmedUpi.isNotBlank() && trimmedUpi.matches(upiRegex)
        }

    val upiValidationError: String?
        get() {
            val trimmed = upiForm.upiId.trim()
            return when {
                trimmed.isBlank() -> "UPI ID is required and cannot be blank"
                !trimmed.matches(upiRegex) -> "Invalid UPI ID structure (e.g. name@upi)"
                else -> null
            }
        }

    val isBankValid: Boolean
        get() {
            val name = bankForm.accountHolderName.trim()
            val accNum = bankForm.accountNumber.trim()
            val confirmAccNum = bankForm.confirmAccountNumber.trim()
            val ifsc = bankForm.ifscCode.trim().uppercase()

            return name.isNotBlank() &&
                    name.matches(accountNameRegex) &&
                    accNum.matches(accountNumberRegex) &&
                    accNum == confirmAccNum &&
                    ifsc.matches(ifscRegex)
        }

    val bankNameValidationError: String?
        get() {
            val name = bankForm.accountHolderName.trim()
            return when {
                name.isBlank() -> "Account Holder Name is required"
                !name.matches(accountNameRegex) -> "Account Holder Name must be 2-100 valid characters"
                else -> null
            }
        }

    val bankAccountNumValidationError: String?
        get() {
            val accNum = bankForm.accountNumber.trim()
            return when {
                accNum.isBlank() -> "Account Number is required"
                !accNum.matches(accountNumberRegex) -> "Account Number must be 8-18 digits"
                else -> null
            }
        }

    val bankConfirmAccountNumValidationError: String?
        get() {
            val accNum = bankForm.accountNumber.trim()
            val confirmAccNum = bankForm.confirmAccountNumber.trim()
            return when {
                confirmAccNum.isBlank() -> "Confirm Account Number is required"
                accNum != confirmAccNum -> "Account numbers do not match"
                else -> null
            }
        }

    val bankIfscValidationError: String?
        get() {
            val ifsc = bankForm.ifscCode.trim().uppercase()
            return when {
                ifsc.isBlank() -> "IFSC Code is required"
                !ifsc.matches(ifscRegex) -> "IFSC Code must be 11 characters (e.g. SBIN0001234)"
                else -> null
            }
        }

    val isFormValid: Boolean
        get() = when (selectedChannel) {
            PayoutChannel.UPI -> isUpiValid
            PayoutChannel.BANK_TRANSFER -> isBankValid
        }

    val isEligibleToRedeem: Boolean
        get() = selectedCoins in 1000..availableCoins &&
                !is24HourLimitReached &&
                isFormValid

    val conversionRate: Double
        get() = (cashoutState as? WalletCashoutUiState.Success)?.cashoutData?.conversionRate
            ?: 100.0

    val grossAmountRupees: Double
        get() = (selectedCoins / conversionRate.coerceAtLeast(1.0))

    val taxAmountRupees: Double
        get() = if (selectedCoins >= 10000) grossAmountRupees * 0.10 else 0.0

    val netAmountRupees: Double
        get() = (grossAmountRupees - taxAmountRupees).coerceAtLeast(0.0)
}

class MpCoinsHubViewModel(
    private val walletRepository: WalletRepository? = null,
) : ViewModel() {

    private val _uiState = MutableStateFlow(MpCoinsHubUiState())
    val uiState: StateFlow<MpCoinsHubUiState> = _uiState.asStateFlow()

    init {
        loadWalletHome()
    }

    fun loadWalletHome(forceRefresh: Boolean = false) {
        if (!forceRefresh && _uiState.value.homeState is WalletHomeUiState.Success) {
            return
        }

        val repo = walletRepository ?: return
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(homeState = WalletHomeUiState.Loading)
            when (val result = repo.fetchWalletHome(forceRefresh)) {
                is NetworkResult.Success -> {
                    val home = result.data
                    val balance =
                        home.balanceBox?.currentBalance?.toInt() ?: _uiState.value.availableCoins
                    _uiState.value = _uiState.value.copy(
                        homeState = WalletHomeUiState.Success(home),
                        availableCoins = balance,
                        selectedCoins = balance.coerceAtLeast(1000)
                    )
                }

                is NetworkResult.Error -> {
                    _uiState.value = _uiState.value.copy(
                        homeState = WalletHomeUiState.Error("Unable to load wallet. Please try again.")
                    )
                }

                is NetworkResult.Exception -> {
                    _uiState.value = _uiState.value.copy(
                        homeState = WalletHomeUiState.Error("Unable to load wallet. Please try again.")
                    )
                }
            }
        }
    }

    fun loadWalletRules(forceRefresh: Boolean = false) {
        val current = _uiState.value.rulesState
        if (!forceRefresh && current is WalletRulesUiState.Success) {
            return
        }

        val repo = walletRepository ?: return
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(rulesState = WalletRulesUiState.Loading)
            when (val result = repo.fetchWalletRules(forceRefresh)) {
                is NetworkResult.Success -> {
                    _uiState.value = _uiState.value.copy(
                        rulesState = WalletRulesUiState.Success(result.data)
                    )
                }

                is NetworkResult.Error -> {
                    _uiState.value = _uiState.value.copy(
                        rulesState = WalletRulesUiState.Error("Unable to load wallet rules. Please try again.")
                    )
                }

                is NetworkResult.Exception -> {
                    _uiState.value = _uiState.value.copy(
                        rulesState = WalletRulesUiState.Error("Unable to load wallet rules. Please try again.")
                    )
                }
            }
        }
    }

    fun loadWalletBuy(forceRefresh: Boolean = false) {
        val current = _uiState.value.buyState
        if (!forceRefresh && current is WalletBuyUiState.Success) {
            return
        }

        val repo = walletRepository ?: return
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(buyState = WalletBuyUiState.Loading)
            when (val result = repo.fetchWalletBuy(forceRefresh)) {
                is NetworkResult.Success -> {
                    _uiState.value = _uiState.value.copy(
                        buyState = WalletBuyUiState.Success(result.data)
                    )
                }

                is NetworkResult.Error -> {
                    _uiState.value = _uiState.value.copy(
                        buyState = WalletBuyUiState.Error("Unable to load coin packages. Please try again.")
                    )
                }

                is NetworkResult.Exception -> {
                    _uiState.value = _uiState.value.copy(
                        buyState = WalletBuyUiState.Error("Unable to load coin packages. Please try again.")
                    )
                }
            }
        }
    }

    fun initiatePurchaseTest(packageDto: WalletPackageDto) {
        if (_uiState.value.purchaseTestState is PurchaseTestState.Initiating) return

        val repo = walletRepository ?: run {
            val testTxnId = "txn_${Random.nextInt(100000, 999999)}"
            _uiState.value = _uiState.value.copy(
                purchaseTestState = PurchaseTestState.Initiated(packageDto, testTxnId)
            )
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(purchaseTestState = PurchaseTestState.Initiating)
            val txnId = "txn_${Random.nextInt(100000, 999999)}"
            when (val result = repo.initiatePurchase(packageDto.id, txnId)) {
                is NetworkResult.Success -> {
                    _uiState.value = _uiState.value.copy(
                        purchaseTestState = PurchaseTestState.Initiated(packageDto, txnId)
                    )
                }

                is NetworkResult.Error -> {
                    _uiState.value = _uiState.value.copy(
                        purchaseTestState = PurchaseTestState.Error("Unable to initiate purchase. Please try again.")
                    )
                }

                is NetworkResult.Exception -> {
                    _uiState.value = _uiState.value.copy(
                        purchaseTestState = PurchaseTestState.Error("Unable to initiate purchase. Please try again.")
                    )
                }
            }
        }
    }

    fun completePurchaseTest(success: Boolean) {
        val currentTest = _uiState.value.purchaseTestState as? PurchaseTestState.Initiated ?: return
        val repo = walletRepository ?: run {
            if (success) {
                val totalAdded =
                    currentTest.packageDto.amountCoins + currentTest.packageDto.bonusCoins
                _uiState.value = _uiState.value.copy(
                    availableCoins = _uiState.value.availableCoins + totalAdded.toInt(),
                    purchaseTestState = PurchaseTestState.Success("Successfully completed test purchase!")
                )
            } else {
                _uiState.value = _uiState.value.copy(
                    purchaseTestState = PurchaseTestState.Error("Test purchase cancelled.")
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(purchaseTestState = PurchaseTestState.Completing)
            when (val result = repo.completePurchase(currentTest.transactionId, success)) {
                is NetworkResult.Success -> {
                    if (success) {
                        _uiState.value = _uiState.value.copy(
                            purchaseTestState = PurchaseTestState.Success("Successfully completed test purchase!")
                        )
                        // Refresh home data and transactions
                        loadWalletHome(forceRefresh = true)
                        loadWalletTransactions(forceRefresh = true)
                    } else {
                        _uiState.value = _uiState.value.copy(
                            purchaseTestState = PurchaseTestState.Error("Test purchase cancelled/failed.")
                        )
                    }
                }

                is NetworkResult.Error -> {
                    _uiState.value = _uiState.value.copy(
                        purchaseTestState = PurchaseTestState.Error("Unable to complete purchase. Please try again.")
                    )
                }

                is NetworkResult.Exception -> {
                    _uiState.value = _uiState.value.copy(
                        purchaseTestState = PurchaseTestState.Error("Unable to complete purchase. Please try again.")
                    )
                }
            }
        }
    }

    fun resetPurchaseTestState() {
        _uiState.value = _uiState.value.copy(purchaseTestState = PurchaseTestState.Idle)
    }

    fun loadWalletEarn(forceRefresh: Boolean = false) {
        val current = _uiState.value.earnState
        if (!forceRefresh && current is WalletEarnUiState.Success) {
            return
        }

        val repo = walletRepository ?: return
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(earnState = WalletEarnUiState.Loading)
            when (val result = repo.fetchWalletEarn(forceRefresh)) {
                is NetworkResult.Success -> {
                    val earn = result.data
                    _uiState.value = _uiState.value.copy(
                        earnState = WalletEarnUiState.Success(earn),
                        userReferralCode = earn.referralBox?.referralCode
                            ?: _uiState.value.userReferralCode,
                        totalFriendsInvited = earn.referralBox?.totalFriendsInvited
                            ?: _uiState.value.totalFriendsInvited,
                        referralCoinsEarned = earn.referralBox?.totalEarnedMpCoins?.toInt()
                            ?: _uiState.value.referralCoinsEarned
                    )
                }

                is NetworkResult.Error -> {
                    _uiState.value = _uiState.value.copy(
                        earnState = WalletEarnUiState.Error("Unable to load referral info. Please try again.")
                    )
                }

                is NetworkResult.Exception -> {
                    _uiState.value = _uiState.value.copy(
                        earnState = WalletEarnUiState.Error("Unable to load referral info. Please try again.")
                    )
                }
            }
        }
    }

    fun loadWalletCashout(forceRefresh: Boolean = false) {
        val current = _uiState.value.cashoutState
        if (!forceRefresh && current is WalletCashoutUiState.Success) {
            return
        }

        val repo = walletRepository ?: return
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(cashoutState = WalletCashoutUiState.Loading)
            when (val result = repo.fetchWalletCashout(forceRefresh)) {
                is NetworkResult.Success -> {
                    _uiState.value = _uiState.value.copy(
                        cashoutState = WalletCashoutUiState.Success(result.data)
                    )
                }

                is NetworkResult.Error -> {
                    _uiState.value = _uiState.value.copy(
                        cashoutState = WalletCashoutUiState.Error("Unable to load cashout info. Please try again.")
                    )
                }

                is NetworkResult.Exception -> {
                    _uiState.value = _uiState.value.copy(
                        cashoutState = WalletCashoutUiState.Error("Unable to load cashout info. Please try again.")
                    )
                }
            }
        }
    }

    fun submitCashoutApiRequest(
        amountCoins: Long,
        type: String,
        detailsJson: String = "{\"upiId\":\"testuser@upi\"}",
    ) {
        if (_uiState.value.cashoutRequestState is CashoutRequestUiState.Submitting) return

        val repo = walletRepository ?: run {
            confirmRedemption()
            return
        }

        viewModelScope.launch {
            _uiState.value =
                _uiState.value.copy(cashoutRequestState = CashoutRequestUiState.Submitting)
            val txnId = "txn_${Random.nextInt(100000, 999999)}"
            val req = WalletCashoutRequestDto(
                amountCoins = amountCoins,
                type = type,
                details = detailsJson,
                transactionId = txnId
            )
            when (val result = repo.requestCashout(req)) {
                is NetworkResult.Success -> {
                    _uiState.value = _uiState.value.copy(
                        cashoutRequestState = CashoutRequestUiState.Success("Cashout request submitted successfully!")
                    )
                    // Refresh home data and transactions
                    loadWalletHome(forceRefresh = true)
                    loadWalletTransactions(forceRefresh = true)
                }

                is NetworkResult.Error -> {
                    _uiState.value = _uiState.value.copy(
                        cashoutRequestState = CashoutRequestUiState.Error(result.message)
                    )
                }

                is NetworkResult.Exception -> {
                    _uiState.value = _uiState.value.copy(
                        cashoutRequestState = CashoutRequestUiState.Error("Unable to submit cashout request. Please try again.")
                    )
                }
            }
        }
    }

    fun resetCashoutRequestState() {
        _uiState.value = _uiState.value.copy(cashoutRequestState = CashoutRequestUiState.Idle)
    }

    fun loadWalletTransactions(forceRefresh: Boolean = false) {
        val current = _uiState.value.historyState
        if (!forceRefresh && current is WalletHistoryUiState.Success && current.items.isNotEmpty()) {
            return
        }

        val repo = walletRepository ?: return
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(historyState = WalletHistoryUiState.Loading)
            when (val result = repo.fetchWalletTransactions(page = 0, size = 20)) {
                is NetworkResult.Success -> {
                    val pageData = result.data
                    val items = pageData.content
                    val totalPages = pageData.page.totalPages
                    val currentPage = pageData.page.number
                    val hasMore = currentPage < totalPages - 1

                    if (items.isEmpty()) {
                        _uiState.value =
                            _uiState.value.copy(historyState = WalletHistoryUiState.Empty)
                    } else {
                        _uiState.value = _uiState.value.copy(
                            historyState = WalletHistoryUiState.Success(
                                items = items,
                                currentPage = currentPage,
                                totalPages = totalPages,
                                hasMorePages = hasMore
                            )
                        )
                    }
                }

                is NetworkResult.Error -> {
                    _uiState.value = _uiState.value.copy(
                        historyState = WalletHistoryUiState.Error("Unable to load transactions. Please try again.")
                    )
                }

                is NetworkResult.Exception -> {
                    _uiState.value = _uiState.value.copy(
                        historyState = WalletHistoryUiState.Error("Unable to load transactions. Please try again.")
                    )
                }
            }
        }
    }

    fun selectTab(tab: CoinsHubTab) {
        _uiState.value = _uiState.value.copy(activeTab = tab)
        when (tab) {
            CoinsHubTab.BUY -> loadWalletBuy()
            CoinsHubTab.REFERRAL -> loadWalletEarn()
            CoinsHubTab.CASHOUT -> loadWalletCashout()
            CoinsHubTab.HISTORY -> loadWalletTransactions()
        }
    }

    fun buyCoinPack(pack: CoinPackItem) {
        val current = _uiState.value
        val totalCredited = pack.coinsAmount + pack.bonusCoins
        val newAvailable = current.availableCoins + totalCredited

        val depositRecord = TransactionRecord(
            id = "BUY-MP-${(10000..99999).random()}",
            dateIso = "Just Now",
            coinsRedeemed = totalCredited,
            grossAmount = pack.priceText,
            netAmount = "+$totalCredited MP",
            payoutChannel = PayoutChannel.UPI,
            destinationMasked = "In-App Store Credit",
            status = TransactionStatus.COMPLETED,
            estimatedArrival = "Instant Credit"
        )

        _uiState.value = current.copy(
            availableCoins = newAvailable,
            purchaseSuccessMessage = "Successfully purchased ${pack.coinsAmount} MP Coins! (+${pack.bonusCoins} Bonus)",
            transactions = listOf(depositRecord) + current.transactions
        )
    }

    fun clearPurchaseMessage() {
        _uiState.value = _uiState.value.copy(purchaseSuccessMessage = null)
    }

    fun updateSelectedCoins(coins: Int) {
        val clamped = coins.coerceIn(1000, _uiState.value.availableCoins.coerceAtLeast(1000))
        _uiState.value = _uiState.value.copy(selectedCoins = clamped)
    }

    fun selectChannel(channel: PayoutChannel) {
        _uiState.value = _uiState.value.copy(selectedChannel = channel)
    }

    fun updateUpiForm(
        upiId: String? = null,
        accountHolderName: String? = null,
        upiProvider: String? = null,
    ) {
        val current = _uiState.value.upiForm
        _uiState.value = _uiState.value.copy(
            upiForm = current.copy(
                upiId = upiId ?: current.upiId,
                accountHolderName = accountHolderName ?: current.accountHolderName,
                upiProvider = upiProvider ?: current.upiProvider
            )
        )
    }

    fun updateBankForm(
        accountHolderName: String? = null,
        accountNumber: String? = null,
        confirmAccountNumber: String? = null,
        ifscCode: String? = null,
        bankName: String? = null,
        accountType: String? = null,
    ) {
        val current = _uiState.value.bankForm
        _uiState.value = _uiState.value.copy(
            bankForm = current.copy(
                accountHolderName = accountHolderName ?: current.accountHolderName,
                accountNumber = accountNumber ?: current.accountNumber,
                confirmAccountNumber = confirmAccountNumber ?: current.confirmAccountNumber,
                ifscCode = ifscCode ?: current.ifscCode,
                bankName = bankName ?: current.bankName,
                accountType = accountType ?: current.accountType
            )
        )
    }

    fun toggleSaveAsDefault(save: Boolean) {
        _uiState.value = _uiState.value.copy(saveAsDefault = save)
    }

    fun triggerBiometricAuthentication() {
        if (!_uiState.value.isEligibleToRedeem) return
        _uiState.value = _uiState.value.copy(isBiometricModalShowing = true)
    }

    fun dismissBiometricModal() {
        _uiState.value = _uiState.value.copy(isBiometricModalShowing = false)
    }

    fun confirmRedemption() {
        val state = _uiState.value
        val redeemedCoins = state.selectedCoins
        val newAvailable = (state.availableCoins - redeemedCoins).coerceAtLeast(0)

        val destinationMasked = when (state.selectedChannel) {
            PayoutChannel.UPI -> state.upiForm.upiId
            PayoutChannel.BANK_TRANSFER -> "A/C •••• ${state.bankForm.accountNumber.takeLast(4)}"
        }

        val newRecord = TransactionRecord(
            id = "TXN-MP-${(10000..99999).random()}",
            dateIso = "Just Now",
            coinsRedeemed = redeemedCoins,
            grossAmount = "₹${state.grossAmountRupees}",
            netAmount = "₹${state.netAmountRupees}",
            payoutChannel = state.selectedChannel,
            destinationMasked = destinationMasked,
            status = TransactionStatus.PROCESSING,
            estimatedArrival = "1-2 Business Days"
        )

        _uiState.value = state.copy(
            availableCoins = newAvailable,
            selectedCoins = newAvailable.coerceAtLeast(1000),
            isBiometricModalShowing = false,
            isSuccessModalShowing = true,
            recentTransaction = newRecord,
            transactions = listOf(newRecord) + state.transactions
        )

        // Submit API request as well
        val typeStr = when (state.selectedChannel) {
            PayoutChannel.BANK_TRANSFER -> "BANK"
            else -> "UPI"
        }

        val detailsJson = when (state.selectedChannel) {
            PayoutChannel.BANK_TRANSFER -> {
                "{\"accountHolderName\":\"${state.bankForm.accountHolderName.trim()}\",\"accountNumber\":\"${state.bankForm.accountNumber.trim()}\",\"ifscCode\":\"${
                    state.bankForm.ifscCode.trim().uppercase()
                }\",\"bankName\":\"${state.bankForm.bankName.trim()}\",\"accountType\":\"${state.bankForm.accountType.trim()}\"}"
            }

            else -> {
                "{\"upiId\":\"${state.upiForm.upiId.trim()}\",\"accountHolderName\":\"${state.upiForm.accountHolderName.trim()}\",\"upiProvider\":\"${state.upiForm.upiProvider.trim()}\"}"
            }
        }

        submitCashoutApiRequest(redeemedCoins.toLong(), typeStr, detailsJson)
    }

    fun dismissSuccessModal() {
        _uiState.value = _uiState.value.copy(isSuccessModalShowing = false)
    }
}
