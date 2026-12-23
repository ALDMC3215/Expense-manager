package com.hesabketab.app.ui.viewmodel

import android.Manifest
import android.app.Application
import android.content.Context
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.hesabketab.app.data.db.AppDatabase
import com.hesabketab.app.data.model.AccountEntity
import com.hesabketab.app.data.model.BudgetEntity
import com.hesabketab.app.data.model.CategoryEntity
import com.hesabketab.app.data.model.CurrencyUnit
import com.hesabketab.app.data.model.TransactionEntity
import com.hesabketab.app.data.model.TransactionType
import com.hesabketab.app.data.repository.AccountingRepository
import com.hesabketab.app.sms.BankSmsParser
import com.hesabketab.app.sms.LiveSmsBus
import com.hesabketab.app.sms.ParsedBankSms
import com.hesabketab.app.sms.SmsInboxReader
import com.hesabketab.app.ui.theme.AppFontStyle
import com.hesabketab.app.ui.theme.AppThemeStyle
import com.hesabketab.app.util.JalaliDate
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class AccountWithBalance(
    val account: AccountEntity,
    val balance: Long
)

data class CategoryBreakdown(
    val category: CategoryEntity,
    val totalAmount: Long,
    val percentage: Float
)

data class MonthlyTrendItem(
    val year: Int,
    val month: Int,
    val monthLabel: String,
    val income: Long,
    val expense: Long
)

data class BudgetProgress(
    val budget: BudgetEntity,
    val category: CategoryEntity,
    val spent: Long,
    val progress: Float
)

