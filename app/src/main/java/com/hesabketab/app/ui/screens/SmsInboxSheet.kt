package com.hesabketab.app.ui.screens

import android.Manifest
import android.content.Intent
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.rounded.NotificationsActive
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.hesabketab.app.data.model.TransactionType
import com.hesabketab.app.sms.ParsedBankSms
import com.hesabketab.app.ui.components.BentoCard
import com.hesabketab.app.ui.theme.LocalHesabPalette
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
    onDismissBankSms: (String) -> Unit,
    onImportEvent: (
        sms: ParsedBankSms,
        type: TransactionType,
        accountId: Long,
        categoryId: Long?,
        customTitle: String,
        personName: String
    ) -> Unit
) {
    val palette = LocalHesabPalette.current
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var showPasteBox by remember { mutableStateOf(false) }
    var pasteText by remember { mutableStateOf("") }
    var pasteError by remember { mutableStateOf<String?>(null) }
    var filterMode by remember { mutableIntStateOf(1) } // 1 = جدید (Default to pending actions), 0 = همه, 2 = ثبت‌شده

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
                            text = "پیامک‌ها و اعلان‌های بانکی",
                            style = MaterialTheme.typography.titleLarge,
                            color = palette.textPrimary
                        )
                        Text(
                            text = "فیلتر خودکار با مانده حساب • تعیین خرج / طلب / واریزی",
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
                        Text("دسترسی پیامک")
                    }
                }
                if (!state.hasNotificationAccess) {
                    OutlinedButton(
                        onClick = {
                            try {
                                context.startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
                            } catch (_: Exception) {
                            }
                        },
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Rounded.NotificationsActive, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("دسترسی نوتیفیکیشن")
                    }
                }
                OutlinedButton(
                    onClick = { showPasteBox = !showPasteBox },
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Rounded.ContentPaste, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("چسباندن متن")
                }
                OutlinedButton(
                    onClick = onLoadSamples,
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("تست نمونه")
                }
            }

            if (showPasteBox) {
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
                                color = palette.expenseColor
                            )
                        }
                        Button(
                            onClick = {
                                val res = onParsePastedSms(pasteText)
                                if (res != null) {
                                    pasteText = ""
                                    showPasteBox = false
                                    filterMode = 1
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

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = filterMode == 1,
                    onClick = { filterMode = 1 },
                    label = { Text("در انتظار تعیین (${Formatters.formatNumber(state.unimportedSmsCount.toLong(), state.usePersianDigits)})") }
                )
                FilterChip(
                    selected = filterMode == 0,
                    onClick = { filterMode = 0 },
                    label = { Text("همه (${Formatters.formatNumber(state.parsedSmsList.size.toLong(), state.usePersianDigits)})") }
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
                        Text("در حال بررسی پیامک‌های بانکی...", color = palette.textSecondary)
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
                        modifier = Modifier.padding(20.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(palette.pastelLavender),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Sms,
                                contentDescription = null,
                                tint = palette.primaryAccent,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = if (state.hasSmsPermission) {
                                "پیامک یا اعلان بانکی جدیدی در انتظار تعیین نیست"
                            } else {
                                "برای خواندن خودکار، دسترسی پیامک یا نوتیفیکیشن را فعال کنید"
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
                    contentPadding = PaddingValues(bottom = 28.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(
                        items = filteredSms,
                        key = { it.sourceKey },
                        contentType = { "sms_item" }
                    ) { sms ->
                        val isImported = sms.sourceKey in state.importedSmsKeys
                        SmsBankActionCard(
                            sms = sms,
                            isImported = isImported,
                            state = state,
                            onDismissItem = { onDismissBankSms(sms.sourceKey) },
                            onConfirmImport = { type, accId, catId, customTitle, personName ->
                                onImportEvent(sms, type, accId, catId, customTitle, personName)
                            }
                        )
                    }
                }
            }
        }
    }
}

private enum class SmsActionStep {
    NONE, EXPENSE, RECEIVABLE, INCOME
}

@Composable
private fun SmsBankActionCard(
    sms: ParsedBankSms,
    isImported: Boolean,
    state: AccountingUiState,
    onDismissItem: () -> Unit,
    onConfirmImport: (
        type: TransactionType,
        accountId: Long,
        categoryId: Long?,
        customTitle: String,
        personName: String
    ) -> Unit
) {
    val palette = LocalHesabPalette.current
    val matchedAcc = remember(sms.cardLast4, state.accounts) {
        sms.cardLast4?.let { last4 ->
            state.accounts.firstOrNull {
                Formatters.toEnglishDigits(it.account.cardLast4) == last4
            }?.account?.id
        } ?: state.accounts.firstOrNull()?.account?.id ?: 0L
    }

    var selectedAccountId by remember(sms.sourceKey) { mutableLongStateOf(matchedAcc) }
    var activeStep by remember(sms.sourceKey) { mutableStateOf(SmsActionStep.NONE) }

    val expenseCategories = remember(state.categories) {
        state.categories.filter { it.type == TransactionType.EXPENSE }
    }
    var selectedExpCatId by remember(sms.sourceKey) {
        mutableStateOf(expenseCategories.firstOrNull()?.id)
    }
    var personName by remember(sms.sourceKey) { mutableStateOf("") }
    var incomeReason by remember(sms.sourceKey) { mutableStateOf("") }

    val jDate = remember(sms.timestamp, state.usePersianDigits) {
        JalaliDate.fromEpochMillis(sms.timestamp).formatFull(state.usePersianDigits)
    }
    val accent = if (sms.suggestedType == TransactionType.INCOME) palette.incomeColor else palette.expenseColor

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
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = palette.surfaceElevated
                    ) {
                        Text(
                            text = sms.sourceChannel,
                            style = MaterialTheme.typography.labelMedium,
                            color = palette.textSecondary,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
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
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = jDate,
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.textSecondary
                    )
                    if (!isImported) {
                        Spacer(modifier = Modifier.width(4.dp))
                        IconButton(onClick = onDismissItem, modifier = Modifier.size(24.dp)) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "نادیده گرفتن",
                                tint = palette.textSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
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
                        color = palette.textPrimary
                    )
                    if (sms.isRialSource) {
                        val rialStr = Formatters.formatNumber(sms.rawAmountInUnit, state.usePersianDigits)
                        Text(
                            text = "متن اصلی: $rialStr ریال",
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
                    fontWeight = FontWeight.SemiBold,
                    color = palette.textSecondary
                )
            }

            if (isImported) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(palette.incomeColor.copy(alpha = 0.14f))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = palette.incomeColor,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "در لیست اصلی ثبت و محاسبه شد",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = palette.incomeColor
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
                            color = if (active) palette.primaryAccent.copy(alpha = 0.16f) else palette.surfaceElevated,
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                if (active) palette.primaryAccent else Color.Transparent
                            ),
                            modifier = Modifier.clickable { selectedAccountId = acc.account.id }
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

                // Exact 3 Requested Action Buttons: خرج خودم | طلب از شخص | واریزی (مورد)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    SmsChoicePill(
                        label = "خرج خودم",
                        color = palette.expenseColor,
                        selected = activeStep == SmsActionStep.EXPENSE || (activeStep == SmsActionStep.NONE && sms.suggestedType == TransactionType.EXPENSE),
                        onClick = {
                            activeStep = if (activeStep == SmsActionStep.EXPENSE) SmsActionStep.NONE else SmsActionStep.EXPENSE
                        },
                        modifier = Modifier.weight(1f)
                    )
                    SmsChoicePill(
                        label = "طلب از شخص",
                        color = palette.receivableColor,
                        selected = activeStep == SmsActionStep.RECEIVABLE,
                        onClick = {
                            activeStep = if (activeStep == SmsActionStep.RECEIVABLE) SmsActionStep.NONE else SmsActionStep.RECEIVABLE
                        },
                        modifier = Modifier.weight(1f)
                    )
                    SmsChoicePill(
                        label = "واریزی / حقوق",
                        color = palette.incomeColor,
                        selected = activeStep == SmsActionStep.INCOME || (activeStep == SmsActionStep.NONE && sms.suggestedType == TransactionType.INCOME),
                        onClick = {
                            activeStep = if (activeStep == SmsActionStep.INCOME) SmsActionStep.NONE else SmsActionStep.INCOME
                        },
                        modifier = Modifier.weight(1f)
                    )
                }

                // Inline Click-First Sub-panels for whichever action user picked
                when (activeStep) {
                    SmsActionStep.EXPENSE -> {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(palette.surfaceElevated)
                                .padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "دسته‌بندی خرج را انتخاب کنید:",
                                style = MaterialTheme.typography.labelMedium,
                                color = palette.textSecondary
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                expenseCategories.forEach { cat ->
                                    FilterChip(
                                        selected = selectedExpCatId == cat.id,
                                        onClick = { selectedExpCatId = cat.id },
                                        label = { Text(cat.name) }
                                    )
                                }
                            }
                            Button(
                                onClick = {
                                    val catName = expenseCategories.firstOrNull { it.id == selectedExpCatId }?.name.orEmpty()
                                    onConfirmImport(
                                        TransactionType.EXPENSE,
                                        selectedAccountId,
                                        selectedExpCatId,
                                        catName.ifBlank { sms.suggestedTitle },
                                        ""
                                    )
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = palette.expenseColor),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("ثبت به عنوان خرج خودم ✓", color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    SmsActionStep.RECEIVABLE -> {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(palette.surfaceElevated)
                                .padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "این پرداختی بابت طلب از چه کسی بوده؟",
                                style = MaterialTheme.typography.labelMedium,
                                color = palette.textSecondary
                            )
                            if (state.knownPersonNames.isNotEmpty()) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    state.knownPersonNames.take(8).forEach { name ->
                                        FilterChip(
                                            selected = personName == name,
                                            onClick = { personName = name },
                                            label = { Text(name) }
                                        )
                                    }
                                }
                            }
                            OutlinedTextField(
                                value = personName,
                                onValueChange = { personName = it },
                                label = { Text("نام شخص بدهکار (مثلاً علی)") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Button(
                                onClick = {
                                    onConfirmImport(
                                        TransactionType.RECEIVABLE,
                                        selectedAccountId,
                                        null,
                                        "طلب از ${personName.trim()}",
                                        personName.trim()
                                    )
                                },
                                enabled = personName.isNotBlank(),
                                colors = ButtonDefaults.buttonColors(containerColor = palette.receivableColor),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("ثبت به عنوان طلب ✓", color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    SmsActionStep.INCOME -> {
                        val presets = listOf("حقوق ماهانه", "پروژه و کار", "فروش", "تسویه طلب", "سود بانکی", "هدیه")
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(palette.surfaceElevated)
                                .padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "این واریزی بابت چه موردی است؟",
                                style = MaterialTheme.typography.labelMedium,
                                color = palette.textSecondary
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                presets.forEach { reason ->
                                    FilterChip(
                                        selected = incomeReason == reason,
                                        onClick = { incomeReason = reason },
                                        label = { Text(reason) }
                                    )
                                }
                            }
                            OutlinedTextField(
                                value = incomeReason,
                                onValueChange = { incomeReason = it },
                                label = { Text("بابت چه موردی؟ (مثلاً حقوق شرکت، فروش کالا...)") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Button(
                                onClick = {
                                    val incCatId = state.categories.firstOrNull { it.type == TransactionType.INCOME }?.id
                                    onConfirmImport(
                                        TransactionType.INCOME,
                                        selectedAccountId,
                                        incCatId,
                                        incomeReason.ifBlank { sms.suggestedTitle },
                                        ""
                                    )
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = palette.incomeColor),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("ثبت واریزی در لیست ✓", color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    SmsActionStep.NONE -> Unit
                }
            }
        }
    }
}

@Composable
private fun SmsChoicePill(
    label: String,
    color: Color,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) color else color.copy(alpha = 0.13f))
            .border(
                width = if (selected) 0.dp else 1.dp,
                color = color.copy(alpha = 0.42f),
                shape = RoundedCornerShape(12.dp)
            )
            .clickable(onClick = onClick)
            .padding(vertical = 9.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = if (selected) Color.White else color,
            maxLines = 1
        )
    }
}
