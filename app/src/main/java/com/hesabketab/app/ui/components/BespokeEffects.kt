package com.hesabketab.app.ui.components

import android.graphics.Bitmap
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material.icons.rounded.Receipt
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.hesabketab.app.data.model.CurrencyUnit
import com.hesabketab.app.ui.theme.LocalHesabPalette
import com.hesabketab.app.util.Formatters
import com.hesabketab.app.util.ReceiptManager

/**
 * Lightweight zero-allocation click modifier so LazyColumn scrolling remains locked at 120Hz.
 */
fun Modifier.bounceClick(
    scaleDown: Float = 0.97f,
    onClick: () -> Unit
): Modifier = this.clickable(onClick = onClick)

@Composable
fun AnimatedMoneyText(
    targetAmountInToman: Long,
    currencyUnit: CurrencyUnit,
    persianDigits: Boolean,
    style: TextStyle,
    color: Color,
    showSign: Boolean = false,
    maxLines: Int = 1,
    modifier: Modifier = Modifier
) {
    val formatted = remember(targetAmountInToman, currencyUnit, persianDigits, showSign) {
        Formatters.formatMoney(
            amountInToman = targetAmountInToman,
            unit = currencyUnit,
            usePersianDigits = persianDigits,
            showSign = showSign
        )
    }
    Text(
        text = formatted,
        style = style,
        color = color,
        maxLines = maxLines,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier
    )
}

@Composable
fun BentoCard(
    modifier: Modifier = Modifier,
    containerColor: Color? = null,
    cornerRadius: Dp = 22.dp,
    elevatedGlow: Boolean = false,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val palette = LocalHesabPalette.current
    val bg = containerColor ?: palette.surface
    val shape = remember(cornerRadius) { RoundedCornerShape(cornerRadius) }
    val borderColor = if (elevatedGlow) palette.cardHighlightBorder else palette.cardBorder
    val elevation = if (!palette.isDark && bg == palette.surface) {
        if (elevatedGlow) 5.dp else 2.dp
    } else 0.dp

    Surface(
        shape = shape,
        color = bg,
        shadowElevation = elevation,
        tonalElevation = 0.dp,
        border = BorderStroke(1.dp, borderColor),
        modifier = modifier
    ) {
        Box(
            modifier = if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier,
            content = content
        )
    }
}

/**
 * Purple glossy FinTech card matching "Visa .... 4821 $5,240.00" in the user mockup.
 */
