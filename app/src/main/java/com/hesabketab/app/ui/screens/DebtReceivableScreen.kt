package com.hesabketab.app.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Handshake
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import com.hesabketab.app.ui.components.BentoCard
import com.hesabketab.app.ui.components.TransactionRow
import com.hesabketab.app.ui.theme.LocalHesabPalette
import com.hesabketab.app.ui.viewmodel.AccountingUiState
import com.hesabketab.app.util.Formatters

@Composable
fun DebtReceivableScreen(
    state: AccountingUiState,
    listState: LazyListState = rememberLazyListState(),
    onAddReceivable: () -> Unit,
    onAddDebt: () -> Unit,
    onEditTransaction: (TransactionEntity) -> Unit,
    onDeleteTransaction: (TransactionEntity) -> Unit,
    onSettle: (tx: TransactionEntity, accountId: Long?, recordCashFlow: Boolean) -> Unit,
    onReceiptClick: (String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalHesabPalette.current
    val accountMap = remember(state.accounts) { state.accounts.associate { it.account.id to it.account } }
    val categoryMap = remember(state.categories) { state.categories.associateBy { it.id } }

    var statusFilter by remember { mutableIntStateOf(0) }
    var settlingTx by remember { mutableStateOf<TransactionEntity?>(null) }

    val filtered = remember(state.debtAndReceivableTransactions, statusFilter) {
        state.debtAndReceivableTransactions.filter { tx ->
            when (statusFilter) {
                0 -> !tx.isSettled
                1 -> tx.isSettled
                else -> true
            }
        }
    }

    LazyColumn(
        state = listState,
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item(key = "header", contentType = "header") {
            Text(
                text = "طلب و بدهی‌ها",
                style = MaterialTheme.typography.titleLarge,
                color = palette.textPrimary
            )
        }

        item(key = "summary_cards", contentType = "summary") {
            Row(
                modifier = Modifier.fillMaxWidth(),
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

        item(key = "actions", contentType = "actions") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onAddReceivable,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = palette.receivableColor),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("ثبت طلب", fontWeight = FontWeight.Bold, color = Color.White)
                }
                Button(
                    onClick = onAddDebt,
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

        item(key = "filters", contentType = "filters") {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = statusFilter == 0,
                    onClick = { statusFilter = 0 },
                    label = { Text("در جریان (باز)") }
                )
                FilterChip(
                    selected = statusFilter == 1,
                    onClick = { statusFilter = 1 },
                    label = { Text("تسویه‌شده") }
                )
                FilterChip(
                    selected = statusFilter == 2,
                    onClick = { statusFilter = 2 },
                    label = { Text("همه") }
                )
            }
        }

        if (filtered.isEmpty()) {
            item(key = "empty_debt", contentType = "empty_card") {
                BentoCard(
                    containerColor = palette.surface,
                    modifier = Modifier.fillMaxWidth()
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
                                imageVector = Icons.Rounded.Handshake,
                                contentDescription = null,
                                tint = palette.primaryAccent,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "موردی در این بخش ثبت نشده است",
                            style = MaterialTheme.typography.titleMedium,
                            color = palette.textPrimary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "طلب‌ها و بدهی‌های خود را با یک کلیک ثبت و زمان تسویه علامت بزنید.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.textSecondary
                        )
                    }
                }
            }
        } else {
            items(
                items = filtered,
                key = { it.id },
                contentType = { "tx_row" }
            ) { tx ->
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
