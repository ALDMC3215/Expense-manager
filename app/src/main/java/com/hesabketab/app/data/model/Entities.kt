package com.hesabketab.app.data.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

enum class TransactionType(val labelFa: String) {
    EXPENSE("خرج"),
    INCOME("واریزی"),
    RECEIVABLE("طلب"),
    DEBT("بدهی"),
    TRANSFER("انتقال")
}

enum class CurrencyUnit(val labelFa: String, val multiplier: Long) {
    TOMAN("تومان", 1L),
    RIAL("ریال", 10L)
}

@Entity(tableName = "accounts")
data class AccountEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val cardLast4: String = "",
    val initialBalance: Long = 0L,
    val colorHex: Long = 0xFF7C3AED,
    val iconName: String = "wallet",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val type: TransactionType,
    val iconName: String = "category",
    val colorHex: Long = 0xFF0284C7,
    val isDefault: Boolean = false
)

@Entity(
    tableName = "transactions",
    foreignKeys = [
        ForeignKey(
            entity = AccountEntity::class,
            parentColumns = ["id"],
            childColumns = ["accountId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = AccountEntity::class,
            parentColumns = ["id"],
            childColumns = ["toAccountId"],
            onDelete = ForeignKey.SET_NULL
        ),
        ForeignKey(
            entity = CategoryEntity::class,
            parentColumns = ["id"],
            childColumns = ["categoryId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index("accountId"),
        Index("toAccountId"),
        Index("categoryId"),
        Index("timestamp"),
        Index("smsSourceKey")
    ]
)
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val type: TransactionType,
    val amount: Long,
    val title: String,
    val note: String = "",
    val categoryId: Long? = null,
    val accountId: Long,
    val toAccountId: Long? = null,
    val timestamp: Long = System.currentTimeMillis(),
    val createdAt: Long = System.currentTimeMillis(),
    val personName: String = "",
    val isSettled: Boolean = false,
    val settledAt: Long? = null,
    val affectsBalance: Boolean = true,
    val receiptImagePath: String? = null,
    val smsSourceKey: String? = null,
    val bankName: String? = null
)

@Entity(
    tableName = "budgets",
    foreignKeys = [
        ForeignKey(
            entity = CategoryEntity::class,
            parentColumns = ["id"],
            childColumns = ["categoryId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["categoryId", "jalaliYear", "jalaliMonth"], unique = true)]
)
data class BudgetEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val categoryId: Long,
    val jalaliYear: Int,
    val jalaliMonth: Int,
    val limitAmount: Long
)

@Entity(tableName = "pending_bank_events")
data class PendingBankEventEntity(
    @PrimaryKey val sourceKey: String,
    val sender: String,
    val bankName: String,
    val rawBody: String,
    val timestamp: Long,
    val amountInToman: Long,
    val rawAmountInUnit: Long,
    val isRialSource: Boolean,
    val suggestedType: TransactionType,
    val suggestedTitle: String,
    val cardLast4: String? = null,
    val remainingBalanceToman: Long? = null,
    val sourceChannel: String = "اعلان" // "پیامک" یا "اعلان"
)

@Entity(tableName = "dismissed_sms")
data class DismissedSmsEntity(
    @PrimaryKey val sourceKey: String,
    val dismissedAt: Long = System.currentTimeMillis()
)
