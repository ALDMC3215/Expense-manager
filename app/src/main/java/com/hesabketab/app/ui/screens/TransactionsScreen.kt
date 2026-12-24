package com.hesabketab.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.Handshake
import androidx.compose.material.icons.rounded.Receipt
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.hesabketab.app.data.model.TransactionEntity
import com.hesabketab.app.data.model.TransactionType
import com.hesabketab.app.ui.components.AnimatedMoneyText
import com.hesabketab.app.ui.components.BankAccountHeroCard
import com.hesabketab.app.ui.components.BentoCard
import com.hesabketab.app.ui.components.HeaderNotificationAndAvatar
import com.hesabketab.app.ui.components.MonthSelectorBar
import com.hesabketab.app.ui.components.TransactionRow
import com.hesabketab.app.ui.theme.LocalHesabPalette
import com.hesabketab.app.ui.viewmodel.AccountingUiState
import com.hesabketab.app.util.Formatters

/**
 * Combined Cards, Transactions, Debts/Receivables & Receipts tab ("کارت‌ها").
 */
@Composable
fun TransactionsScreen(
    state: AccountingUiState,
    selectedSection: Int,
    onSectionChange: (Int) -> Unit,
    listState: LazyListState = rememberLazyListState(),
    onBackHome: () -> Unit,
    onOpenProfile: () -> Unit,
    onOpenSmsInbox: () -> Unit,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onSearchChange: (String) -> Unit,
    onFilterTypeChange: (TransactionType?) -> Unit,
    onAccountFilterChange: (Long?) -> Unit,
    onAddAccount: () -> Unit,
    onQuickCreate: (TransactionType) -> Unit,
    onEditTransaction: (TransactionEntity) -> Unit,
    onDeleteTransaction: (TransactionEntity) -> Unit,
    onSettle: (tx: TransactionEntity, accountId: Long?, recordCashFlow: Boolean) -> Unit,
    onReceiptClick: (String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalHesabPalette.current
    val accountMap = remember(state.accounts) { state.accounts.associate { it.account.id to it.account } }
    val categoryMap = remember(state.categories) { state.categories.associateBy { it.id } }

    var debtStatusFilter by remember { mutableIntStateOf(0) } // 0 = باز, 1 = تسویه‌شده, 2 = همه
    var settlingTx by remember { mutableStateOf<TransactionEntity?>(null) }

    val debtFilteredList = remember(state.debtAndReceivableTransactions, debtStatusFilter, state.selectedAccountIdFilter) {
        state.debtAndReceivableTransactions.filter { tx ->
            val accMatch = state.selectedAccountIdFilter == null || tx.accountId == state.selectedAccountIdFilter
            val statusMatch = when (debtStatusFilter) {
                0 -> !tx.isSettled
                1 -> tx.isSettled
                else -> true
            }
            accMatch && statusMatch
        }
    }

    val receiptTransactions = remember(state.allTransactions, state.selectedAccountIdFilter) {
        state.allTransactions.filter { tx ->
            !tx.receiptImagePath.isNullOrBlank() &&
                (state.selectedAccountIdFilter == null || tx.accountId == state.selectedAccountIdFilter)
        }
    }

    LazyColumn(
        state = listState,
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 10.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Clean Top Header + "+ ثبت"
        item(key = "header", contentType = "header") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBackHome) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "بازگشت",
                            tint = palette.textPrimary
                        )
                    }
                    Text(
                        text = "کارت‌ها و تراکنش‌ها",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = palette.textPrimary
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = palette.primaryAccent,
                        modifier = Modifier.clickable {
                            onQuickCreate(
                                if (selectedSection == 1) TransactionType.RECEIVABLE else TransactionType.EXPENSE
                            )
                        }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = "ثبت",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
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
        }

        // 2. Horizontal Bank Cards Strip (tap card to filter transactions!)
        item(key = "cards_carousel", contentType = "cards") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (state.selectedAccountIdFilter == null) {
                            "برای فیلتر روی هر کارت ضربه بزنید"
                        } else {
                            "فیلتر کارت: ${accountMap[state.selectedAccountIdFilter]?.name ?: ""}"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = if (state.selectedAccountIdFilter != null) palette.primaryAccent else palette.textSecondary,
                        fontWeight = if (state.selectedAccountIdFilter != null) FontWeight.Bold else FontWeight.Normal
                    )
                    if (state.selectedAccountIdFilter != null) {
                        Text(
                            text = "نمایش همه کارت‌ها",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = palette.primaryAccent,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { onAccountFilterChange(null) }
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    } else {
                        Text(
                            text = "+ کارت جدید",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = palette.primaryAccent,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable(onClick = onAddAccount)
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }

                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    itemsIndexed(
                        items = state.accounts,
                        key = { _, it -> it.account.id },
                        contentType = { _, _ -> "card" }
                    ) { idx, acc ->
                        val active = state.selectedAccountIdFilter == acc.account.id
                        BankAccountHeroCard(
                            accountName = acc.account.name,
                            cardLast4 = acc.account.cardLast4,
                            balanceToman = acc.balance,
                            currencyUnit = state.currencyUnit,
                            persianDigits = state.usePersianDigits,
                            isSelected = active,
                            variantIndex = idx,
                            onClick = {
                                onAccountFilterChange(if (active) null else acc.account.id)
                            }
                        )
                    }
                }
            }
        }

        // 3. Clean 3-Segment Switch: تراکنش‌ها | طلب و بدهی | رسیدها
        item(key = "section_switch", contentType = "switch") {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = palette.surface,
                border = BorderStroke(1.dp, palette.cardBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(5.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    val tabs = listOf(
                        "همه تراکنش‌ها",
                        "طلب و بدهی",
                        "رسیدهای خرید"
                    )
                    tabs.forEachIndexed { idx, label ->
                        val active = selectedSection == idx
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (active) palette.primaryAccent else Color.Transparent)
                                .clickable { onSectionChange(idx) }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (active) Color.White else palette.textSecondary,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        when (selectedSection) {
            0 -> {
                item(key = "month_bar", contentType = "month_bar") {
                    MonthSelectorBar(
                        selectedMonth = state.selectedMonth,
                        persianDigits = state.usePersianDigits,
                        onPrevious = onPreviousMonth,
                        onNext = onNextMonth,
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )
                }

                item(key = "search_box", contentType = "search") {
                    OutlinedTextField(
                        value = state.searchQuery,
                        onValueChange = onSearchChange,
                        placeholder = { Text("جستجو در عنوان، شخص، بانک یا دسته‌بندی...") },
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = palette.textSecondary) },
                        trailingIcon = {
                            if (state.searchQuery.isNotEmpty()) {
                                IconButton(onClick = { onSearchChange("") }) {
                                    Icon(Icons.Rounded.Close, contentDescription = "پاک کردن")
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = palette.surface,
                            unfocusedContainerColor = palette.surface,
                            focusedBorderColor = palette.primaryAccent,
                            unfocusedBorderColor = palette.cardBorder
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                    )
                }

                item(key = "type_chips", contentType = "chips") {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        item(key = "all") {
                            FilterChip(
                                selected = state.filterType == null,
                                onClick = { onFilterTypeChange(null) },
                                label = { Text("همه") }
                            )
                        }
                        items(TransactionType.entries, key = { it.name }) { t ->
                            FilterChip(
                                selected = state.filterType == t,
                                onClick = { onFilterTypeChange(if (state.filterType == t) null else t) },
                                label = { Text(t.labelFa) }
                            )
                        }
                    }
                }

                if (state.monthlyTransactions.isEmpty()) {
                    item(key = "tx_empty", contentType = "empty") {
                        EmptySectionCard(
                            icon = Icons.Rounded.CreditCard,
                            title = "تراکنشی در این فیلتر یافت نشد",
                            subtitle = "می‌توانید از دکمه + ثبت یا صندوق پیامک‌های بانکی تراکنش جدید اضافه کنید.",
                            modifier = Modifier.padding(horizontal = 20.dp)
                        )
                    }
                } else {
                    items(
                        items = state.monthlyTransactions,
                        key = { it.id },
                        contentType = { "tx_row" }
                    ) { tx ->
                        Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                            TransactionRow(
                                transaction = tx,
                                category = tx.categoryId?.let { categoryMap[it] },
                                account = accountMap[tx.accountId],
                                toAccount = tx.toAccountId?.let { accountMap[it] },
                                currencyUnit = state.currencyUnit,
                                persianDigits = state.usePersianDigits,
                                onClick = { onEditTransaction(tx) },
                                onReceiptClick = onReceiptClick,
                                onDelete = { onDeleteTransaction(tx) }
                            )
                        }
                    }
                }
            }

            1 -> {
                item(key = "debt_summary", contentType = "summary") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        BentoCard(
                            modifier = Modifier.weight(1f),
                            containerColor = palette.pastelMint
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    text = "جمع طلب‌های باز",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = palette.textSecondary
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                AnimatedMoneyText(
                                    targetAmountInToman = state.openReceivablesTotal,
                                    currencyUnit = state.currencyUnit,
                                    persianDigits = state.usePersianDigits,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                    color = palette.receivableColor
                                )
                            }
                        }
                        BentoCard(
                            modifier = Modifier.weight(1f),
                            containerColor = palette.pastelAmber
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    text = "جمع بدهی‌های باز",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = palette.textSecondary
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                AnimatedMoneyText(
                                    targetAmountInToman = state.openDebtsTotal,
                                    currencyUnit = state.currencyUnit,
                                    persianDigits = state.usePersianDigits,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                    color = palette.debtColor
                                )
                            }
                        }
                    }
                }

                item(key = "debt_actions", contentType = "actions") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { onQuickCreate(TransactionType.RECEIVABLE) },
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = palette.primaryAccent),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("ثبت طلب", fontWeight = FontWeight.Bold, color = Color.White)
                        }
                        Button(
                            onClick = { onQuickCreate(TransactionType.DEBT) },
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = palette.debtColor),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("ثبت بدهی", fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }
                }

                item(key = "debt_filters", contentType = "filters") {
                    Row(
                        modifier = Modifier.padding(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(selected = debtStatusFilter == 0, onClick = { debtStatusFilter = 0 }, label = { Text("در جریان (باز)") })
                        FilterChip(selected = debtStatusFilter == 1, onClick = { debtStatusFilter = 1 }, label = { Text("تسویه‌شده") })
                        FilterChip(selected = debtStatusFilter == 2, onClick = { debtStatusFilter = 2 }, label = { Text("همه") })
                    }
                }

                if (debtFilteredList.isEmpty()) {
                    item(key = "debt_empty", contentType = "empty") {
                        EmptySectionCard(
                            icon = Icons.Rounded.Handshake,
                            title = "موردی در این بخش ثبت نشده است",
                            subtitle = "طلب‌ها و بدهی‌های خود را با نام شخص ثبت و هنگام وصول تسویه کنید.",
                            modifier = Modifier.padding(horizontal = 20.dp)
                        )
                    }
                } else {
                    items(
                        items = debtFilteredList,
                        key = { "debt_${it.id}" },
                        contentType = { "tx_row" }
                    ) { tx ->
                        Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                            TransactionRow(
                                transaction = tx,
                                category = tx.categoryId?.let { categoryMap[it] },
                                account = accountMap[tx.accountId],
                                toAccount = null,
                                currencyUnit = state.currencyUnit,
                                persianDigits = state.usePersianDigits,
                                onClick = { onEditTransaction(tx) },
                                onReceiptClick = onReceiptClick,
                                onQuickSettle = if (!tx.isSettled) {
                                    { settlingTx = tx }
                                } else null,
                                onDelete = { onDeleteTransaction(tx) }
                            )
                        }
                    }
                }
            }

            else -> {
                if (receiptTransactions.isEmpty()) {
                    item(key = "receipts_empty", contentType = "empty") {
                        EmptySectionCard(
                            icon = Icons.Rounded.Receipt,
                            title = "رسید عکسی ثبت نشده است",
                            subtitle = "هنگام ثبت خرج می‌توانید از دوربین یا گالری عکس فاکتور را پیوست کنید.",
                            modifier = Modifier.padding(horizontal = 20.dp)
                        )
                    }
                } else {
                    items(
                        items = receiptTransactions,
                        key = { "rcp_${it.id}" },
                        contentType = { "tx_row" }
                    ) { tx ->
                        Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                            TransactionRow(
                                transaction = tx,
                                category = tx.categoryId?.let { categoryMap[it] },
                                account = accountMap[tx.accountId],
                                toAccount = tx.toAccountId?.let { accountMap[it] },
                                currencyUnit = state.currencyUnit,
                                persianDigits = state.usePersianDigits,
                                onClick = { onEditTransaction(tx) },
                                onReceiptClick = onReceiptClick,
                                onDelete = { onDeleteTransaction(tx) }
                            )
                        }
                    }
                }
            }
        }
    }

    settlingTx?.let { tx ->
        var selectedAccId by remember(tx.id) { mutableLongStateOf(tx.accountId) }
        var recordCashFlow by remember(tx.id) { mutableStateOf(true) }

        AlertDialog(
            onDismissRequest = { settlingTx = null },
            containerColor = palette.surface,
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = palette.incomeColor)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (tx.type == TransactionType.RECEIVABLE) "وصول و تسویه طلب" else "پرداخت و تسویه بدهی",
                        color = palette.textPrimary
                    )
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "مبلغ: ${Formatters.formatMoney(tx.amount, state.currencyUnit, state.usePersianDigits)}",
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.textPrimary
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = if (tx.type == TransactionType.RECEIVABLE) {
                                "به موجودی حساب اضافه شود"
                            } else {
                                "از موجودی حساب کسر شود"
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.textPrimary,
                            modifier = Modifier.weight(1f)
                        )
                        Switch(checked = recordCashFlow, onCheckedChange = { recordCashFlow = it })
                    }
                    if (recordCashFlow) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            state.accounts.forEach { acc ->
                                FilterChip(
                                    selected = selectedAccId == acc.account.id,
                                    onClick = { selectedAccId = acc.account.id },
                                    label = { Text(acc.account.name) }
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    onSettle(tx, if (recordCashFlow) selectedAccId else null, recordCashFlow)
                    settlingTx = null
                }) {
                    Text("ثبت تسویه ✓", color = palette.incomeColor, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { settlingTx = null }) {
                    Text("انصراف")
                }
            }
        )
    }
}

@Composable
private fun EmptySectionCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    val palette = LocalHesabPalette.current
    BentoCard(
        containerColor = palette.surface,
        cornerRadius = 22.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(palette.pastelLavender),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = palette.primaryAccent,
                    modifier = Modifier.size(28.dp)
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = palette.textPrimary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = palette.textSecondary
            )
        }
    }
}
