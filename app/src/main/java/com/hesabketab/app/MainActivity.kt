package com.hesabketab.app

import android.graphics.Color as AndroidColor
import android.os.Build
import android.os.Bundle
import android.view.Display
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import com.hesabketab.app.data.model.TransactionEntity
import com.hesabketab.app.data.model.TransactionType
import com.hesabketab.app.ui.components.AddEditTransactionSheet
import com.hesabketab.app.ui.components.DockNavItem
import com.hesabketab.app.ui.components.FloatingPillBottomDock
import com.hesabketab.app.ui.components.ReceiptPreviewDialog
import com.hesabketab.app.ui.screens.AccountEditorDialog
import com.hesabketab.app.ui.screens.AccountsSettingsScreen
import com.hesabketab.app.ui.screens.AnalyticsScreen
import com.hesabketab.app.ui.screens.DashboardScreen
import com.hesabketab.app.ui.screens.SmsInboxSheet
import com.hesabketab.app.ui.screens.SplashPermissionScreen
import com.hesabketab.app.ui.screens.TransactionsScreen
import com.hesabketab.app.ui.theme.HesabKetabTheme
import com.hesabketab.app.ui.theme.LocalHesabPalette
import com.hesabketab.app.ui.viewmodel.AccountingViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private enum class AppTab(val id: String, val label: String) {
    HOME("home", "خانه"),
    CARDS("cards", "کارت‌ها"),
    ANALYTICS("analytics", "تحلیل"),
    PROFILE("profile", "پروفایل")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableNativeMaxRefreshRate()
        enableEdgeToEdge()
        setContent {
            HesabKetabRoot(activity = this)
        }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            enableNativeMaxRefreshRate()
        }
    }

    @Suppress("DEPRECATION")
    private fun enableNativeMaxRefreshRate() {
        try {
            val currentDisplay: Display? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                display
            } else {
                windowManager.defaultDisplay
            }
            val currentMode = currentDisplay?.mode ?: return
            val modes = currentDisplay.supportedModes ?: return
            val bestMode = modes
                .filter {
                    it.physicalWidth == currentMode.physicalWidth &&
                        it.physicalHeight == currentMode.physicalHeight
                }
                .maxByOrNull { it.refreshRate } ?: currentMode

            window.attributes = window.attributes.apply {
                preferredDisplayModeId = bestMode.modeId
                preferredRefreshRate = bestMode.refreshRate
            }
        } catch (_: Exception) {
        }
    }
}

@Composable
private fun HesabKetabRoot(
    activity: ComponentActivity,
    vm: AccountingViewModel = viewModel()
) {
    val state by vm.uiState.collectAsState()
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                vm.refreshPermissionStates()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    HesabKetabTheme(themeStyle = state.themeStyle) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            if (!state.onboardingDone) {
                val isDark = LocalHesabPalette.current.isDark
                DisposableEffect(isDark) {
                    activity.enableEdgeToEdge(
                        statusBarStyle = if (isDark) SystemBarStyle.dark(AndroidColor.TRANSPARENT)
                        else SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT),
                        navigationBarStyle = if (isDark) SystemBarStyle.dark(AndroidColor.TRANSPARENT)
                        else SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
                    )
                    onDispose {}
                }
                SplashPermissionScreen(
                    state = state,
                    onRefreshPermissions = vm::refreshPermissionStates,
                    onSmsPermissionResult = vm::onSmsPermissionChanged,
                    onContinueToApp = vm::completeOnboarding
                )
            } else {
                HesabKetabMainScreen(activity = activity, vm = vm)
            }
        }
    }
}