@Composable
fun BankAccountHeroCard(
    accountName: String,
    cardLast4: String,
    balanceToman: Long,
    currencyUnit: CurrencyUnit,
    persianDigits: Boolean,
    hideBalance: Boolean = false,
    isSelected: Boolean = false,
    variantIndex: Int = 0,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalHesabPalette.current
    val shape = remember { RoundedCornerShape(20.dp) }
    val maskedLast4 = remember(cardLast4, persianDigits) {
        val raw = cardLast4.trim()
        if (raw.isEmpty()) "" else {
            val digits = if (persianDigits) Formatters.toPersianDigits(raw) else Formatters.toEnglishDigits(raw)
            "•••• $digits"
        }
    }
    val balanceText = remember(balanceToman, currencyUnit, persianDigits, hideBalance) {
        if (hideBalance) "•••••• ${currencyUnit.labelFa}"
        else Formatters.formatMoney(balanceToman, currencyUnit, persianDigits)
    }

    val startCol = when (variantIndex % 3) {
        0 -> Color(0xFF7B4DFF)
        1 -> Color(0xFF47378C)
        else -> Color(0xFF5D3FD3)
    }
    val endCol = when (variantIndex % 3) {
        0 -> Color(0xFF5124D4)
        1 -> Color(0xFF281B59)
        else -> Color(0xFF3E1EB8)
    }

    Surface(
        shape = shape,
        shadowElevation = if (palette.isDark) 0.dp else 5.dp,
        border = if (isSelected) BorderStroke(2.dp, Color.White) else null,
        modifier = modifier
            .width(228.dp)
            .height(116.dp)
            .clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawWithCache {
                    val bgBrush = Brush.linearGradient(
                        colors = listOf(startCol, endCol),
                        start = Offset(0f, 0f),
                        end = Offset(size.width, size.height)
                    )
                    val glowCircle = Brush.radialGradient(
                        colors = listOf(Color.White.copy(alpha = 0.22f), Color.Transparent),
                        center = Offset(size.width * 0.65f, size.height * 0.25f),
                        radius = size.width * 0.55f
                    )
                    val wavePath = Path().apply {
                        moveTo(size.width * 0.35f, size.height)
                        cubicTo(
                            size.width * 0.55f, size.height * 0.45f,
                            size.width * 0.85f, size.height * 0.80f,
                            size.width, size.height * 0.28f
                        )
                        lineTo(size.width, size.height)
                        close()
                    }
                    onDrawBehind {
                        drawRect(brush = bgBrush)
                        drawCircle(
                            brush = glowCircle,
                            radius = size.width * 0.55f,
                            center = Offset(size.width * 0.65f, size.height * 0.25f)
                        )
                        drawPath(path = wavePath, color = Color.White.copy(alpha = 0.11f))
                    }
                }
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopStart),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = accountName,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (maskedLast4.isNotEmpty()) {
                        Text(
                            text = maskedLast4,
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White.copy(alpha = 0.86f),
                            maxLines = 1
                        )
                    }
                }
                ContactlessSymbol(modifier = Modifier.size(18.dp))
            }

            Column(modifier = Modifier.align(Alignment.BottomStart)) {
                Text(
                    text = balanceText,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun ContactlessSymbol(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.drawWithCache {
            val stroke = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round)
            val color = Color.White.copy(alpha = 0.88f)
            onDrawBehind {
                val cx = size.width * 0.22f
                val cy = size.height * 0.5f
                listOf(0.28f, 0.48f, 0.68f).forEach { factor ->
                    val r = size.width * factor
                    drawArc(
                        color = color,
                        startAngle = -42f,
                        sweepAngle = 84f,
                        useCenter = false,
                        topLeft = Offset(cx - r, cy - r),
                        size = Size(r * 2f, r * 2f),
                        style = stroke
                    )
                }
            }
        }
    )
}

/**
 * Clean horizontal capsule progress bar matching "Monthly Balance 68%" in Screen 1.
 */
@Composable
fun StripedGradientProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
    height: Dp = 10.dp,
    startColor: Color = Color(0xFF6938EF),
    endColor: Color = Color(0xFFA78BFA)
) {
    val palette = LocalHesabPalette.current
    val clamped = progress.coerceIn(0f, 1f)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(CircleShape)
            .background(palette.surfaceElevated)
            .drawWithCache {
                val fillBrush = Brush.horizontalGradient(listOf(startColor, endColor))
                val radius = size.height / 2f
                val fillPath = Path()
                onDrawBehind {
                    val fillWidth = size.width * clamped
                    if (fillWidth > 0f) {
                        fillPath.reset()
                        fillPath.addRoundRect(
                            RoundRect(
                                left = 0f,
                                top = 0f,
                                right = fillWidth,
                                bottom = size.height,
                                cornerRadius = CornerRadius(radius, radius)
                            )
                        )
                        drawPath(path = fillPath, brush = fillBrush)
                    }
                }
            }
    )
}

@Composable
fun SheetDragHandle(modifier: Modifier = Modifier) {
    val palette = LocalHesabPalette.current
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 10.dp, bottom = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .width(38.dp)
                .height(4.dp)
                .clip(CircleShape)
                .background(palette.textSecondary.copy(alpha = 0.25f))
        )
    }
}

