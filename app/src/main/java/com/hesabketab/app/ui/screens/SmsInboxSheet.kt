package com.hesabketab.app.ui.screens

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Sms
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.hesabketab.app.data.model.TransactionType
import com.hesabketab.app.sms.ParsedBankSms
import com.hesabketab.app.ui.components.AnimatedWavePulseRing
import com.hesabketab.app.ui.components.BentoCard
import com.hesabketab.app.ui.components.bounceClick
import com.hesabketab.app.ui.theme.DebtOrange
import com.hesabketab.app.ui.theme.ExpenseRed
import com.hesabketab.app.ui.theme.IncomeGreen
import com.hesabketab.app.ui.theme.LocalHesabPalette
import com.hesabketab.app.ui.theme.ReceivableTeal
import com.hesabketab.app.ui.viewmodel.AccountingUiState
import com.hesabketab.app.util.Formatters
import com.hesabketab.app.util.JalaliDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SmsInboxSheet(
    state: AccountingUiState,
    onDismiss: () -> Unit,
    onPermissionResult: (Boolean) -> Unit,
    onRefreshSms: () -> Unit,
    onLoadSamples: () -> Unit,
    onParsePastedSms: (String) -> ParsedBankSms?,
    onImportSms: (sms: ParsedBankSms, type: TransactionType, accountId: Long, categoryId: Long?) -> Unit
) {
    val palette = LocalHesabPalette.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var showPasteBox by remember { mutableStateOf(false) }
    var pasteText by remember { mutableStateOf("") }
    var pasteError by remember { mutableStateOf<String?>(null) }
    var filterMode by remember { mutableStateOf(0) } // 0 = All, 1 = Unimported, 2 = Imported

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        val granted = result[Manifest.permission.READ_SMS] == true
        onPermissionResult(granted)
    }

    val filteredSms = remember(state.parsedSmsList, state.importedSmsKeys, filterMode) {
        state.parsedSmsList.filter { sms ->
            val imported = sms.sourceKey in state.importedSmsKeys
            when (filterMode) {
                1 -> !imported
                2 -> imported
                else -> true
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = palette.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.92f)
                .imePadding()
                .padding(horizontal = 16.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(palette.pastelAmber),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Sms,
                            contentDescription = null,
                            tint = palette.secondaryAccent
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "پیامک‌های بانکی هوشمند",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = palette.textPrimary
                        )
                        Text(
                            text = "استخراج خودکار مبلغ و ثبت با ۱ کلیک",
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.textSecondary
                        )
                    }
                }
                Row {
                    if (state.hasSmsPermission) {
                        IconButton(onClick = onRefreshSms) {
                            Icon(Icons.Rounded.Refresh, contentDescription = "بروزرسانی", tint = palette.primaryAccent)
                        }
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "بستن", tint = palette.textSecondary)
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Quick Actions Row (Permission + Paste + Samples)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (!state.hasSmsPermission) {
                    Button(
                        onClick = {
                            permissionLauncher.launch(
                                arrayOf(
                                    Manifest.permission.READ_SMS,
                                    Manifest.permission.RECEIVE_SMS
                                )
                            )
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = palette.primaryAccent)
                    ) {
                        Icon(Icons.Rounded.Sms, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("خواندن پیامک‌های گوشی")
                    }
                }
                OutlinedButton(
                    onClick = { showPasteBox = !showPasteBox },
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Rounded.ContentPaste, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("چسباندن متن پیامک")
                }
                OutlinedButton(
                    onClick = onLoadSamples,
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("تست پیامک نمونه")
                }
            }

            AnimatedVisibility(visible = showPasteBox) {
                BentoCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp),
                    containerColor = palette.surface
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = pasteText,
                            onValueChange = {
                                pasteText = it
                                pasteError = null
                            },
                            label = { Text("متن پیامک بانکی را اینجا بچسبانید...") },
                            minLines = 2,
                            maxLines = 4,
                            modifier = Modifier.fillMaxWidth()
                        )
                        if (pasteError != null) {
                            Text(
                                text = pasteError!!,
                                style = MaterialTheme.typography.labelMedium,
                                color = ExpenseRed
                            )
                        }
                        Button(
                            onClick = {
                                val res = onParsePastedSms(pasteText)
                                if (res != null) {
                                    pasteText = ""
                                    showPasteBox = false
                                } else {
                                    pasteError = "مبلغ بانکی معتبری در این متن پیدا نشد"
                                }
                            },
                            enabled = pasteText.isNotBlank(),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("تحلیل پیامک و افزودن به لیست")
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Filter Pills
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = filterMode == 0,
                    onClick = { filterMode = 0 },
                    label = { Text("همه (${Formatters.formatNumber(state.parsedSmsList.size.toLong(), state.usePersianDigits)})") }
                )
                FilterChip(
                    selected = filterMode == 1,
                    onClick = { filterMode = 1 },
                    label = { Text("جدید (${Formatters.formatNumber(state.unimportedSmsCount.toLong(), state.usePersianDigits)})") }
                )
                FilterChip(
                    selected = filterMode == 2,
                    onClick = { filterMode = 2 },
                    label = { Text("ثبت‌شده") }
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (state.isLoadingSms) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = palette.primaryAccent)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("در حال خواندن پیامک‌های بانکی...", color = palette.textSecondary)
                    }
                }
            } else if (filteredSms.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(16.dp)
                    ) {
                        AnimatedWavePulseRing {
                            Icon(
                                imageVector = Icons.Rounded.Sms,
                                contentDescription = null,
                                tint = palette.primaryAccent,
                                modifier = Modifier.size(34.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = if (state.hasSmsPermission) {
                                "پیامک بانکی جدیدی پیدا نشد"
                            } else {
                                "برای استخراج خودکار پیامک‌ها، دسترسی SMS را بدهید یا از «تست پیامک نمونه» استفاده کنید"
                            },
                            style = MaterialTheme.typography.bodyLarge,
                            color = palette.textSecondary
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentPadding = PaddingValues(bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(
                        items = filteredSms,
                        key = { it.sourceKey },
                        contentType = { "sms_item" }
                    ) { sms ->
                        val isImported = sms.sourceKey in state.importedSmsKeys
                        SmsBankItemCard(
                            sms = sms,
                            isImported = isImported,
                            state = state,
                            onImport = { chosenType, accId ->
                                val catId = state.categories.firstOrNull {
                                    it.type == if (chosenType == TransactionType.INCOME) TransactionType.INCOME else TransactionType.EXPENSE
                                }?.id
                                onImportSms(sms, chosenType, accId, catId)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SmsBankItemCard(
    sms: ParsedBankSms,
    isImported: Boolean,
    state: AccountingUiState,
    onImport: (TransactionType, Long) -> Unit
) {
    val palette = LocalHesabPalette.current
    val matchedAcc = sms.cardLast4?.let { last4 ->
        state.accounts.firstOrNull {
            Formatters.toEnglishDigits(it.account.cardLast4) == last4
        }?.account?.id
    } ?: state.accounts.firstOrNull()?.account?.id ?: 0L

    var selectedAccountId by remember(sms.sourceKey) { mutableLongStateOf(matchedAcc) }
    val jDate = JalaliDate.fromEpochMillis(sms.timestamp).formatFull(state.usePersianDigits)
    val accent = if (sms.suggestedType == TransactionType.INCOME) IncomeGreen else ExpenseRed

    BentoCard(
        containerColor = palette.surface,
        cornerRadius = 20.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = palette.pastelLavender
                    ) {
                        Text(
                            text = "بانک ${sms.bankName}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = palette.primaryAccent,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    if (!sms.cardLast4.isNullOrBlank()) {
                        Text(
                            text = "*${Formatters.toPersianDigits(sms.cardLast4)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = palette.textSecondary
                        )
                    }
                }
                Text(
                    text = jDate,
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.textSecondary
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = sms.suggestedTitle,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = palette.textPrimary
                    )
                    if (sms.isRialSource) {
                        val rialStr = Formatters.formatNumber(sms.rawAmountInUnit, state.usePersianDigits)
                        Text(
                            text = "متن پیامک: $rialStr ریال",
                            style = MaterialTheme.typography.labelMedium,
                            color = palette.textSecondary
                        )
                    }
                }
                Text(
                    text = Formatters.formatMoney(
                        sms.amountInToman,
                        state.currencyUnit,
                        state.usePersianDigits,
                        showSign = true
                    ),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = accent
                )
            }

            Text(
                text = sms.rawBody,
                style = MaterialTheme.typography.bodyMedium,
                color = palette.textSecondary,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(palette.surfaceElevated)
                    .padding(8.dp)
            )

            if (sms.remainingBalanceToman != null) {
                Text(
                    text = "مانده حساب: ${Formatters.formatMoney(sms.remainingBalanceToman, state.currencyUnit, state.usePersianDigits)}",
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.textSecondary
                )
            }

            if (isImported) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(IncomeGreen.copy(alpha = 0.14f))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = IncomeGreen,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "در لیست حساب‌های شما ثبت شد",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = IncomeGreen
                    )
                }
            } else {
                // Account quick selector
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    state.accounts.forEach { acc ->
                        val active = selectedAccountId == acc.account.id
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (active) palette.primaryAccent.copy(alpha = 0.18f) else palette.surfaceElevated,
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                if (active) palette.primaryAccent else Color.Transparent
                            ),
                            modifier = Modifier.bounceClick(0.94f) { selectedAccountId = acc.account.id }
                        ) {
                            Text(
                                text = acc.account.name,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (active) palette.primaryAccent else palette.textSecondary,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                // 4 Click-First Import Buttons: خرج | واریزی | طلب | بدهی
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    SmsActionPill(
                        label = "خرج",
                        color = ExpenseRed,
                        highlighted = sms.suggestedType == TransactionType.EXPENSE,
                        onClick = { onImport(TransactionType.EXPENSE, selectedAccountId) },
                        modifier = Modifier.weight(1f)
                    )
                    SmsActionPill(
                        label = "واریزی",
                        color = IncomeGreen,
                        highlighted = sms.suggestedType == TransactionType.INCOME,
                        onClick = { onImport(TransactionType.INCOME, selectedAccountId) },
                        modifier = Modifier.weight(1f)
                    )
                    SmsActionPill(
                        label = "طلب",
                        color = ReceivableTeal,
                        highlighted = false,
                        onClick = { onImport(TransactionType.RECEIVABLE, selectedAccountId) },
                        modifier = Modifier.weight(1f)
                    )
                    SmsActionPill(
                        label = "بدهی",
                        color = DebtOrange,
                        highlighted = false,
                        onClick = { onImport(TransactionType.DEBT, selectedAccountId) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun SmsActionPill(
    label: String,
    color: Color,
    highlighted: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (highlighted) color else color.copy(alpha = 0.14f))
            .border(
                width = if (highlighted) 0.dp else 1.dp,
                color = color.copy(alpha = 0.4f),
                shape = RoundedCornerShape(12.dp)
            )
            .bounceClick(0.92f, onClick = onClick)
            .padding(vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = if (highlighted) Color.White else color
        )
    }
}
