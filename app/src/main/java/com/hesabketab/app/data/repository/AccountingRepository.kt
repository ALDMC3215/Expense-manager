package com.hesabketab.app.data.repository

import androidx.room.withTransaction
import com.hesabketab.app.data.db.AppDatabase
import com.hesabketab.app.data.model.AccountEntity
import com.hesabketab.app.data.model.BudgetEntity
import com.hesabketab.app.data.model.CategoryEntity
import com.hesabketab.app.data.model.DismissedSmsEntity
import com.hesabketab.app.data.model.PendingBankEventEntity
import com.hesabketab.app.data.model.TransactionEntity
import com.hesabketab.app.data.model.TransactionType
import com.hesabketab.app.util.JalaliDate
import kotlinx.coroutines.flow.Flow
import org.json.JSONArray
import org.json.JSONObject

class AccountingRepository(private val db: AppDatabase) {
    private val accountDao = db.accountDao()
    private val categoryDao = db.categoryDao()
    private val transactionDao = db.transactionDao()
    private val budgetDao = db.budgetDao()
    private val bankEventDao = db.bankEventDao()

    fun observeAccounts(): Flow<List<AccountEntity>> = accountDao.observeAll()
    fun observeCategories(): Flow<List<CategoryEntity>> = categoryDao.observeAll()
    fun observeTransactions(): Flow<List<TransactionEntity>> = transactionDao.observeAll()
    fun observeImportedSmsKeys(): Flow<List<String>> = transactionDao.observeImportedSmsKeys()
    fun observeDismissedSmsKeys(): Flow<List<String>> = bankEventDao.observeDismissedKeys()
    fun observePendingBankEvents(): Flow<List<PendingBankEventEntity>> = bankEventDao.observePendingEvents()
    fun observePersonNames(): Flow<List<String>> = transactionDao.observePersonNames()
    fun observeBudgets(year: Int, month: Int): Flow<List<BudgetEntity>> =
        budgetDao.observeByMonth(year, month)

    suspend fun saveAccount(account: AccountEntity): Long {
        return if (account.id == 0L) accountDao.insert(account)
        else {
            accountDao.update(account)
            account.id
        }
    }

    suspend fun deleteAccount(account: AccountEntity) = accountDao.delete(account)

    suspend fun saveCategory(category: CategoryEntity): Long = categoryDao.insert(category)

    suspend fun deleteCategory(category: CategoryEntity) = categoryDao.delete(category)

    suspend fun saveTransaction(tx: TransactionEntity): Long {
        return db.withTransaction {
            val id = if (tx.id == 0L) transactionDao.insert(tx)
            else {
                transactionDao.update(tx)
                tx.id
            }
            if (!tx.smsSourceKey.isNullOrBlank()) {
                bankEventDao.deletePendingByKey(tx.smsSourceKey)
            }
            id
        }
    }

    suspend fun savePendingBankEvent(event: PendingBankEventEntity) {
        bankEventDao.insertPending(event)
    }

    suspend fun dismissBankEvent(sourceKey: String) {
        db.withTransaction {
            bankEventDao.deletePendingByKey(sourceKey)
            bankEventDao.insertDismissed(DismissedSmsEntity(sourceKey = sourceKey))
        }
    }

    suspend fun settleDebtOrReceivable(
        tx: TransactionEntity,
        settlementAccountId: Long?,
        recordCashFlow: Boolean
    ) {
        val now = System.currentTimeMillis()
        db.withTransaction {
            transactionDao.update(
                tx.copy(
                    isSettled = true,
                    settledAt = now
                )
            )
            if (recordCashFlow && settlementAccountId != null) {
                val settlementType = if (tx.type == TransactionType.RECEIVABLE) {
                    TransactionType.INCOME
                } else {
                    TransactionType.EXPENSE
                }
                val prefix = if (tx.type == TransactionType.RECEIVABLE) "وصول طلب" else "پرداخت بدهی"
                val personPart = if (tx.personName.isNotBlank()) " از/به ${tx.personName}" else ""
                transactionDao.insert(
                    TransactionEntity(
                        type = settlementType,
                        amount = tx.amount,
                        title = "$prefix$personPart",
                        note = tx.title,
                        accountId = settlementAccountId,
                        timestamp = now,
                        createdAt = now,
                        personName = tx.personName,
                        affectsBalance = true
                    )
                )
            }
        }
    }