@Composable
fun HeaderNotificationAndAvatar(
    userName: String,
    unimportedSmsCount: Int,
    persianDigits: Boolean,
    useLightContent: Boolean = false,
    onOpenSmsInbox: () -> Unit,
    onAvatarClick: () -> Unit
) {
    val palette = LocalHesabPalette.current
    val bellColor = if (useLightContent) Color.White else palette.textPrimary
    val bellBg = if (useLightContent) Color.White.copy(alpha = 0.16f) else palette.surfaceElevated

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(bellBg)
                .clickable(onClick = onOpenSmsInbox),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.NotificationsNone,
                contentDescription = "پیامک‌ها و اعلان‌های بانکی",
                tint = bellColor,
                modifier = Modifier.size(19.dp)
            )
            if (unimportedSmsCount > 0) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(5.dp)
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(palette.expenseColor)
                )
            }
        }

        PersonMonogramAvatar(
            name = userName,
            size = 34.dp,
            isPrimaryStyle = true,
            borderColor = if (useLightContent) Color.White.copy(alpha = 0.85f) else palette.primaryAccent.copy(alpha = 0.40f),
            onClick = onAvatarClick
        )
    }
}

@Composable
fun PersonMonogramAvatar(
    name: String,
    size: Dp = 44.dp,
    isPrimaryStyle: Boolean = false,
    borderColor: Color? = null,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val trimmed = name.trim()
    val letter = trimmed.firstOrNull()?.toString() ?: "ک"
    val idx = (trimmed.hashCode().let { kotlin.math.abs(it) }) % 5
    val bgBrush = remember(idx, isPrimaryStyle) {
        if (isPrimaryStyle) {
            Brush.linearGradient(listOf(Color(0xFF7B4DFF), Color(0xFF4F24C9)))
        } else {
            val pair = when (idx) {
                0 -> Color(0xFF8B5CF6) to Color(0xFF6D28D9)
                1 -> Color(0xFF0EA5E9) to Color(0xFF2563EB)
                2 -> Color(0xFF10B981) to Color(0xFF059669)
                3 -> Color(0xFFF59E0B) to Color(0xFFD97706)
                else -> Color(0xFFEC4899) to Color(0xFFDB2777)
            }
            Brush.linearGradient(listOf(pair.first, pair.second))
        }
    }

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(bgBrush)
            .then(
                if (borderColor != null) Modifier.border(1.5.dp, borderColor, CircleShape)
                else Modifier
            )
            .then(
                if (onClick != null) Modifier.clickable(onClick = onClick)
                else Modifier
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = letter,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.ExtraBold,
            color = Color.White
        )
    }
}

/**
 * Compact curved organic purple wave top header matching Screen 3 ("Send Money").
 */
@Composable
fun PurpleWaveHeader(
    title: String,
    userName: String,
    unimportedSmsCount: Int,
    persianDigits: Boolean,
    onBack: () -> Unit,
    onOpenSmsInbox: () -> Unit,
    onAvatarClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .drawWithCache {
                val baseBrush = Brush.linearGradient(
                    colors = listOf(Color(0xFF794AF8), Color(0xFF4F22CE)),
                    start = Offset(0f, 0f),
                    end = Offset(size.width, size.height)
                )
                val accentWave = Path().apply {
                    moveTo(0f, size.height * 0.48f)
                    cubicTo(
                        size.width * 0.35f, size.height * 0.92f,
                        size.width * 0.72f, size.height * 0.30f,
                        size.width, size.height * 0.65f
                    )
                    lineTo(size.width, size.height)
                    lineTo(0f, size.height)
                    close()
                }
                val bottomClip = Path().apply {
                    moveTo(0f, 0f)
                    lineTo(size.width, 0f)
                    lineTo(size.width, size.height - 16.dp.toPx())
                    cubicTo(
                        size.width * 0.68f, size.height + 8.dp.toPx(),
                        size.width * 0.32f, size.height - 26.dp.toPx(),
                        0f, size.height - 6.dp.toPx()
                    )
                    close()
                }
                onDrawBehind {
                    clipPath(bottomClip) {
                        drawRect(brush = baseBrush)
                        drawPath(path = accentWave, color = Color(0xFF4519B8).copy(alpha = 0.45f))
                    }
                }
            }
            .statusBarsPadding()
            .padding(horizontal = 12.dp)
            .padding(top = 6.dp, bottom = 20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                IconButton(onClick = onBack, modifier = Modifier.size(36.dp)) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "بازگشت",
                        tint = Color.White,
                        modifier = Modifier.size(21.dp)
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            HeaderNotificationAndAvatar(
                userName = userName,
                unimportedSmsCount = unimportedSmsCount,
                persianDigits = persianDigits,
                useLightContent = true,
                onOpenSmsInbox = onOpenSmsInbox,
                onAvatarClick = onAvatarClick
            )
        }
    }
}

