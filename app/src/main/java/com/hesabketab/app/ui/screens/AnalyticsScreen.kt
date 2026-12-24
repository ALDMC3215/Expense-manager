package com.hesabketab.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Handshake
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.hesabketab.app.data.model.AccountEntity
import com.hesabketab.app.data.model.CategoryEntity
import com.hesabketab.app.data.model.CurrencyUnit
import com.hesabketab.app.data.model.TransactionEntity
import com.hesabketab.app.data.model.TransactionType
import com.hesabketab.app.ui.components.BentoCard
import com.hesabketab.app.ui.components.HeaderNotificationAndAvatar
import com.hesabketab.app.ui.components.IconMapper
import com.hesabketab.app.ui.components.ReceiptImageThumbnail
import com.hesabketab.app.ui.components.SmoothSplineChart
import com.hesabketab.app.ui.components.WeeklyExpenseCapsuleChart
import com.hesabketab.app.ui.theme.LocalHesabPalette
import com.hesabketab.app.ui.viewmodel.AccountingUiState
import com.hesabketab.app.util.Formatters
import com.hesabketab.app.util.JalaliDate

@Composable
fun AnalyticsScreen(
    state: AccountingUiState,
    listState: LazyListState = rememberLazyListState(),
    onBackHome: () -> Unit,
    onOpenSmsInbox: () -> Unit,
    onOpenProfile: () -> Unit,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onSeeAllTransactions: () -> Unit,
    onEditTransaction: (TransactionEntity) -> Unit,
    onReceiptClick: (String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalHesabPalette.current
    val categoryMap = remember(state.categories) { state.categories.associateBy { it.id } }
    val accountMap = remember(state.accounts) { state.accounts.associate { it.account.id to it.account } }

    // Selected category card in Categories carousel (defaults to top category if available, null = show all recent)
    var selectedCategoryId by remember { mutableStateOf<Long?>(null) }

    val activeHighlightCategoryId = selectedCategoryId ?: state.expenseBreakdown.firstOrNull()?.category?.id

    val recentTransactions = remember(state.monthlyTransactions, selectedCategoryId) {
        val base = if (selectedCategoryId != null) {
            state.monthlyTransactions.filter { it.categoryId == selectedCategoryId }
        } else {
            state.monthlyTransactions
        }
        base.take(6)
    }

    LazyColumn(
        state = listState,
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 10.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // 1. Clean Screen-2 Top Bar (<- Analytics | Bell + Avatar)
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
                        text = "تحلیل و آمار",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = palette.textPrimary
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

        // 2. Hero Card: Total Spending + Mint/Rose Delta Pill + 7-bar Gradient Capsule Chart
        item(key = "hero_spending", contentType = "hero_chart") {
            BentoCard(
                containerColor = palette.surface,
                cornerRadius = 24.dp,
                elevatedGlow = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "مجموع هزینه ${state.selectedMonth.monthName()}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = palette.textSecondary
                                )
                                Icon(
                                    imageVector = Icons.Rounded.ChevronRight,
                                    contentDescription = "ماه قبل",
                                    tint = palette.textSecondary,
                                    modifier = Modifier
                                        .size(18.dp)
                                        .clip(CircleShape)
                                        .clickable(onClick = onPreviousMonth)
                                )
                                Icon(
                                    imageVector = Icons.Rounded.ChevronLeft,
                                    contentDescription = "ماه بعد",
                                    tint = palette.textSecondary,
                                    modifier = Modifier
                                        .size(18.dp)
                                        .clip(CircleShape)
                                        .clickable(onClick = onNextMonth)
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = Formatters.formatMoney(
                                    state.monthlyExpense,
                                    state.currencyUnit,
                                    state.usePersianDigits
                                ),
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = palette.textPrimary
                            )
                        }

                        // Comparison pill matching "▼ -12% vs last month"
                        val delta = state.expenseDeltaPercent
                        if (delta != null) {
                            val decreased = delta <= 0
                            val pillBg = if (decreased) palette.pastelMint else palette.pastelRose
                            val pillFg = if (decreased) palette.incomeColor else palette.expenseColor
                            val arrow = if (decreased) "▼" else "▲"
                            val sign = if (delta > 0) "+" else ""
                            val rawStr = "$arrow $sign$delta%"
                            val pctLabel = if (state.usePersianDigits) Formatters.toPersianDigits(rawStr) else rawStr

                            Column(horizontalAlignment = Alignment.End) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = pillBg
                                ) {
                                    Text(
                                        text = pctLabel,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = pillFg,
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = "نسبت به ماه قبل",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = palette.textSecondary
                                )
                            }
                        } else {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = palette.pastelLavender
                            ) {
                                Text(
                                    text = "درآمد: ${Formatters.formatCompactMoney(state.monthlyIncome, state.currencyUnit, state.usePersianDigits)}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = palette.primaryAccent,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    WeeklyExpenseCapsuleChart(
                        dailyItems = state.dailySpending,
                        currencyUnit = state.currencyUnit,
                        persianDigits = state.usePersianDigits
                    )
                }
            }
        }

        // 3. "Categories" + "See All" + Horizontal Category Cards (Purple Active + Crisp White Cards)
        item(key = "categories_section", contentType = "categories") {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "دسته‌بندی‌ها",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = palette.textPrimary
                    )
                    Text(
                        text = if (selectedCategoryId != null) "نمایش همه" else "مشاهده همه",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = palette.primaryAccent,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable {
                                if (selectedCategoryId != null) {
                                    selectedCategoryId = null
                                } else {
                                    onSeeAllTransactions()
                                }
                            }
                            .padding(horizontal = 4.dp, vertical = 2.dp)
                    )
                }

                if (state.expenseBreakdown.isEmpty()) {
                    BentoCard(
                        containerColor = palette.surface,
                        cornerRadius = 18.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                    ) {
                        Text(
                            text = "هنوز هزینه‌ای در این ماه ثبت نشده است.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.textSecondary,
                            modifier = Modifier.padding(18.dp)
                        )
                    }
                } else {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        itemsIndexed(
                            items = state.expenseBreakdown,
                            key = { _, it -> it.category.id },
                            contentType = { _, _ -> "cat_tile" }
                        ) { _, item ->
                            val isHighlighted = item.category.id == activeHighlightCategoryId
                            CategoryHighlightTile(
                                category = item.category,
                                totalAmount = item.totalAmount,
                                currencyUnit = state.currencyUnit,
                                persianDigits = state.usePersianDigits,
                                isHighlighted = isHighlighted,
                                onClick = {
                                    selectedCategoryId = if (selectedCategoryId == item.category.id) null else item.category.id
                                }
                            )
                        }
                    }
                }
            }
        }

        // 4. "Recent Transactions" + "See All" Grouped White Card
        item(key = "recent_transactions", contentType = "recent_list") {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (selectedCategoryId != null) {
                            "تراکنش‌های ${categoryMap[selectedCategoryId]?.name ?: ""}"
                        } else {
                            "تراکنش‌های اخیر"
                        },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = palette.textPrimary
                    )
                    Text(
                        text = "مشاهده همه",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = palette.primaryAccent,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onSeeAllTransactions)
                            .padding(horizontal = 4.dp, vertical = 2.dp)
                    )
                }

                BentoCard(
                    containerColor = palette.surface,
                    cornerRadius = 22.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                ) {
                    if (recentTransactions.isEmpty()) {
                        Text(
                            text = "تراکنشی یافت نشد",
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.textSecondary,
                            modifier = Modifier.padding(20.dp)
                        )
                    } else {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            recentTransactions.forEachIndexed { idx, tx ->
                                AnalyticsRecentRow(
                                    transaction = tx,
                                    category = tx.categoryId?.let { categoryMap[it] },
                                    account = accountMap[tx.accountId],
                                    currencyUnit = state.currencyUnit,
                                    persianDigits = state.usePersianDigits,
                                    onClick = { onEditTransaction(tx) },
                                    onReceiptClick = onReceiptClick
                                )
                                if (idx < recentTransactions.lastIndex) {
                                    HorizontalDivider(
                                        thickness = 1.dp,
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

        // 5. 6-Month Smooth Spline Trend Card (tucked cleanly below main Analytics view)
        item(key = "spline_trend", contentType = "spline") {
            BentoCard(
                containerColor = palette.surface,
                cornerRadius = 22.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = "روند ۶ ماهه دخل و خرج",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = palette.textPrimary
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    SmoothSplineChart(
                        trend = state.monthlyTrend,
                        currencyUnit = state.currencyUnit,
                        persianDigits = state.usePersianDigits
                    )
                }
            }
        }
    }
}

@Composable
private fun CategoryHighlightTile(
    category: CategoryEntity,
    totalAmount: Long,
    currencyUnit: CurrencyUnit,
    persianDigits: Boolean,
    isHighlighted: Boolean,
    onClick: () -> Unit
) {
    val palette = LocalHesabPalette.current
    val shape = remember { RoundedCornerShape(22.dp) }
    val amountStr = remember(totalAmount, currencyUnit, persianDigits) {
        Formatters.formatCompactMoney(totalAmount, currencyUnit, persianDigits)
    }

    Surface(
        shape = shape,
        color = if (isHighlighted) palette.primaryAccent else palette.surface,
        shadowElevation = if (palette.isDark) 0.dp else if (isHighlighted) 6.dp else 2.dp,
        border = if (isHighlighted) null else BorderStroke(1.dp, palette.cardBorder),
        modifier = Modifier
            .width(114.dp)
            .height(128.dp)
            .clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(
                    if (isHighlighted) {
                        Modifier.background(
                            Brush.linearGradient(listOf(palette.heroPurpleStart, palette.heroPurpleEnd))
                        )
                    } else Modifier
                )
                .padding(14.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (isHighlighted) Color.White.copy(alpha = 0.22f)
                            else palette.pastelLavender
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = IconMapper.getIcon(category.iconName),
                        contentDescription = category.name,
                        tint = if (isHighlighted) Color.White else palette.primaryAccent,
                        modifier = Modifier.size(21.dp)
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = amountStr,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (isHighlighted) Color.White else palette.textPrimary,
                        maxLines = 1
                    )
                    Text(
                        text = category.name,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (isHighlighted) Color.White.copy(alpha = 0.88f) else palette.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun AnalyticsRecentRow(
    transaction: TransactionEntity,
    category: CategoryEntity?,
    account: AccountEntity?,
    currencyUnit: CurrencyUnit,
    persianDigits: Boolean,
    onClick: () -> Unit,
    onReceiptClick: (String, String) -> Unit
) {
    val palette = LocalHesabPalette.current
    val (accent, iconVec) = when (transaction.type) {
        TransactionType.EXPENSE -> (category?.let { Color(it.colorHex) } ?: palette.expenseColor) to
            (category?.let { IconMapper.getIcon(it.iconName) } ?: Icons.Rounded.ArrowUpward)
        TransactionType.INCOME -> palette.incomeColor to Icons.Rounded.ArrowDownward
        TransactionType.RECEIVABLE -> palette.receivableColor to Icons.Rounded.Handshake
        TransactionType.DEBT -> palette.debtColor to Icons.Rounded.Handshake
        TransactionType.TRANSFER -> palette.transferColor to Icons.Rounded.SwapHoriz
    }

    val signed = if (transaction.type == TransactionType.EXPENSE) -transaction.amount else transaction.amount
    val titleText = transaction.title.ifBlank { category?.name ?: transaction.type.labelFa }
    val subText = when (transaction.type) {
        TransactionType.RECEIVABLE, TransactionType.DEBT -> transaction.personName.ifBlank { transaction.type.labelFa }
        else -> category?.name ?: account?.name ?: transaction.type.labelFa
    }
    val dateShort = remember(transaction.timestamp, persianDigits) {
        val d = JalaliDate.fromEpochMillis(transaction.timestamp)
        val raw = "${d.day} ${d.monthName()}"
        if (persianDigits) Formatters.toPersianDigits(raw) else raw
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(accent.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = iconVec,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(20.dp)
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = titleText,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = palette.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subText,
                style = MaterialTheme.typography.labelMedium,
                color = palette.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        if (!transaction.receiptImagePath.isNullOrBlank()) {
            ReceiptImageThumbnail(
                imagePath = transaction.receiptImagePath,
                size = 32.dp,
                onClick = { onReceiptClick(transaction.receiptImagePath, titleText) }
            )
            Spacer(modifier = Modifier.width(8.dp))
        }

        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = Formatters.formatMoney(
                    signed,
                    currencyUnit,
                    persianDigits,
                    showSign = transaction.type == TransactionType.EXPENSE || transaction.type == TransactionType.INCOME
                ),
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.ExtraBold,
                color = if (transaction.type == TransactionType.INCOME) palette.incomeColor else palette.textPrimary,
                maxLines = 1
            )
            Text(
                text = dateShort,
                style = MaterialTheme.typography.labelMedium,
                color = palette.textSecondary
            )
        }
    }
}
