package com.hesabketab.app.ui.screens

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.hesabketab.app.data.model.AccountEntity
import com.hesabketab.app.data.model.BudgetEntity
import com.hesabketab.app.data.model.CategoryEntity
import com.hesabketab.app.data.model.CurrencyUnit
import com.hesabketab.app.data.model.TransactionType
import com.hesabketab.app.ui.components.BentoCard
import com.hesabketab.app.ui.components.IconMapper
import com.hesabketab.app.ui.components.MonthSelectorBar
import com.hesabketab.app.ui.components.StripedGradientProgressBar
import com.hesabketab.app.ui.components.bounceClick
import com.hesabketab.app.ui.theme.AppFontStyle
import com.hesabketab.app.ui.theme.AppThemeStyle
import com.hesabketab.app.ui.theme.LocalHesabPalette
import com.hesabketab.app.ui.viewmodel.AccountingUiState
import com.hesabketab.app.util.Formatters

@Composable
fun AccountsSettingsScreen(
    state: AccountingUiState,
    listState: LazyListState = rememberLazyListState(),
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onSaveAccount: (AccountEntity) -> Unit,
    onDeleteAccount: (AccountEntity) -> Unit,
    onSaveCategory: (CategoryEntity) -> Unit,
    onSaveBudget: (categoryId: Long, limitAmountToman: Long) -> Unit,
    onDeleteBudget: (BudgetEntity) -> Unit,
    onThemeStyleChange: (AppThemeStyle) -> Unit,
    onFontStyleChange: (AppFontStyle) -> Unit,
    onCurrencyChange: (CurrencyUnit) -> Unit,
    onPersianDigitsChange: (Boolean) -> Unit,
    onExportCsv: () -> Unit,
    onExportBackupJson: () -> Unit,
    onRestoreBackupJson: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalHesabPalette.current
    var subTab by remember { mutableIntStateOf(0) }

    var showAccountDialog by remember { mutableStateOf(false) }
    var editingAccount by remember { mutableStateOf<AccountEntity?>(null) }
    var showCategoryDialog by remember { mutableStateOf(false) }
    var showBudgetDialog by remember { mutableStateOf(false) }

    LazyColumn(
        state = listState,
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item(key = "header", contentType = "header") {
            Text(
                text = "حساب‌ها، بودجه و تنظیمات",
                style = MaterialTheme.typography.titleLarge,
                color = palette.textPrimary
            )
        }

        item(key = "subtabs", contentType = "subtabs") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(palette.surface)
                    .padding(5.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                listOf("حساب‌ها", "بودجه ماهانه", "ظاهر و بکاپ").forEachIndexed { idx, label ->
                    val active = subTab == idx
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(18.dp))
                            .background(if (active) palette.primaryAccent else Color.Transparent)
                            .bounceClick(0.95f) { subTab = idx }
                            .padding(vertical = 9.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (active) Color.White else palette.textSecondary
                        )
                    }
                }
            }
        }

        when (subTab) {
            0 -> {
                item(key = "acc_header", contentType = "section_header") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "حساب‌ها و کارت‌های بانکی",
                            style = MaterialTheme.typography.titleMedium,
                            color = palette.textPrimary
                        )
                        TextButton(onClick = {
                            editingAccount = null
                            showAccountDialog = true
                        }) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("حساب جدید")
                        }
                    }
                }

                items(state.accounts, key = { it.account.id }, contentType = { "acc_row" }) { item ->
                    val accColor = Color(item.account.colorHex)
                    BentoCard(
                        containerColor = palette.surface,
                        cornerRadius = 18.dp,
                        onClick = {
                            editingAccount = item.account
                            showAccountDialog = true
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(accColor.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = IconMapper.getIcon(item.account.iconName),
                                    contentDescription = null,
                                    tint = accColor
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.account.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = palette.textPrimary
                                )
                                if (item.account.cardLast4.isNotBlank()) {
                                    Text(
                                        text = "شماره کارت: **** ${Formatters.toPersianDigits(item.account.cardLast4)}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = palette.textSecondary
                                    )
                                }
                            }
                            Text(
                                text = Formatters.formatMoney(item.balance, state.currencyUnit, state.usePersianDigits),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = palette.textPrimary
                            )
                            if (state.accounts.size > 1) {
                                IconButton(onClick = { onDeleteAccount(item.account) }) {
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteOutline,
                                        contentDescription = "حذف حساب",
                                        tint = palette.textSecondary
                                    )
                                }
                            }
                        }
                    }
                }

                item(key = "add_cat_btn", contentType = "btn") {
                    OutlinedButton(
                        onClick = { showCategoryDialog = true },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("افزودن دسته‌بندی سفارشی")
                    }
                }
            }

            1 -> {
                item(key = "budget_month", contentType = "month_bar") {
                    MonthSelectorBar(
                        selectedMonth = state.selectedMonth,
                        persianDigits = state.usePersianDigits,
                        onPrevious = onPreviousMonth,
                        onNext = onNextMonth
                    )
                }

                item(key = "budget_add_btn", contentType = "btn") {
                    Button(
                        onClick = { showBudgetDialog = true },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("تعیین سقف بودجه برای دسته‌بندی")
                    }
                }

                if (state.budgetProgressList.isEmpty()) {
                    item(key = "budget_empty", contentType = "empty_card") {
                        BentoCard(
                            containerColor = palette.surface,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "بودجه‌ای برای این ماه تعریف نشده است",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = palette.textPrimary
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "برای دسته‌هایی مثل خوراک یا خرید سقف هزینه تعیین کنید تا مصرف کنترل شود.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = palette.textSecondary
                                )
                            }
                        }
                    }
                } else {
                    items(state.budgetProgressList, key = { it.budget.id }, contentType = { "budget_row" }) { item ->
                        val barColor = when {
                            item.progress >= 1f -> palette.expenseColor
                            item.progress >= 0.8f -> palette.debtColor
                            else -> palette.incomeColor
                        }
                        val remaining = item.budget.limitAmount - item.spent
                        val pct = (item.progress * 100).toInt()
                        val pctStr = if (state.usePersianDigits) Formatters.toPersianDigits("$pct%") else "$pct%"

                        BentoCard(
                            containerColor = palette.surface,
                            cornerRadius = 18.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(36.dp)
                                                .clip(CircleShape)
                                                .background(Color(item.category.colorHex).copy(alpha = 0.16f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = IconMapper.getIcon(item.category.iconName),
                                                contentDescription = null,
                                                tint = Color(item.category.colorHex),
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column {
                                            Text(
                                                text = item.category.name,
                                                style = MaterialTheme.typography.titleMedium,
                                                color = palette.textPrimary
                                            )
                                            Text(
                                                text = "مصرف: ${Formatters.formatMoney(item.spent, state.currencyUnit, state.usePersianDigits)} از ${Formatters.formatMoney(item.budget.limitAmount, state.currencyUnit, state.usePersianDigits)}",
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = palette.textSecondary
                                            )
                                        }
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = pctStr,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = barColor
                                        )
                                        IconButton(onClick = { onDeleteBudget(item.budget) }) {
                                            Icon(
                                                imageVector = Icons.Rounded.DeleteOutline,
                                                contentDescription = "حذف بودجه",
                                                tint = palette.textSecondary
                                            )
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                StripedGradientProgressBar(
                                    progress = item.progress,
                                    height = 10.dp,
                                    startColor = barColor,
                                    endColor = barColor.copy(alpha = 0.65f)
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = if (remaining >= 0) {
                                        "باقی‌مانده: ${Formatters.formatMoney(remaining, state.currencyUnit, state.usePersianDigits)}"
                                    } else {
                                        "فراتر از بودجه: ${Formatters.formatMoney(-remaining, state.currencyUnit, state.usePersianDigits)}"
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (remaining >= 0) palette.textSecondary else palette.expenseColor
                                )
                            }
                        }
                    }
                }
            }

            else -> {
                item(key = "appearance_card", contentType = "settings_card") {
                    BentoCard(
                        containerColor = palette.surface,
                        cornerRadius = 20.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Text(
                                text = "استایل بصری برنامه",
                                style = MaterialTheme.typography.titleMedium,
                                color = palette.textPrimary
                            )
                            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                                AppThemeStyle.entries.forEachIndexed { idx, style ->
                                    SegmentedButton(
                                        selected = state.themeStyle == style,
                                        onClick = { onThemeStyleChange(style) },
                                        shape = SegmentedButtonDefaults.itemShape(
                                            index = idx,
                                            count = AppThemeStyle.entries.size
                                        )
                                    ) {
                                        Text(style.labelFa)
                                    }
                                }
                            }

                            Text(
                                text = "فونت اختصاصی فارسی",
                                style = MaterialTheme.typography.titleMedium,
                                color = palette.textPrimary
                            )
                            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                                AppFontStyle.entries.forEachIndexed { idx, font ->
                                    SegmentedButton(
                                        selected = state.fontStyle == font,
                                        onClick = { onFontStyleChange(font) },
                                        shape = SegmentedButtonDefaults.itemShape(
                                            index = idx,
                                            count = AppFontStyle.entries.size
                                        )
                                    ) {
                                        Text(font.labelFa, maxLines = 1)
                                    }
                                }
                            }

                            Text(
                                text = "واحد پول نمایش",
                                style = MaterialTheme.typography.titleMedium,
                                color = palette.textPrimary
                            )
                            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                                CurrencyUnit.entries.forEachIndexed { idx, unit ->
                                    SegmentedButton(
                                        selected = state.currencyUnit == unit,
                                        onClick = { onCurrencyChange(unit) },
                                        shape = SegmentedButtonDefaults.itemShape(
                                            index = idx,
                                            count = CurrencyUnit.entries.size
                                        )
                                    ) {
                                        Text(unit.labelFa)
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "نمایش اعداد با ارقام فارسی (۱۲۳)",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = palette.textPrimary
                                )
                                Switch(
                                    checked = state.usePersianDigits,
                                    onCheckedChange = onPersianDigitsChange
                                )
                            }
                        }
                    }
                }

                item(key = "backup_card", contentType = "backup_card") {
                    BentoCard(
                        containerColor = palette.surface,
                        cornerRadius = 20.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "خروجی اکسل و پشتیبان‌گیری",
                                style = MaterialTheme.typography.titleMedium,
                                color = palette.textPrimary
                            )
                            Button(
                                onClick = onExportCsv,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Rounded.Download, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("خروجی اکسل (CSV) تراکنش‌ها")
                            }
                            OutlinedButton(
                                onClick = onExportBackupJson,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Rounded.Download, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("ذخیره فایل پشتیبان کامل (JSON)")
                            }
                            OutlinedButton(
                                onClick = onRestoreBackupJson,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Rounded.Upload, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("بازیابی از فایل پشتیبان (JSON)")
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAccountDialog) {
        AccountEditorDialog(
            existing = editingAccount,
            currencyUnit = state.currencyUnit,
            onDismiss = { showAccountDialog = false },
            onSave = {
                onSaveAccount(it)
                showAccountDialog = false
            }
        )
    }

    if (showCategoryDialog) {
        CategoryCreatorDialog(
            onDismiss = { showCategoryDialog = false },
            onSave = {
                onSaveCategory(it)
                showCategoryDialog = false
            }
        )
    }

    if (showBudgetDialog) {
        val expenseCats = state.categories.filter { it.type == TransactionType.EXPENSE }
        var selectedCatId by remember { mutableLongStateOf(expenseCats.firstOrNull()?.id ?: 0L) }
        var limitText by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showBudgetDialog = false },
            containerColor = palette.surface,
            title = { Text("تنظیم بودجه ماهانه") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("دسته‌بندی هزینه:", style = MaterialTheme.typography.bodyMedium)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        expenseCats.forEach { cat ->
                            FilterChip(
                                selected = selectedCatId == cat.id,
                                onClick = { selectedCatId = cat.id },
                                label = { Text(cat.name) }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = limitText,
                        onValueChange = { input ->
                            val cleaned = Formatters.toEnglishDigits(input).filter { it.isDigit() }
                            if (cleaned.length <= 14) limitText = cleaned
                        },
                        label = { Text("سقف مبلغ (${state.currencyUnit.labelFa})") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                val parsed = Formatters.parseAmount(limitText) ?: 0L
                val amountInToman = parsed / state.currencyUnit.multiplier
                TextButton(
                    enabled = selectedCatId != 0L && amountInToman > 0L,
                    onClick = {
                        onSaveBudget(selectedCatId, amountInToman)
                        showBudgetDialog = false
                    }
                ) { Text("ذخیره") }
            },
            dismissButton = {
                TextButton(onClick = { showBudgetDialog = false }) { Text("انصراف") }
            }
        )
    }
}

@Composable
private fun AccountEditorDialog(
    existing: AccountEntity?,
    currencyUnit: CurrencyUnit,
    onDismiss: () -> Unit,
    onSave: (AccountEntity) -> Unit
) {
    val palette = LocalHesabPalette.current
    var name by remember { mutableStateOf(existing?.name ?: "") }
    var cardLast4 by remember { mutableStateOf(existing?.cardLast4 ?: "") }
    var initialText by remember {
        mutableStateOf(existing?.let { (it.initialBalance * currencyUnit.multiplier).toString() } ?: "0")
    }
    val colors = listOf(0xFF7C3AED, 0xFFF59E0B, 0xFF10B981, 0xFFFF5C35, 0xFF3B82F6)
    var selectedColor by remember { mutableLongStateOf(existing?.colorHex ?: colors.first()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.surface,
        title = { Text(if (existing == null) "افزودن حساب جدید" else "ویرایش حساب") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("نام حساب (مثلاً کارت ملت)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = cardLast4,
                    onValueChange = { if (it.length <= 4) cardLast4 = it },
                    label = { Text("۴ رقم آخر کارت (برای تشخیص پیامک)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = initialText,
                    onValueChange = { input ->
                        val cleaned = Formatters.toEnglishDigits(input).filter { it.isDigit() }
                        if (cleaned.length <= 14) initialText = cleaned
                    },
                    label = { Text("موجودی اولیه (${currencyUnit.labelFa})") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    colors.forEach { c ->
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(Color(c))
                                .clickable { selectedColor = c }
                        ) {
                            if (selectedColor == c) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.Center)
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(Color.White)
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            val initAmount = (Formatters.parseAmount(initialText) ?: 0L) / currencyUnit.multiplier
            TextButton(
                enabled = name.isNotBlank(),
                onClick = {
                    onSave(
                        AccountEntity(
                            id = existing?.id ?: 0L,
                            name = name.trim(),
                            cardLast4 = cardLast4.trim(),
                            initialBalance = initAmount,
                            colorHex = selectedColor,
                            iconName = if (cardLast4.isNotBlank()) "credit_card" else "wallet",
                            createdAt = existing?.createdAt ?: System.currentTimeMillis()
                        )
                    )
                }
            ) {
                Text("ذخیره")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("انصراف") }
        }
    )
}

@Composable
private fun CategoryCreatorDialog(
    onDismiss: () -> Unit,
    onSave: (CategoryEntity) -> Unit
) {
    val palette = LocalHesabPalette.current
    var name by remember { mutableStateOf("") }
    var type by remember { mutableStateOf(TransactionType.EXPENSE) }
    val colors = listOf(0xFFFF5C35, 0xFF10B981, 0xFF3B82F6, 0xFF8B5CF6, 0xFFF59E0B, 0xFFEC4899)
    var selectedColor by remember { mutableLongStateOf(colors.first()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.surface,
        title = { Text("دسته‌بندی جدید") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    listOf(TransactionType.EXPENSE, TransactionType.INCOME).forEachIndexed { idx, t ->
                        SegmentedButton(
                            selected = type == t,
                            onClick = { type = t },
                            shape = SegmentedButtonDefaults.itemShape(index = idx, count = 2)
                        ) {
                            Text(t.labelFa)
                        }
                    }
                }
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("نام دسته‌بندی") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    colors.forEach { c ->
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(Color(c))
                                .clickable { selectedColor = c }
                        ) {
                            if (selectedColor == c) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.Center)
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(Color.White)
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = name.isNotBlank(),
                onClick = {
                    onSave(
                        CategoryEntity(
                            name = name.trim(),
                            type = type,
                            iconName = if (type == TransactionType.EXPENSE) "shopping_bag" else "payments",
                            colorHex = selectedColor,
                            isDefault = false
                        )
                    )
                }
            ) { Text("افزودن") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("انصراف") }
        }
    )
}