data class AccountingUiState(
    val selectedMonth: JalaliDate = JalaliDate.today().copy(day = 1),
    val currencyUnit: CurrencyUnit = CurrencyUnit.TOMAN,
    val usePersianDigits: Boolean = true,
    val themeStyle: AppThemeStyle = AppThemeStyle.SOFT_PASTEL,
    val fontStyle: AppFontStyle = AppFontStyle.MIKHAK,
    val accounts: List<AccountWithBalance> = emptyList(),
    val totalBalance: Long = 0L,
    val categories: List<CategoryEntity> = emptyList(),
    val allTransactions: List<TransactionEntity> = emptyList(),
    val monthlyTransactions: List<TransactionEntity> = emptyList(),
    val debtAndReceivableTransactions: List<TransactionEntity> = emptyList(),
    val openReceivablesTotal: Long = 0L,
    val openDebtsTotal: Long = 0L,
    val knownPersonNames: List<String> = emptyList(),
    val monthlyIncome: Long = 0L,
    val monthlyExpense: Long = 0L,
    val expenseBreakdown: List<CategoryBreakdown> = emptyList(),
    val monthlyTrend: List<MonthlyTrendItem> = emptyList(),
    val budgetProgressList: List<BudgetProgress> = emptyList(),
    val searchQuery: String = "",
    val filterType: TransactionType? = null,
    val hasSmsPermission: Boolean = false,
    val isLoadingSms: Boolean = false,
    val parsedSmsList: List<ParsedBankSms> = emptyList(),
    val importedSmsKeys: Set<String> = emptySet(),
    val unimportedSmsCount: Int = 0,
    val latestLiveSms: ParsedBankSms? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
class AccountingViewModel(application: Application) : AndroidViewModel(application) {
    private val prefs = application.getSharedPreferences("hesab_ketab_prefs", Context.MODE_PRIVATE)
    private val db = AppDatabase.getInstance(application)
    val repository = AccountingRepository(db)

    private val selectedMonth = MutableStateFlow(JalaliDate.today().copy(day = 1))
    private val currencyUnit = MutableStateFlow(
        if (prefs.getString("currency", "TOMAN") == "RIAL") CurrencyUnit.RIAL else CurrencyUnit.TOMAN
    )
    private val usePersianDigits = MutableStateFlow(prefs.getBoolean("persian_digits", true))
    private val themeStyle = MutableStateFlow(
        if (prefs.getString("theme_style", AppThemeStyle.SOFT_PASTEL.name) == AppThemeStyle.DARK_BENTO.name) {
            AppThemeStyle.DARK_BENTO
        } else {
            AppThemeStyle.SOFT_PASTEL
        }
    )
    private val fontStyle = MutableStateFlow(
        if (prefs.getString("font_style", AppFontStyle.MIKHAK.name) == AppFontStyle.ESTEDAD.name) {
            AppFontStyle.ESTEDAD
        } else {
            AppFontStyle.MIKHAK
        }
    )
    private val searchQuery = MutableStateFlow("")
    private val filterType = MutableStateFlow<TransactionType?>(null)

    private val hasSmsPermission = MutableStateFlow(checkSmsPermission())
    private val isLoadingSms = MutableStateFlow(false)
    private val parsedSmsList = MutableStateFlow<List<ParsedBankSms>>(emptyList())
    private val latestLiveSms = MutableStateFlow<ParsedBankSms?>(null)

    init {
        if (hasSmsPermission.value) {
            refreshBankSmsInbox()
        }
        viewModelScope.launch {
            LiveSmsBus.incoming.collect { sms ->
                latestLiveSms.value = sms
                parsedSmsList.value = listOf(sms) + parsedSmsList.value.filterNot { it.sourceKey == sms.sourceKey }
            }
        }
    }

    private fun checkSmsPermission(): Boolean {
        val ctx = getApplication<Application>()
        return ContextCompat.checkSelfPermission(
            ctx,
            Manifest.permission.READ_SMS
        ) == PackageManager.PERMISSION_GRANTED
    }

    fun onSmsPermissionChanged(granted: Boolean) {
        hasSmsPermission.value = granted || checkSmsPermission()
        if (hasSmsPermission.value) {
            refreshBankSmsInbox()
        }
    }

    fun refreshBankSmsInbox() {
        val ctx = getApplication<Application>()
        if (!checkSmsPermission()) {
            hasSmsPermission.value = false
            return
        }
        hasSmsPermission.value = true
        viewModelScope.launch {
            isLoadingSms.value = true
            val list = SmsInboxReader.readBankMessages(ctx)
            parsedSmsList.value = list
            isLoadingSms.value = false
        }
    }

    fun loadSampleSmsForPreview() {
        val samples = BankSmsParser.sampleMessages()
        val existingKeys = parsedSmsList.value.map { it.sourceKey }.toSet()
        val merged = parsedSmsList.value + samples.filterNot { it.sourceKey in existingKeys }
        parsedSmsList.value = merged.sortedByDescending { it.timestamp }
    }

    fun parsePastedSms(text: String): ParsedBankSms? {
        val parsed = BankSmsParser.parse(
            sender = "پیامک دستی",
            body = text,
            timestamp = System.currentTimeMillis(),
            idHint = "manual_${text.hashCode()}_${System.currentTimeMillis() / 1000}"
        )
        if (parsed != null) {
            parsedSmsList.value = listOf(parsed) + parsedSmsList.value
        }
        return parsed
    }

    fun dismissLiveSmsBanner() {
        latestLiveSms.value = null
    }

    private val currentBudgets = selectedMonth.flatMapLatest { m ->
        repository.observeBudgets(m.year, m.month)
    }

    private data class SettingsState(
        val month: JalaliDate,
        val unit: CurrencyUnit,
        val persianDigits: Boolean,
        val theme: AppThemeStyle,
        val font: AppFontStyle,
        val query: String,
        val typeFilter: TransactionType?
    )

    private val settingsFlow = combine(
        combine(selectedMonth, currencyUnit, usePersianDigits, themeStyle, fontStyle) { m, u, d, t, f ->
            Triple(m, u, Triple(d, t, f))
        },
        searchQuery,
        filterType
    ) { base, query, type ->
        SettingsState(
            month = base.first,
            unit = base.second,
            persianDigits = base.third.first,
            theme = base.third.second,
            font = base.third.third,
            query = query,
            typeFilter = type
        )
    }

    private data class SmsState(
        val hasPerm: Boolean,
        val loading: Boolean,
        val smsList: List<ParsedBankSms>,
        val importedKeys: Set<String>,
        val liveSms: ParsedBankSms?
    )

    private val smsFlow = combine(
        hasSmsPermission,
        isLoadingSms,
        parsedSmsList,
        repository.observeImportedSmsKeys(),
        latestLiveSms
    ) { hasPerm, loading, list, keys, live ->
        SmsState(hasPerm, loading, list, keys.toSet(), live)
    }

    private data class DbDataState(
        val accounts: List<AccountEntity>,
        val categories: List<CategoryEntity>,
        val transactions: List<TransactionEntity>,
        val budgets: List<BudgetEntity>,
        val persons: List<String>
    )

    private val dbDataFlow = combine(
        repository.observeAccounts(),
        repository.observeCategories(),
        repository.observeTransactions(),
        currentBudgets,
        repository.observePersonNames()
    ) { accounts, categories, transactions, budgets, persons ->
        DbDataState(accounts, categories, transactions, budgets, persons)
    }

    val uiState: StateFlow<AccountingUiState> = combine(
        settingsFlow,
        dbDataFlow,
        smsFlow
    ) { settings, dbData, smsState ->
        val accounts = dbData.accounts
        val categories = dbData.categories
        val transactions = dbData.transactions
        val budgets = dbData.budgets

        val accountsWithBalance = accounts.map { acc ->
            var balance = acc.initialBalance
            for (tx in transactions) {
                when (tx.type) {
                    TransactionType.INCOME -> if (tx.accountId == acc.id) balance += tx.amount
                    TransactionType.EXPENSE -> if (tx.accountId == acc.id) balance -= tx.amount
                    TransactionType.TRANSFER -> {
                        if (tx.accountId == acc.id) balance -= tx.amount
                        if (tx.toAccountId == acc.id) balance += tx.amount
                    }
                    TransactionType.RECEIVABLE -> {
                        if (tx.affectsBalance && tx.accountId == acc.id) balance -= tx.amount
                    }
                    TransactionType.DEBT -> {
                        if (tx.affectsBalance && tx.accountId == acc.id) balance += tx.amount
                    }
                }
            }
            AccountWithBalance(acc, balance)
        }
        val totalBalance = accountsWithBalance.sumOf { it.balance }

        val (startMillis, endMillis) = JalaliDate.monthBoundsMillis(
            settings.month.year,
            settings.month.month
        )
        val monthTxAll = transactions.filter { it.timestamp in startMillis..endMillis }

        val monthlyIncome = monthTxAll
            .filter { it.type == TransactionType.INCOME }
            .sumOf { it.amount }
        val monthlyExpense = monthTxAll
            .filter { it.type == TransactionType.EXPENSE }
            .sumOf { it.amount }

        val categoryMap = categories.associateBy { it.id }

        val filteredMonthlyTx = monthTxAll.filter { tx ->
            val matchesType = settings.typeFilter == null || tx.type == settings.typeFilter
            val q = settings.query.trim()
            val matchesQuery = q.isEmpty() ||
                tx.title.contains(q, ignoreCase = true) ||
                tx.note.contains(q, ignoreCase = true) ||
                tx.personName.contains(q, ignoreCase = true) ||
                (tx.bankName?.contains(q, ignoreCase = true) == true) ||
                (tx.categoryId?.let { categoryMap[it]?.name?.contains(q, ignoreCase = true) } == true)
            matchesType && matchesQuery
        }

        val debtAndReceivableList = transactions.filter {
            it.type == TransactionType.RECEIVABLE || it.type == TransactionType.DEBT
        }
        val openReceivablesTotal = debtAndReceivableList
            .filter { it.type == TransactionType.RECEIVABLE && !it.isSettled }
            .sumOf { it.amount }
        val openDebtsTotal = debtAndReceivableList
            .filter { it.type == TransactionType.DEBT && !it.isSettled }
            .sumOf { it.amount }

        // Category breakdown for expenses in selected month
        val expenseByCat = monthTxAll
            .filter { it.type == TransactionType.EXPENSE && it.categoryId != null }
            .groupBy { it.categoryId!! }
            .mapNotNull { (catId, txs) ->
                val cat = categoryMap[catId] ?: return@mapNotNull null
                val sum = txs.sumOf { it.amount }
                val pct = if (monthlyExpense > 0) sum.toFloat() / monthlyExpense.toFloat() else 0f
                CategoryBreakdown(cat, sum, pct)
            }
            .sortedByDescending { it.totalAmount }

        // 6-month trend ending at selectedMonth
        val trendMonths = mutableListOf<JalaliDate>()
        var cursor = settings.month
        repeat(6) {
            trendMonths.add(0, cursor)
            cursor = cursor.previousMonth()
        }
        val trend = trendMonths.map { m ->
            val (s, e) = JalaliDate.monthBoundsMillis(m.year, m.month)
            val mTxs = transactions.filter { it.timestamp in s..e }
            MonthlyTrendItem(
                year = m.year,
                month = m.month,
                monthLabel = m.monthName(),
                income = mTxs.filter { it.type == TransactionType.INCOME }.sumOf { it.amount },
                expense = mTxs.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amount }
            )
        }

        // Budget progress
        val spentByCat = monthTxAll
            .filter { it.type == TransactionType.EXPENSE && it.categoryId != null }
            .groupBy { it.categoryId!! }
            .mapValues { (_, list) -> list.sumOf { it.amount } }

        val budgetProgressList = budgets.mapNotNull { b ->
            val cat = categoryMap[b.categoryId] ?: return@mapNotNull null
            val spent = spentByCat[b.categoryId] ?: 0L
            val prog = if (b.limitAmount > 0) spent.toFloat() / b.limitAmount.toFloat() else 0f
            BudgetProgress(b, cat, spent, prog)
        }.sortedByDescending { it.progress }

        val unimportedCount = smsState.smsList.count { it.sourceKey !in smsState.importedKeys }

        AccountingUiState(
            selectedMonth = settings.month,
            currencyUnit = settings.unit,
            usePersianDigits = settings.persianDigits,
            themeStyle = settings.theme,
            fontStyle = settings.font,
            accounts = accountsWithBalance,
            totalBalance = totalBalance,
            categories = categories,
            allTransactions = transactions,
            monthlyTransactions = filteredMonthlyTx,
            debtAndReceivableTransactions = debtAndReceivableList,
            openReceivablesTotal = openReceivablesTotal,
            openDebtsTotal = openDebtsTotal,
            knownPersonNames = dbData.persons,
            monthlyIncome = monthlyIncome,
            monthlyExpense = monthlyExpense,
            expenseBreakdown = expenseByCat,
            monthlyTrend = trend,
            budgetProgressList = budgetProgressList,
            searchQuery = settings.query,
            filterType = settings.typeFilter,
            hasSmsPermission = smsState.hasPerm,
            isLoadingSms = smsState.loading,
            parsedSmsList = smsState.smsList,
            importedSmsKeys = smsState.importedKeys,
            unimportedSmsCount = unimportedCount,
            latestLiveSms = smsState.liveSms
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AccountingUiState()
    )

    fun previousMonth() {
        selectedMonth.value = selectedMonth.value.previousMonth()
    }

    fun nextMonth() {
        selectedMonth.value = selectedMonth.value.nextMonth()
    }

    fun setMonth(year: Int, month: Int) {
        selectedMonth.value = JalaliDate(year, month, 1)
    }

    fun setSearchQuery(query: String) {
        searchQuery.value = query
    }

    fun setFilterType(type: TransactionType?) {
        filterType.value = type
    }

    fun setCurrencyUnit(unit: CurrencyUnit) {
        currencyUnit.value = unit
        prefs.edit().putString("currency", unit.name).apply()
    }

    fun setUsePersianDigits(enabled: Boolean) {
        usePersianDigits.value = enabled
        prefs.edit().putBoolean("persian_digits", enabled).apply()
    }

    fun toggleThemeStyle() {
        val next = if (themeStyle.value == AppThemeStyle.SOFT_PASTEL) {
            AppThemeStyle.DARK_BENTO
        } else {
            AppThemeStyle.SOFT_PASTEL
        }
        setThemeStyle(next)
    }

    fun setThemeStyle(style: AppThemeStyle) {
        themeStyle.value = style
        prefs.edit().putString("theme_style", style.name).apply()
    }

    fun setFontStyle(style: AppFontStyle) {
        fontStyle.value = style
        prefs.edit().putString("font_style", style.name).apply()
    }

    fun saveTransaction(tx: TransactionEntity) {
        viewModelScope.launch { repository.saveTransaction(tx) }
    }

    fun quickImportSms(
        sms: ParsedBankSms,
        targetType: TransactionType,
        accountId: Long,
        categoryId: Long?,
        personName: String = ""
    ) {
        viewModelScope.launch {
            repository.saveTransaction(
                TransactionEntity(
                    type = targetType,
                    amount = sms.amountInToman,
                    title = sms.suggestedTitle,
                    note = sms.rawBody,
                    categoryId = categoryId,
                    accountId = accountId,
                    timestamp = sms.timestamp,
                    createdAt = System.currentTimeMillis(),
                    personName = personName,
                    affectsBalance = targetType != TransactionType.RECEIVABLE && targetType != TransactionType.DEBT,
                    smsSourceKey = sms.sourceKey,
                    bankName = sms.bankName
                )
            )
            if (latestLiveSms.value?.sourceKey == sms.sourceKey) {
                latestLiveSms.value = null
            }
        }
    }

    fun settleDebtOrReceivable(
        tx: TransactionEntity,
        settlementAccountId: Long?,
        recordCashFlow: Boolean
    ) {
        viewModelScope.launch {
            repository.settleDebtOrReceivable(tx, settlementAccountId, recordCashFlow)
        }
    }

    fun deleteTransaction(tx: TransactionEntity) {
        viewModelScope.launch { repository.deleteTransaction(tx) }
    }

    fun saveAccount(account: AccountEntity) {
        viewModelScope.launch { repository.saveAccount(account) }
    }

    fun deleteAccount(account: AccountEntity) {
        viewModelScope.launch { repository.deleteAccount(account) }
    }

    fun saveCategory(category: CategoryEntity) {
        viewModelScope.launch { repository.saveCategory(category) }
    }

    fun deleteCategory(category: CategoryEntity) {
        viewModelScope.launch { repository.deleteCategory(category) }
    }

    fun saveBudget(categoryId: Long, limitAmount: Long) {
        val m = selectedMonth.value
        viewModelScope.launch {
            repository.saveBudget(
                BudgetEntity(
                    categoryId = categoryId,
                    jalaliYear = m.year,
                    jalaliMonth = m.month,
                    limitAmount = limitAmount
                )
            )
        }
    }

    fun deleteBudget(budget: BudgetEntity) {
        viewModelScope.launch { repository.deleteBudget(budget) }
    }
}
