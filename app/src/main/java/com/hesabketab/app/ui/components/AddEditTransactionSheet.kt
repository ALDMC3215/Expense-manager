package com.hesabketab.app.ui.components

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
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
import com.hesabketab.app.util.ReceiptManager
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditTransactionSheet(
    existing: TransactionEntity?,
    initialType: TransactionType = TransactionType.EXPENSE,
    accounts: List<AccountEntity>,
    categories: List<CategoryEntity>,
    knownPersons: List<String>,
    currencyUnit: CurrencyUnit,
    persianDigits: Boolean,
    onDismiss: () -> Unit,
    onSave: (TransactionEntity) -> Unit
) {
    val palette = LocalHesabPalette.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var type by remember { mutableStateOf(existing?.type ?: initialType) }
    val initialDisplayedAmount = existing?.let { (it.amount * currencyUnit.multiplier).toString() } ?: ""
    var amountText by remember { mutableStateOf(initialDisplayedAmount) }
    var showNumpad by remember { mutableStateOf(true) }
    var title by remember { mutableStateOf(existing?.title ?: "") }
    var note by remember { mutableStateOf(existing?.note ?: "") }
    var personName by remember { mutableStateOf(existing?.personName ?: "") }
    var affectsBalance by remember {
        mutableStateOf(
            existing?.affectsBalance ?: (initialType != TransactionType.RECEIVABLE && initialType != TransactionType.DEBT)
        )
    }
    var receiptPath by remember { mutableStateOf(existing?.receiptImagePath) }
    var pendingCameraPath by remember { mutableStateOf<String?>(null) }
    var previewReceiptFull by remember { mutableStateOf(false) }

    val filteredCategories = categories.filter {
        val targetCatType = if (type == TransactionType.INCOME) TransactionType.INCOME else TransactionType.EXPENSE
        it.type == targetCatType
    }
    var selectedCategoryId by remember(type) {
        mutableStateOf(
            if (existing != null && existing.type == type) existing.categoryId
            else filteredCategories.firstOrNull()?.id
        )
    }

    var selectedAccountId by remember {
        mutableLongStateOf(existing?.accountId ?: accounts.firstOrNull()?.id ?: 0L)
    }
    var selectedToAccountId by remember {
        mutableStateOf(
            existing?.toAccountId ?: accounts.firstOrNull { it.id != selectedAccountId }?.id
        )
    }

    var selectedDate by remember {
        mutableStateOf(
            existing?.let { JalaliDate.fromEpochMillis(it.timestamp) } ?: JalaliDate.today()
        )
    }
    var showDatePicker by remember { mutableStateOf(false) }

    val takePictureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val path = pendingCameraPath
        if (success && path != null) {
            scope.launch {
                val saved = ReceiptManager.compressCapturedReceiptIfNeeded(path)
                if (saved != null) {
                    receiptPath = saved
                }
            }
        }
    }

    val pickGalleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val saved = ReceiptManager.copyUriToInternalReceipt(context, uri)
                if (saved != null) {
                    receiptPath = saved
                } else {
                    Toast.makeText(context, "خطا در خواندن عکس", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    val parsedDisplayAmount = Formatters.parseAmount(amountText) ?: 0L
    val amountInToman = parsedDisplayAmount / currencyUnit.multiplier

    val isValid = amountInToman > 0L &&
        selectedAccountId != 0L &&
        (type != TransactionType.TRANSFER || (selectedToAccountId != null && selectedToAccountId != selectedAccountId))

    val typeAccent = when (type) {
        TransactionType.EXPENSE -> palette.expenseColor
        TransactionType.INCOME -> palette.incomeColor
        TransactionType.RECEIVABLE -> palette.receivableColor
        TransactionType.DEBT -> palette.debtColor
        TransactionType.TRANSFER -> palette.transferColor
    }

    val quickAmountsToman = listOf(
        10_000L to "+۱۰ هزار",
        50_000L to "+۵۰ هزار",
        100_000L to "+۱۰۰ هزار",
        500_000L to "+۵۰۰ هزار",
        1_000_000L to "+۱ میلیون"
    )

    val quickTitles = when (type) {
        TransactionType.EXPENSE -> listOf("قهوه و کافه", "سوپرمارکت", "اسنپ", "ناهار", "بنزین", "قبض و شارژ", "خرید آنلاین", "داروخانه")
        TransactionType.INCOME -> listOf("حقوق ماهانه", "پروژه", "فروش", "هدیه", "سود بانکی", "بازگشت وجه")
        TransactionType.RECEIVABLE -> listOf("قرض دوستانه", "دنگ غذا/سفر", "خرید مشترک", "حساب دفتری")
        TransactionType.DEBT -> listOf("قرض گرفتم", "دنگ باید بدم", "خرید نسیه", "قسط")
        TransactionType.TRANSFER -> listOf("کارت به کارت", "پس‌انداز ماهانه", "شارژ کیف پول")
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = palette.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (existing == null) "ثبت سریع (کلیک‌محور)" else "ویرایش تراکنش",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = palette.textPrimary
                )
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = palette.surfaceElevated,
                    modifier = Modifier.bounceClick { showNumpad = !showNumpad }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Keyboard,
                            contentDescription = null,
                            tint = palette.primaryAccent,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (showNumpad) "بستن شماره‌گیر" else "شماره‌گیر سریع",
                            style = MaterialTheme.typography.labelMedium,
                            color = palette.primaryAccent
                        )
                    }
                }
            }

            // 1. Click-first Type Pills (خرج | واریزی | طلب | بدهی | انتقال)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TransactionType.entries.forEach { item ->
                    val active = type == item
                    val pillColor = when (item) {
                        TransactionType.EXPENSE -> ExpenseRed
                        TransactionType.INCOME -> IncomeGreen
                        TransactionType.RECEIVABLE -> ReceivableTeal
                        TransactionType.DEBT -> DebtOrange
                        TransactionType.TRANSFER -> TransferBlue
                    }
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (active) pillColor else palette.surfaceElevated,
                        modifier = Modifier.bounceClick(0.93f) {
                            type = item
                            if (existing == null) {
                                affectsBalance = (item != TransactionType.RECEIVABLE && item != TransactionType.DEBT)
                            }
                        }
                    ) {
                        Text(
                            text = item.labelFa,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (active) Color.White else palette.textPrimary,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp)
                        )
                    }
                }
            }

            // 2. Large Click-First Amount Display
            BentoCard(
                containerColor = palette.surfaceElevated,
                cornerRadius = 20.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = if (amountInToman > 0L) {
                            Formatters.formatMoney(amountInToman, currencyUnit, persianDigits)
                        } else {
                            "۰ ${currencyUnit.labelFa}"
                        },
                        style = MaterialTheme.typography.displaySmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = typeAccent
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    // One-tap quick additive amount chips
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        quickAmountsToman.forEach { (addToman, label) ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = palette.surface,
                                border = androidx.compose.foundation.BorderStroke(1.dp, palette.cardBorder),
                                modifier = Modifier.bounceClick(0.92f) {
                                    val currentDisplay = Formatters.parseAmount(amountText) ?: 0L
                                    val nextDisplay = currentDisplay + (addToman * currencyUnit.multiplier)
                                    amountText = nextDisplay.toString()
                                }
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = palette.textPrimary,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = ExpenseRed.copy(alpha = 0.14f),
                            modifier = Modifier.bounceClick(0.92f) { amountText = "" }
                        ) {
                            Text(
                                text = "پاک",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = ExpenseRed,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }

                    // Built-in tactile quick numpad (click-first, zero popup keyboard lag)
                    AnimatedVisibility(visible = showNumpad) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            val rows = listOf(
                                listOf("1", "2", "3"),
                                listOf("4", "5", "6"),
                                listOf("7", "8", "9"),
                                listOf("000", "0", "DEL")
                            )
                            rows.forEach { row ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    row.forEach { key ->
                                        Surface(
                                            shape = RoundedCornerShape(14.dp),
                                            color = palette.surface,
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(42.dp)
                                                .bounceClick(0.92f) {
                                                    if (key == "DEL") {
                                                        if (amountText.isNotEmpty()) {
                                                            amountText = amountText.dropLast(1)
                                                        }
                                                    } else {
                                                        val candidate = amountText + key
                                                        if (candidate.length <= 13 && !(amountText.isEmpty() && (key == "0" || key == "000"))) {
                                                            amountText = candidate
                                                        }
                                                    }
                                                }
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                if (key == "DEL") {
                                                    Icon(
                                                        imageVector = Icons.AutoMirrored.Rounded.Backspace,
                                                        contentDescription = "حذف رقم",
                                                        tint = ExpenseRed,
                                                        modifier = Modifier.size(19.dp)
                                                    )
                                                } else {
                                                    Text(
                                                        text = if (persianDigits) Formatters.toPersianDigits(key) else key,
                                                        style = MaterialTheme.typography.titleMedium,
                                                        fontWeight = FontWeight.Bold,
                                                        color = palette.textPrimary
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    AnimatedVisibility(visible = !showNumpad) {
                        OutlinedTextField(
                            value = amountText,
                            onValueChange = { input ->
                                val cleaned = Formatters.toEnglishDigits(input).filter { it.isDigit() }
                                if (cleaned.length <= 13) amountText = cleaned
                            },
                            label = { Text("مبلغ دلخواه (${currencyUnit.labelFa})") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp)
                        )
                    }
                }
            }

            // 3. Click-first Quick Title Chips + Optional Custom Title
            Text(
                text = "عنوان سریع (کلیک کنید)",
                style = MaterialTheme.typography.bodyMedium,
                color = palette.textSecondary
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                quickTitles.forEach { preset ->
                    val selected = title == preset
                    FilterChip(
                        selected = selected,
                        onClick = { title = if (selected) "" else preset },
                        label = { Text(preset) }
                    )
                }
            }

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("عنوان (یا از بالا انتخاب کنید)") },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )

            // 4. Person Name & Balance Impact for Debt / Receivable
            AnimatedVisibility(visible = type == TransactionType.RECEIVABLE || type == TransactionType.DEBT) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (knownPersons.isNotEmpty()) {
                        Text(
                            text = "طرف حساب‌های قبلی:",
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.textSecondary
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            knownPersons.take(8).forEach { name ->
                                FilterChip(
                                    selected = personName == name,
                                    onClick = { personName = name },
                                    label = { Text(name) }
                                )
                            }
                        }
                    }
                    OutlinedTextField(
                        value = personName,
                        onValueChange = { personName = it },
                        label = {
                            Text(if (type == TransactionType.RECEIVABLE) "نام بدهکار (کی به شما بدهکاره؟)" else "نام طلبکار (به کی بدهکارید؟)")
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(palette.surfaceElevated)
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (type == TransactionType.RECEIVABLE) {
                                    "پول نقد از حسابم کسر شود"
                                } else {
                                    "مبلغ به موجودی حسابم اضافه شود"
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = palette.textPrimary
                            )
                            Text(
                                text = "اگر فقط یادداشت دفتری است، خاموش بگذارید",
                                style = MaterialTheme.typography.labelMedium,
                                color = palette.textSecondary
                            )
                        }
                        Switch(
                            checked = affectsBalance,
                            onCheckedChange = { affectsBalance = it }
                        )
                    }
                }
            }

            // 5. Category Chips (for Expense / Income / Debt / Receivable)
            if (type != TransactionType.TRANSFER) {
                Text(
                    text = "دسته‌بندی",
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.textSecondary
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    filteredCategories.forEach { cat ->
                        val isSelected = selectedCategoryId == cat.id
                        val catColor = Color(cat.colorHex)
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .background(
                                    if (isSelected) catColor.copy(alpha = 0.18f)
                                    else palette.surfaceElevated
                                )
                                .border(
                                    width = if (isSelected) 1.5.dp else 0.dp,
                                    color = if (isSelected) catColor else Color.Transparent,
                                    shape = RoundedCornerShape(16.dp)
                                )
                                .bounceClick(0.93f) { selectedCategoryId = cat.id }
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(catColor.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = IconMapper.getIcon(cat.iconName),
                                    contentDescription = cat.name,
                                    tint = catColor,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = cat.name,
                                style = MaterialTheme.typography.labelMedium,
                                color = palette.textPrimary,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                }
            }

            // 6. Account Picker
            Text(
                text = if (type == TransactionType.TRANSFER) "از حساب مبدا" else "حساب / کارت",
                style = MaterialTheme.typography.bodyMedium,
                color = palette.textSecondary
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                accounts.forEach { acc ->
                    FilterChip(
                        selected = selectedAccountId == acc.id,
                        onClick = {
                            selectedAccountId = acc.id
                            if (selectedToAccountId == acc.id) {
                                selectedToAccountId = accounts.firstOrNull { it.id != acc.id }?.id
                            }
                        },
                        label = { Text(acc.name) }
                    )
                }
            }

            if (type == TransactionType.TRANSFER) {
                Text(
                    text = "به حساب مقصد",
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.textSecondary
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    accounts.filter { it.id != selectedAccountId }.forEach { acc ->
                        FilterChip(
                            selected = selectedToAccountId == acc.id,
                            onClick = { selectedToAccountId = acc.id },
                            label = { Text(acc.name) }
                        )
                    }
                }
            }

            // 7. Receipt Camera & Gallery + Quick Date Chips
            Text(
                text = "رسید خرید و تاریخ",
                style = MaterialTheme.typography.bodyMedium,
                color = palette.textSecondary
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = {
                        try {
                            val (uri, path) = ReceiptManager.createCameraOutputUri(context)
                            pendingCameraPath = path
                            takePictureLauncher.launch(uri)
                        } catch (_: Exception) {
                            Toast.makeText(context, "دوربین در دسترس نیست", Toast.LENGTH_SHORT).show()
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Rounded.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("عکس از رسید")
                }

                OutlinedButton(
                    onClick = {
                        pickGalleryLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("گالری")
                }
            }

            if (!receiptPath.isNullOrBlank()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(palette.pastelMint)
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        ReceiptImageThumbnail(
                            imagePath = receiptPath!!,
                            size = 48.dp,
                            onClick = { previewReceiptFull = true }
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "تصویر رسید پیوست شد",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = palette.textPrimary
                            )
                            Text(
                                text = "برای مشاهده بزرگ ضربه بزنید",
                                style = MaterialTheme.typography.labelMedium,
                                color = palette.textSecondary
                            )
                        }
                    }
                    IconButton(onClick = { receiptPath = null }) {
                        Icon(Icons.Rounded.Close, contentDescription = "حذف عکس")
                    }
                }
            }

            // Quick Date Chips + Calendar button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val today = JalaliDate.today()
                val yesterday = JalaliDate.fromEpochMillis(System.currentTimeMillis() - 86_400_000L)
                FilterChip(
                    selected = selectedDate == today,
                    onClick = { selectedDate = today },
                    label = { Text("امروز") }
                )
                FilterChip(
                    selected = selectedDate == yesterday,
                    onClick = { selectedDate = yesterday },
                    label = { Text("دیروز") }
                )
                OutlinedButton(
                    onClick = { showDatePicker = true },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Rounded.CalendarMonth, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(selectedDate.formatFull(persianDigits), maxLines = 1)
                }
            }

            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text("یادداشت کوتاه (اختیاری)") },
                maxLines = 2,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = {
                    val tx = TransactionEntity(
                        id = existing?.id ?: 0L,
                        type = type,
                        amount = amountInToman,
                        title = title.trim(),
                        note = note.trim(),
                        categoryId = if (type == TransactionType.TRANSFER) null else selectedCategoryId,
                        accountId = selectedAccountId,
                        toAccountId = if (type == TransactionType.TRANSFER) selectedToAccountId else null,
                        timestamp = selectedDate.toEpochMillis(),
                        createdAt = existing?.createdAt ?: System.currentTimeMillis(),
                        personName = personName.trim(),
                        isSettled = existing?.isSettled ?: false,
                        settledAt = existing?.settledAt,
                        affectsBalance = affectsBalance,
                        receiptImagePath = receiptPath,
                        smsSourceKey = existing?.smsSourceKey,
                        bankName = existing?.bankName
                    )
                    onSave(tx)
                },
                enabled = isValid,
                colors = ButtonDefaults.buttonColors(containerColor = typeAccent),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(18.dp)
            ) {
                Text(
                    text = if (existing == null) "ثبت ${type.labelFa}" else "ذخیره تغییرات",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )
            }
        }
    }

    if (showDatePicker) {
        JalaliDatePickerDialog(
            initialDate = selectedDate,
            persianDigits = persianDigits,
            onDismiss = { showDatePicker = false },
            onDateSelected = {
                selectedDate = it
                showDatePicker = false
            }
        )
    }

    if (previewReceiptFull && !receiptPath.isNullOrBlank()) {
        ReceiptPreviewDialog(
            imagePath = receiptPath!!,
            title = title.ifBlank { "رسید خرید" },
            onDismiss = { previewReceiptFull = false }
        )
    }
}
