package com.hesabketab.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Handshake
import androidx.compose.material.icons.rounded.Sms
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.hesabketab.app.data.model.AccountEntity
import com.hesabketab.app.data.model.CategoryEntity
import com.hesabketab.app.data.model.CurrencyUnit
import com.hesabketab.app.data.model.TransactionEntity
import com.hesabketab.app.data.model.TransactionType
import com.hesabketab.app.ui.theme.LocalHesabPalette
import com.hesabketab.app.util.Formatters
import com.hesabketab.app.util.JalaliDate

@Composable
fun TransactionRow(
    transaction: TransactionEntity,
    category: CategoryEntity?,
    account: AccountEntity?,
    toAccount: AccountEntity?,
    currencyUnit: CurrencyUnit,
    persianDigits: Boolean,
    compactFlatMode: Boolean = false,
    onClick: () -> Unit,
    onReceiptClick: ((String, String) -> Unit)? = null,
    onQuickSettle: (() -> Unit)? = null,
    onDelete: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val palette = LocalHesabPalette.current
    val rowShape = remember { RoundedCornerShape(18.dp) }

    val (accentColor, iconBgColor, iconVector) = when (transaction.type) {
        TransactionType.EXPENSE -> {
            val c = category?.let { Color(it.colorHex) } ?: palette.textSecondary
            val ic = category?.let { IconMapper.getIcon(it.iconName) } ?: Icons.Rounded.ArrowUpward
            Triple(c, palette.surfaceElevated, ic)
        }
        TransactionType.INCOME -> {
            val ic = category?.let { IconMapper.getIcon(it.iconName) } ?: Icons.Rounded.ArrowDownward
            Triple(palette.incomeColor, palette.pastelMint, ic)
        }
        TransactionType.RECEIVABLE -> Triple(palette.receivableColor, palette.pastelSky, Icons.Rounded.Handshake)
        TransactionType.DEBT -> Triple(palette.debtColor, palette.pastelAmber, Icons.Rounded.Handshake)
        TransactionType.TRANSFER -> Triple(palette.transferColor, palette.pastelLavender, Icons.Rounded.SwapHoriz)
    }

    val amountColor = when (transaction.type) {
        TransactionType.EXPENSE -> palette.textPrimary
        TransactionType.INCOME -> palette.incomeColor
        TransactionType.RECEIVABLE -> if (transaction.isSettled) palette.textSecondary else palette.receivableColor
        TransactionType.DEBT -> if (transaction.isSettled) palette.textSecondary else palette.debtColor
        TransactionType.TRANSFER -> palette.transferColor
    }

    val signedAmount = when (transaction.type) {
        TransactionType.EXPENSE -> -transaction.amount
        else -> transaction.amount
    }

    val dateStr = remember(transaction.timestamp, persianDigits) {
        JalaliDate.fromEpochMillis(transaction.timestamp).formatFull(persianDigits)
    }

    val mainTitle = transaction.title.ifBlank {
        when (transaction.type) {
            TransactionType.TRANSFER -> "انتقال بین حساب"
            TransactionType.RECEIVABLE -> "طلب از ${transaction.personName.ifBlank { "طرف حساب" }}"
            TransactionType.DEBT -> "بدهی به ${transaction.personName.ifBlank { "طرف حساب" }}"
            else -> category?.name ?: transaction.type.labelFa
        }
    }

    val subtitle = when (transaction.type) {
        TransactionType.TRANSFER -> {
            val fromName = account?.name ?: "مبدا"
            val toName = toAccount?.name ?: "مقصد"
            "$fromName ⬅ $toName • $dateStr"
        }
        TransactionType.RECEIVABLE, TransactionType.DEBT -> {
            val p = transaction.personName.ifBlank { "بدون نام" }
            "$p • $dateStr"
        }
        else -> {
            val catName = category?.name ?: transaction.type.labelFa
            val accName = account?.name ?: ""
            if (accName.isNotEmpty()) "$catName • $dateStr" else dateStr
        }
    }

    val rowBody: @Composable () -> Unit = {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(
                    horizontal = if (compactFlatMode) 16.dp else 14.dp,
                    vertical = if (compactFlatMode) 11.dp else 11.dp
                ),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(iconBgColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = iconVector,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(19.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text(
                        text = mainTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (transaction.type == TransactionType.RECEIVABLE || transaction.type == TransactionType.DEBT) {
                        val settled = transaction.isSettled
                        val tagColor = if (settled) palette.incomeColor else accentColor
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = tagColor.copy(alpha = 0.14f)
                        ) {
                            Text(
                                text = if (settled) "تسویه‌شده" else transaction.type.labelFa,
                                style = MaterialTheme.typography.labelMedium,
                                color = tagColor,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                            )
                        }
                    } else if (!transaction.bankName.isNullOrBlank()) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = palette.pastelLavender
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Sms,
                                    contentDescription = null,
                                    tint = palette.primaryAccent,
                                    modifier = Modifier.size(10.dp)
                                )
                                Spacer(modifier = Modifier.width(3.dp))
                                Text(
                                    text = transaction.bankName,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = palette.primaryAccent,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (!transaction.receiptImagePath.isNullOrBlank() && onReceiptClick != null) {
                Spacer(modifier = Modifier.width(6.dp))
                ReceiptImageThumbnail(
                    imagePath = transaction.receiptImagePath,
                    size = 34.dp,
                    onClick = { onReceiptClick(transaction.receiptImagePath, mainTitle) }
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Column(horizontalAlignment = Alignment.End) {
                val moneyText = Formatters.formatMoney(
                    amountInToman = signedAmount,
                    unit = currencyUnit,
                    usePersianDigits = persianDigits,
                    showSign = false
                )

                // BluBank-inspired Mint Green highlight pill behind incoming deposits
                if (transaction.type == TransactionType.INCOME) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(palette.incomeHighlightBg)
                            .padding(horizontal = 7.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = moneyText,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = palette.incomeColor,
                            maxLines = 1
                        )
                    }
                } else {
                    Text(
                        text = moneyText,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Bold,
                        color = amountColor,
                        maxLines = 1
                    )
                }

                if (onQuickSettle != null && !transaction.isSettled &&
                    (transaction.type == TransactionType.RECEIVABLE || transaction.type == TransactionType.DEBT)
                ) {
                    Spacer(modifier = Modifier.height(3.dp))
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = palette.incomeColor.copy(alpha = 0.14f),
                        modifier = Modifier.clickable(onClick = onQuickSettle)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = palette.incomeColor,
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = "تسویه",
                                style = MaterialTheme.typography.labelMedium,
                                color = palette.incomeColor,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            if (onDelete != null) {
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = "حذف",
                        tint = palette.textSecondary,
                        modifier = Modifier.size(17.dp)
                    )
                }
            }
        }
    }

    if (compactFlatMode) {
        rowBody()
    } else {
        Surface(
            shape = rowShape,
            color = palette.surface,
            shadowElevation = if (palette.isDark) 0.dp else 1.dp,
            tonalElevation = 0.dp,
            border = BorderStroke(1.dp, palette.cardBorder),
            modifier = modifier.fillMaxWidth()
        ) {
            rowBody()
        }
    }
}
