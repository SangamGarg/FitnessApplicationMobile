package com.muscleplay.app.feature.coins

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Stars
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.muscleplay.app.core.network.dto.WalletPackageDto
import com.muscleplay.app.core.network.dto.WalletTransactionResponseDto
import com.muscleplay.app.feature.coins.model.CoinsHubTab
import com.muscleplay.app.feature.coins.model.PayoutChannel
import com.muscleplay.app.feature.coins.model.TransactionRecord
import com.muscleplay.app.feature.coins.model.TransactionStatus

private val OrangePrimary = Color(0xFFFF5722)
private val OrangeSecondary = Color(0xFFFF9800)
private val DarkBackground = Color(0xFF0F0F17)
private val TextMuted = Color(0xFF9E9B9E)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MpCoinsHubScreen(
    walletRepository: com.muscleplay.app.feature.coins.data.WalletRepository? = null,
    onBack: () -> Unit,
) {
    val viewModel = remember(walletRepository) { MpCoinsHubViewModel(walletRepository) }
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val clipboardManager = LocalClipboardManager.current

    var showPolicyBottomSheet by remember { mutableStateOf(false) }
    var snackbarMessage by remember { mutableStateOf<String?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.purchaseSuccessMessage) {
        uiState.purchaseSuccessMessage?.let {
            snackbarMessage = it
            viewModel.clearPurchaseMessage()
        }
    }

    LaunchedEffect(snackbarMessage) {
        snackbarMessage?.let {
            snackbarHostState.showSnackbar(it)
            snackbarMessage = null
        }
    }

    Box(
        modifier = Modifier.fillMaxSize().background(DarkBackground)
    ) {
        Scaffold(containerColor = Color.Transparent, snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.padding(bottom = 88.dp, start = 16.dp, end = 16.dp)
            ) { data ->
                Snackbar(
                    snackbarData = data,
                    shape = RoundedCornerShape(16.dp),
                    containerColor = Color(0xFF181824),
                    contentColor = Color.White,
                    actionColor = OrangeSecondary,
                    dismissActionContentColor = Color.White.copy(alpha = 0.7f)
                )
            }
        }, topBar = {
            val walletHome = (uiState.homeState as? WalletHomeUiState.Success)?.homeData
            val appBarTitle = walletHome?.title?.ifBlank { null } ?: "MP Coins"
            val appBarSubtitle = walletHome?.subtitle?.ifBlank { null }

            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = appBarTitle,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                        appBarSubtitle?.let { sub ->
                            Text(
                                text = sub,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.7f)
                            )
                        }
                    }
                }, navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                }, actions = {
                    IconButton(onClick = { showPolicyBottomSheet = true }) {
                        Icon(
                            Icons.AutoMirrored.Filled.HelpOutline,
                            contentDescription = "Rules & Economy Policy",
                            tint = OrangeSecondary
                        )
                    }
                }, colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
            )
        }) { innerPadding ->
            Column(
                modifier = Modifier.fillMaxSize().padding(innerPadding).padding(horizontal = 20.dp)
            ) {
                Spacer(modifier = Modifier.height(4.dp))

                // Balance Hero Card with Loading Shimmer, Error Retry, and Live Success Data
                when (val homeState = uiState.homeState) {
                    is WalletHomeUiState.Loading -> {
                        ShimmerBalanceHeroCard()
                    }

                    is WalletHomeUiState.Success -> {
                        val homeData = homeState.homeData
                        val balanceBox = homeData.balanceBox
                        val cardTitle = balanceBox?.title?.ifBlank { null } ?: "CURRENT MP COINS BALANCE"
                        val currentBal = balanceBox?.currentBalance ?: uiState.availableCoins.toLong()
                        val isEligible = currentBal >= 1000
                        val eligibleStatusText = if (isEligible) {
                            balanceBox?.eligibleString?.ifBlank { null } ?: "Eligible to Cashout"
                        } else {
                            balanceBox?.threshouldReqString?.ifBlank { null } ?: "1,000 MP Min for Cashout"
                        }
                        val thresholdProgress = (balanceBox?.thresholdProgress?.toFloat() ?: (currentBal.toFloat() / 1000f)).coerceIn(0f, 1f)
                        val currencyValue = balanceBox?.currencyValue ?: (currentBal / 100.0)

                        GlassCoinCard {
                            Column(
                                modifier = Modifier.padding(20.dp),
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = cardTitle,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = OrangeSecondary,
                                            fontWeight = FontWeight.Bold,
                                            letterSpacing = 1.2.sp
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                    }
                                    Surface(
                                        color = if (isEligible) Color(0xFF4CAF50).copy(alpha = 0.2f) else OrangePrimary.copy(alpha = 0.2f),
                                        shape = RoundedCornerShape(14.dp),
                                        border = androidx.compose.foundation.BorderStroke(
                                            1.dp,
                                            if (isEligible) Color(0xFF4CAF50) else OrangePrimary
                                        )
                                    ) {
                                        Text(
                                            text = eligibleStatusText,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isEligible) Color(0xFF4CAF50) else OrangeSecondary,
                                            modifier = Modifier.padding(
                                                horizontal = 10.dp, vertical = 6.dp
                                            )
                                        )
                                    }
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Box(
                                        modifier = Modifier.size(32.dp).clip(CircleShape)
                                            .background(OrangeSecondary.copy(alpha = 0.25f))
                                            .border(1.dp, OrangeSecondary, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            Icons.Default.MonetizationOn,
                                            contentDescription = null,
                                            tint = OrangeSecondary,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                    Text(
                                        text = "$currentBal MP",
                                        style = MaterialTheme.typography.headlineLarge,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White
                                    )
                                }

                                // Linear Progress Indicator
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "Cashout Threshold Progress (${(thresholdProgress * 100).toInt()}%)",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White.copy(alpha = 0.7f)
                                        )
                                        Text(
                                            text = "₹$currencyValue Value",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = OrangeSecondary
                                        )
                                    }
                                    LinearProgressIndicator(
                                        progress = { thresholdProgress },
                                        modifier = Modifier.fillMaxWidth().height(8.dp)
                                            .clip(RoundedCornerShape(4.dp)),
                                        color = if (isEligible) Color(0xFF4CAF50) else OrangePrimary,
                                        trackColor = Color.White.copy(alpha = 0.1f)
                                    )
                                }
                            }
                        }
                    }

                    is WalletHomeUiState.Error -> {
                        Surface(
                            color = OrangePrimary.copy(alpha = 0.15f),
                            shape = RoundedCornerShape(20.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, OrangePrimary.copy(alpha = 0.4f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = homeState.message,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White,
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedButton(
                                    onClick = { viewModel.loadWalletHome(forceRefresh = true) },
                                    shape = RoundedCornerShape(10.dp),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, OrangePrimary),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = OrangePrimary)
                                ) {
                                    Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Retry", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Four-Way Glossy & Glassy Segmented Tab Controller
                Box(
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.12f), Color.White.copy(alpha = 0.04f)
                            )
                        )
                    ).border(
                        width = 1.dp, brush = Brush.linearGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.35f),
                                OrangePrimary.copy(alpha = 0.25f),
                                Color.White.copy(alpha = 0.08f)
                            )
                        ), shape = RoundedCornerShape(20.dp)
                    ).padding(5.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        CoinsHubTab.entries.forEach { tab ->
                            val isSelected = uiState.activeTab == tab
                            Box(
                                modifier = Modifier.weight(1f).clip(RoundedCornerShape(15.dp))
                                    .background(
                                        if (isSelected) {
                                            Brush.linearGradient(
                                                colors = listOf(
                                                    OrangePrimary, Color(0xFFFF3D00)
                                                )
                                            )
                                        } else {
                                            Brush.linearGradient(
                                                colors = listOf(
                                                    Color.Transparent, Color.Transparent
                                                )
                                            )
                                        }
                                    ).then(
                                        if (isSelected) {
                                            Modifier.border(
                                                width = 1.dp, brush = Brush.linearGradient(
                                                    colors = listOf(
                                                        Color.White.copy(alpha = 0.6f),
                                                        OrangeSecondary
                                                    )
                                                ), shape = RoundedCornerShape(15.dp)
                                            )
                                        } else Modifier
                                    ).clickable { viewModel.selectTab(tab) }
                                    .padding(vertical = 11.dp), contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = tab.label,
                                    fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium,
                                    color = if (isSelected) Color.White else Color.White.copy(alpha = 0.7f),
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Dynamic Views based on Active Tab
                when (uiState.activeTab) {
                    CoinsHubTab.BUY -> {
                        // TAB 1: BUY COIN STORE
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                            contentPadding = PaddingValues(bottom = 90.dp)
                        ) {
                            when (val state = uiState.buyState) {
                                is WalletBuyUiState.Loading -> {
                                    items(3) {
                                        ShimmerPackCard()
                                    }
                                }

                                is WalletBuyUiState.Success -> {
                                    val buyData = state.buyData
                                    val packages = buyData.packages

                                    // Dynamic Promo / Title Banner from API
                                    if (!buyData.title.isNullOrBlank() || !buyData.description.isNullOrBlank() || !buyData.subtitle.isNullOrBlank()) {
                                        item {
                                            Surface(
                                                color = OrangePrimary.copy(alpha = 0.18f),
                                                shape = RoundedCornerShape(18.dp),
                                                border = androidx.compose.foundation.BorderStroke(
                                                    1.dp, OrangePrimary.copy(alpha = 0.4f)
                                                ),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(14.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                                ) {
                                                    Icon(
                                                        Icons.Default.Stars,
                                                        contentDescription = null,
                                                        tint = OrangeSecondary,
                                                        modifier = Modifier.size(24.dp)
                                                    )
                                                    Column(
                                                        verticalArrangement = Arrangement.spacedBy(
                                                            2.dp
                                                        )
                                                    ) {
                                                        buyData.title?.ifBlank { null }
                                                            ?.let { titleText ->
                                                                Text(
                                                                    text = titleText,
                                                                    style = MaterialTheme.typography.titleSmall,
                                                                    fontWeight = FontWeight.Bold,
                                                                    color = Color.White
                                                                )
                                                            }
                                                        (buyData.description?.ifBlank { null }
                                                            ?: buyData.subtitle?.ifBlank { null })?.let { descText ->
                                                            Text(
                                                                text = descText,
                                                                style = MaterialTheme.typography.bodySmall,
                                                                color = Color.White.copy(alpha = 0.85f)
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    if (packages.isEmpty()) {
                                        item {
                                            Text(
                                                text = "No packages available right now.",
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = TextMuted,
                                                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                                modifier = Modifier.fillMaxWidth()
                                                    .padding(vertical = 32.dp)
                                            )
                                        }
                                    } else {
                                        packages.forEach { pack ->
                                            item(key = pack.id) {
                                                GlassCoinPackItemCard(
                                                    pack = pack,
                                                    onBuy = { viewModel.initiatePurchaseTest(pack) }
                                                )
                                            }
                                        }
                                    }
                                }

                                is WalletBuyUiState.Error -> {
                                    item {
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(8.dp),
                                            modifier = Modifier.fillMaxWidth()
                                                .padding(vertical = 20.dp)
                                        ) {
                                            Text(
                                                text = state.message,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = TextMuted
                                            )
                                            OutlinedButton(
                                                onClick = { viewModel.loadWalletBuy(forceRefresh = true) },
                                                shape = RoundedCornerShape(10.dp),
                                                border = androidx.compose.foundation.BorderStroke(
                                                    1.dp,
                                                    OrangePrimary
                                                ),
                                                colors = ButtonDefaults.outlinedButtonColors(
                                                    contentColor = OrangePrimary
                                                )
                                            ) {
                                                Text("Retry", fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    CoinsHubTab.REFERRAL -> {
                        // TAB 2: SHARE & EARN (REFERRAL VIRAL GROWTH)
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                            contentPadding = PaddingValues(bottom = 90.dp)
                        ) {
                            when (val state = uiState.earnState) {
                                is WalletEarnUiState.Loading -> {
                                    items(2) {
                                        ShimmerEarnCard()
                                    }
                                }

                                is WalletEarnUiState.Success -> {
                                    val earn = state.earnData
                                    val refBox = earn.referralBox
                                    val friends = earn.referredFriends

                                    item {
                                        GlassCoinCard {
                                            Column(
                                                modifier = Modifier.padding(15.dp),
                                                verticalArrangement = Arrangement.spacedBy(12.dp)
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                                ) {
                                                    Box(
                                                        modifier = Modifier.size(48.dp)
                                                            .clip(CircleShape)
                                                            .background(OrangePrimary.copy(alpha = 0.25f)),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Icon(
                                                            Icons.Default.CardGiftcard,
                                                            contentDescription = null,
                                                            tint = OrangeSecondary,
                                                            modifier = Modifier.size(28.dp)
                                                        )
                                                    }
                                                    Column(modifier = Modifier.weight(1f)) {
                                                        Text(
                                                            earn.title
                                                                ?: "Invite Friends, Earn MP Coins! 🎉",
                                                            style = MaterialTheme.typography.titleMedium,
                                                            fontWeight = FontWeight.Medium,
                                                            color = Color.White
                                                        )
                                                        Text(
                                                            earn.description
                                                                ?: "Your friend gets starter bonus, and you receive MP Coins when they join.",
                                                            style = MaterialTheme.typography.bodySmall,
                                                            color = Color.White.copy(alpha = 0.8f)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    item {
                                        GlassCoinCard {
                                            Column(
                                                modifier = Modifier.padding(20.dp),
                                                verticalArrangement = Arrangement.spacedBy(14.dp)
                                            ) {
                                                Text(
                                                    refBox?.header ?: "Your Unique Referral Code",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = OrangeSecondary,
                                                    fontWeight = FontWeight.Bold
                                                )

                                                val refCode =
                                                    refBox?.referralCode ?: uiState.userReferralCode

                                                Row(
                                                    modifier = Modifier.fillMaxWidth()
                                                        .clip(RoundedCornerShape(16.dp))
                                                        .background(Color.White.copy(alpha = 0.08f))
                                                        .border(
                                                            1.dp,
                                                            OrangePrimary.copy(alpha = 0.4f),
                                                            RoundedCornerShape(16.dp)
                                                        ).padding(
                                                            horizontal = 16.dp,
                                                            vertical = 10.dp
                                                        ),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text(
                                                        refCode,
                                                        style = MaterialTheme.typography.titleLarge,
                                                        fontWeight = FontWeight.ExtraBold,
                                                        color = Color.White,
                                                        letterSpacing = 2.sp
                                                    )

                                                    Button(
                                                        onClick = {
                                                            clipboardManager.setText(AnnotatedString(refCode))
                                                            snackbarMessage = "Copied referral code $refCode!"
                                                        },
                                                        modifier = Modifier.height(34.dp),
                                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                                        shape = RoundedCornerShape(10.dp),
                                                        colors = ButtonDefaults.buttonColors(containerColor = OrangePrimary)
                                                    ) {
                                                        Row(
                                                            verticalAlignment = Alignment.CenterVertically,
                                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                        ) {
                                                            Icon(
                                                                Icons.Default.ContentCopy,
                                                                contentDescription = "Copy",
                                                                modifier = Modifier.size(14.dp)
                                                            )
                                                            Text(
                                                                "Copy",
                                                                fontWeight = FontWeight.Bold,
                                                                fontSize = 12.sp
                                                            )
                                                        }
                                                    }
                                                }

                                                Button(
                                                    onClick = {
                                                        val shareText =
                                                            "Join me on MusclePlay! Use my code $refCode for bonus MP Coins: https://muscleplay.app/ref/$refCode"
                                                        snackbarMessage =
                                                            "Copied share link to clipboard!"
                                                        clipboardManager.setText(
                                                            AnnotatedString(
                                                                shareText
                                                            )
                                                        )
                                                    },
                                                    modifier = Modifier.fillMaxWidth()
                                                        .height(48.dp),
                                                    shape = RoundedCornerShape(16.dp),
                                                    colors = ButtonDefaults.buttonColors(
                                                        containerColor = OrangePrimary
                                                    )
                                                ) {
                                                    Row(
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(
                                                            8.dp
                                                        )
                                                    ) {
                                                        Icon(
                                                            Icons.Default.Share,
                                                            contentDescription = null
                                                        )
                                                        Text(
                                                            "Share Invite Link",
                                                            fontWeight = FontWeight.Bold
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    item {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                refBox?.friendInvitedText
                                                    ?: "Friends Invited: ${refBox?.totalFriendsInvited ?: 0}",
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White
                                            )
                                            Text(
                                                "Earned: ${refBox?.totalEarnedMpCoins ?: 0} MP",
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = OrangeSecondary
                                            )
                                        }
                                    }

                                    if (friends.isEmpty()) {
                                        item {
                                            Text(
                                                text = "No referred friends yet. Share your code to earn MP Coins!",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = TextMuted,
                                                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                                modifier = Modifier.fillMaxWidth()
                                                    .padding(vertical = 20.dp)
                                            )
                                        }
                                    } else {
                                        friends.forEach { friendDto: com.muscleplay.app.core.network.dto.ReferralFriendDto ->
                                            item {
                                                GlassCoinCard {
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth()
                                                            .padding(14.dp),
                                                        horizontalArrangement = Arrangement.SpaceBetween,
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Column(
                                                            verticalArrangement = Arrangement.spacedBy(
                                                                2.dp
                                                            )
                                                        ) {
                                                            Text(
                                                                friendDto.name ?: "Friend",
                                                                style = MaterialTheme.typography.titleSmall,
                                                                fontWeight = FontWeight.Bold,
                                                                color = Color.White
                                                            )
                                                            Text(
                                                                friendDto.status ?: "Joined",
                                                                style = MaterialTheme.typography.bodySmall,
                                                                color = Color.White.copy(alpha = 0.7f)
                                                            )
                                                        }

                                                        Surface(
                                                            color = Color(0xFF4CAF50).copy(alpha = 0.2f),
                                                            shape = RoundedCornerShape(8.dp)
                                                        ) {
                                                            Text(
                                                                text = "+${friendDto.earnedCoins} MP ✓",
                                                                style = MaterialTheme.typography.labelSmall,
                                                                fontWeight = FontWeight.Bold,
                                                                color = Color(0xFF4CAF50),
                                                                modifier = Modifier.padding(
                                                                    horizontal = 8.dp,
                                                                    vertical = 4.dp
                                                                )
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }

                                is WalletEarnUiState.Error -> {
                                    item {
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(8.dp),
                                            modifier = Modifier.fillMaxWidth()
                                                .padding(vertical = 20.dp)
                                        ) {
                                            Text(
                                                text = state.message,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = TextMuted
                                            )
                                            OutlinedButton(
                                                onClick = { viewModel.loadWalletEarn(forceRefresh = true) },
                                                shape = RoundedCornerShape(10.dp),
                                                border = androidx.compose.foundation.BorderStroke(
                                                    1.dp,
                                                    OrangePrimary
                                                ),
                                                colors = ButtonDefaults.outlinedButtonColors(
                                                    contentColor = OrangePrimary
                                                )
                                            ) {
                                                Text("Retry", fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    CoinsHubTab.CASHOUT -> {
                        // TAB 3: CASHOUT FLOW
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                            contentPadding = PaddingValues(bottom = 90.dp)
                        ) {
                            val cashoutData = (uiState.cashoutState as? WalletCashoutUiState.Success)?.cashoutData
                            val headerTitle = cashoutData?.title?.ifBlank { null } ?: "Cashout & Rewards Redemption 💸"
                            val headerSubtitle = cashoutData?.subtitle?.ifBlank { null } ?: "Convert your MP Coins into real cash transferred to your account."

                            item {
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(headerTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, color = Color.White)
                                    Text(headerSubtitle, style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.7f))
                                }
                            }
                            // Amount Selection & Financial Breakdown
                            item {
                                GlassCoinCard {
                                    Column(
                                        modifier = Modifier.padding(20.dp),
                                        verticalArrangement = Arrangement.spacedBy(14.dp)
                                    ) {
                                        Text(
                                            text = "Select Coins to Convert",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )

                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            listOf(1000, 2000, uiState.availableCoins).distinct()
                                                .forEach { amt ->
                                                    FilterChip(
                                                        selected = uiState.selectedCoins == amt,
                                                        onClick = {
                                                            viewModel.updateSelectedCoins(
                                                                amt
                                                            )
                                                        },
                                                        label = { Text(if (amt == uiState.availableCoins) "Max ($amt)" else "$amt MP") },
                                                        colors = FilterChipDefaults.filterChipColors(
                                                            selectedContainerColor = OrangePrimary,
                                                            selectedLabelColor = Color.White,
                                                            containerColor = Color.White.copy(alpha = 0.08f),
                                                            labelColor = Color.White.copy(alpha = 0.8f)
                                                        ),
                                                        modifier = Modifier.weight(1f)
                                                    )
                                                }
                                        }

                                        HorizontalDivider(color = Color.White.copy(alpha = 0.1f))

                                        // Financial Breakdown
                                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                            BreakdownRow(
                                                "Gross Conversion Value",
                                                "₹${uiState.grossAmountRupees}"
                                            )
                                            BreakdownRow("Processing Fee", "₹0.00 (Free)")
                                            BreakdownRow(
                                                "Estimated Tax / TDS", "₹${uiState.taxAmountRupees}"
                                            )
                                            HorizontalDivider(color = Color.White.copy(alpha = 0.1f))
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    "Net Payout Amount",
                                                    style = MaterialTheme.typography.titleMedium,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color.White
                                                )
                                                Text(
                                                    "₹${uiState.netAmountRupees}",
                                                    style = MaterialTheme.typography.headlineSmall,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = OrangeSecondary
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            // Payout Channel Selector & Dynamic Form
                            item {
                                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Text(
                                        text = "Choose Payout Destination",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )

                                    // Channel Pills (Scrollable LazyRow to prevent squishing)
                                    LazyRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        contentPadding = PaddingValues(horizontal = 2.dp)
                                    ) {
                                        items(PayoutChannel.entries) { channel ->
                                            FilterChip(
                                                selected = uiState.selectedChannel == channel,
                                                onClick = { viewModel.selectChannel(channel) },
                                                label = {
                                                    Text(
                                                        channel.label,
                                                        fontSize = 12.sp,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                },
                                                colors = FilterChipDefaults.filterChipColors(
                                                    selectedContainerColor = OrangeSecondary,
                                                    selectedLabelColor = Color.White,
                                                    containerColor = Color.White.copy(alpha = 0.08f),
                                                    labelColor = Color.White.copy(alpha = 0.8f)
                                                )
                                            )
                                        }
                                    }

                                    // Dynamic Channel Form Container
                                    GlassCoinCard {
                                        Column(
                                            modifier = Modifier.padding(18.dp),
                                            verticalArrangement = Arrangement.spacedBy(12.dp)
                                        ) {
                                            when (uiState.selectedChannel) {
                                                PayoutChannel.UPI -> {
                                                    OutlinedTextField(
                                                        value = uiState.upiForm.upiId,
                                                        onValueChange = {
                                                            viewModel.updateUpiForm(
                                                                upiId = it
                                                            )
                                                        },
                                                        label = { Text("UPI ID (VPA) *") },
                                                        placeholder = { Text("example@upi", color = Color.White.copy(alpha = 0.3f)) },
                                                        isError = uiState.upiForm.upiId.isNotBlank() && !uiState.isUpiValid,
                                                        modifier = Modifier.fillMaxWidth(),
                                                        colors = inputColors()
                                                    )
                                                    uiState.upiValidationError?.let { err ->
                                                        if (uiState.upiForm.upiId.isNotBlank()) {
                                                            Text(err, style = MaterialTheme.typography.labelSmall, color = Color(0xFFFF5252))
                                                        }
                                                    }

                                                    OutlinedTextField(
                                                        value = uiState.upiForm.accountHolderName,
                                                        onValueChange = {
                                                            viewModel.updateUpiForm(
                                                                accountHolderName = it
                                                            )
                                                        },
                                                        label = { Text("Account Holder Name (Optional)") },
                                                        placeholder = { Text("As per bank account", color = Color.White.copy(alpha = 0.3f)) },
                                                        modifier = Modifier.fillMaxWidth(),
                                                        colors = inputColors()
                                                    )

                                                    OutlinedTextField(
                                                        value = uiState.upiForm.upiProvider,
                                                        onValueChange = {
                                                            viewModel.updateUpiForm(
                                                                upiProvider = it
                                                            )
                                                        },
                                                        label = { Text("UPI Provider / App (Optional)") },
                                                        placeholder = { Text("Google Pay, PhonePe, Paytm, etc.", color = Color.White.copy(alpha = 0.3f)) },
                                                        modifier = Modifier.fillMaxWidth(),
                                                        colors = inputColors()
                                                    )
                                                }

                                                PayoutChannel.BANK_TRANSFER -> {
                                                    OutlinedTextField(
                                                        value = uiState.bankForm.accountHolderName,
                                                        onValueChange = {
                                                            viewModel.updateBankForm(
                                                                accountHolderName = it
                                                            )
                                                        },
                                                        label = { Text("Account Holder Name *") },
                                                        placeholder = { Text("Full name registered with bank", color = Color.White.copy(alpha = 0.3f)) },
                                                        isError = uiState.bankForm.accountHolderName.isNotBlank() && uiState.bankNameValidationError != null,
                                                        modifier = Modifier.fillMaxWidth(),
                                                        colors = inputColors()
                                                    )
                                                    uiState.bankNameValidationError?.let { err ->
                                                        if (uiState.bankForm.accountHolderName.isNotBlank()) {
                                                            Text(err, style = MaterialTheme.typography.labelSmall, color = Color(0xFFFF5252))
                                                        }
                                                    }

                                                    OutlinedTextField(
                                                        value = uiState.bankForm.accountNumber,
                                                        onValueChange = {
                                                            viewModel.updateBankForm(
                                                                accountNumber = it.filter { char -> char.isDigit() }
                                                            )
                                                        },
                                                        label = { Text("Bank Account Number *") },
                                                        placeholder = { Text("8-18 digits", color = Color.White.copy(alpha = 0.3f)) },
                                                        isError = uiState.bankForm.accountNumber.isNotBlank() && uiState.bankAccountNumValidationError != null,
                                                        modifier = Modifier.fillMaxWidth(),
                                                        colors = inputColors()
                                                    )
                                                    uiState.bankAccountNumValidationError?.let { err ->
                                                        if (uiState.bankForm.accountNumber.isNotBlank()) {
                                                            Text(err, style = MaterialTheme.typography.labelSmall, color = Color(0xFFFF5252))
                                                        }
                                                    }

                                                    OutlinedTextField(
                                                        value = uiState.bankForm.confirmAccountNumber,
                                                        onValueChange = {
                                                            viewModel.updateBankForm(
                                                                confirmAccountNumber = it.filter { char -> char.isDigit() }
                                                            )
                                                        },
                                                        label = { Text("Confirm Account Number *") },
                                                        placeholder = { Text("Re-enter account number", color = Color.White.copy(alpha = 0.3f)) },
                                                        isError = uiState.bankForm.confirmAccountNumber.isNotBlank() && uiState.bankConfirmAccountNumValidationError != null,
                                                        modifier = Modifier.fillMaxWidth(),
                                                        colors = inputColors()
                                                    )
                                                    uiState.bankConfirmAccountNumValidationError?.let { err ->
                                                        if (uiState.bankForm.confirmAccountNumber.isNotBlank()) {
                                                            Text(err, style = MaterialTheme.typography.labelSmall, color = Color(0xFFFF5252))
                                                        }
                                                    }

                                                    OutlinedTextField(
                                                        value = uiState.bankForm.ifscCode,
                                                        onValueChange = {
                                                            viewModel.updateBankForm(
                                                                ifscCode = it.uppercase()
                                                            )
                                                        },
                                                        label = { Text("IFSC Code *") },
                                                        placeholder = { Text("SBIN0001234", color = Color.White.copy(alpha = 0.3f)) },
                                                        isError = uiState.bankForm.ifscCode.isNotBlank() && uiState.bankIfscValidationError != null,
                                                        modifier = Modifier.fillMaxWidth(),
                                                        colors = inputColors()
                                                    )
                                                    uiState.bankIfscValidationError?.let { err ->
                                                        if (uiState.bankForm.ifscCode.isNotBlank()) {
                                                            Text(err, style = MaterialTheme.typography.labelSmall, color = Color(0xFFFF5252))
                                                        }
                                                    }

                                                    OutlinedTextField(
                                                        value = uiState.bankForm.bankName,
                                                        onValueChange = {
                                                            viewModel.updateBankForm(
                                                                bankName = it
                                                            )
                                                        },
                                                        label = { Text("Bank Name (Optional)") },
                                                        placeholder = { Text("State Bank of India, HDFC, etc.", color = Color.White.copy(alpha = 0.3f)) },
                                                        modifier = Modifier.fillMaxWidth(),
                                                        colors = inputColors()
                                                    )

                                                    OutlinedTextField(
                                                        value = uiState.bankForm.accountType,
                                                        onValueChange = {
                                                            viewModel.updateBankForm(
                                                                accountType = it
                                                            )
                                                        },
                                                        label = { Text("Account Type (Optional)") },
                                                        placeholder = { Text("Savings / Current", color = Color.White.copy(alpha = 0.3f)) },
                                                        modifier = Modifier.fillMaxWidth(),
                                                        colors = inputColors()
                                                    )
                                                }
                                            }

                                            // Save default checkbox
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier.clickable {
                                                    viewModel.toggleSaveAsDefault(
                                                        !uiState.saveAsDefault
                                                    )
                                                }) {
                                                Checkbox(
                                                    checked = uiState.saveAsDefault,
                                                    onCheckedChange = {
                                                        viewModel.toggleSaveAsDefault(
                                                            it
                                                        )
                                                    },
                                                    colors = CheckboxDefaults.colors(checkedColor = OrangePrimary)
                                                )
                                                Text(
                                                    text = "Save as default payout method",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = Color.White.copy(alpha = 0.8f)
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            // Convert To Cash Action Button
                            item {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = { viewModel.triggerBiometricAuthentication() },
                                        enabled = uiState.isEligibleToRedeem,
                                        modifier = Modifier.fillMaxWidth().height(52.dp),
                                        shape = RoundedCornerShape(20.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = OrangePrimary,
                                            disabledContainerColor = Color.White.copy(alpha = 0.12f)
                                        )
                                    ) {
                                        Text(
                                            text = "Convert to Cash (₹${uiState.netAmountRupees}) 🔥",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 16.sp,
                                            color = if (uiState.isEligibleToRedeem) Color.White else Color.White.copy(
                                                alpha = 0.4f
                                            )
                                        )
                                    }

                                    if (!uiState.isEligibleToRedeem) {
                                        Text(
                                            text = when {
                                                uiState.selectedCoins < 1000 -> "⚠️ Minimum redemption threshold is 1,000 MP Coins."
                                                uiState.selectedCoins > uiState.availableCoins -> "⚠️ Selected amount exceeds your available balance."
                                                uiState.selectedChannel == PayoutChannel.UPI && !uiState.isUpiValid -> "⚠️ ${uiState.upiValidationError ?: "Please enter a valid UPI ID (e.g. name@upi)"}"
                                                uiState.selectedChannel == PayoutChannel.BANK_TRANSFER && !uiState.isBankValid -> "⚠️ ${uiState.bankNameValidationError ?: uiState.bankAccountNumValidationError ?: uiState.bankConfirmAccountNumValidationError ?: uiState.bankIfscValidationError ?: "Please fill required bank details"}"
                                                else -> "⚠️ Please complete required payout details."
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = OrangeSecondary,
                                            modifier = Modifier.padding(start = 4.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    CoinsHubTab.HISTORY -> {
                        // TAB 4: REDEMPTION HISTORY TAB
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            contentPadding = PaddingValues(bottom = 90.dp)
                        ) {
                            when (val state = uiState.historyState) {
                                is WalletHistoryUiState.Loading -> {
                                    items(4) {
                                        ShimmerHistoryCard()
                                    }
                                }

                                is WalletHistoryUiState.Success -> {
                                    state.items.forEachIndexed { index, txDto ->
                                        item(key = txDto.id ?: index.toLong()) {
                                            ApiTransactionRowCard(dto = txDto)
                                        }
                                    }
                                }

                                is WalletHistoryUiState.Empty -> {
                                    item {
                                        Text(
                                            text = "No transactions yet. Start playing games or purchasing coins!",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = TextMuted,
                                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                            modifier = Modifier.fillMaxWidth()
                                                .padding(vertical = 40.dp)
                                        )
                                    }
                                }

                                is WalletHistoryUiState.Error -> {
                                    item {
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(8.dp),
                                            modifier = Modifier.fillMaxWidth()
                                                .padding(vertical = 20.dp)
                                        ) {
                                            Text(
                                                text = state.message,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = TextMuted
                                            )
                                            OutlinedButton(
                                                onClick = {
                                                    viewModel.loadWalletTransactions(
                                                        forceRefresh = true
                                                    )
                                                },
                                                shape = RoundedCornerShape(10.dp),
                                                border = androidx.compose.foundation.BorderStroke(
                                                    1.dp,
                                                    OrangePrimary
                                                ),
                                                colors = ButtonDefaults.outlinedButtonColors(
                                                    contentColor = OrangePrimary
                                                )
                                            ) {
                                                Text("Retry", fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Biometric Confirmation Dialog Modal
        if (uiState.isBiometricModalShowing) {
            AlertDialog(
                onDismissRequest = { viewModel.dismissBiometricModal() },
                shape = RoundedCornerShape(28.dp),
                containerColor = Color(0xFF181824),
                icon = {
                    Box(
                        modifier = Modifier.size(56.dp).clip(CircleShape)
                            .background(OrangePrimary.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.Fingerprint,
                            contentDescription = "Biometric",
                            tint = OrangeSecondary,
                            modifier = Modifier.size(36.dp)
                        )
                    }
                },
                title = {
                    Text(
                        "Biometric Confirmation", fontWeight = FontWeight.Bold, color = Color.White
                    )
                },
                text = {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            "Authenticate using Fingerprint or Face ID to authorize cashout of ${uiState.selectedCoins} MP Coins (₹${uiState.netAmountRupees}).",
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = { viewModel.confirmRedemption() },
                        colors = ButtonDefaults.buttonColors(containerColor = OrangePrimary)
                    ) {
                        Text("Authorize Cashout", fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { viewModel.dismissBiometricModal() }) {
                        Text("Cancel", color = Color.White.copy(alpha = 0.6f))
                    }
                })
        }

        // Success Confirmation Modal
        if (uiState.isSuccessModalShowing) {
            AlertDialog(
                onDismissRequest = { viewModel.dismissSuccessModal() },
                shape = RoundedCornerShape(28.dp),
                containerColor = Color(0xFF181824),
                icon = {
                    Box(
                        modifier = Modifier.size(56.dp).clip(CircleShape)
                            .background(Color(0xFF4CAF50).copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.CheckCircle,
                            contentDescription = "Success",
                            tint = Color(0xFF4CAF50),
                            modifier = Modifier.size(36.dp)
                        )
                    }
                },
                title = {
                    Text(
                        "Redemption Requested!", fontWeight = FontWeight.Bold, color = Color.White
                    )
                },
                text = {
                    uiState.recentTransaction?.let { tx ->
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                "Transaction ID: ${tx.id}",
                                fontWeight = FontWeight.Bold,
                                color = OrangeSecondary
                            )
                            Text("Net Payout: ${tx.netAmount}", color = Color.White)
                            Text("Destination: ${tx.destinationMasked}", color = Color.White)
                            Text(
                                "Estimated Arrival: ${tx.estimatedArrival}",
                                color = Color.White.copy(alpha = 0.7f)
                            )
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = { viewModel.dismissSuccessModal() },
                        colors = ButtonDefaults.buttonColors(containerColor = OrangePrimary)
                    ) {
                        Text("Done", fontWeight = FontWeight.Bold)
                    }
                })
        }

        // Temporary Test Purchase Dialog
        val purchaseTestState = uiState.purchaseTestState
        if (purchaseTestState is PurchaseTestState.Initiated) {
            AlertDialog(
                onDismissRequest = { viewModel.resetPurchaseTestState() },
                shape = RoundedCornerShape(24.dp),
                containerColor = Color(0xFF181824),
                icon = {
                    Icon(
                        Icons.Default.MonetizationOn,
                        contentDescription = null,
                        tint = OrangeSecondary,
                        modifier = Modifier.size(32.dp)
                    )
                },
                title = {
                    Text(
                        "Simulate Test Purchase",
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            "Package: ${purchaseTestState.packageDto.name}",
                            fontWeight = FontWeight.Bold,
                            color = OrangeSecondary
                        )
                        Text(
                            "Coins: ${purchaseTestState.packageDto.amountCoins} (+${purchaseTestState.packageDto.bonusCoins} Bonus)",
                            color = Color.White
                        )
                        Text(
                            "Price: ${purchaseTestState.packageDto.currency} ${purchaseTestState.packageDto.price}",
                            color = Color.White.copy(alpha = 0.8f)
                        )
                        Text(
                            "Description: ${purchaseTestState.packageDto.description}",
                            color = Color.White.copy(alpha = 0.8f)
                        )
                        Text(
                            "Txn ID: ${purchaseTestState.transactionId}",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "⚠️ This is a temporary test flow before Google Play Billing integration.",
                            style = MaterialTheme.typography.labelSmall,
                            color = OrangeSecondary
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = { viewModel.completePurchaseTest(success = true) },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50))
                    ) {
                        Text("Simulate Success", fontWeight = FontWeight.Bold, color = Color.White)
                    }
                },
                dismissButton = {
                    OutlinedButton(
                        onClick = { viewModel.completePurchaseTest(success = false) },
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFF5252)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFFF5252))
                    ) {
                        Text("Simulate Failure", fontWeight = FontWeight.Bold)
                    }
                }
            )
        }

        // Rules & Policy Bottom Sheet
        if (showPolicyBottomSheet) {
            LaunchedEffect(Unit) {
                viewModel.loadWalletRules()
            }
            ModalBottomSheet(
                onDismissRequest = { showPolicyBottomSheet = false },
                containerColor = Color(0xFF14141F)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    when (val rulesState = uiState.rulesState) {
                        is WalletRulesUiState.Loading -> {
                            CircularProgressIndicator(
                                modifier = Modifier.align(Alignment.CenterHorizontally),
                                color = OrangePrimary
                            )
                        }

                        is WalletRulesUiState.Success -> {
                            val data = rulesState.rulesData
                            Text(
                                data.header ?: "MP Coins Economy & Security Policy",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                            data.subheader?.let {
                                Text(
                                    it,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.7f)
                                )
                            }
                            HorizontalDivider(color = Color.White.copy(alpha = 0.1f))
                            data.rules.forEach { rule ->
                                PolicyBullet(
                                    title = rule.title ?: "",
                                    text = rule.description ?: ""
                                )
                            }
                        }

                        is WalletRulesUiState.Error -> {
                            Text(
                                rulesState.message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White
                            )
                        }

                        else -> {}
                    }
                    Spacer(modifier = Modifier.height(20.dp))
                }
            }
        }
    }
}

@Composable
private fun BreakdownRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            label,
            style = MaterialTheme.typography.bodySmall,
            color = Color.White.copy(alpha = 0.7f)
        )
        Text(
            value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
    }
}

@Composable
private fun PolicyBullet(title: String, text: String) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.Top
    ) {
        Text("•", color = OrangeSecondary, fontWeight = FontWeight.Bold)
        Column {
            Text(
                title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Text(
                text,
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.7f)
            )
        }
    }
}

@Composable
private fun TransactionRowCard(record: TransactionRecord) {
    GlassCoinCard {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    record.id,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    "${record.payoutChannel.label} • ${record.destinationMasked}",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.7f)
                )
                Text(
                    record.dateIso,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.5f)
                )
            }

            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    record.netAmount,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = OrangeSecondary
                )
                Surface(
                    color = when (record.status) {
                        TransactionStatus.COMPLETED -> Color(0xFF4CAF50).copy(alpha = 0.2f)
                        TransactionStatus.PROCESSING, TransactionStatus.PENDING -> OrangeSecondary.copy(
                            alpha = 0.2f
                        )

                        else -> Color(0xFFFF5252).copy(alpha = 0.2f)
                    }, shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = record.status.label,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = when (record.status) {
                            TransactionStatus.COMPLETED -> Color(0xFF4CAF50)
                            TransactionStatus.PROCESSING, TransactionStatus.PENDING -> OrangeSecondary
                            else -> Color(0xFFFF5252)
                        },
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun GlassCoinCard(content: @Composable () -> Unit) {
    Box(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp)).background(
            brush = Brush.linearGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.10f), Color.White.copy(alpha = 0.03f)
                )
            )
        ).border(
            width = 1.dp, brush = Brush.linearGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.30f), OrangePrimary.copy(alpha = 0.20f)
                )
            ), shape = RoundedCornerShape(22.dp)
        )
    ) {
        content()
    }
}

@Composable
private fun inputColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = Color.White,
    unfocusedTextColor = Color.White,
    focusedBorderColor = OrangePrimary,
    unfocusedBorderColor = Color.White.copy(alpha = 0.2f)
)

@Composable
private fun GlassCoinPackItemCard(
    pack: WalletPackageDto,
    onBuy: () -> Unit,
) {
    GlassCoinCard {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier.size(46.dp).clip(CircleShape)
                        .background(OrangePrimary.copy(alpha = 0.25f))
                        .border(
                            1.dp,
                            OrangePrimary.copy(alpha = 0.5f),
                            CircleShape
                        ), contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.Savings,
                        contentDescription = null,
                        tint = OrangeSecondary,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    pack.tag?.let { tag ->
                        Surface(
                            color = OrangeSecondary,
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = tag,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(
                                    horizontal = 6.dp,
                                    vertical = 2.dp
                                )
                            )
                        }
                    }
                    Text(
                        text = "${pack.amountCoins} MP Coins",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        maxLines = 1
                    )
                    Text(
                        text = if (pack.bonusCoins > 0) "Includes +${pack.bonusCoins} Bonus Coins" else "No Bonus",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.6f),
                        maxLines = 1
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Button(
                onClick = onBuy,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = OrangePrimary),
                contentPadding = PaddingValues(
                    horizontal = 12.dp, vertical = 8.dp
                )
            ) {
                Text(
                    "${pack.currency} ${pack.price}",
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun ApiTransactionRowCard(dto: WalletTransactionResponseDto) {
    val typeStr = dto.type?.uppercase() ?: "CREDIT"
    val isDebit = typeStr == "DEBIT" || typeStr == "CASHOUT"
    val statusColor = when (typeStr) {
        "CREDIT", "PURCHASE", "EARNED", "REWARD", "COMPLETED" -> Color(0xFF4CAF50)
        "CASHOUT", "DEBIT" -> OrangeSecondary
        else -> Color.White
    }

    GlassCoinCard {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = dto.idempotencyKey?.ifBlank { null } ?: "Transaction Id",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted
                )
                Text(
                    text = dto.reason?.ifBlank { null } ?: dto.type ?: "Wallet Transaction",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    text = dto.createdAt?.take(10) ?: "Recent",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted
                )
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = if (isDebit) "-${dto.amountCoins ?: 0L} MP" else "+${dto.amountCoins ?: 0L} MP",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = statusColor
                )
                Text(
                    text = "Bal: ${dto.balanceAfter ?: 0L} MP",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.6f)
                )
            }
        }
    }
}

@Composable
private fun ShimmerBalanceHeroCard() {
    val infiniteTransition = rememberInfiniteTransition(label = "shimmer")
    val alpha by infiniteTransition.animateFloat(
        initialValue = 0.2f,
        targetValue = 0.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "alpha"
    )

    GlassCoinCard {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.5f)
                        .height(16.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color.White.copy(alpha = alpha))
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.3f)
                        .height(24.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White.copy(alpha = alpha))
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.4f)
                    .height(36.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color.White.copy(alpha = alpha))
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(12.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(Color.White.copy(alpha = alpha))
            )
        }
    }
}

@Composable
private fun ShimmerPackCard() {
    val infiniteTransition = rememberInfiniteTransition(label = "shimmer")
    val alpha by infiniteTransition.animateFloat(
        initialValue = 0.2f,
        targetValue = 0.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "alpha"
    )

    GlassCoinCard {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(80.dp)
                .background(Color.White.copy(alpha = alpha))
        )
    }
}

@Composable
private fun ShimmerEarnCard() {
    val infiniteTransition = rememberInfiniteTransition(label = "shimmer")
    val alpha by infiniteTransition.animateFloat(
        initialValue = 0.2f,
        targetValue = 0.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "alpha"
    )

    GlassCoinCard {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(100.dp)
                .background(Color.White.copy(alpha = alpha))
        )
    }
}

@Composable
private fun ShimmerCashoutCard() {
    val infiniteTransition = rememberInfiniteTransition(label = "shimmer")
    val alpha by infiniteTransition.animateFloat(
        initialValue = 0.2f,
        targetValue = 0.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "alpha"
    )

    GlassCoinCard {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)
                .background(Color.White.copy(alpha = alpha))
        )
    }
}

@Composable
private fun ShimmerHistoryCard() {
    val infiniteTransition = rememberInfiniteTransition(label = "shimmer")
    val alpha by infiniteTransition.animateFloat(
        initialValue = 0.2f,
        targetValue = 0.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "alpha"
    )

    GlassCoinCard {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp)
                .background(Color.White.copy(alpha = alpha))
        )
    }
}