@Composable
private fun HesabKetabMainScreen(
    activity: ComponentActivity,
    vm: AccountingViewModel
) {
    val state by vm.uiState.collectAsState()
    val palette = LocalHesabPalette.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val stateHolder = rememberSaveableStateHolder()

    var currentTab by remember { mutableStateOf(AppTab.HOME) }
    var cardsSection by rememberSaveable { mutableIntStateOf(0) } // 0 = tx, 1 = debt, 2 = receipts
    var hideBalances by rememberSaveable { mutableStateOf(false) }

    var showTransactionSheet by remember { mutableStateOf(false) }
    var sheetInitialType by remember { mutableStateOf(TransactionType.EXPENSE) }
    var sheetInitialPerson by remember { mutableStateOf("") }
    var editingTransaction by remember { mutableStateOf<TransactionEntity?>(null) }

    var showAddAccountDialog by remember { mutableStateOf(false) }
    var showSmsInbox by remember { mutableStateOf(false) }
    var previewReceipt by remember { mutableStateOf<Pair<String, String>?>(null) }

    // Use light status bar icons on Purple Home Hero, and adaptive dark/light icons on other tabs
    val useWhiteStatusBarIcons = palette.isDark || currentTab == AppTab.HOME
    DisposableEffect(useWhiteStatusBarIcons, palette.isDark) {
        activity.enableEdgeToEdge(
            statusBarStyle = if (useWhiteStatusBarIcons) {
                SystemBarStyle.dark(AndroidColor.TRANSPARENT)
            } else {
                SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
            },
            navigationBarStyle = if (palette.isDark) {
                SystemBarStyle.dark(AndroidColor.TRANSPARENT)
            } else {
                SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
            }
        )
        onDispose {}
    }

    val homeListState = rememberSaveable(saver = LazyListState.Saver) { LazyListState() }
    val cardsListState = rememberSaveable(saver = LazyListState.Saver) { LazyListState() }
    val analyticsListState = rememberSaveable(saver = LazyListState.Saver) { LazyListState() }
    val profileListState = rememberSaveable(saver = LazyListState.Saver) { LazyListState() }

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
            DockNavItem(AppTab.HOME.id, AppTab.HOME.label, Icons.Rounded.Home),
            DockNavItem(AppTab.CARDS.id, AppTab.CARDS.label, Icons.Rounded.CreditCard),
            DockNavItem(AppTab.ANALYTICS.id, AppTab.ANALYTICS.label, Icons.Rounded.BarChart),
            DockNavItem(AppTab.PROFILE.id, AppTab.PROFILE.label, Icons.Rounded.Person)
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
    ) {
        Scaffold(
            containerColor = palette.background,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                FloatingPillBottomDock(
                    items = dockItems,
                    selectedId = currentTab.id,
                    onSelect = { selectedId ->
                        currentTab = AppTab.entries.firstOrNull { it.id == selectedId } ?: AppTab.HOME
                    }
                )
            }
        ) { innerPadding ->
            val contentModifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding())

            // Direct zero-overlap tab switching with SaveableStateProvider for 120Hz responsiveness
            stateHolder.SaveableStateProvider(currentTab.id) {
                when (currentTab) {
                    AppTab.HOME -> DashboardScreen(
                        state = state,
                        hideBalances = hideBalances,
                        onToggleHideBalances = { hideBalances = !hideBalances },
                        listState = homeListState,
                        onPreviousMonth = vm::previousMonth,
                        onNextMonth = vm::nextMonth,
                        onEditUserName = vm::setUserName,
                        onOpenSmsInbox = { showSmsInbox = true },
                        onOpenSearch = {
                            cardsSection = 0
                            currentTab = AppTab.CARDS
                        },
                        onOpenProfile = { currentTab = AppTab.PROFILE },
                        onSelectAccountFilter = vm::setAccountFilter,
                        onAddAccount = { showAddAccountDialog = true },
                        onOpenQuickCreate = { type, person ->
                            editingTransaction = null
                            sheetInitialType = type
                            sheetInitialPerson = person
                            showTransactionSheet = true
                        },
                        onOpenDebts = {
                            cardsSection = 1
                            currentTab = AppTab.CARDS
                        },
                        onOpenAnalytics = { currentTab = AppTab.ANALYTICS },
                        onSeeAllTransactions = {
                            cardsSection = 0
                            currentTab = AppTab.CARDS
                        },
                        onEditTransaction = {
                            editingTransaction = it
                            sheetInitialType = it.type
                            sheetInitialPerson = it.personName
                            showTransactionSheet = true
                        },
                        onReceiptClick = { path, title -> previewReceipt = path to title },
                        onDismissLiveSms = vm::dismissLiveSmsBanner,
                        modifier = contentModifier
                    )

                    AppTab.CARDS -> TransactionsScreen(
                        state = state,
                        hideBalances = hideBalances,
                        selectedSection = cardsSection,
                        onSectionChange = { cardsSection = it },
                        listState = cardsListState,
                        onOpenProfile = { currentTab = AppTab.PROFILE },
                        onOpenSmsInbox = { showSmsInbox = true },
                        onPreviousMonth = vm::previousMonth,
                        onNextMonth = vm::nextMonth,
                        onSearchChange = vm::setSearchQuery,
                        onFilterTypeChange = vm::setFilterType,
                        onAccountFilterChange = vm::setAccountFilter,
                        onAddAccount = { showAddAccountDialog = true },
                        onQuickCreate = { type ->
                            editingTransaction = null
                            sheetInitialType = type
                            sheetInitialPerson = ""
                            showTransactionSheet = true
                        },
                        onEditTransaction = {
                            editingTransaction = it
                            sheetInitialType = it.type
                            sheetInitialPerson = it.personName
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
                        onOpenSmsInbox = { showSmsInbox = true },
                        onOpenProfile = { currentTab = AppTab.PROFILE },
                        onPreviousMonth = vm::previousMonth,
                        onNextMonth = vm::nextMonth,
                        onSeeAllTransactions = {
                            cardsSection = 0
                            currentTab = AppTab.CARDS
                        },
                        onEditTransaction = {
                            editingTransaction = it
                            sheetInitialType = it.type
                            sheetInitialPerson = it.personName
                            showTransactionSheet = true
                        },
                        onReceiptClick = { path, title -> previewReceipt = path to title },
                        modifier = contentModifier
                    )

                    AppTab.PROFILE -> AccountsSettingsScreen(
                        state = state,
                        listState = profileListState,
                        onOpenSmsInbox = { showSmsInbox = true },
                        onEditUserName = vm::setUserName,
                        onPreviousMonth = vm::previousMonth,
                        onNextMonth = vm::nextMonth,
                        onSaveAccount = vm::saveAccount,
                        onDeleteAccount = vm::deleteAccount,
                        onSaveCategory = vm::saveCategory,
                        onSaveBudget = vm::saveBudget,
                        onDeleteBudget = vm::deleteBudget,
                        onThemeStyleChange = vm::setThemeStyle,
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
    }

    if (showTransactionSheet) {
        AddEditTransactionSheet(
            existing = editingTransaction,
            initialType = sheetInitialType,
            initialPerson = sheetInitialPerson,
            userName = state.userName,
            unimportedSmsCount = state.unimportedSmsCount,
            accounts = state.accounts,
            categories = state.categories,
            knownPersons = state.knownPersonNames,
            currencyUnit = state.currencyUnit,
            persianDigits = state.usePersianDigits,
            onOpenSmsInbox = {
                showTransactionSheet = false
                showSmsInbox = true
            },
            onOpenProfile = {
                showTransactionSheet = false
                currentTab = AppTab.PROFILE
            },
            onDismiss = { showTransactionSheet = false },
            onSave = { tx ->
                vm.saveTransaction(tx)
                showTransactionSheet = false
                scope.launch {
                    snackbarHostState.showSnackbar("با موفقیت ثبت شد ✓")
                }
            }
        )
    }

    if (showAddAccountDialog) {
        AccountEditorDialog(
            existing = null,
            currencyUnit = state.currencyUnit,
            onDismiss = { showAddAccountDialog = false },
            onSave = { acc ->
                vm.saveAccount(acc)
                showAddAccountDialog = false
                scope.launch {
                    snackbarHostState.showSnackbar("حساب جدید اضافه شد ✓")
                }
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
            onDismissBankSms = vm::dismissBankSms,
            onImportEvent = { sms, type, accId, catId, customTitle, personName ->
                vm.importBankEvent(sms, type, accId, catId, customTitle, personName)
                scope.launch {
                    snackbarHostState.showSnackbar("در لیست اصلی ثبت شد ✓")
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
