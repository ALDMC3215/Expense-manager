package com.hesabketab.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Sms
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.hesabketab.app.data.model.TransactionEntity
import com.hesabketab.app.data.model.TransactionType
import com.hesabketab.app.ui.components.BentoCard
import com.hesabketab.app.ui.components.MonthSelectorBar
import com.hesabketab.app.ui.components.TransactionRow
import com.hesabketab.app.ui.components.bounceClick
import com.hesabketab.app.ui.theme.LocalHesabPalette
import com.hesabketab.app.ui.viewmodel.AccountingUiState
import com.hesabketab.app.util.Formatters

@Composable
fun TransactionsScreen(
    state: AccountingUiState,
    listState: LazyListState = rememberLazyListState(),
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onSearchChange: (String) -> Unit,
    onFilterTypeChange: (TransactionType?) -> Unit,
    onOpenSmsInbox: () -> Unit,
    onEditTransaction: (TransactionEntity) -> Unit,
    onDeleteTransaction: (TransactionEntity) -> Unit,
    onReceiptClick: (String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalHesabPalette.current
    val accountMap = remember(state.accounts) { state.accounts.associate { it.account.id to it.account } }
    val categoryMap = remember(state.categories) { state.categories.associateBy { it.id } }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .padding(top = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "فهرست تراکنش‌ها",
                style = MaterialTheme.typography.titleLarge,
                color = palette.textPrimary
            )
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = palette.pastelAmber,
                modifier = Modifier.bounceClick(0.93f, onClick = onOpenSmsInbox)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Sms,
                        contentDescription = null,
                        tint = palette.secondaryAccent,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    val smsLabel = if (state.unimportedSmsCount > 0) {
                        val c = if (state.usePersianDigits) Formatters.toPersianDigits(state.unimportedSmsCount.toString()) else state.unimportedSmsCount.toString()
                        "پیامک‌ها ($c)"
                    } else "پیامک بانکی"
                    Text(
                        text = smsLabel,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = palette.textPrimary
                    )
                }
            }
        }

        MonthSelectorBar(
            selectedMonth = state.selectedMonth,
            persianDigits = state.usePersianDigits,
            onPrevious = onPreviousMonth,
            onNext = onNextMonth
        )

        OutlinedTextField(
            value = state.searchQuery,
            onValueChange = onSearchChange,
            placeholder = { Text("جستجو در عنوان، شخص، بانک یا دسته‌بندی...") },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
            trailingIcon = {
                if (state.searchQuery.isNotEmpty()) {
                    IconButton(onClick = { onSearchChange("") }) {
                        Icon(Icons.Rounded.Close, contentDescription = "پاک کردن")
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier.fillMaxWidth()
        )

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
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

        if (state.monthlyTransactions.isEmpty()) {
            BentoCard(
                containerColor = palette.surface,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "تراکنشی در این فیلتر یافت نشد",
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.textSecondary
                    )
                }
            }
        } else {
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 110.dp),
                verticalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                items(
                    items = state.monthlyTransactions,
                    key = { it.id },
                    contentType = { "tx_row" }
                ) { tx ->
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
