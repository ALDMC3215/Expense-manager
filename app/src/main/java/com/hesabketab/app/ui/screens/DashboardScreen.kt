package com.hesabketab.app.ui.screens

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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Handshake
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Sms
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.hesabketab.app.data.model.TransactionEntity
import com.hesabketab.app.data.model.TransactionType
import com.hesabketab.app.sms.ParsedBankSms
import com.hesabketab.app.ui.components.AnimatedMoneyText
import com.hesabketab.app.ui.components.BentoCard
import com.hesabketab.app.ui.components.HeroPatternTile
import com.hesabketab.app.ui.components.IconMapper
import com.hesabketab.app.ui.components.MonthSelectorBar
import com.hesabketab.app.ui.components.StripedGradientProgressBar
import com.hesabketab.app.ui.components.TransactionRow
import com.hesabketab.app.ui.components.Wallet3DIllustration
import com.hesabketab.app.ui.components.bounceClick
import com.hesabketab.app.ui.theme.AppThemeStyle
import com.hesabketab.app.ui.theme.DebtOrange
import com.hesabketab.app.ui.theme.ExpenseRed
import com.hesabketab.app.ui.theme.GoldAccent
import com.hesabketab.app.ui.theme.IncomeGreen
import com.hesabketab.app.ui.theme.LocalHesabPalette
import com.hesabketab.app.ui.theme.ReceivableTeal
import com.hesabketab.app.ui.theme.TransferBlue
import com.hesabketab.app.ui.theme.VioletAccent
import com.hesabketab.app.ui.viewmodel.AccountingUiState
import com.hesabketab.app.util.Formatters
import com.hesabketab.app.util.JalaliDate

