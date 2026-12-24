package com.hesabketab.app.ui.components

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.hesabketab.app.data.model.CategoryEntity
import com.hesabketab.app.data.model.CurrencyUnit
import com.hesabketab.app.data.model.TransactionEntity
import com.hesabketab.app.data.model.TransactionType
import com.hesabketab.app.ui.theme.ExpenseRed
import com.hesabketab.app.ui.theme.LocalHesabPalette
import com.hesabketab.app.ui.viewmodel.AccountWithBalance
import com.hesabketab.app.util.Formatters
import com.hesabketab.app.util.JalaliDate
import com.hesabketab.app.util.ReceiptManager
import kotlinx.coroutines.launch
import kotlin.math.roundToLong

/**
 * Full-screen Screen 3 ("Send Money" / Quick Entry) flow matching the FinTech purple mockup.
 */
@Composable
fun AddEditTransactionSheet(
    existing: TransactionEntity?,
    initialType: TransactionType = TransactionType.EXPENSE,
    initialPerson: String = "",
    userName: String = "کاربر عزیز",
    unimportedSmsCount: Int = 0,
    accounts: List<AccountWithBalance>,
    categories: List<CategoryEntity>,
    knownPersons: List<String>,
    currencyUnit: CurrencyUnit,
    persianDigits: Boolean,
    onOpenSmsInbox: () -> Unit = {},
    onOpenProfile: () -> Unit = {},
    onDismiss: () -> Unit,
    onSave: (TransactionEntity) -> Unit
) {
    val palette = LocalHesabPalette.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var type by remember { mutableStateOf(existing?.type ?: initialType) }
    val initialDisplayedAmount = existing?.let { (it.amount * currencyUnit.multiplier).toString() }
        ?: (150_000L * currencyUnit.multiplier).toString()
    var amountText by remember { mutableStateOf(initialDisplayedAmount) }
    var showNumpad by remember { mutableStateOf(false) }

    var title by remember { mutableStateOf(existing?.title ?: "") }
    var note by remember { mutableStateOf(existing?.note ?: "") }
    var personName by remember {
        mutableStateOf(
            existing?.personName?.takeIf { it.isNotBlank() } ?: initialPerson
        )
    }
    var affectsBalance by remember {
        mutableStateOf(
            existing?.affectsBalance ?: true
        )
    }
    var receiptPath by remember { mutableStateOf(existing?.receiptImagePath) }
    var pendingCameraPath by remember { mutableStateOf<String?>(null) }
    var previewReceiptFull by remember { mutableStateOf(false) }

    val filteredCategories = remember(categories, type) {
        categories.filter {
            val targetCatType = if (type == TransactionType.INCOME) TransactionType.INCOME else TransactionType.EXPENSE
            it.type == targetCatType
        }
    }
    var selectedCategoryId by remember(type) {
        mutableStateOf(
            if (existing != null && existing.type == type) existing.categoryId
            else filteredCategories.firstOrNull()?.id
        )
    }

    var selectedAccountId by remember {
        mutableLongStateOf(existing?.accountId ?: accounts.firstOrNull()?.account?.id ?: 0L)
    }
    var selectedToAccountId by remember {
        mutableStateOf(
            existing?.toAccountId ?: accounts.firstOrNull { it.account.id != selectedAccountId }?.account?.id
        )
    }
    var showAccountDropdown by remember { mutableStateOf(false) }
    var showToAccountDropdown by remember { mutableStateOf(false) }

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

    val activeAccount = accounts.firstOrNull { it.account.id == selectedAccountId } ?: accounts.firstOrNull()
    val activeToAccount = accounts.firstOrNull { it.account.id == selectedToAccountId }

    val headerTitle = when {
        existing != null -> "ویرایش تراکنش"
        type == TransactionType.RECEIVABLE -> "ثبت طلب از شخص"
        type == TransactionType.DEBT -> "ثبت بدهی به شخص"
        type == TransactionType.INCOME -> "ثبت واریزی و درآمد"
        type == TransactionType.TRANSFER -> "انتقال بین کارت‌ها"
        else -> "ثبت هزینه جدید"
    }

    val presetAmountsToman = listOf(
        50_000L to "۵۰ هـ",
        100_000L to "۱۰۰ هـ",
        150_000L to "۱۵۰ هـ",
        500_000L to "۵۰۰ هـ",
        1_000_000L to "۱ م"
    )

    val quickTitles = when (type) {
        TransactionType.EXPENSE -> listOf("خرید سوپرمارکت", "قهوه و کافه", "اسنپ", "غذا", "بنزین", "قبض")
        TransactionType.INCOME -> listOf("حقوق ماهانه", "پروژه", "فروش", "هدیه", "سود بانکی")
        TransactionType.RECEIVABLE -> listOf("قرض دوستانه", "دنگ سفر/غذا", "خرید مشترک")
        TransactionType.DEBT -> listOf("قرض گرفتم", "دنگ باید بدم", "قسط")
        TransactionType.TRANSFER -> listOf("کارت به کارت", "پس‌انداز ماهانه")
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(palette.background)
                .navigationBarsPadding()
                .imePadding()
        ) {
            // 1. Curved Purple Wave Header (exact Screen 3 top header)
            PurpleWaveHeader(
                title = headerTitle,
                userName = userName,
                unimportedSmsCount = unimportedSmsCount,
                persianDigits = persianDigits,
                onBack = onDismiss,
                onOpenSmsInbox = onOpenSmsInbox,
                onAvatarClick = onOpenProfile
            )

            // 2. Scrollable Body
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Transaction Mode Selector Pills
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TransactionType.entries.forEach { item ->
                        val active = type == item
                        Surface(
                            shape = CircleShape,
                            color = if (active) palette.primaryAccent else palette.surface,
                            border = if (active) null else BorderStroke(1.dp, palette.cardBorder),
                            modifier = Modifier.clickable {
                                type = item
                                if (existing == null && (item == TransactionType.RECEIVABLE || item == TransactionType.DEBT)) {
                                    affectsBalance = true
                                }
                            }
                        ) {
                            Text(
                                text = item.labelFa,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (active) Color.White else palette.textPrimary,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                            )
                        }
                    }
                }

                // "From Account" Card with Dropdown Selector
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = if (type == TransactionType.INCOME) "واریز به حساب" else "از حساب / کارت",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = palette.textPrimary
                    )

                    Box {
                        BentoCard(
                            containerColor = palette.surface,
                            cornerRadius = 18.dp,
                            onClick = { showAccountDropdown = true },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(palette.pastelLavender),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.CreditCard,
                                        contentDescription = null,
                                        tint = palette.primaryAccent,
                                        modifier = Modifier.size(21.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    val last4 = activeAccount?.account?.cardLast4?.trim().orEmpty()
                                    val masked = if (last4.isNotEmpty()) {
                                        val digits = if (persianDigits) Formatters.toPersianDigits(last4) else Formatters.toEnglishDigits(last4)
                                        "${activeAccount?.account?.name ?: ""}  •••• $digits"
                                    } else {
                                        activeAccount?.account?.name ?: "انتخاب حساب"
                                    }
                                    Text(
                                        text = masked,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = palette.textPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (activeAccount != null) {
                                        Text(
                                            text = "موجودی: ${Formatters.formatMoney(activeAccount.balance, currencyUnit, persianDigits)}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = palette.textSecondary
                                        )
                                    }
                                }
                                Icon(
                                    imageVector = Icons.Rounded.KeyboardArrowDown,
                                    contentDescription = "تغییر حساب",
                                    tint = palette.textSecondary
                                )
                            }
                        }

                        DropdownMenu(
                            expanded = showAccountDropdown,
                            onDismissRequest = { showAccountDropdown = false }
                        ) {
                            accounts.forEach { acc ->
                                DropdownMenuItem(
                                    text = {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(acc.account.name, fontWeight = FontWeight.Bold)
                                            Spacer(modifier = Modifier.width(12.dp))
                                            Text(
                                                Formatters.formatMoney(acc.balance, currencyUnit, persianDigits),
                                                color = palette.textSecondary
                                            )
                                        }
                                    },
                                    onClick = {
                                        selectedAccountId = acc.account.id
                                        if (selectedToAccountId == acc.account.id) {
                                            selectedToAccountId = accounts.firstOrNull { it.account.id != acc.account.id }?.account?.id
                                        }
                                        showAccountDropdown = false
                                    }
                                )
                            }
                        }
                    }

                    if (type == TransactionType.TRANSFER) {
                        Box {
                            BentoCard(
                                containerColor = palette.surface,
                                cornerRadius = 18.dp,
                                onClick = { showToAccountDropdown = true },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "به حساب مقصد: ${activeToAccount?.account?.name ?: "انتخاب کنید"}",
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = palette.primaryAccent,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Icon(
                                        imageVector = Icons.Rounded.KeyboardArrowDown,
                                        contentDescription = null,
                                        tint = palette.textSecondary
                                    )
                                }
                            }
                            DropdownMenu(
                                expanded = showToAccountDropdown,
                                onDismissRequest = { showToAccountDropdown = false }
                            ) {
                                accounts.filter { it.account.id != selectedAccountId }.forEach { acc ->
                                    DropdownMenuItem(
                                        text = { Text(acc.account.name, fontWeight = FontWeight.Bold) },
                                        onClick = {
                                            selectedToAccountId = acc.account.id
                                            showToAccountDropdown = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                // "Amount" White Card with Slider + Preset Amount Chips + Tap-to-Type Numpad
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "مبلغ (${currencyUnit.labelFa})",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = palette.textPrimary
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Keyboard,
                                contentDescription = null,
                                tint = palette.primaryAccent,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = if (showNumpad) "بستن شماره‌گیر" else "مبلغ دلخواه",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = palette.primaryAccent,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { showNumpad = !showNumpad }
                                    .padding(horizontal = 4.dp, vertical = 2.dp)
                            )
                        }
                    }

                    BentoCard(
                        containerColor = palette.surface,
                        cornerRadius = 22.dp,
                        elevatedGlow = true,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 16.dp),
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
                                color = palette.textPrimary,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { showNumpad = !showNumpad }
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            val sliderMax = 2_000_000f
                            val sliderVal = amountInToman.toFloat().coerceIn(0f, sliderMax)
                            Slider(
                                value = sliderVal,
                                onValueChange = { raw ->
                                    val snappedToman = ((raw / 25_000f).roundToLong() * 25_000L).coerceAtLeast(0L)
                                    amountText = (snappedToman * currencyUnit.multiplier).toString()
                                },
                                valueRange = 0f..sliderMax,
                                colors = SliderDefaults.colors(
                                    thumbColor = palette.primaryAccent,
                                    activeTrackColor = palette.primaryAccent,
                                    inactiveTrackColor = palette.pastelLavender
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                presetAmountsToman.forEach { (presetToman, label) ->
                                    val active = amountInToman == presetToman
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (active) palette.primaryAccent else palette.pastelLavender,
                                        modifier = Modifier.clickable {
                                            amountText = (presetToman * currencyUnit.multiplier).toString()
                                        }
                                    ) {
                                        Text(
                                            text = if (persianDigits) label else Formatters.toEnglishDigits(label),
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = if (active) Color.White else palette.textPrimary,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                        )
                                    }
                                }
                            }

                            AnimatedVisibility(visible = showNumpad) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 12.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    OutlinedTextField(
                                        value = amountText,
                                        onValueChange = { input ->
                                            val cleaned = Formatters.toEnglishDigits(input).filter { it.isDigit() }
                                            if (cleaned.length <= 13) amountText = cleaned
                                        },
                                        label = { Text("مبلغ دقیق (${currencyUnit.labelFa})") },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        singleLine = true,
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    )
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
                                                    shape = RoundedCornerShape(12.dp),
                                                    color = palette.surfaceElevated,
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .height(40.dp)
                                                        .clickable {
                                                            if (key == "DEL") {
                                                                if (amountText.isNotEmpty()) amountText = amountText.dropLast(1)
                                                            } else {
                                                                val cand = amountText + key
                                                                if (cand.length <= 13 && !(amountText.isEmpty() && (key == "0" || key == "000"))) {
                                                                    amountText = cand
                                                                }
                                                            }
                                                        }
                                                ) {
                                                    Box(contentAlignment = Alignment.Center) {
                                                        if (key == "DEL") {
                                                            Icon(
                                                                Icons.AutoMirrored.Rounded.Backspace,
                                                                contentDescription = "حذف",
                                                                tint = ExpenseRed,
                                                                modifier = Modifier.size(18.dp)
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
                        }
                    }
                }

                // "Send to / بابت و شخص" Section
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = if (type == TransactionType.RECEIVABLE || type == TransactionType.DEBT) {
                            "طرف حساب / بابت"
                        } else {
                            "عنوان، دسته‌بندی و رسید"
                        },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = palette.textPrimary
                    )

                    val activeInputValue = if (type == TransactionType.RECEIVABLE || type == TransactionType.DEBT) {
                        personName
                    } else {
                        title
                    }
                    OutlinedTextField(
                        value = activeInputValue,
                        onValueChange = { input ->
                            if (type == TransactionType.RECEIVABLE || type == TransactionType.DEBT) {
                                personName = input
                            } else {
                                title = input
                            }
                        },
                        placeholder = {
                            Text(
                                if (type == TransactionType.RECEIVABLE) "نام بدهکار (طلب از چه کسی؟)"
                                else if (type == TransactionType.DEBT) "نام طلبکار (بدهی به چه کسی؟)"
                                else "جستجو یا نوشتن عنوان (مثلاً خرید یا حقوق...)"
                            )
                        },
                        leadingIcon = {
                            Icon(Icons.Rounded.Search, contentDescription = null, tint = palette.textSecondary)
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(18.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = palette.surface,
                            unfocusedContainerColor = palette.surface,
                            focusedBorderColor = palette.primaryAccent,
                            unfocusedBorderColor = palette.cardBorder
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Contact avatars row matching Screen 3 ("Send to" horizontal circles)
                    if (knownPersons.isNotEmpty() || type == TransactionType.RECEIVABLE || type == TransactionType.DEBT) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            knownPersons.take(8).forEach { name ->
                                val selected = personName == name
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.clickable { personName = name }
                                ) {
                                    PersonMonogramAvatar(
                                        name = name,
                                        size = 48.dp,
                                        borderColor = if (selected) palette.primaryAccent else null
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = name,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                        color = if (selected) palette.primaryAccent else palette.textSecondary,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }

                    // Quick Title Pills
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

                    // Category Selection Row (for Expense & Income)
                    if (type == TransactionType.EXPENSE || type == TransactionType.INCOME) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            filteredCategories.forEach { cat ->
                                val isSelected = selectedCategoryId == cat.id
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (isSelected) palette.primaryAccent else palette.surface,
                                    border = if (isSelected) null else BorderStroke(1.dp, palette.cardBorder),
                                    modifier = Modifier.clickable { selectedCategoryId = cat.id }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = IconMapper.getIcon(cat.iconName),
                                            contentDescription = cat.name,
                                            tint = if (isSelected) Color.White else palette.primaryAccent,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = cat.name,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isSelected) Color.White else palette.textPrimary
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Balance impact toggle for Debt/Receivable
                    if (type == TransactionType.RECEIVABLE || type == TransactionType.DEBT) {
                        BentoCard(
                            containerColor = palette.surface,
                            cornerRadius = 16.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (type == TransactionType.RECEIVABLE) {
                                            "مبلغ از موجودی حساب کسر شود"
                                        } else {
                                            "مبلغ به موجودی حساب اضافه شود"
                                        },
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = palette.textPrimary
                                    )
                                    Text(
                                        text = "برای یادداشت دفتری خاموش کنید",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = palette.textSecondary
                                    )
                                }
                                Switch(checked = affectsBalance, onCheckedChange = { affectsBalance = it })
                            }
                        }
                    }

                    // Receipt Camera / Gallery & Date Row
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
                            Icon(Icons.Rounded.CameraAlt, contentDescription = null, modifier = Modifier.size(17.dp))
                            Spacer(modifier = Modifier.width(5.dp))
                            Text("دوربین رسید", maxLines = 1)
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
                            Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, modifier = Modifier.size(17.dp))
                            Spacer(modifier = Modifier.width(5.dp))
                            Text("گالری", maxLines = 1)
                        }

                        OutlinedButton(
                            onClick = { showDatePicker = true },
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Rounded.CalendarMonth, contentDescription = null, modifier = Modifier.size(17.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(selectedDate.formatNumeric(persianDigits), maxLines = 1)
                        }
                    }

                    if (!receiptPath.isNullOrBlank()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(palette.pastelMint)
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                ReceiptImageThumbnail(
                                    imagePath = receiptPath!!,
                                    size = 44.dp,
                                    onClick = { previewReceiptFull = true }
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "تصویر رسید پیوست شد",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = palette.incomeColor
                                )
                            }
                            IconButton(onClick = { receiptPath = null }) {
                                Icon(Icons.Rounded.Close, contentDescription = "حذف عکس")
                            }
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
                }

                Spacer(modifier = Modifier.height(8.dp))
            }

            // 3. Bottom Gradient Purple Pill CTA Button (matching "Send $150.00" in Screen 3)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(palette.background)
                    .padding(horizontal = 20.dp, vertical = 14.dp)
            ) {
                val ctaBrush = remember(isValid) {
                    if (isValid) {
                        Brush.linearGradient(listOf(Color(0xFF7B4DFF), Color(0xFF5324D4)))
                    } else {
                        Brush.linearGradient(listOf(Color(0xFFB5A9DC), Color(0xFFA092D1)))
                    }
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .clip(CircleShape)
                        .background(ctaBrush)
                        .clickable(enabled = isValid) {
                            val finalTitle = when {
                                title.isNotBlank() -> title.trim()
                                type == TransactionType.RECEIVABLE && personName.isNotBlank() -> "طلب از ${personName.trim()}"
                                type == TransactionType.DEBT && personName.isNotBlank() -> "بدهی به ${personName.trim()}"
                                else -> ""
                            }
                            val tx = TransactionEntity(
                                id = existing?.id ?: 0L,
                                type = type,
                                amount = amountInToman,
                                title = finalTitle,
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
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Send,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(19.dp)
                        )
                        Text(
                            text = when {
                                existing != null -> "ذخیره ${Formatters.formatMoney(amountInToman, currencyUnit, persianDigits)}"
                                amountInToman > 0L -> "ثبت ${Formatters.formatMoney(amountInToman, currencyUnit, persianDigits)}"
                                else -> "مبلغ را انتخاب کنید"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                    }
                }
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