    suspend fun deleteTransaction(tx: TransactionEntity) = transactionDao.delete(tx)

    suspend fun saveBudget(budget: BudgetEntity): Long = budgetDao.upsert(budget)

    suspend fun deleteBudget(budget: BudgetEntity) = budgetDao.delete(budget)

    suspend fun exportCsv(): String {
        val accounts = accountDao.getAll().associateBy { it.id }
        val categories = categoryDao.getAll().associateBy { it.id }
        val transactions = transactionDao.getAll()

        val sb = StringBuilder()
        sb.append('\uFEFF')
        sb.appendLine("شناسه,نوع,مبلغ (تومان),عنوان,طرف حساب,وضعیت تسویه,دسته‌بندی,حساب مبدا,حساب مقصد,بانک,رسید عکس,تاریخ شمسی,توضیحات")
        for (tx in transactions) {
            val jDate = JalaliDate.fromEpochMillis(tx.timestamp).formatNumeric()
            val catName = tx.categoryId?.let { categories[it]?.name } ?: "-"
            val accName = accounts[tx.accountId]?.name ?: "-"
            val toAccName = tx.toAccountId?.let { accounts[it]?.name } ?: "-"
            val settledLabel = when (tx.type) {
                TransactionType.RECEIVABLE, TransactionType.DEBT ->
                    if (tx.isSettled) "تسویه‌شده" else "باز"
                else -> "-"
            }
            val hasReceipt = if (!tx.receiptImagePath.isNullOrBlank()) "دارد" else "ندارد"
            val cleanTitle = tx.title.replace("\"", "\"\"")
            val cleanNote = tx.note.replace("\"", "\"\"")
            val cleanPerson = tx.personName.replace("\"", "\"\"")
            val bank = (tx.bankName ?: "-").replace("\"", "\"\"")
            sb.appendLine(
                "${tx.id},${tx.type.labelFa},${tx.amount},\"$cleanTitle\",\"$cleanPerson\",\"$settledLabel\",\"$catName\",\"$accName\",\"$toAccName\",\"$bank\",\"$hasReceipt\",$jDate,\"$cleanNote\""
            )
        }
        return sb.toString()
    }

    suspend fun exportBackupJson(): String {
        val accounts = accountDao.getAll()
        val categories = categoryDao.getAll()
        val transactions = transactionDao.getAll()
        val budgets = budgetDao.getAll()

        val root = JSONObject()
        root.put("version", 2)
        root.put("exportedAt", System.currentTimeMillis())

        root.put("accounts", JSONArray().apply {
            accounts.forEach { a ->
                put(JSONObject().apply {
                    put("id", a.id)
                    put("name", a.name)
                    put("cardLast4", a.cardLast4)
                    put("initialBalance", a.initialBalance)
                    put("colorHex", a.colorHex)
                    put("iconName", a.iconName)
                    put("createdAt", a.createdAt)
                })
            }
        })

        root.put("categories", JSONArray().apply {
            categories.forEach { c ->
                put(JSONObject().apply {
                    put("id", c.id)
                    put("name", c.name)
                    put("type", c.type.name)
                    put("iconName", c.iconName)
                    put("colorHex", c.colorHex)
                    put("isDefault", c.isDefault)
                })
            }
        })

        root.put("transactions", JSONArray().apply {
            transactions.forEach { t ->
                put(JSONObject().apply {
                    put("id", t.id)
                    put("type", t.type.name)
                    put("amount", t.amount)
                    put("title", t.title)
                    put("note", t.note)
                    put("categoryId", t.categoryId ?: JSONObject.NULL)
                    put("accountId", t.accountId)
                    put("toAccountId", t.toAccountId ?: JSONObject.NULL)
                    put("timestamp", t.timestamp)
                    put("createdAt", t.createdAt)
                    put("personName", t.personName)
                    put("isSettled", t.isSettled)
                    put("settledAt", t.settledAt ?: JSONObject.NULL)
                    put("affectsBalance", t.affectsBalance)
                    put("receiptImagePath", t.receiptImagePath ?: JSONObject.NULL)
                    put("smsSourceKey", t.smsSourceKey ?: JSONObject.NULL)
                    put("bankName", t.bankName ?: JSONObject.NULL)
                })
            }
        })

        root.put("budgets", JSONArray().apply {
            budgets.forEach { b ->
                put(JSONObject().apply {
                    put("id", b.id)
                    put("categoryId", b.categoryId)
                    put("jalaliYear", b.jalaliYear)
                    put("jalaliMonth", b.jalaliMonth)
                    put("limitAmount", b.limitAmount)
                })
            }
        })

        return root.toString(2)
    }

