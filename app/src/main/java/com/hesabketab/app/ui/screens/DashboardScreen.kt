package com.hesabketab.app.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Handshake
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Sms
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hesabketab.app.data.model.TransactionEntity
import com.hesabketab.app.data.model.TransactionType
import com.hesabketab.app.ui.components.BentoCard
import com.hesabketab.app.ui.components.PersonMonogramAvatar
import com.hesabketab.app.ui.components.SheetDragHandle
import com.hesabketab.app.ui.components.SpendingOverviewCardContent
import com.hesabketab.app.ui.components.StripedGradientProgressBar
import com.hesabketab.app.ui.components.TransactionRow
import com.hesabketab.app.ui.theme.LocalHesabPalette
import com.hesabketab.app.ui.viewmodel.AccountingUiState
import com.hesabketab.app.util.Formatters

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    state: AccountingUiState,
    hideBalances: Boolean,
    onToggleHideBalances: () -> Unit,
    listState: LazyListState = rememberLazyListState(),
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onEditUserName: (String) -> Unit,
    onOpenSmsInbox: () -> Unit,
    onOpenSearch: () -> Unit,
    onOpenProfile: () -> Unit,
    onSelectAccountFilter: (Long?) -> Unit,
    onAddAccount: () -> Unit,
    onOpenQuickCreate: (TransactionType, String) -> Unit,
    onOpenDebts: () -> Unit,
    onOpenAnalytics: () -> Unit,
    onSeeAllTransactions: () -> Unit,
    onEditTransaction: (TransactionEntity) -> Unit,
    onReceiptClick: (String, String) -> Unit,
    onDismissLiveSms: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalHesabPalette.current
    val accountMap = remember(state.accounts) { state.accounts.associate { it.account.id to it.account } }
    val categoryMap = remember(state.categories) { state.categories.associateBy { it.id } }

    var showAccountSwitcher by remember { mutableStateOf(false) }
    var showRenameDialog by remember { mutableStateOf(false) }

    val selectedAccBalance = remember(state.selectedAccountIdFilter, state.accounts, state.totalBalance) {
        state.selectedAccountIdFilter?.let { id ->
            state.accounts.firstOrNull { it.account.id == id }?.balance
        } ?: state.totalBalance
    }
    val selectedAccLabel = remember(state.selectedAccountIdFilter, state.accounts) {
        state.selectedAccountIdFilter?.let { id ->
            state.accounts.firstOrNull { it.account.id == id }?.account?.name
        } ?: "موجودی کل"
    }

    val (balanceProgressRatio, balancePctLabel) = remember(
        state.monthlyIncome,
        state.monthlyExpense,
        state.budgetProgressList,
        state.usePersianDigits
    ) {
        val totalBudget = state.budgetProgressList.sumOf { it.budget.limitAmount }
        val ratio = when {
            totalBudget > 0L -> {
                val spentBudget = state.budgetProgressList.sumOf { it.spent }
                ((totalBudget - spentBudget).toFloat() / totalBudget.toFloat()).coerceIn(0f, 1f)
            }
            state.monthlyIncome > 0L -> {
                ((state.monthlyIncome - state.monthlyExpense).toFloat() / state.monthlyIncome.toFloat()).coerceIn(0f, 1f)
            }
            state.monthlyExpense > 0L -> 0f
            else -> 1f
        }
        val pct = (ratio * 100f).toInt().coerceIn(0, 100)
        val pctStr = if (state.usePersianDigits) Formatters.toPersianDigits("$pct%") else "$pct%"
        ratio to pctStr
    }

    val recentTx = remember(state.monthlyTransactions) { state.monthlyTransactions.take(6) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .drawWithCache {
                val heroBrush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF794AF8), Color(0xFF4F22CE)),
                    startY = 0f,
                    endY = 300.dp.toPx()
                )
                onDrawBehind {
                    drawRect(brush = heroBrush)
                }
            }
    ) {
        // 1. BluBank-inspired Hero Zone (Top Icons + Centered Balance + Eye Toggle + 3 Circular Hero Buttons)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(top = 6.dp, bottom = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Compact Top Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PersonMonogramAvatar(
                        name = state.userName,
                        size = 34.dp,
                        isPrimaryStyle = true,
                        borderColor = Color.White.copy(alpha = 0.75f),
                        onClick = onOpenProfile
                    )
                    Column(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { showRenameDialog = true }
                    ) {
                        Text(
                            text = "سلام، ${state.userName}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.14f))
                            .clickable(onClick = onOpenSearch),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = "جستجو",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.14f))
                            .clickable(onClick = onOpenSmsInbox),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.NotificationsNone,
                            contentDescription = "صندوق پیامک بانکی",
                            tint = Color.White,
                            modifier = Modifier.size(19.dp)
                        )
                        if (state.unimportedSmsCount > 0) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(5.dp)
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(palette.expenseColor)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Hero Balance Amount + Account Switcher Chevron + Eye Toggle
            Text(
                text = if (hideBalances) {
                    "•••••• ${state.currencyUnit.labelFa}"
                } else {
                    Formatters.formatMoney(selectedAccBalance, state.currencyUnit, state.usePersianDigits)
                },
                fontSize = 25.sp,
                lineHeight = 33.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(4.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable { showAccountSwitcher = true }
                        .padding(horizontal = 8.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = selectedAccLabel,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.90f)
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowDown,
                        contentDescription = "تغییر حساب",
                        tint = Color.White.copy(alpha = 0.90f),
                        modifier = Modifier.size(17.dp)
                    )
                }

                IconButton(
                    onClick = onToggleHideBalances,
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        imageVector = if (hideBalances) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                        contentDescription = "نمایش یا مخفی‌سازی موجودی",
                        tint = Color.White.copy(alpha = 0.88f),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 3 Centered Hero Circular Quick Action Buttons (exact BluBank Image 4 ergonomics)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                HeroCircleAction(
                    label = "ثبت جدید",
                    icon = Icons.Rounded.Add,
                    isPrimaryWhite = true,
                    onClick = { onOpenQuickCreate(TransactionType.EXPENSE, "") }
                )
                HeroCircleAction(
                    label = "طلب و بدهی",
                    icon = Icons.Rounded.Handshake,
                    isPrimaryWhite = false,
                    onClick = onOpenDebts
                )
                HeroCircleAction(
                    label = "گزارش مالی",
                    icon = Icons.Rounded.BarChart,
                    isPrimaryWhite = false,
                    onClick = onOpenAnalytics
                )
            }
        }

        // 2. White Rounded Bottom Drawer Surface (matches BluBank Image 4 + Mockup Screen 1 cards inside)
        Surface(
            shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp),
            color = palette.background,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item(key = "handle", contentType = "handle") {
                    SheetDragHandle()
                }

                if (state.latestLiveSms != null) {
                    item(key = "live_sms", contentType = "banner") {
                        val sms = state.latestLiveSms
                        BentoCard(
                            containerColor = palette.pastelLavender,
                            cornerRadius = 16.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Sms,
                                    contentDescription = null,
                                    tint = palette.primaryAccent,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${sms.sourceChannel} جدید ${sms.bankName}",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = palette.textPrimary
                                    )
                                    Text(
                                        text = Formatters.formatMoney(sms.amountInToman, state.currencyUnit, state.usePersianDigits),
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = palette.primaryAccent
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = palette.primaryAccent,
                                    modifier = Modifier.clickable(onClick = onOpenSmsInbox)
                                ) {
                                    Text(
                                        text = "ثبت",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                                IconButton(onClick = onDismissLiveSms, modifier = Modifier.size(26.dp)) {
                                    Icon(Icons.Rounded.Close, contentDescription = "بستن", tint = palette.textSecondary)
                                }
                            }
                        }
                    }
                }

                // Compact Monthly Balance Bar + Donut Overview White Card
                item(key = "overview_bento", contentType = "overview") {
                    BentoCard(
                        containerColor = palette.surface,
                        cornerRadius = 20.dp,
                        onClick = onOpenAnalytics,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "مانده تراز ${state.selectedMonth.monthName()}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = palette.textPrimary
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        Icons.Rounded.ChevronRight,
                                        contentDescription = "ماه قبل",
                                        tint = palette.textSecondary,
                                        modifier = Modifier
                                            .size(20.dp)
                                            .clip(CircleShape)
                                            .clickable(onClick = onPreviousMonth)
                                    )
                                    Text(
                                        text = balancePctLabel,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = palette.primaryAccent
                                    )
                                    Icon(
                                        Icons.Rounded.ChevronLeft,
                                        contentDescription = "ماه بعد",
                                        tint = palette.textSecondary,
                                        modifier = Modifier
                                            .size(20.dp)
                                            .clip(CircleShape)
                                            .clickable(onClick = onNextMonth)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(7.dp))

                            StripedGradientProgressBar(
                                progress = balanceProgressRatio,
                                height = 8.dp,
                                startColor = palette.heroPurpleStart,
                                endColor = palette.secondaryAccent
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            SpendingOverviewCardContent(
                                breakdown = state.expenseBreakdown,
                                totalExpense = state.monthlyExpense,
                                currencyUnit = state.currencyUnit,
                                persianDigits = state.usePersianDigits,
                                monthLabel = state.selectedMonth.monthName()
                            )
                        }
                    }
                }

                // Quick People & Shortcuts Strip
                item(key = "people_strip", contentType = "people") {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "دسترسی سریع و افراد",
                            style = MaterialTheme.typography.titleMedium,
                            color = palette.textPrimary,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            item(key = "sms_shortcut") {
                                QuickCircleShortcut(
                                    label = if (state.unimportedSmsCount > 0) "پیامک (${Formatters.toPersianDigits(state.unimportedSmsCount.toString())})" else "پیامک بانکی",
                                    icon = Icons.Rounded.Sms,
                                    onClick = onOpenSmsInbox
                                )
                            }
                            item(key = "receipt_shortcut") {
                                QuickCircleShortcut(
                                    label = "عکس رسید",
                                    icon = Icons.Rounded.CameraAlt,
                                    onClick = { onOpenQuickCreate(TransactionType.EXPENSE, "") }
                                )
                            }
                            items(
                                items = state.knownPersonNames.take(5),
                                key = { "p_$it" },
                                contentType = { "person" }
                            ) { person ->
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.clickable { onOpenQuickCreate(TransactionType.RECEIVABLE, person) }
                                ) {
                                    PersonMonogramAvatar(name = person, size = 46.dp)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = person,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = palette.textPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }

                // BluBank-Style Recent Transactions White Card (Borderless Rows + Mint Deposit Highlight)
                item(key = "recent_header", contentType = "section_header") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "گردش حساب اخیر",
                            style = MaterialTheme.typography.titleMedium,
                            color = palette.textPrimary
                        )
                        Text(
                            text = "مشاهده همه",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = palette.primaryAccent,
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .clickable(onClick = onSeeAllTransactions)
                                .padding(horizontal = 4.dp, vertical = 2.dp)
                        )
                    }
                }

                item(key = "recent_list_card", contentType = "tx_group") {
                    BentoCard(
                        containerColor = palette.surface,
                        cornerRadius = 20.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                    ) {
                        if (recentTx.isEmpty()) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "هنوز تراکنشی در ${state.selectedMonth.monthName()} ثبت نشده است",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = palette.textSecondary
                                )
                            }
                        } else {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                recentTx.forEachIndexed { idx, tx ->
                                    TransactionRow(
                                        transaction = tx,
                                        category = tx.categoryId?.let { categoryMap[it] },
                                        account = accountMap[tx.accountId],
                                        toAccount = tx.toAccountId?.let { accountMap[it] },
                                        currencyUnit = state.currencyUnit,
                                        persianDigits = state.usePersianDigits,
                                        compactFlatMode = true,
                                        onClick = { onEditTransaction(tx) },
                                        onReceiptClick = onReceiptClick
                                    )
                                    if (idx < recentTx.lastIndex) {
                                        HorizontalDivider(
                                            thickness = 0.7.dp,
                                            color = palette.cardBorder.copy(alpha = 0.65f),
                                            modifier = Modifier.padding(horizontal = 16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // BluBank-inspired Account Switcher Modal Sheet (triggered by "موجودی کل v")
    if (showAccountSwitcher) {
        ModalBottomSheet(
            onDismissRequest = { showAccountSwitcher = false },
            containerColor = palette.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(bottom = 20.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            onSelectAccountFilter(null)
                            showAccountSwitcher = false
                        }
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        PersonMonogramAvatar(name = state.userName, size = 40.dp, isPrimaryStyle = true)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "همه حساب‌ها (موجودی کل)",
                                style = MaterialTheme.typography.titleMedium,
                                color = palette.textPrimary
                            )
                            Text(
                                text = Formatters.formatMoney(state.totalBalance, state.currencyUnit, state.usePersianDigits),
                                style = MaterialTheme.typography.bodyMedium,
                                color = palette.textSecondary
                            )
                        }
                    }
                    if (state.selectedAccountIdFilter == null) {
                        Box(
                            modifier = Modifier
                                .size(18.dp)
                                .border(4.5.dp, palette.incomeColor, CircleShape)
                        )
                    }
                }

                HorizontalDivider(thickness = 0.8.dp, color = palette.cardBorder, modifier = Modifier.padding(horizontal = 20.dp))

                state.accounts.forEach { acc ->
                    val selected = state.selectedAccountIdFilter == acc.account.id
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onSelectAccountFilter(acc.account.id)
                                showAccountSwitcher = false
                            }
                            .padding(horizontal = 20.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(palette.pastelLavender),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = acc.account.name.take(1),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = palette.primaryAccent
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = acc.account.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = palette.textPrimary
                                )
                                Text(
                                    text = Formatters.formatMoney(acc.balance, state.currencyUnit, state.usePersianDigits),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = palette.textSecondary
                                )
                            }
                        }
                        if (selected) {
                            Box(
                                modifier = Modifier
                                    .size(18.dp)
                                    .border(4.5.dp, palette.incomeColor, CircleShape)
                            )
                        }
                    }
                }

                HorizontalDivider(thickness = 0.8.dp, color = palette.cardBorder, modifier = Modifier.padding(horizontal = 20.dp))

                // "+ Add new account" row styled like Image 1 bottom row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            showAccountSwitcher = false
                            onAddAccount()
                        }
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(palette.pastelLavender),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = null,
                            tint = palette.primaryAccent,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "افزودن کارت / حساب جدید",
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.textPrimary
                    )
                }
            }
        }
    }

    if (showRenameDialog) {
        var draftName by remember(state.userName) { mutableStateOf(state.userName) }
        AlertDialog(
            onDismissRequest = { showRenameDialog = false },
            containerColor = palette.surface,
            title = { Text("نام نمایشی شما", color = palette.textPrimary) },
            text = {
                OutlinedTextField(
                    value = draftName,
                    onValueChange = { draftName = it },
                    label = { Text("نام") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    onEditUserName(draftName)
                    showRenameDialog = false
                }) {
                    Text("ذخیره", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showRenameDialog = false }) {
                    Text("انصراف")
                }
            }
        )
    }
}

@Composable
private fun HeroCircleAction(
    label: String,
    icon: ImageVector,
    isPrimaryWhite: Boolean,
    onClick: () -> Unit
) {
    val palette = LocalHesabPalette.current
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 2.dp)
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(
                    if (isPrimaryWhite) Color.White else Color.White.copy(alpha = 0.18f)
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (isPrimaryWhite) palette.primaryAccent else Color.White,
                modifier = Modifier.size(22.dp)
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            maxLines = 1
        )
    }
}

@Composable
private fun QuickCircleShortcut(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    val palette = LocalHesabPalette.current
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .size(46.dp)
                .clip(CircleShape)
                .background(palette.pastelLavender)
                .border(1.dp, palette.cardBorder, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = palette.primaryAccent,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = palette.textPrimary,
            maxLines = 1
        )
    }
}
