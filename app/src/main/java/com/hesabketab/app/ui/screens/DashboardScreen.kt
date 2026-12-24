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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Handshake
import androidx.compose.material.icons.rounded.Sms
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.hesabketab.app.data.model.TransactionType
import com.hesabketab.app.ui.components.BankAccountHeroCard
import com.hesabketab.app.ui.components.BentoCard
import com.hesabketab.app.ui.components.HeaderNotificationAndAvatar
import com.hesabketab.app.ui.components.PersonMonogramAvatar
import com.hesabketab.app.ui.components.SpendingOverviewCardContent
import com.hesabketab.app.ui.components.StripedGradientProgressBar
import com.hesabketab.app.ui.theme.LocalHesabPalette
import com.hesabketab.app.ui.viewmodel.AccountingUiState
import com.hesabketab.app.util.Formatters

@Composable
fun DashboardScreen(
    state: AccountingUiState,
    listState: LazyListState = rememberLazyListState(),
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onEditUserName: (String) -> Unit,
    onOpenSmsInbox: () -> Unit,
    onOpenProfile: () -> Unit,
    onOpenCards: (Long?) -> Unit,
    onAddAccount: () -> Unit,
    onOpenQuickCreate: (TransactionType, String) -> Unit,
    onOpenDebts: () -> Unit,
    onOpenAnalytics: () -> Unit,
    onDismissLiveSms: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalHesabPalette.current
    var showRenameDialog by remember { mutableStateOf(false) }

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

    LazyColumn(
        state = listState,
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 12.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // 1. Greeting Header ("سلام، <نام>" + Notification Bell + Profile Avatar)
        item(key = "header", contentType = "header") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { showRenameDialog = true }
                ) {
                    Text(
                        text = "سلام،",
                        style = MaterialTheme.typography.bodyLarge,
                        color = palette.textSecondary
                    )
                    Text(
                        text = state.userName,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = palette.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                HeaderNotificationAndAvatar(
                    userName = state.userName,
                    unimportedSmsCount = state.unimportedSmsCount,
                    persianDigits = state.usePersianDigits,
                    useLightContent = false,
                    onOpenSmsInbox = onOpenSmsInbox,
                    onAvatarClick = onOpenProfile
                )
            }
        }

        // Live Bank SMS / Notification Pill (if any new event arrived)
        if (state.latestLiveSms != null) {
            item(key = "live_sms", contentType = "banner") {
                val sms = state.latestLiveSms
                BentoCard(
                    containerColor = palette.pastelLavender,
                    cornerRadius = 18.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Sms,
                            contentDescription = null,
                            tint = palette.primaryAccent,
                            modifier = Modifier.size(20.dp)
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
                            shape = RoundedCornerShape(12.dp),
                            color = palette.primaryAccent,
                            modifier = Modifier.clickable(onClick = onOpenSmsInbox)
                        ) {
                            Text(
                                text = "تعیین تکلیف",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                        IconButton(onClick = onDismissLiveSms, modifier = Modifier.size(28.dp)) {
                            Icon(Icons.Rounded.Close, contentDescription = "بستن", tint = palette.textSecondary)
                        }
                    }
                }
            }
        }

        // 2. "Your Accounts" + "+ Add" Purple Pill + Horizontal Glossy Bank Card Carousel
        item(key = "accounts_section", contentType = "accounts") {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "حساب‌های من",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = palette.textPrimary
                    )
                    Surface(
                        shape = CircleShape,
                        color = palette.primaryAccent,
                        modifier = Modifier.clickable(onClick = onAddAccount)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "افزودن",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }

                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    itemsIndexed(
                        items = state.accounts,
                        key = { _, item -> item.account.id },
                        contentType = { _, _ -> "bank_card" }
                    ) { index, item ->
                        BankAccountHeroCard(
                            accountName = item.account.name,
                            cardLast4 = item.account.cardLast4,
                            balanceToman = item.balance,
                            currencyUnit = state.currencyUnit,
                            persianDigits = state.usePersianDigits,
                            isSelected = state.selectedAccountIdFilter == item.account.id,
                            variantIndex = index,
                            onClick = { onOpenCards(item.account.id) }
                        )
                    }
                }
            }
        }

        // 3. "Monthly Balance" + 68% Purple Bar
        item(key = "monthly_balance", contentType = "balance_bar") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "مانده تراز ${state.selectedMonth.monthName()}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = palette.textPrimary
                    )
                    Text(
                        text = balancePctLabel,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = palette.textPrimary
                    )
                }
                StripedGradientProgressBar(
                    progress = balanceProgressRatio,
                    height = 9.dp,
                    startColor = palette.heroPurpleStart,
                    endColor = palette.secondaryAccent
                )
            }
        }

        // 4. "Send Money To / ثبت سریع با افراد" (+ New circle + Contact Avatars)
        item(key = "quick_people", contentType = "people_row") {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "انتقال و ثبت سریع",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = palette.textPrimary,
                    modifier = Modifier.padding(horizontal = 20.dp)
                )

                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // "+ New" Circle
                    item(key = "new_action") {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.clickable { onOpenQuickCreate(TransactionType.EXPENSE, "") }
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .clip(CircleShape)
                                    .background(palette.pastelLavender)
                                    .border(1.5.dp, palette.primaryAccent.copy(alpha = 0.35f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = "جدید",
                                    tint = palette.primaryAccent,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "جدید",
                                style = MaterialTheme.typography.labelMedium,
                                color = palette.textPrimary,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }

                    // Existing Known Persons from Room Ledger (Receivables/Debts)
                    items(
                        items = state.knownPersonNames.take(6),
                        key = { "person_$it" },
                        contentType = { "person_circle" }
                    ) { person ->
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.clickable { onOpenQuickCreate(TransactionType.RECEIVABLE, person) }
                        ) {
                            PersonMonogramAvatar(
                                name = person,
                                size = 54.dp
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = person,
                                style = MaterialTheme.typography.labelMedium,
                                color = palette.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    // Quick Action Shortcut Circles when few contacts are saved yet
                    if (state.knownPersonNames.size < 3) {
                        val shortcuts = listOf(
                            Triple("رسید خرید", Icons.Rounded.CameraAlt, TransactionType.EXPENSE),
                            Triple("واریزی", Icons.Rounded.ArrowDownward, TransactionType.INCOME),
                            Triple("طلب جدید", Icons.Rounded.Handshake, TransactionType.RECEIVABLE)
                        )
                        items(shortcuts, key = { it.first }) { (lbl, ic, type) ->
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.clickable { onOpenQuickCreate(type, "") }
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(54.dp)
                                        .clip(CircleShape)
                                        .background(palette.surface)
                                        .border(1.dp, palette.cardBorder, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = ic,
                                        contentDescription = lbl,
                                        tint = palette.primaryAccent,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = lbl,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = palette.textPrimary,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }

        // 5. "Spending Overview" White Card (Donut Chart + Category Dot Legend)
        item(key = "spending_overview", contentType = "overview_card") {
            BentoCard(
                containerColor = palette.surface,
                cornerRadius = 24.dp,
                elevatedGlow = true,
                onClick = onOpenAnalytics,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "نمای کلی هزینه‌ها",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = palette.textPrimary
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            IconButton(onClick = onPreviousMonth, modifier = Modifier.size(26.dp)) {
                                Icon(
                                    Icons.Rounded.ChevronRight,
                                    contentDescription = "ماه قبل",
                                    tint = palette.textSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Text(
                                text = state.selectedMonth.monthName(),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = palette.primaryAccent
                            )
                            IconButton(onClick = onNextMonth, modifier = Modifier.size(26.dp)) {
                                Icon(
                                    Icons.Rounded.ChevronLeft,
                                    contentDescription = "ماه بعد",
                                    tint = palette.textSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    SpendingOverviewCardContent(
                        breakdown = state.expenseBreakdown,
                        totalExpense = state.monthlyExpense,
                        currencyUnit = state.currencyUnit,
                        persianDigits = state.usePersianDigits,
                        monthLabel = "این ماه"
                    )
                }
            }
        }

        // 6. Bottom 4-Tile Action Card (matching Screen 1 "Home | Transfer | Bills | Reports")
        item(key = "quick_action_strip", contentType = "action_strip") {
            BentoCard(
                containerColor = palette.surface,
                cornerRadius = 22.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 14.dp, horizontal = 8.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    val smsBadge = if (state.unimportedSmsCount > 0) {
                        val c = if (state.usePersianDigits) Formatters.toPersianDigits(state.unimportedSmsCount.toString()) else state.unimportedSmsCount.toString()
                        c
                    } else null

                    QuickStripTile(
                        label = "ثبت سریع",
                        icon = Icons.Rounded.CameraAlt,
                        onClick = { onOpenQuickCreate(TransactionType.EXPENSE, "") },
                        modifier = Modifier.weight(1f)
                    )
                    QuickStripTile(
                        label = "پیامک‌ها",
                        icon = Icons.Rounded.Sms,
                        badge = smsBadge,
                        onClick = onOpenSmsInbox,
                        modifier = Modifier.weight(1f)
                    )
                    QuickStripTile(
                        label = "طلب و بدهی",
                        icon = Icons.Rounded.Handshake,
                        onClick = onOpenDebts,
                        modifier = Modifier.weight(1f)
                    )
                    QuickStripTile(
                        label = "گزارش‌ها",
                        icon = Icons.Rounded.BarChart,
                        onClick = onOpenAnalytics,
                        modifier = Modifier.weight(1f)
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
private fun QuickStripTile(
    label: String,
    icon: ImageVector,
    badge: String? = null,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalHesabPalette.current
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(contentAlignment = Alignment.TopEnd) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(palette.pastelLavender),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = palette.primaryAccent,
                    modifier = Modifier.size(21.dp)
                )
            }
            if (badge != null) {
                Box(
                    modifier = Modifier
                        .size(18.dp)
                        .clip(CircleShape)
                        .background(palette.expenseColor),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = badge,
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = palette.textSecondary,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
