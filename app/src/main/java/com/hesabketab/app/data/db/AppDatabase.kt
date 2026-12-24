package com.hesabketab.app.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.hesabketab.app.data.dao.AccountDao
import com.hesabketab.app.data.dao.BankEventDao
import com.hesabketab.app.data.dao.BudgetDao
import com.hesabketab.app.data.dao.CategoryDao
import com.hesabketab.app.data.dao.TransactionDao
import com.hesabketab.app.data.model.AccountEntity
import com.hesabketab.app.data.model.BudgetEntity
import com.hesabketab.app.data.model.CategoryEntity
import com.hesabketab.app.data.model.DismissedSmsEntity
import com.hesabketab.app.data.model.PendingBankEventEntity
import com.hesabketab.app.data.model.TransactionEntity
import com.hesabketab.app.data.model.TransactionType
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class Converters {
    @TypeConverter
    fun fromTransactionType(type: TransactionType): String = type.name

    @TypeConverter
    fun toTransactionType(value: String): TransactionType =
        TransactionType.entries.find { it.name == value } ?: TransactionType.EXPENSE
}

@Database(
    entities = [
        AccountEntity::class,
        CategoryEntity::class,
        TransactionEntity::class,
        BudgetEntity::class,
        PendingBankEventEntity::class,
        DismissedSmsEntity::class
    ],
    version = 3,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun accountDao(): AccountDao
    abstract fun categoryDao(): CategoryDao
    abstract fun transactionDao(): TransactionDao
    abstract fun budgetDao(): BudgetDao
    abstract fun bankEventDao(): BankEventDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE transactions ADD COLUMN personName TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE transactions ADD COLUMN isSettled INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE transactions ADD COLUMN settledAt INTEGER")
                db.execSQL("ALTER TABLE transactions ADD COLUMN affectsBalance INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE transactions ADD COLUMN receiptImagePath TEXT")
                db.execSQL("ALTER TABLE transactions ADD COLUMN smsSourceKey TEXT")
                db.execSQL("ALTER TABLE transactions ADD COLUMN bankName TEXT")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_transactions_smsSourceKey ON transactions(smsSourceKey)")
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS pending_bank_events (
                        sourceKey TEXT NOT NULL PRIMARY KEY,
                        sender TEXT NOT NULL,
                        bankName TEXT NOT NULL,
                        rawBody TEXT NOT NULL,
                        timestamp INTEGER NOT NULL,
                        amountInToman INTEGER NOT NULL,
                        rawAmountInUnit INTEGER NOT NULL,
                        isRialSource INTEGER NOT NULL,
                        suggestedType TEXT NOT NULL,
                        suggestedTitle TEXT NOT NULL,
                        cardLast4 TEXT,
                        remainingBalanceToman INTEGER,
                        sourceChannel TEXT NOT NULL DEFAULT 'اعلان'
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS dismissed_sms (
                        sourceKey TEXT NOT NULL PRIMARY KEY,
                        dismissedAt INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "hesab_ketab.db"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                CoroutineScope(Dispatchers.IO).launch {
                    seedIfEmpty(instance)
                }
                instance
            }
        }

        suspend fun seedIfEmpty(db: AppDatabase) {
            if (db.accountDao().getAll().isEmpty()) {
                db.accountDao().insert(
                    AccountEntity(
                        name = "کارت بانکی اصلی",
                        cardLast4 = "۶۲۱۹",
                        initialBalance = 0L,
                        colorHex = 0xFF7C3AED,
                        iconName = "credit_card"
                    )
                )
                db.accountDao().insert(
                    AccountEntity(
                        name = "کیف پول نقد",
                        cardLast4 = "",
                        initialBalance = 0L,
                        colorHex = 0xFFF59E0B,
                        iconName = "wallet"
                    )
                )
                db.accountDao().insert(
                    AccountEntity(
                        name = "حساب پس‌انداز",
                        cardLast4 = "۰۳۹۰",
                        initialBalance = 0L,
                        colorHex = 0xFF10B981,
                        iconName = "savings"
                    )
                )
            }

            if (db.categoryDao().getAll().isEmpty()) {
                val defaults = listOf(
                    CategoryEntity(name = "خوراک و کافه", type = TransactionType.EXPENSE, iconName = "restaurant", colorHex = 0xFFFF5C35, isDefault = true),
                    CategoryEntity(name = "حمل‌ونقل و بنزین", type = TransactionType.EXPENSE, iconName = "directions_car", colorHex = 0xFFF59E0B, isDefault = true),
                    CategoryEntity(name = "مسکن و قبوض", type = TransactionType.EXPENSE, iconName = "home", colorHex = 0xFF8B5CF6, isDefault = true),
                    CategoryEntity(name = "خرید و پوشاک", type = TransactionType.EXPENSE, iconName = "shopping_bag", colorHex = 0xFFEC4899, isDefault = true),
                    CategoryEntity(name = "سلامت و درمان", type = TransactionType.EXPENSE, iconName = "medical_services", colorHex = 0xFF10B981, isDefault = true),
                    CategoryEntity(name = "تفریح و سفر", type = TransactionType.EXPENSE, iconName = "flight", colorHex = 0xFF06B6D4, isDefault = true),
                    CategoryEntity(name = "آموزش و کتاب", type = TransactionType.EXPENSE, iconName = "school", colorHex = 0xFF3B82F6, isDefault = true),
                    CategoryEntity(name = "اینترنت و اشتراک", type = TransactionType.EXPENSE, iconName = "wifi", colorHex = 0xFF6366F1, isDefault = true),
                    CategoryEntity(name = "سایر خرج‌ها", type = TransactionType.EXPENSE, iconName = "more_horiz", colorHex = 0xFF64748B, isDefault = true),
                    CategoryEntity(name = "حقوق و دستمزد", type = TransactionType.INCOME, iconName = "payments", colorHex = 0xFF10B981, isDefault = true),
                    CategoryEntity(name = "پروژه و فروش", type = TransactionType.INCOME, iconName = "work", colorHex = 0xFF14B8A6, isDefault = true),
                    CategoryEntity(name = "سود و سرمایه‌گذاری", type = TransactionType.INCOME, iconName = "trending_up", colorHex = 0xFF3B82F6, isDefault = true),
                    CategoryEntity(name = "هدیه و پاداش", type = TransactionType.INCOME, iconName = "card_giftcard", colorHex = 0xFFF59E0B, isDefault = true),
                    CategoryEntity(name = "سایر واریزی‌ها", type = TransactionType.INCOME, iconName = "add_circle", colorHex = 0xFF64748B, isDefault = true)
                )
                db.categoryDao().insertAll(defaults)
            }
        }
    }
}