data class DockNavItem(
    val id: String,
    val label: String,
    val icon: ImageVector
)

/**
 * Compact BluBank-proportioned 4-tab FinTech Bottom Navigation Bar.
 */
@Composable
fun FloatingPillBottomDock(
    items: List<DockNavItem>,
    selectedId: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalHesabPalette.current
    val activeBgShape = remember { RoundedCornerShape(10.dp) }

    Surface(
        color = palette.dockBackground,
        shadowElevation = if (palette.isDark) 0.dp else 8.dp,
        tonalElevation = 0.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Column {
            HorizontalDivider(thickness = 0.8.dp, color = palette.cardBorder)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 6.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                items.forEach { item ->
                    val selected = item.id == selectedId
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onSelect(item.id) }
                            .padding(vertical = 3.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(width = 38.dp, height = 26.dp)
                                .clip(activeBgShape)
                                .background(
                                    if (selected) palette.dockActivePill.copy(alpha = 0.14f) else Color.Transparent
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = item.icon,
                                contentDescription = item.label,
                                tint = if (selected) palette.dockActiveIcon else palette.dockInactiveIcon,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = item.label,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = if (selected) palette.dockActiveIcon else palette.dockInactiveIcon,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ReceiptImageThumbnail(
    imagePath: String,
    size: Dp = 42.dp,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var bitmap by remember(imagePath) { mutableStateOf<Bitmap?>(null) }
    LaunchedEffect(imagePath) {
        bitmap = ReceiptManager.loadReceiptBitmap(imagePath, maxSize = 200)
    }

    val palette = LocalHesabPalette.current
    val shape = remember { RoundedCornerShape(12.dp) }
    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(palette.surfaceElevated)
            .border(1.dp, palette.cardBorder, shape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        val bmp = bitmap
        if (bmp != null) {
            Image(
                bitmap = bmp.asImageBitmap(),
                contentDescription = "رسید خرید",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Icon(
                imageVector = Icons.Rounded.Receipt,
                contentDescription = "رسید",
                tint = palette.primaryAccent,
                modifier = Modifier.size(19.dp)
            )
        }
    }
}

@Composable
fun ReceiptPreviewDialog(
    imagePath: String,
    title: String,
    onDismiss: () -> Unit
) {
    var bitmap by remember(imagePath) { mutableStateOf<Bitmap?>(null) }
    LaunchedEffect(imagePath) {
        bitmap = ReceiptManager.loadReceiptBitmap(imagePath, maxSize = 1400)
    }
    var zoomed by remember { mutableStateOf(false) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.94f))
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title.ifBlank { "تصویر رسید خرید" },
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "بستن", tint = Color.White)
                }
            }

            val bmp = bitmap
            if (bmp != null) {
                Image(
                    bitmap = bmp.asImageBitmap(),
                    contentDescription = "تصویر رسید",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.Center)
                        .graphicsLayer {
                            val s = if (zoomed) 1.75f else 1f
                            scaleX = s
                            scaleY = s
                        }
                        .pointerInput(Unit) {
                            detectTapGestures(onTap = { zoomed = !zoomed })
                        }
                )
            } else {
                Text(
                    text = "در حال بارگذاری رسید...",
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.White.copy(alpha = 0.8f),
                    modifier = Modifier.align(Alignment.Center)
                )
            }
        }
    }
}