    suspend fun restoreBackupJson(jsonString: String) {
        val root = JSONObject(jsonString)
        val accountsArr = root.getJSONArray("accounts")
        val categoriesArr = root.getJSONArray("categories")
        val transactionsArr = root.getJSONArray("transactions")
        val budgetsArr = root.getJSONArray("budgets")

        db.withTransaction {
            budgetDao.deleteAll()
            transactionDao.deleteAll()
            categoryDao.deleteAll()
            accountDao.deleteAll()

            for (i in 0 until accountsArr.length()) {
                val o = accountsArr.getJSONObject(i)
                accountDao.insert(
                    AccountEntity(
                        id = o.getLong("id"),
                        name = o.getString("name"),
                        cardLast4 = o.optString("cardLast4", ""),
                        initialBalance = o.getLong("initialBalance"),
                        colorHex = o.getLong("colorHex"),
                        iconName = o.optString("iconName", "wallet"),
                        createdAt = o.optLong("createdAt", System.currentTimeMillis())
                    )
                )
            }

            for (i in 0 until categoriesArr.length()) {
                val o = categoriesArr.getJSONObject(i)
                categoryDao.insert(
                    CategoryEntity(
                        id = o.getLong("id"),
                        name = o.getString("name"),
                        type = TransactionType.valueOf(o.getString("type")),
                        iconName = o.optString("iconName", "category"),
                        colorHex = o.getLong("colorHex"),
                        isDefault = o.optBoolean("isDefault", false)
                    )
                )
            }

            for (i in 0 until transactionsArr.length()) {
                val o = transactionsArr.getJSONObject(i)
                transactionDao.insert(
                    TransactionEntity(
                        id = o.getLong("id"),
                        type = TransactionType.valueOf(o.getString("type")),
                        amount = o.getLong("amount"),
                        title = o.getString("title"),
                        note = o.optString("note", ""),
                        categoryId = if (o.isNull("categoryId")) null else o.getLong("categoryId"),
                        accountId = o.getLong("accountId"),
                        toAccountId = if (o.isNull("toAccountId")) null else o.getLong("toAccountId"),
                        timestamp = o.getLong("timestamp"),
                        createdAt = o.optLong("createdAt", System.currentTimeMillis()),
                        personName = o.optString("personName", ""),
                        isSettled = o.optBoolean("isSettled", false),
                        settledAt = if (o.isNull("settledAt")) null else o.getLong("settledAt"),
                        affectsBalance = o.optBoolean("affectsBalance", true),
                        receiptImagePath = if (o.isNull("receiptImagePath")) null else o.optString("receiptImagePath"),
                        smsSourceKey = if (o.isNull("smsSourceKey")) null else o.optString("smsSourceKey"),
                        bankName = if (o.isNull("bankName")) null else o.optString("bankName")
                    )
                )
            }

            for (i in 0 until budgetsArr.length()) {
                val o = budgetsArr.getJSONObject(i)
                budgetDao.upsert(
                    BudgetEntity(
                        id = o.getLong("id"),
                        categoryId = o.getLong("categoryId"),
                        jalaliYear = o.getInt("jalaliYear"),
                        jalaliMonth = o.getInt("jalaliMonth"),
                        limitAmount = o.getLong("limitAmount")
                    )
                )
            }
        }
    }
}
