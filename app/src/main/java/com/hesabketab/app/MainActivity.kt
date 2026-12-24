package com.hesabketab.app

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Handshake
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.hesabketab.app.data.model.TransactionEntity
import com.hesabketab.app.data.model.TransactionType
import com.hesabketab.app.ui.components.AddEditTransactionSheet
import com.hesabketab.app.ui.components.DockNavItem
import com.hesabketab.app.ui.components.FloatingPillBottomDock
import com.hesabketab.app.ui.components.ReceiptPreviewDialog
import com.hesabketab.app.ui.screens.AccountsSettingsScreen
import com.hesabketab.app.ui.screens.AnalyticsScreen
import com.hesabketab.app.ui.screens.DashboardScreen
import com.hesabketab.app.ui.screens.DebtReceivableScreen
import com.hesabketab.app.ui.screens.SmsInboxSheet
import com.hesabketab.app.ui.screens.TransactionsScreen
import com.hesabketab.app.ui.theme.HesabKetabTheme
import com.hesabketab.app.ui.theme.LocalHesabPalette
import com.hesabketab.app.ui.viewmodel.AccountingViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private enum class AppTab(val id: String, val label: String) {
    DASHBOARD("dashboard", "خانه"),
    TRANSACTIONS("transactions", "تراکنش"),
    DEBTS("debts", "طلب/بدهی"),
    ANALYTICS("analytics", "گزارش"),
    ACCOUNTS("accounts", "حساب‌ها")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            HesabKetabRoot(activity = this)
        }
    }
}

@Composable
private fun HesabKetabRoot(
    activity: ComponentActivity,
    vm: AccountingViewModel = viewModel()
) {
    val state by vm.uiState.collectAsState()
    HesabKetabTheme(
        themeStyle = state.themeStyle,
        fontStyle = state.fontStyle
    ) {
        val isDark = LocalHesabPalette.current.isDark
        DisposableEffect(isDark) {
            activity.enableEdgeToEdge(
                statusBarStyle = if (isDark) {
                    SystemBarStyle.dark(AndroidColor.TRANSPARENT)
                } else {
                    SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
                },
                navigationBarStyle = if (isDark) {
                    SystemBarStyle.dark(AndroidColor.TRANSPARENT)
                } else {
                    SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
                }
            )
            onDispose {}
        }

        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            HesabKetabMainScreen(vm = vm)
        }
    }
}

