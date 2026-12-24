package com.hesabketab.app.ui.screens

import android.content.Intent
import android.provider.Settings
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.Brightness4
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.CurrencyExchange
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material.icons.rounded.Numbers
import androidx.compose.material.icons.rounded.PersonOutline
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Sms
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.hesabketab.app.data.model.AccountEntity
import com.hesabketab.app.data.model.BudgetEntity
import com.hesabketab.app.data.model.CategoryEntity
import com.hesabketab.app.data.model.CurrencyUnit
import com.hesabketab.app.data.model.TransactionType
import com.hesabketab.app.ui.components.BentoCard
import com.hesabketab.app.ui.components.IconMapper
import com.hesabketab.app.ui.components.MonthSelectorBar
import com.hesabketab.app.ui.components.PersonMonogramAvatar
import com.hesabketab.app.ui.components.SheetDragHandle
import com.hesabketab.app.ui.components.StripedGradientProgressBar
import com.hesabketab.app.ui.theme.AppThemeStyle
import com.hesabketab.app.ui.theme.LocalHesabPalette
import com.hesabketab.app.ui.viewmodel.AccountingUiState
import com.hesabketab.app.util.Formatters

@Composable
fun AccountsSettingsScreen(
    state: AccountingUiState,
    listState: LazyListState = rememberLazyListState(),
    onOpenSmsInbox: () -> Unit,
    onEditUserName: (String) -> Unit,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onSaveAccount: (AccountEntity) -> Unit,
    onDeleteAccount: (AccountEntity) -> Unit,
    onSaveCategory: (CategoryEntity) -> Unit,
    onSaveBudget: (categoryId: Long, limitAmountToman: Long) -> Unit,
    onDeleteBudget: (BudgetEntity) -> Unit,
    onThemeStyleChange: (AppThemeStyle) -> Unit,
    onCurrencyChange: (CurrencyUnit) -> Unit,
    onPersianDigitsChange: (Boolean) -> Unit,
    onExportCsv: () -> Unit,
    onExportBackupJson: () -> Unit,
    onRestoreBackupJson: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalHesabPalette.current
    val context = LocalContext.current
    var subTab by remember { mutableIntStateOf(0) } // 0 = تنظیمات, 1 = حساب‌ها, 2 = بودجه

    var showRenameDialog by remember { mutableStateOf(false) }
    var showAccountDialog by remember { mutableStateOf(false) }
    var editingAccount by remember { mutableStateOf<AccountEntity?>(null) }
    var showCategoryDialog by remember { mutableStateOf(false) }
    var showBudgetDialog by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(palette.background)
            .statusBarsPadding()
    ) {
        // 1. BluBank Image 2 Profile Hero Area
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(palette.surfaceElevated)
                    .clickable(onClick = onOpenSmsInbox),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.NotificationsNone,
                    contentDescription = "صندوق پیامک بانکی",
                    tint = palette.primaryAccent,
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

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            PersonMonogramAvatar(
                name = state.userName,
                size = 64.dp,
                isPrimaryStyle = true,
                onClick = { showRenameDialog = true }
            )
            Spacer(modifier = Modifier.height(10.dp))
            Surface(
                shape = CircleShape,
                color = palette.surface,
                shadowElevation = if (palette.isDark) 0.dp else 2.dp,
                modifier = Modifier.clickable { showRenameDialog = true }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = state.userName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = palette.primaryAccent
                    )
                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowDown,
                        contentDescription = "تغییر نام",
                        tint = palette.primaryAccent,
                        modifier = Modifier.size(17.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "حساب شخصی • ${Formatters.formatMoney(state.totalBalance, state.currencyUnit, state.usePersianDigits)}",
                style = MaterialTheme.typography.bodyMedium,
                color = palette.textSecondary
            )
        }

        // 2. White Rising Sheet (Exact BluBank Image 2 Setting Sheet)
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
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item(key = "handle", contentType = "handle") {
                    SheetDragHandle()
                }

                // Segmented Sub-tabs
                item(key = "subtabs", contentType = "subtabs") {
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
                            listOf("تنظیمات", "حساب‌ها و دسته‌ها", "بودجه ماهانه").forEachIndexed { idx, label ->
                                val active = subTab == idx
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(11.dp))
                                        .background(if (active) palette.primaryAccent else Color.Transparent)
                                        .clickable { subTab = idx }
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

                when (subTab) {
                    0 -> {
                        // BluBank Image 2 Purple Gradient Feature Banner
                        item(key = "sms_promo_banner", contentType = "banner") {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp)
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(
                                        Brush.linearGradient(listOf(palette.heroPurpleStart, palette.heroPurpleEnd))
                                    )
                                    .clickable(onClick = onOpenSmsInbox)
                                    .padding(16.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "پایش هوشمند پیامک و اعلان بانکی",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Color.White
                                        )
                                        Spacer(modifier = Modifier.height(3.dp))
                                        Text(
                                            text = if (state.unimportedSmsCount > 0) {
                                                "${Formatters.toPersianDigits(state.unimportedSmsCount.toString())} پیامک بانکی آماده ثبت کلیک‌محور"
                                            } else {
                                                "بررسی خودکار پیامک‌های دارای مانده حساب"
                                            },
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = Color.White.copy(alpha = 0.90f)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(CircleShape)
                                            .background(Color.White.copy(alpha = 0.22f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Sms,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                        }

                        item(key = "settings_title", contentType = "title") {
                            Text(
                                text = "تنظیمات",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = palette.textPrimary,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp)
                            )
                        }

                        // BluBank Circular Icon Settings Rows
                        item(key = "settings_rows", contentType = "settings") {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                SettingCircleRow(
                                    icon = Icons.Rounded.PersonOutline,
                                    circleColor = palette.primaryAccent,
                                    title = "جزییات پروفایل و نام نمایشی",
                                    subtitle = "نام فعلی: ${state.userName}",
                                    onClick = { showRenameDialog = true }
                                )
                                SettingCircleRow(
                                    icon = Icons.Rounded.NotificationsActive,
                                    circleColor = if (state.hasNotificationAccess) palette.incomeColor else palette.debtColor,
                                    title = "اطلاع‌رسانی و شنود نوتیفیکیشن",
                                    subtitle = if (state.hasNotificationAccess) "فعال (تشخیص خودکار پیامک و اعلان)" else "غیرفعال — برای فعال‌سازی ضربه بزنید",
                                    onClick = {
                                        try {
                                            context.startActivity(
                                                Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                            )
                                        } catch (_: Exception) {
                                        }
                                    }
                                )
                                SettingCircleSwitchRow(
                                    icon = Icons.Rounded.Brightness4,
                                    circleColor = palette.transferColor,
                                    title = "حالت روز و شب (دارک‌مود)",
                                    subtitle = state.themeStyle.labelFa,
                                    checked = state.themeStyle == AppThemeStyle.DARK_BENTO,
                                    onCheckedChange = { dark ->
                                        onThemeStyleChange(if (dark) AppThemeStyle.DARK_BENTO else AppThemeStyle.SOFT_PASTEL)
                                    }
                                )
                                SettingCircleRow(
                                    icon = Icons.Rounded.CurrencyExchange,
                                    circleColor = palette.secondaryAccent,
                                    title = "واحد پول نمایش",
                                    subtitle = "فعال: ${state.currencyUnit.labelFa} (برای تغییر به ${if (state.currencyUnit == CurrencyUnit.TOMAN) "ریال" else "تومان"} لمس کنید)",
                                    onClick = {
                                        onCurrencyChange(
                                            if (state.currencyUnit == CurrencyUnit.TOMAN) CurrencyUnit.RIAL else CurrencyUnit.TOMAN
                                        )
                                    }
                                )
                                SettingCircleSwitchRow(
                                    icon = Icons.Rounded.Numbers,
                                    circleColor = palette.receivableColor,
                                    title = "نمایش اعداد فارسی (۱۲۳)",
                                    subtitle = if (state.usePersianDigits) "اعداد فارسی فعال است" else "اعداد انگلیسی فعال است",
                                    checked = state.usePersianDigits,
                                    onCheckedChange = onPersianDigitsChange
                                )
                                HorizontalDivider(
                                    thickness = 0.7.dp,
                                    color = palette.cardBorder,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                                )
                                SettingCircleRow(
                                    icon = Icons.Rounded.Download,
                                    circleColor = palette.incomeColor,
                                    title = "خروجی اکسل (CSV) تراکنش‌ها",
                                    subtitle = "ذخیره فایل جدول تراکنش‌ها در گوشی",
                                    onClick = onExportCsv
                                )
                                SettingCircleRow(
                                    icon = Icons.Rounded.Backup,
                                    circleColor = palette.primaryAccent,
                                    title = "ذخیره فایل پشتیبان کامل (JSON)",
                                    subtitle = "بکاپ تمام حساب‌ها و تراکنش‌ها",
                                    onClick = onExportBackupJson
                                )
                                SettingCircleRow(
                                    icon = Icons.Rounded.Restore,
                                    circleColor = palette.debtColor,
                                    title = "بازیابی از فایل پشتیبان (JSON)",
                                    subtitle = "بازگردانی اطلاعات ذخیره‌شده قبلی",
                                    onClick = onRestoreBackupJson
                                )
                            }
                        }
                    }

                    1 -> {
                        item(key = "acc_header", contentType = "section_header") {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp),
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
                                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(17.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("حساب جدید")
                                }
                            }
                        }

                        items(state.accounts, key = { it.account.id }, contentType = { "acc_row" }) { item ->
                            val accColor = Color(item.account.colorHex)
                            BentoCard(
                                containerColor = palette.background,
                                cornerRadius = 16.dp,
                                onClick = {
                                    editingAccount = item.account
                                    showAccountDialog = true
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(13.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(CircleShape)
                                            .background(accColor.copy(alpha = 0.16f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = IconMapper.getIcon(item.account.iconName),
                                            contentDescription = null,
                                            tint = accColor,
                                            modifier = Modifier.size(19.dp)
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
                                                text = "کارت: **** ${Formatters.toPersianDigits(item.account.cardLast4)}",
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = palette.textSecondary
                                            )
                                        }
                                    }
                                    Text(
                                        text = Formatters.formatMoney(item.balance, state.currencyUnit, state.usePersianDigits),
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = palette.textPrimary
                                    )
                                    if (state.accounts.size > 1) {
                                        IconButton(onClick = { onDeleteAccount(item.account) }, modifier = Modifier.size(30.dp)) {
                                            Icon(
                                                imageVector = Icons.Rounded.DeleteOutline,
                                                contentDescription = "حذف حساب",
                                                tint = palette.textSecondary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        item(key = "add_cat_btn", contentType = "btn") {
                            OutlinedButton(
                                onClick = { showCategoryDialog = true },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp)
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("افزودن دسته‌بندی سفارشی")
                            }
                        }
                    }

                    else -> {
                        item(key = "budget_month", contentType = "month_bar") {
                            MonthSelectorBar(
                                selectedMonth = state.selectedMonth,
                                persianDigits = state.usePersianDigits,
                                onPrevious = onPreviousMonth,
                                onNext = onNextMonth,
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                        }

                        item(key = "budget_add_btn", contentType = "btn") {
                            Button(
                                onClick = { showBudgetDialog = true },
                                colors = ButtonDefaults.buttonColors(containerColor = palette.primaryAccent),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp)
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("تعیین سقف بودجه دسته‌بندی", color = Color.White)
                            }
                        }

                        if (state.budgetProgressList.isEmpty()) {
                            item(key = "budget_empty", contentType = "empty_card") {
                                BentoCard(
                                    containerColor = palette.background,
                                    cornerRadius = 18.dp,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp)
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(22.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            text = "بودجه‌ای برای این ماه تعیین نشده است",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = palette.textPrimary
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = "برای کنترل مخارج، سقف بودجه برای خوراک یا خرید تعریف کنید.",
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
                                    containerColor = palette.background,
                                    cornerRadius = 16.dp,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp)
                                ) {
                                    Column(modifier = Modifier.padding(13.dp)) {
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
                                                        .size(34.dp)
                                                        .clip(CircleShape)
                                                        .background(Color(item.category.colorHex).copy(alpha = 0.16f)),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Icon(
                                                        imageVector = IconMapper.getIcon(item.category.iconName),
                                                        contentDescription = null,
                                                        tint = Color(item.category.colorHex),
                                                        modifier = Modifier.size(17.dp)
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
                                                IconButton(onClick = { onDeleteBudget(item.budget) }, modifier = Modifier.size(28.dp)) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.DeleteOutline,
                                                        contentDescription = "حذف بودجه",
                                                        tint = palette.textSecondary,
                                                        modifier = Modifier.size(17.dp)
                                                    )
                                                }
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(7.dp))
                                        StripedGradientProgressBar(
                                            progress = item.progress,
                                            height = 8.dp,
                                            startColor = barColor,
                                            endColor = barColor.copy(alpha = 0.65f)
                                        )
                                        Spacer(modifier = Modifier.height(5.dp))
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

    if (showRenameDialog) {
        var draftName by remember(state.userName) { mutableStateOf(state.userName) }
        AlertDialog(
            onDismissRequest = { showRenameDialog = false },
            containerColor = palette.surface,
            title = { Text("نام نمایشی شما") },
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
private fun SettingCircleRow(
    icon: ImageVector,
    circleColor: Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    val palette = LocalHesabPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(circleColor),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = palette.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = palette.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Icon(
            imageVector = Icons.Rounded.ChevronLeft,
            contentDescription = null,
            tint = palette.textSecondary.copy(alpha = 0.7f),
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
private fun SettingCircleSwitchRow(
    icon: ImageVector,
    circleColor: Color,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val palette = LocalHesabPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(circleColor),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = palette.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = palette.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
fun AccountEditorDialog(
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
    val colors = listOf(0xFF6938EF, 0xFF47378C, 0xFF10B981, 0xFFF59E0B, 0xFF3B82F6)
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
                    label = { Text("نام حساب (مثلاً بلوبانک)") },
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
    val colors = listOf(0xFF6938EF, 0xFF10B981, 0xFF3B82F6, 0xFFF59E0B, 0xFFEC4899)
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