@Composable
fun DashboardScreen(
    state: AccountingUiState,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onToggleTheme: () -> Unit,
    onOpenSmsInbox: () -> Unit,
    onOpenSearch: () -> Unit,
    onQuickCreate: (TransactionType) -> Unit,
    onEditTransaction: (TransactionEntity) -> Unit,
    onSeeAllTransactions: () -> Unit,
    onSeeDebts: () -> Unit,
    onManageAccounts: () -> Unit,
    onReceiptClick: (String, String) -> Unit,
    onImportLiveSms: (ParsedBankSms) -> Unit,
    onDismissLiveSms: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalHesabPalette.current
    val accountMap = state.accounts.associate { it.account.id to it.account }
    val categoryMap = state.categories.associateBy { it.id }
    val todayFull = JalaliDate.today().formatFull(state.usePersianDigits)

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Bespoke Greeting & Theme/SMS Header (inspired by Photo 1)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(palette.pastelLavender)
                            .border(1.5.dp, palette.primaryAccent.copy(alpha = 0.4f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "ح",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = palette.primaryAccent
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "حساب‌کتاب شخصی",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = palette.textPrimary
                        )
                        Text(
                            text = "امروز $todayFull",
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.textSecondary
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    // Instant Theme Style Switcher (Soft Pastel <-> Dark Bento)
                    Surface(
                        shape = CircleShape,
                        color = palette.surface,
                        border = androidx.compose.foundation.BorderStroke(1.dp, palette.cardBorder),
                        modifier = Modifier
                            .size(40.dp)
                            .bounceClick(0.90f, onClick = onToggleTheme)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (state.themeStyle == AppThemeStyle.DARK_BENTO) {
                                    Icons.Rounded.LightMode
                                } else {
                                    Icons.Rounded.DarkMode
                                },
                                contentDescription = "تغییر تم",
                                tint = palette.secondaryAccent,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    // Search Button
                    Surface(
                        shape = CircleShape,
                        color = palette.surface,
                        border = androidx.compose.foundation.BorderStroke(1.dp, palette.cardBorder),
                        modifier = Modifier
                            .size(40.dp)
                            .bounceClick(0.90f, onClick = onOpenSearch)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = "جستجو",
                                tint = palette.textPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    // SMS Bell with live badge
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .bounceClick(0.90f, onClick = onOpenSmsInbox)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = palette.surface,
                            border = androidx.compose.foundation.BorderStroke(1.dp, palette.cardBorder),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.NotificationsActive,
                                    contentDescription = "صندوق پیامک",
                                    tint = palette.primaryAccent,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        if (state.unimportedSmsCount > 0) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .size(17.dp)
                                    .clip(CircleShape)
                                    .background(ExpenseRed),
                                contentAlignment = Alignment.Center
                            ) {
                                val badge = if (state.usePersianDigits) {
                                    Formatters.toPersianDigits(state.unimportedSmsCount.coerceAtMost(9).toString())
                                } else {
                                    state.unimportedSmsCount.coerceAtMost(9).toString()
                                }
                                Text(
                                    text = badge,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }

        // Live incoming bank SMS banner
        item {
            AnimatedVisibility(visible = state.latestLiveSms != null) {
                state.latestLiveSms?.let { sms ->
                    BentoCard(
                        containerColor = palette.pastelSky,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.Sms, contentDescription = null, tint = TransferBlue)
                            Spacer(modifier = Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "پیامک جدید بانک ${sms.bankName}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = palette.textPrimary
                                )
                                Text(
                                    text = Formatters.formatMoney(sms.amountInToman, state.currencyUnit, state.usePersianDigits),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TransferBlue,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = TransferBlue,
                                modifier = Modifier.bounceClick { onImportLiveSms(sms) }
                            ) {
                                Text(
                                    text = "ثبت سریع",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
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
        }

        // Month selector
        item {
            MonthSelectorBar(
                selectedMonth = state.selectedMonth,
                persianDigits = state.usePersianDigits,
                onPrevious = onPreviousMonth,
                onNext = onNextMonth
            )
        }

        // 2. Hero Portfolio Bento Card with 3D Glowing Wallet Illustration (inspired by Photo 2 Datara!)
        item {
            BentoCard(
                containerColor = palette.surface,
                cornerRadius = 26.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "کل موجودی خالص حساب‌ها",
                                style = MaterialTheme.typography.bodyMedium,
                                color = palette.textSecondary
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            AnimatedMoneyText(
                                targetAmountInToman = state.totalBalance,
                                currencyUnit = state.currencyUnit,
                                persianDigits = state.usePersianDigits,
                                style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.ExtraBold),
                                color = palette.textPrimary
                            )
                        }
                        Wallet3DIllustration()
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        BentoCard(
                            containerColor = palette.pastelMint,
                            cornerRadius = 16.dp,
                            modifier = Modifier.weight(1f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ArrowDownward,
                                    contentDescription = null,
                                    tint = IncomeGreen,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Column {
                                    Text(
                                        text = "واریزی ماه",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = palette.textSecondary
                                    )
                                    AnimatedMoneyText(
                                        targetAmountInToman = state.monthlyIncome,
                                        currencyUnit = state.currencyUnit,
                                        persianDigits = state.usePersianDigits,
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                        color = IncomeGreen
                                    )
                                }
                            }
                        }

                        BentoCard(
                            containerColor = palette.pastelRose,
                            cornerRadius = 16.dp,
                            modifier = Modifier.weight(1f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ArrowUpward,
                                    contentDescription = null,
                                    tint = ExpenseRed,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Column {
                                    Text(
                                        text = "خرج ماه",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = palette.textSecondary
                                    )
                                    AnimatedMoneyText(
                                        targetAmountInToman = state.monthlyExpense,
                                        currencyUnit = state.currencyUnit,
                                        persianDigits = state.usePersianDigits,
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                        color = ExpenseRed
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 3. Dual Vibrant Hero Action Cards (Purple + Gold, inspired by Photo 1!)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                HeroPatternTile(
                    title = "ثبت سریع خرج",
                    subtitle = "کلیک‌محور با رسید",
                    startColor = palette.heroPurpleStart,
                    endColor = palette.heroPurpleEnd,
                    icon = Icons.Rounded.Add,
                    onClick = { onQuickCreate(TransactionType.EXPENSE) },
                    modifier = Modifier.weight(1f)
                )
                HeroPatternTile(
                    title = "پیامک‌های بانکی",
                    subtitle = if (state.unimportedSmsCount > 0) {
                        val c = if (state.usePersianDigits) Formatters.toPersianDigits(state.unimportedSmsCount.toString()) else state.unimportedSmsCount.toString()
                        "$c پیامک آماده ثبت"
                    } else "خواندن خودکار SMS",
                    startColor = palette.heroGoldStart,
                    endColor = palette.heroGoldEnd,
                    icon = Icons.Rounded.Sms,
                    onClick = onOpenSmsInbox,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // 4. Striped Progress Card (inspired by Photo 1's striped purple-gold progress card)
        item {
            val ratio = if (state.monthlyIncome > 0L) {
                (state.monthlyExpense.toFloat() / state.monthlyIncome.toFloat()).coerceIn(0f, 1f)
            } else if (state.monthlyExpense > 0L) 1f else 0f
            val pct = (ratio * 100).toInt()
            val pctStr = if (state.usePersianDigits) Formatters.toPersianDigits("$pct%") else "$pct%"

            BentoCard(
                containerColor = palette.surface,
                cornerRadius = 20.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "نسبت خرج به واریزی ماه",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = palette.textPrimary
                        )
                        Text(
                            text = pctStr,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = palette.primaryAccent
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    StripedGradientProgressBar(
                        progress = ratio,
                        startColor = VioletAccent,
                        endColor = GoldAccent
                    )
                }
            }
        }

        // 5. Click-First Quick Actions Strip (inspired by Photo 1 "Actions" pastel tiles)
        item {
            Text(
                text = "دسترسی سریع (۱ کلیک)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = palette.textPrimary
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuickActionTile(
                    label = "رسید خرید",
                    bgColor = palette.pastelRose,
                    iconTint = ExpenseRed,
                    icon = Icons.Rounded.CameraAlt,
                    onClick = { onQuickCreate(TransactionType.EXPENSE) }
                )
                QuickActionTile(
                    label = "واریزی جدید",
                    bgColor = palette.pastelMint,
                    iconTint = IncomeGreen,
                    icon = Icons.Rounded.ArrowDownward,
                    onClick = { onQuickCreate(TransactionType.INCOME) }
                )
                QuickActionTile(
                    label = "ثبت طلب",
                    bgColor = palette.pastelSky,
                    iconTint = ReceivableTeal,
                    icon = Icons.Rounded.Handshake,
                    onClick = { onQuickCreate(TransactionType.RECEIVABLE) }
                )
                QuickActionTile(
                    label = "ثبت بدهی",
                    bgColor = palette.pastelAmber,
                    iconTint = DebtOrange,
                    icon = Icons.Rounded.Handshake,
                    onClick = { onQuickCreate(TransactionType.DEBT) }
                )
                QuickActionTile(
                    label = "انتقال کارت",
                    bgColor = palette.pastelLavender,
                    iconTint = TransferBlue,
                    icon = Icons.Rounded.SwapHoriz,
                    onClick = { onQuickCreate(TransactionType.TRANSFER) }
                )
            }
        }

        // Debt & Receivable mini overview if any open items
        if (state.openReceivablesTotal > 0L || state.openDebtsTotal > 0L) {
            item {
                BentoCard(
                    containerColor = palette.surface,
                    cornerRadius = 20.dp,
                    onClick = onSeeDebts,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "طلب و بدهی‌های باز",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = palette.textPrimary
                            )
                            Text(
                                text = "طلب: ${Formatters.formatMoney(state.openReceivablesTotal, state.currencyUnit, state.usePersianDigits)} • بدهی: ${Formatters.formatMoney(state.openDebtsTotal, state.currencyUnit, state.usePersianDigits)}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = palette.textSecondary
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = palette.pastelLavender
                        ) {
                            Text(
                                text = "مدیریت",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = palette.primaryAccent,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        }

        // 6. Accounts Horizontal Bento Cards
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "کارت‌ها و کیف پول",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = palette.textPrimary
                )
                TextButton(onClick = onManageAccounts) {
                    Text("مدیریت", color = palette.primaryAccent)
                }
            }
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(state.accounts, key = { it.account.id }) { item ->
                    val accColor = Color(item.account.colorHex)
                    BentoCard(
                        containerColor = palette.surface,
                        cornerRadius = 20.dp,
                        onClick = onManageAccounts,
                        modifier = Modifier.width(176.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(accColor.copy(alpha = 0.16f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = IconMapper.getIcon(item.account.iconName),
                                        contentDescription = null,
                                        tint = accColor,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                if (item.account.cardLast4.isNotBlank()) {
                                    Text(
                                        text = "*${Formatters.toPersianDigits(item.account.cardLast4)}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = palette.textSecondary
                                    )
                                }
                            }
                            Column {
                                Text(
                                    text = item.account.name,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = palette.textSecondary,
                                    maxLines = 1
                                )
                                Text(
                                    text = Formatters.formatMoney(
                                        item.balance,
                                        state.currencyUnit,
                                        state.usePersianDigits
                                    ),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (item.balance >= 0) palette.textPrimary else ExpenseRed
                                )
                            }
                        }
                    }
                }
            }
        }

        // 7. Recent Transactions
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "تراکنش‌های اخیر",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = palette.textPrimary
                )
                TextButton(onClick = onSeeAllTransactions) {
                    Text("مشاهده همه", color = palette.primaryAccent)
                }
            }
        }

        if (state.monthlyTransactions.isEmpty()) {
            item {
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
                            text = "هنوز تراکنشی در این ماه ثبت نشده",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = palette.textPrimary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "از کارت‌های سریع بالا یا دکمه + پایین صفحه برای ثبت کلیک‌محور استفاده کنید.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.textSecondary
                        )
                    }
                }
            }
        } else {
            items(state.monthlyTransactions.take(6), key = { it.id }) { tx ->
                TransactionRow(
                    transaction = tx,
                    category = tx.categoryId?.let { categoryMap[it] },
                    account = accountMap[tx.accountId],
                    toAccount = tx.toAccountId?.let { accountMap[it] },
                    currencyUnit = state.currencyUnit,
                    persianDigits = state.usePersianDigits,
                    onClick = { onEditTransaction(tx) },
                    onReceiptClick = onReceiptClick
                )
            }
        }

        item { Spacer(modifier = Modifier.height(92.dp)) }
    }
}

@Composable
private fun QuickActionTile(
    label: String,
    bgColor: Color,
    iconTint: Color,
    icon: ImageVector,
    onClick: () -> Unit
) {
    val palette = LocalHesabPalette.current
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .width(80.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(palette.surface)
            .border(1.dp, palette.cardBorder, RoundedCornerShape(18.dp))
            .bounceClick(0.92f, onClick = onClick)
            .padding(vertical = 10.dp, horizontal = 6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(bgColor),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = iconTint,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = palette.textPrimary,
            maxLines = 1
        )
    }
}