@Composable
private fun HesabKetabMainScreen(
    vm: AccountingViewModel
) {
    val state by vm.uiState.collectAsState()
    val palette = LocalHesabPalette.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var currentTab by remember { mutableStateOf(AppTab.DASHBOARD) }
    var showTransactionSheet by remember { mutableStateOf(false) }
    var sheetInitialType by remember { mutableStateOf(TransactionType.EXPENSE) }
    var editingTransaction by remember { mutableStateOf<TransactionEntity?>(null) }
    var showSmsInbox by remember { mutableStateOf(false) }
    var previewReceipt by remember { mutableStateOf<Pair<String, String>?>(null) }

    // Preserve scroll positions seamlessly across tab switches
    val dashboardListState = rememberSaveable(saver = LazyListState.Saver) { LazyListState() }
    val txListState = rememberSaveable(saver = LazyListState.Saver) { LazyListState() }
    val debtsListState = rememberSaveable(saver = LazyListState.Saver) { LazyListState() }
    val analyticsListState = rememberSaveable(saver = LazyListState.Saver) { LazyListState() }
    val accountsListState = rememberSaveable(saver = LazyListState.Saver) { LazyListState() }

    val exportCsvLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                try {
                    val csv = withContext(Dispatchers.IO) { vm.repository.exportCsv() }
                    withContext(Dispatchers.IO) {
                        context.contentResolver.openOutputStream(uri)?.use { out ->
                            out.write(csv.toByteArray(Charsets.UTF_8))
                        }
                    }
                    snackbarHostState.showSnackbar("فایل اکسل (CSV) با موفقیت ذخیره شد")
                } catch (e: Exception) {
                    snackbarHostState.showSnackbar("خطا در ذخیره فایل: ${e.localizedMessage}")
                }
            }
        }
    }

    val exportJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                try {
                    val json = withContext(Dispatchers.IO) { vm.repository.exportBackupJson() }
                    withContext(Dispatchers.IO) {
                        context.contentResolver.openOutputStream(uri)?.use { out ->
                            out.write(json.toByteArray(Charsets.UTF_8))
                        }
                    }
                    snackbarHostState.showSnackbar("فایل پشتیبان با موفقیت ذخیره شد")
                } catch (e: Exception) {
                    snackbarHostState.showSnackbar("خطا در پشتیبان‌گیری: ${e.localizedMessage}")
                }
            }
        }
    }

    val restoreJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                try {
                    val json = withContext(Dispatchers.IO) {
                        context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                    }
                    if (!json.isNullOrBlank()) {
                        withContext(Dispatchers.IO) { vm.repository.restoreBackupJson(json) }
                        snackbarHostState.showSnackbar("اطلاعات با موفقیت بازیابی شد")
                    }
                } catch (_: Exception) {
                    snackbarHostState.showSnackbar("فایل پشتیبان معتبر نیست")
                }
            }
        }
    }

    val dockItems = remember {
        listOf(
            DockNavItem(AppTab.DASHBOARD.id, AppTab.DASHBOARD.label, Icons.Rounded.Home),
            DockNavItem(AppTab.TRANSACTIONS.id, AppTab.TRANSACTIONS.label, Icons.AutoMirrored.Rounded.ReceiptLong),
            DockNavItem(AppTab.DEBTS.id, AppTab.DEBTS.label, Icons.Rounded.Handshake),
            DockNavItem(AppTab.ANALYTICS.id, AppTab.ANALYTICS.label, Icons.Rounded.BarChart),
            DockNavItem(AppTab.ACCOUNTS.id, AppTab.ACCOUNTS.label, Icons.Rounded.AccountBalanceWallet)
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
    ) {
        Scaffold(
            containerColor = palette.background,
            snackbarHost = {
                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier.padding(bottom = 92.dp)
                )
            }
        ) { innerPadding ->
            val contentModifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(bottom = innerPadding.calculateBottomPadding())

            Crossfade(
                targetState = currentTab,
                animationSpec = tween(durationMillis = 200),
                label = "tabCrossfade"
            ) { tab ->
                when (tab) {
                    AppTab.DASHBOARD -> DashboardScreen(
                        state = state,
                        listState = dashboardListState,
                        onPreviousMonth = vm::previousMonth,
                        onNextMonth = vm::nextMonth,
                        onToggleTheme = vm::toggleThemeStyle,
                        onOpenSmsInbox = { showSmsInbox = true },
                        onOpenSearch = { currentTab = AppTab.TRANSACTIONS },
                        onQuickCreate = { initialType ->
                            editingTransaction = null
                            sheetInitialType = initialType
                            showTransactionSheet = true
                        },
                        onEditTransaction = {
                            editingTransaction = it
                            sheetInitialType = it.type
                            showTransactionSheet = true
                        },
                        onSeeAllTransactions = { currentTab = AppTab.TRANSACTIONS },
                        onSeeDebts = { currentTab = AppTab.DEBTS },
                        onManageAccounts = { currentTab = AppTab.ACCOUNTS },
                        onReceiptClick = { path, title -> previewReceipt = path to title },
                        onImportLiveSms = { sms ->
                            val accId = state.accounts.firstOrNull()?.account?.id ?: 0L
                            val catId = state.categories.firstOrNull {
                                it.type == sms.suggestedType
                            }?.id
                            if (accId != 0L) {
                                vm.quickImportSms(sms, sms.suggestedType, accId, catId)
                                scope.launch {
                                    snackbarHostState.showSnackbar("پیامک با موفقیت ثبت شد")
                                }
                            }
                        },
                        onDismissLiveSms = vm::dismissLiveSmsBanner,
                        modifier = contentModifier
                    )

                    AppTab.TRANSACTIONS -> TransactionsScreen(
                        state = state,
                        listState = txListState,
                        onPreviousMonth = vm::previousMonth,
                        onNextMonth = vm::nextMonth,
                        onSearchChange = vm::setSearchQuery,
                        onFilterTypeChange = vm::setFilterType,
                        onOpenSmsInbox = { showSmsInbox = true },
                        onEditTransaction = {
                            editingTransaction = it
                            sheetInitialType = it.type
                            showTransactionSheet = true
                        },
                        onDeleteTransaction = vm::deleteTransaction,
                        onReceiptClick = { path, title -> previewReceipt = path to title },
                        modifier = contentModifier
                    )

                    AppTab.DEBTS -> DebtReceivableScreen(
                        state = state,
                        listState = debtsListState,
                        onAddReceivable = {
                            editingTransaction = null
                            sheetInitialType = TransactionType.RECEIVABLE
                            showTransactionSheet = true
                        },
                        onAddDebt = {
                            editingTransaction = null
                            sheetInitialType = TransactionType.DEBT
                            showTransactionSheet = true
                        },
                        onEditTransaction = {
                            editingTransaction = it
                            sheetInitialType = it.type
                            showTransactionSheet = true
                        },
                        onDeleteTransaction = vm::deleteTransaction,
                        onSettle = { tx, accId, cashFlow ->
                            vm.settleDebtOrReceivable(tx, accId, cashFlow)
                            scope.launch {
                                snackbarHostState.showSnackbar("تسویه با موفقیت ثبت شد ✓")
                            }
                        },
                        onReceiptClick = { path, title -> previewReceipt = path to title },
                        modifier = contentModifier
                    )

                    AppTab.ANALYTICS -> AnalyticsScreen(
                        state = state,
                        listState = analyticsListState,
                        onPreviousMonth = vm::previousMonth,
                        onNextMonth = vm::nextMonth,
                        modifier = contentModifier
                    )

                    AppTab.ACCOUNTS -> AccountsSettingsScreen(
                        state = state,
                        listState = accountsListState,
                        onPreviousMonth = vm::previousMonth,
                        onNextMonth = vm::nextMonth,
                        onSaveAccount = vm::saveAccount,
                        onDeleteAccount = vm::deleteAccount,
                        onSaveCategory = vm::saveCategory,
                        onSaveBudget = vm::saveBudget,
                        onDeleteBudget = vm::deleteBudget,
                        onThemeStyleChange = vm::setThemeStyle,
                        onFontStyleChange = vm::setFontStyle,
                        onCurrencyChange = vm::setCurrencyUnit,
                        onPersianDigitsChange = vm::setUsePersianDigits,
                        onExportCsv = { exportCsvLauncher.launch("hesab_ketab_transactions.csv") },
                        onExportBackupJson = { exportJsonLauncher.launch("hesab_ketab_backup.json") },
                        onRestoreBackupJson = { restoreJsonLauncher.launch(arrayOf("application/json", "*/*")) },
                        modifier = contentModifier
                    )
                }
            }
        }

        FloatingPillBottomDock(
            items = dockItems,
            selectedId = currentTab.id,
            onSelect = { selectedId ->
                currentTab = AppTab.entries.firstOrNull { it.id == selectedId } ?: AppTab.DASHBOARD
            },
            onCreateClick = {
                editingTransaction = null
                sheetInitialType = when (currentTab) {
                    AppTab.DEBTS -> TransactionType.RECEIVABLE
                    else -> TransactionType.EXPENSE
                }
                showTransactionSheet = true
            },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
        )
    }

    if (showTransactionSheet) {
        AddEditTransactionSheet(
            existing = editingTransaction,
            initialType = sheetInitialType,
            accounts = state.accounts.map { it.account },
            categories = state.categories,
            knownPersons = state.knownPersonNames,
            currencyUnit = state.currencyUnit,
            persianDigits = state.usePersianDigits,
            onDismiss = { showTransactionSheet = false },
            onSave = { tx ->
                vm.saveTransaction(tx)
                showTransactionSheet = false
            }
        )
    }

    if (showSmsInbox) {
        SmsInboxSheet(
            state = state,
            onDismiss = { showSmsInbox = false },
            onPermissionResult = vm::onSmsPermissionChanged,
            onRefreshSms = vm::refreshBankSmsInbox,
            onLoadSamples = vm::loadSampleSmsForPreview,
            onParsePastedSms = vm::parsePastedSms,
            onImportSms = { sms, type, accId, catId ->
                vm.quickImportSms(sms, type, accId, catId)
                scope.launch {
                    snackbarHostState.showSnackbar("تراکنش پیامکی با موفقیت ثبت شد")
                }
            }
        )
    }

    previewReceipt?.let { (path, title) ->
        ReceiptPreviewDialog(
            imagePath = path,
            title = title,
            onDismiss = { previewReceipt = null }
        )
    }
}
