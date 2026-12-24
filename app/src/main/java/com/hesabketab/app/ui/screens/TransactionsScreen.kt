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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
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
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.hesabketab.app.data.model.TransactionEntity
import com.hesabketab.app.data.model.TransactionType
import com.hesabketab.app.ui.components.AnimatedMoneyText
import com.hesabketab.app.ui.components.BankAccountHeroCard
import com.hesabketab.app.ui.components.BentoCard
import com.hesabketab.app.ui.components.HeaderNotificationAndAvatar
import com.hesabketab.app.ui.components.MonthSelectorBar
import com.hesabketab.app.ui.components.SheetDragHandle
import com.hesabketab.app.ui.components.TransactionRow
import com.hesabketab.app.ui.theme.LocalHesabPalette
import com.hesabketab.app.ui.viewmodel.AccountingUiState
import com.hesabketab.app.util.Formatters

/**
 * Combined Cards & Ledger tab ("کارت‌ها") blending BluBank Image 3 ergonomics with Purple FinTech cards.
 */
@Composable
fun TransactionsScreen(
    state: AccountingUiState,
    hideBalances: Boolean,
    selectedSection: Int,
    onSectionChange: (Int) -> Unit,
    listState: LazyListState = rememberLazyListState(),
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

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(palette.background)
            .statusBarsPadding()
    ) {
        // 1. Clean 2-Item Header (Title on start, Bell + Avatar on end)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "کارت‌ها و دفتر کل",
                style = MaterialTheme.typography.headlineMedium,
                color = palette.textPrimary
            )
            HeaderNotificationAndAvatar(
                userName = state.userName,
                unimportedSmsCount = state.unimportedSmsCount,
                persianDigits = state.usePersianDigits,
                useLightContent = false,
                onOpenSmsInbox = onOpenSmsInbox,
                onAvatarClick = onOpenProfile
            )
        }

        // 2. Bank Cards Carousel (compact 228x116dp)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (state.selectedAccountIdFilter == null) {
                    "برای فیلتر روی کارت ضربه بزنید"
                } else {
                    "کارت انتخابی: ${accountMap[state.selectedAccountIdFilter]?.name ?: ""}"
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
                        .clip(RoundedCornerShape(6.dp))
                        .clickable { onAccountFilterChange(null) }
                        .padding(horizontal = 4.dp, vertical = 2.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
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
                    hideBalance = hideBalances,
                    isSelected = active,
                    variantIndex = idx,
                    onClick = { onAccountFilterChange(if (active) null else acc.account.id) }
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // 3. White Rising Drawer Sheet (BluBank Image 3 style: 2 soft lavender boxes + clean list)
        Surface(
            shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp),
            color = palette.surface,
            shadowElevation = if (palette.isDark) 0.dp else 4.dp,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item(key = "handle", contentType = "handle") {
                    SheetDragHandle()
                }

                // 2 Soft Lavender Action Tiles matching BluBank Image 3
                item(key = "soft_tiles", contentType = "tiles") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        SoftActionTileBox(
                            label = "ثبت تراکنش جدید",
                            icon = Icons.Rounded.Add,
                            onClick = {
                                onQuickCreate(if (selectedSection == 1) TransactionType.RECEIVABLE else TransactionType.EXPENSE)
                            },
                            modifier = Modifier.weight(1f)
                        )
                        SoftActionTileBox(
                            label = "افزودن کارت جدید",
                            icon = Icons.Rounded.CreditCard,
                            onClick = onAddAccount,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // 3-Segment Clean Switch
                item(key = "section_switch", contentType = "switch") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(palette.background)
                            .padding(4.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            listOf("همه تراکنش‌ها", "طلب و بدهی", "رسیدهای خرید").forEachIndexed { idx, label ->
                                val active = selectedSection == idx
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(11.dp))
                                        .background(if (active) palette.primaryAccent else Color.Transparent)
                                        .clickable { onSectionChange(idx) }
                                        .padding(vertical = 8.dp),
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
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                        }

                        item(key = "search_box", contentType = "search") {
                            OutlinedTextField(
                                value = state.searchQuery,
                                onValueChange = onSearchChange,
                                placeholder = {
                                    Text(
                                        "جستجو در عنوان، شخص، بانک یا دسته...",
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                },
                                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = palette.textSecondary, modifier = Modifier.size(19.dp)) },
                                trailingIcon = {
                                    if (state.searchQuery.isNotEmpty()) {
                                        IconButton(onClick = { onSearchChange("") }) {
                                            Icon(Icons.Rounded.Close, contentDescription = "پاک کردن", modifier = Modifier.size(18.dp))
                                        }
                                    }
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = palette.background,
                                    unfocusedContainerColor = palette.background,
                                    focusedBorderColor = palette.primaryAccent,
                                    unfocusedBorderColor = palette.cardBorder
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp)
                            )
                        }

                        item(key = "type_chips", contentType = "chips") {
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 16.dp),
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
                                    title = "تراکنشی یافت نشد",
                                    subtitle = "با دکمه ثبت تراکنش یا صندوق پیامک‌های بانکی مورد جدید ثبت کنید.",
                                    modifier = Modifier.padding(horizontal = 16.dp)
                                )
                            }
                        } else {
                            itemsIndexed(
                                items = state.monthlyTransactions,
                                key = { _, tx -> tx.id },
                                contentType = { _, _ -> "tx_row" }
                            ) { idx, tx ->
                                Column(modifier = Modifier.fillMaxWidth()) {
                                    TransactionRow(
                                        transaction = tx,
                                        category = tx.categoryId?.let { categoryMap[it] },
                                        account = accountMap[tx.accountId],
                                        toAccount = tx.toAccountId?.let { accountMap[it] },
                                        currencyUnit = state.currencyUnit,
                                        persianDigits = state.usePersianDigits,
                                        compactFlatMode = true,
                                        onClick = { onEditTransaction(tx) },
                                        onReceiptClick = onReceiptClick,
                                        onDelete = { onDeleteTransaction(tx) }
                                    )
                                    if (idx < state.monthlyTransactions.lastIndex) {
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

                    1 -> {
                        item(key = "debt_summary", contentType = "summary") {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                BentoCard(
                                    modifier = Modifier.weight(1f),
                                    containerColor = palette.pastelMint,
                                    cornerRadius = 16.dp
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Text(
                                            text = "جمع طلب‌های باز",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = palette.textSecondary
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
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
                                    containerColor = palette.pastelAmber,
                                    cornerRadius = 16.dp
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Text(
                                            text = "جمع بدهی‌های باز",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = palette.textSecondary
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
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
                                    .padding(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Button(
                                    onClick = { onQuickCreate(TransactionType.RECEIVABLE) },
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = palette.primaryAccent),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text("ثبت طلب", fontWeight = FontWeight.Bold, color = Color.White)
                                }
                                Button(
                                    onClick = { onQuickCreate(TransactionType.DEBT) },
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = palette.debtColor),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text("ثبت بدهی", fontWeight = FontWeight.Bold, color = Color.White)
                                }
                            }
                        }

                        item(key = "debt_filters", contentType = "filters") {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp),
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
                                    title = "موردی در این بخش نیست",
                                    subtitle = "طلب‌ها و بدهی‌های خود را با نام شخص ثبت و زمان وصول تسویه کنید.",
                                    modifier = Modifier.padding(horizontal = 16.dp)
                                )
                            }
                        } else {
                            itemsIndexed(
                                items = debtFilteredList,
                                key = { _, tx -> "debt_${tx.id}" },
                                contentType = { _, _ -> "tx_row" }
                            ) { idx, tx ->
                                Column(modifier = Modifier.fillMaxWidth()) {
                                    TransactionRow(
                                        transaction = tx,
                                        category = tx.categoryId?.let { categoryMap[it] },
                                        account = accountMap[tx.accountId],
                                        toAccount = null,
                                        currencyUnit = state.currencyUnit,
                                        persianDigits = state.usePersianDigits,
                                        compactFlatMode = true,
                                        onClick = { onEditTransaction(tx) },
                                        onReceiptClick = onReceiptClick,
                                        onQuickSettle = if (!tx.isSettled) {
                                            { settlingTx = tx }
                                        } else null,
                                        onDelete = { onDeleteTransaction(tx) }
                                    )
                                    if (idx < debtFilteredList.lastIndex) {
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

                    else -> {
                        if (receiptTransactions.isEmpty()) {
                            item(key = "receipts_empty", contentType = "empty") {
                                EmptySectionCard(
                                    icon = Icons.Rounded.Receipt,
                                    title = "رسید عکسی ثبت نشده است",
                                    subtitle = "هنگام ثبت خرج می‌توانید از دوربین یا گالری عکس فاکتور را پیوست کنید.",
                                    modifier = Modifier.padding(horizontal = 16.dp)
                                )
                            }
                        } else {
                            itemsIndexed(
                                items = receiptTransactions,
                                key = { _, tx -> "rcp_${tx.id}" },
                                contentType = { _, _ -> "tx_row" }
                            ) { idx, tx ->
                                Column(modifier = Modifier.fillMaxWidth()) {
                                    TransactionRow(
                                        transaction = tx,
                                        category = tx.categoryId?.let { categoryMap[it] },
                                        account = accountMap[tx.accountId],
                                        toAccount = tx.toAccountId?.let { accountMap[it] },
                                        currencyUnit = state.currencyUnit,
                                        persianDigits = state.usePersianDigits,
                                        compactFlatMode = true,
                                        onClick = { onEditTransaction(tx) },
                                        onReceiptClick = onReceiptClick,
                                        onDelete = { onDeleteTransaction(tx) }
                                    )
                                    if (idx < receiptTransactions.lastIndex) {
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
private fun SoftActionTileBox(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalHesabPalette.current
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = palette.pastelLavender,
        modifier = modifier
            .height(64.dp)
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = palette.primaryAccent,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = palette.primaryAccent,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun EmptySectionCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    val palette = LocalHesabPalette.current
    BentoCard(
        containerColor = palette.background,
        cornerRadius = 18.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(palette.pastelLavender),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = palette.primaryAccent,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = palette.textPrimary
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = palette.textSecondary
            )
        }
    }
}
