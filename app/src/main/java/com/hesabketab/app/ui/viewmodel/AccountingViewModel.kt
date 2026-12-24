package com.hesabketab.app.ui.viewmodel

import android.Manifest
import android.app.Application
import android.content.Context
import android.content.pm.PackageManager
import androidx.core.app.NotificationManagerCompat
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
import com.hesabketab.app.sms.toParsedSms
import com.hesabketab.app.ui.theme.AppThemeStyle
import com.hesabketab.app.util.Formatters
import com.hesabketab.app.util.JalaliDate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Calendar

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

data class DailySpendingItem(
    val shortLabel: String,
    val fullLabel: String,
    val amount: Long,
    val isHighlighted: Boolean = false
)

data class BudgetProgress(
    val budget: BudgetEntity,
    val category: CategoryEntity,
    val spent: Long,
    val progress: Float
)

data class AccountingUiState(
    val selectedMonth: JalaliDate = JalaliDate.today().copy(day = 1),
    val userName: String = "کاربر عزیز",
    val currencyUnit: CurrencyUnit = CurrencyUnit.TOMAN,
    val usePersianDigits: Boolean = true,
    val themeStyle: AppThemeStyle = AppThemeStyle.SOFT_PASTEL,
    val onboardingDone: Boolean = false,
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
    val previousMonthExpense: Long = 0L,
    val expenseDeltaPercent: Int? = null,
    val dailySpending: List<DailySpendingItem> = emptyList(),
    val expenseBreakdown: List<CategoryBreakdown> = emptyList(),
    val monthlyTrend: List<MonthlyTrendItem> = emptyList(),
    val budgetProgressList: List<BudgetProgress> = emptyList(),
    val searchQuery: String = "",
    val filterType: TransactionType? = null,
    val selectedAccountIdFilter: Long? = null,
    val hasSmsPermission: Boolean = false,
    val hasNotificationAccess: Boolean = false,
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
    private val userName = MutableStateFlow(
        prefs.getString("user_name", "کاربر عزیز")?.ifBlank { "کاربر عزیز" } ?: "کاربر عزیز"
    )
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
    private val onboardingDone = MutableStateFlow(prefs.getBoolean("onboarding_done", false))
    private val searchQuery = MutableStateFlow("")
    private val filterType = MutableStateFlow<TransactionType?>(null)
    private val selectedAccountIdFilter = MutableStateFlow<Long?>(null)

    private val hasSmsPermission = MutableStateFlow(checkSmsPermission())
    private val hasNotificationAccess = MutableStateFlow(checkNotificationListenerPermission())
    private val isLoadingSms = MutableStateFlow(false)
    private val deviceSmsList = MutableStateFlow<List<ParsedBankSms>>(emptyList())
    private val latestLiveSms = MutableStateFlow<ParsedBankSms?>(null)

    init {
        if (hasSmsPermission.value) {
            refreshBankSmsInbox()
        }
        viewModelScope.launch {
            LiveSmsBus.incoming.collect { sms ->
                latestLiveSms.value = sms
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

    private fun checkNotificationListenerPermission(): Boolean {
        val ctx = getApplication<Application>()
        return NotificationManagerCompat.getEnabledListenerPackages(ctx).contains(ctx.packageName)
    }

    fun refreshPermissionStates() {
        val smsGranted = checkSmsPermission()
        val notifGranted = checkNotificationListenerPermission()
        val changedToGranted = !hasSmsPermission.value && smsGranted
        hasSmsPermission.value = smsGranted
        hasNotificationAccess.value = notifGranted
        if (changedToGranted || (smsGranted && deviceSmsList.value.isEmpty())) {
            refreshBankSmsInbox()
        }
    }

    fun completeOnboarding() {
        onboardingDone.value = true
        prefs.edit().putBoolean("onboarding_done", true).apply()
        if (checkSmsPermission()) {
            refreshBankSmsInbox()
        }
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
            deviceSmsList.value = list
            isLoadingSms.value = false
        }
    }

    fun loadSampleSmsForPreview() {
        val samples = BankSmsParser.sampleMessages()
        viewModelScope.launch(Dispatchers.IO) {
            samples.forEach { repository.savePendingBankEvent(it.toEntity()) }
        }
    }

    fun parsePastedSms(text: String): ParsedBankSms? {
        val parsed = BankSmsParser.parse(
            sender = "پیامک دستی",
            body = text,
            timestamp = System.currentTimeMillis(),
            idHint = "manual_${text.hashCode()}_${System.currentTimeMillis() / 1000}",
            sourceChannel = "پیامک",
            requireBalanceKeyword = false
        )
        if (parsed != null) {
            viewModelScope.launch(Dispatchers.IO) {
                repository.savePendingBankEvent(parsed.toEntity())
            }
        }
        return parsed
    }

    fun dismissBankSms(sourceKey: String) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.dismissBankEvent(sourceKey)
        }
        if (latestLiveSms.value?.sourceKey == sourceKey) {
            latestLiveSms.value = null
        }
    }

    fun dismissLiveSmsBanner() {
        latestLiveSms.value = null
    }

    private val currentBudgets = selectedMonth.flatMapLatest { m ->
        repository.observeBudgets(m.year, m.month)
    }

    private data class SettingsState(
        val month: JalaliDate,
        val userName: String,
        val unit: CurrencyUnit,
        val persianDigits: Boolean,
        val theme: AppThemeStyle,
        val onboardingDone: Boolean,
        val query: String,
        val typeFilter: TransactionType?,
        val accountIdFilter: Long?
    )

    private val settingsFlow = combine(
        combine(selectedMonth, userName, currencyUnit, usePersianDigits) { m, name, u, d ->
            Triple(m, name, u to d)
        },
        combine(themeStyle, onboardingDone, searchQuery, filterType, selectedAccountIdFilter) { t, ob, q, f, accF ->
            Triple(t to ob, q, f to accF)
        }
    ) { left, right ->
        SettingsState(
            month = left.first,
            userName = left.second,
            unit = left.third.first,
            persianDigits = left.third.second,
            theme = right.first.first,
            onboardingDone = right.first.second,
            query = right.second,
            typeFilter = right.third.first,
            accountIdFilter = right.third.second
        )
    }

    private data class SmsState(
        val hasPerm: Boolean,
        val hasNotif: Boolean,
        val loading: Boolean,
        val mergedEvents: List<ParsedBankSms>,
        val importedKeys: Set<String>,
        val liveSms: ParsedBankSms?
    )

    private val smsFlow = combine(
        combine(hasSmsPermission, hasNotificationAccess, isLoadingSms) { p, n, l -> Triple(p, n, l) },
        deviceSmsList,
        repository.observePendingBankEvents(),
        combine(repository.observeImportedSmsKeys(), repository.observeDismissedSmsKeys(), latestLiveSms) { imp, dis, live ->
            Triple(imp.toSet(), dis.toSet(), live)
        }
    ) { flags, devSms, pendingEntities, keysTriple ->
        val (impKeys, disKeys, liveSms) = keysTriple
        val pendingParsed = pendingEntities.map { it.toParsedSms() }
        val map = LinkedHashMap<String, ParsedBankSms>()
        for (item in pendingParsed) {
            if (item.sourceKey !in disKeys) map[item.sourceKey] = item
        }
        for (item in devSms) {
            if (item.sourceKey !in disKeys && item.sourceKey !in map) {
                map[item.sourceKey] = item
            }
        }
        val merged = map.values.sortedByDescending { it.timestamp }
        SmsState(flags.first, flags.second, flags.third, merged, impKeys, liveSms)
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
        withContext(Dispatchers.Default) {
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

            val prevMonth = settings.month.previousMonth()
            val (prevStart, prevEnd) = JalaliDate.monthBoundsMillis(prevMonth.year, prevMonth.month)
            val prevMonthExpense = transactions
                .filter { it.type == TransactionType.EXPENSE && it.timestamp in prevStart..prevEnd }
                .sumOf { it.amount }
            val deltaPct = if (prevMonthExpense > 0L) {
                (((monthlyExpense - prevMonthExpense).toFloat() / prevMonthExpense.toFloat()) * 100f).toInt()
            } else null

            val today = JalaliDate.today()
            val isCurrentMonth = settings.month.year == today.year && settings.month.month == today.month
            val dailyList = if (isCurrentMonth) {
                val cal = Calendar.getInstance().apply {
                    set(Calendar.HOUR_OF_DAY, 0)
                    set(Calendar.MINUTE, 0)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }
                val todayStart = cal.timeInMillis
                val offsetFromSat = (cal.get(Calendar.DAY_OF_WEEK) - Calendar.SATURDAY + 7) % 7
                cal.add(Calendar.DAY_OF_MONTH, -offsetFromSat)
                val shortNames = listOf("ش", "۱ش", "۲ش", "۳ش", "۴ش", "۵ش", "ج")
                val fullNames = listOf("شنبه", "یکشنبه", "دوشنبه", "سه‌شنبه", "چهارشنبه", "پنج‌شنبه", "جمعه")
                (0..6).map { idx ->
                    val s = cal.timeInMillis
                    val e = s + 86_399_999L
                    val amt = transactions
                        .filter { it.type == TransactionType.EXPENSE && it.timestamp in s..e }
                        .sumOf { it.amount }
                    cal.add(Calendar.DAY_OF_MONTH, 1)
                    DailySpendingItem(
                        shortLabel = shortNames[idx],
                        fullLabel = fullNames[idx],
                        amount = amt,
                        isHighlighted = (s == todayStart)
                    )
                }
            } else {
                val totalDays = JalaliDate.daysInMonth(settings.month.year, settings.month.month)
                val firstDay = (totalDays - 6).coerceAtLeast(1)
                val rawItems = (firstDay..totalDays).map { day ->
                    val d = JalaliDate(settings.month.year, settings.month.month, day)
                    val s = d.toEpochMillis(hour = 0, minute = 0)
                    val e = s + 86_399_999L
                    val amt = monthTxAll
                        .filter { it.type == TransactionType.EXPENSE && it.timestamp in s..e }
                        .sumOf { it.amount }
                    val dayStr = if (settings.persianDigits) Formatters.toPersianDigits(day.toString()) else day.toString()
                    Triple(dayStr, d.formatFull(settings.persianDigits), amt)
                }
                val peakAmt = rawItems.maxOfOrNull { it.third } ?: 0L
                rawItems.map { (shortLbl, fullLbl, amt) ->
                    DailySpendingItem(
                        shortLabel = shortLbl,
                        fullLabel = fullLbl,
                        amount = amt,
                        isHighlighted = peakAmt > 0L && amt == peakAmt
                    )
                }
            }

            val categoryMap = categories.associateBy { it.id }

            val filteredMonthlyTx = monthTxAll.filter { tx ->
                val matchesType = settings.typeFilter == null || tx.type == settings.typeFilter
                val matchesAcc = settings.accountIdFilter == null ||
                    tx.accountId == settings.accountIdFilter ||
                    tx.toAccountId == settings.accountIdFilter
                val q = settings.query.trim()
                val matchesQuery = q.isEmpty() ||
                    tx.title.contains(q, ignoreCase = true) ||
                    tx.note.contains(q, ignoreCase = true) ||
                    tx.personName.contains(q, ignoreCase = true) ||
                    (tx.bankName?.contains(q, ignoreCase = true) == true) ||
                    (tx.categoryId?.let { categoryMap[it]?.name?.contains(q, ignoreCase = true) } == true)
                matchesType && matchesAcc && matchesQuery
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

            val unimportedCount = smsState.mergedEvents.count { it.sourceKey !in smsState.importedKeys }

            AccountingUiState(
                selectedMonth = settings.month,
                userName = settings.userName,
                currencyUnit = settings.unit,
                usePersianDigits = settings.persianDigits,
                themeStyle = settings.theme,
                onboardingDone = settings.onboardingDone,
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
                previousMonthExpense = prevMonthExpense,
                expenseDeltaPercent = deltaPct,
                dailySpending = dailyList,
                expenseBreakdown = expenseByCat,
                monthlyTrend = trend,
                budgetProgressList = budgetProgressList,
                searchQuery = settings.query,
                filterType = settings.typeFilter,
                selectedAccountIdFilter = settings.accountIdFilter,
                hasSmsPermission = smsState.hasPerm,
                hasNotificationAccess = smsState.hasNotif,
                isLoadingSms = smsState.loading,
                parsedSmsList = smsState.mergedEvents,
                importedSmsKeys = smsState.importedKeys,
                unimportedSmsCount = unimportedCount,
                latestLiveSms = smsState.liveSms
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AccountingUiState(
            userName = prefs.getString("user_name", "کاربر عزیز")?.ifBlank { "کاربر عزیز" } ?: "کاربر عزیز",
            onboardingDone = prefs.getBoolean("onboarding_done", false),
            hasSmsPermission = checkSmsPermission(),
            hasNotificationAccess = checkNotificationListenerPermission()
        )
    )

    fun setUserName(name: String) {
        val cleaned = name.trim().ifBlank { "کاربر عزیز" }
        userName.value = cleaned
        prefs.edit().putString("user_name", cleaned).apply()
    }

    fun setAccountFilter(accountId: Long?) {
        selectedAccountIdFilter.value = accountId
    }

    fun previousMonth() {
        selectedMonth.value = selectedMonth.value.previousMonth()
    }

    fun nextMonth() {
        selectedMonth.value = selectedMonth.value.nextMonth()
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

    fun saveTransaction(tx: TransactionEntity) {
        viewModelScope.launch { repository.saveTransaction(tx) }
    }

    fun importBankEvent(
        sms: ParsedBankSms,
        targetType: TransactionType,
        accountId: Long,
        categoryId: Long?,
        customTitle: String = "",
        personName: String = ""
    ) {
        val finalTitle = when {
            customTitle.isNotBlank() -> customTitle.trim()
            targetType == TransactionType.RECEIVABLE && personName.isNotBlank() -> "طلب از ${personName.trim()}"
            else -> sms.suggestedTitle
        }
        viewModelScope.launch {
            repository.saveTransaction(
                TransactionEntity(
                    type = targetType,
                    amount = sms.amountInToman,
                    title = finalTitle,
                    note = sms.rawBody,
                    categoryId = if (targetType == TransactionType.RECEIVABLE) null else categoryId,
                    accountId = accountId,
                    timestamp = sms.timestamp,
                    createdAt = System.currentTimeMillis(),
                    personName = personName.trim(),
                    affectsBalance = true, // Actual money movement happened on the bank SMS/notification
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
