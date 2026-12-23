package com.hesabketab.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import com.hesabketab.app.ui.theme.DebtOrange
import com.hesabketab.app.ui.theme.ExpenseRed
import com.hesabketab.app.ui.theme.IncomeGreen
import com.hesabketab.app.ui.theme.LocalHesabPalette
import com.hesabketab.app.ui.theme.ReceivableTeal
import com.hesabketab.app.ui.theme.TransferBlue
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
    onClick: () -> Unit,
    onReceiptClick: ((String, String) -> Unit)? = null,
    onQuickSettle: (() -> Unit)? = null,
    onDelete: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val palette = LocalHesabPalette.current

    val (accentColor, iconVector) = when (transaction.type) {
        TransactionType.EXPENSE -> {
            val c = category?.let { Color(it.colorHex) } ?: ExpenseRed
            val ic = category?.let { IconMapper.getIcon(it.iconName) } ?: Icons.Rounded.ArrowUpward
            c to ic
        }
        TransactionType.INCOME -> {
            val c = category?.let { Color(it.colorHex) } ?: IncomeGreen
            val ic = category?.let { IconMapper.getIcon(it.iconName) } ?: Icons.Rounded.ArrowDownward
            c to ic
        }
        TransactionType.RECEIVABLE -> ReceivableTeal to Icons.Rounded.Handshake
        TransactionType.DEBT -> DebtOrange to Icons.Rounded.Handshake
        TransactionType.TRANSFER -> TransferBlue to Icons.Rounded.SwapHoriz
    }

    val amountColor = when (transaction.type) {
        TransactionType.EXPENSE -> ExpenseRed
        TransactionType.INCOME -> IncomeGreen
        TransactionType.RECEIVABLE -> if (transaction.isSettled) palette.textSecondary else ReceivableTeal
        TransactionType.DEBT -> if (transaction.isSettled) palette.textSecondary else DebtOrange
        TransactionType.TRANSFER -> TransferBlue
    }

    val signedAmount = when (transaction.type) {
        TransactionType.EXPENSE -> -transaction.amount
        TransactionType.INCOME -> transaction.amount
        else -> transaction.amount
    }

    val dateStr = JalaliDate.fromEpochMillis(transaction.timestamp).formatFull(persianDigits)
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
            val person = transaction.personName.ifBlank { "بدون نام" }
            "$person • $dateStr"
        }
        else -> {
            val catName = category?.name ?: transaction.type.labelFa
            val accName = account?.name ?: ""
            if (accName.isNotEmpty()) "$catName • $accName • $dateStr" else "$catName • $dateStr"
        }
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(palette.surface)
            .border(1.dp, palette.cardBorder, RoundedCornerShape(20.dp))
            .bounceClick(0.97f, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(accentColor.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = iconVector,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(22.dp)
            )
        }

        Spacer(modifier = Modifier.width(11.dp))

        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = mainTitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                // Tag pill for Debt/Receivable status or SMS bank source
                if (transaction.type == TransactionType.RECEIVABLE || transaction.type == TransactionType.DEBT) {
                    val settled = transaction.isSettled
                    val tagColor = if (settled) IncomeGreen else accentColor
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = tagColor.copy(alpha = 0.15f)
                    ) {
                        Text(
                            text = if (settled) "تسویه‌شده" else transaction.type.labelFa,
                            style = MaterialTheme.typography.labelMedium,
                            color = tagColor,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                        )
                    }
                } else if (!transaction.bankName.isNullOrBlank()) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = palette.pastelSky
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Sms,
                                contentDescription = null,
                                tint = TransferBlue,
                                modifier = Modifier.size(11.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = transaction.bankName,
                                style = MaterialTheme.typography.labelMedium,
                                color = TransferBlue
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
                size = 38.dp,
                onClick = { onReceiptClick(transaction.receiptImagePath, mainTitle) }
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = Formatters.formatMoney(
                    amountInToman = signedAmount,
                    unit = currencyUnit,
                    usePersianDigits = persianDigits,
                    showSign = transaction.type == TransactionType.EXPENSE || transaction.type == TransactionType.INCOME
                ),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = amountColor
            )
            if (onQuickSettle != null && !transaction.isSettled &&
                (transaction.type == TransactionType.RECEIVABLE || transaction.type == TransactionType.DEBT)
            ) {
                Spacer(modifier = Modifier.height(4.dp))
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = IncomeGreen.copy(alpha = 0.16f),
                    modifier = Modifier.bounceClick(0.92f, onClick = onQuickSettle)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = IncomeGreen,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = "تسویه",
                            style = MaterialTheme.typography.labelMedium,
                            color = IncomeGreen,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        if (onDelete != null) {
            IconButton(
                onClick = onDelete,
                modifier = Modifier.size(30.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = "حذف",
                    tint = palette.textSecondary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
