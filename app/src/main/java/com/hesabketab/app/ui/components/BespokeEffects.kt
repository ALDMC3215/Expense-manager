package com.hesabketab.app.ui.components

import android.graphics.Bitmap
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Receipt
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.shadow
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
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.hesabketab.app.data.model.CurrencyUnit
import com.hesabketab.app.ui.theme.GoldAccent
import com.hesabketab.app.ui.theme.LocalHesabPalette
import com.hesabketab.app.ui.theme.VioletAccent
import com.hesabketab.app.util.Formatters
import com.hesabketab.app.util.ReceiptManager
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToLong
import kotlin.math.sin

fun Modifier.bounceClick(
    scaleDown: Float = 0.96f,
    onClick: () -> Unit
): Modifier = composed {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) scaleDown else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "bounce"
    )
    this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .clickable(
            interactionSource = interactionSource,
            indication = ripple(bounded = true),
            onClick = onClick
        )
}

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
    val animatedVal by animateFloatAsState(
        targetValue = targetAmountInToman.toFloat(),
        animationSpec = tween(durationMillis = 520, easing = FastOutSlowInEasing),
        label = "moneyRoll"
    )
    Text(
        text = Formatters.formatMoney(
            amountInToman = animatedVal.roundToLong(),
            unit = currencyUnit,
            usePersianDigits = persianDigits,
            showSign = showSign
        ),
        style = style,
        color = color,
        maxLines = maxLines,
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
    val borderBrush = remember(elevatedGlow, palette.cardBorder, palette.cardHighlightBorder) {
        if (elevatedGlow) {
            Brush.verticalGradient(listOf(palette.cardHighlightBorder, palette.cardBorder))
        } else {
            null
        }
    }

    val baseMod = modifier
        .clip(shape)
        .background(bg)
        .let {
            if (borderBrush != null) it.border(1.dp, borderBrush, shape)
            else it.border(1.dp, palette.cardBorder, shape)
        }
        .let { if (onClick != null) it.bounceClick(onClick = onClick) else it }

    Box(modifier = baseMod, content = content)
}

@Composable
fun HeroPatternTile(
    title: String,
    subtitle: String,
    startColor: Color,
    endColor: Color,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = remember { RoundedCornerShape(24.dp) }
    Box(
        modifier = modifier
            .height(122.dp)
            .shadow(
                elevation = 8.dp,
                shape = shape,
                ambientColor = endColor.copy(alpha = 0.28f),
                spotColor = endColor.copy(alpha = 0.28f)
            )
            .clip(shape)
            .drawWithCache {
                val grad = Brush.linearGradient(listOf(startColor, endColor))
                val lineColor = Color.White.copy(alpha = 0.14f)
                val circleColor = Color.White.copy(alpha = 0.11f)
                val stroke = 1.8.dp.toPx()
                onDrawBehind {
                    drawRect(brush = grad)
                    drawLine(
                        color = lineColor,
                        start = Offset(size.width * 0.22f, 0f),
                        end = Offset(size.width * 0.85f, size.height),
                        strokeWidth = stroke
                    )
                    drawLine(
                        color = lineColor,
                        start = Offset(0f, size.height * 0.65f),
                        end = Offset(size.width, size.height * 0.18f),
                        strokeWidth = stroke
                    )
                    drawCircle(
                        color = circleColor,
                        radius = size.height * 0.44f,
                        center = Offset(size.width * 0.08f, size.height * 0.92f)
                    )
                }
            }
            .bounceClick(0.95f, onClick = onClick)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.24f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White.copy(alpha = 0.92f),
                    maxLines = 1
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
fun StripedGradientProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
    height: Dp = 12.dp,
    startColor: Color = VioletAccent,
    endColor: Color = GoldAccent
) {
    val palette = LocalHesabPalette.current
    val animProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
        label = "stripedProgress"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(CircleShape)
            .background(palette.surfaceElevated)
            .drawWithCache {
                val fillBrush = Brush.horizontalGradient(listOf(startColor, endColor))
                val stripeColor = Color.White.copy(alpha = 0.22f)
                val step = 12.dp.toPx()
                val stripeStroke = 3.5.dp.toPx()
                val radius = size.height / 2f
                val fillPath = Path()
                onDrawBehind {
                    val fillWidth = size.width * animProgress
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
                        clipPath(fillPath) {
                            var x = -size.height
                            while (x < fillWidth + size.height) {
                                drawLine(
                                    color = stripeColor,
                                    start = Offset(x, size.height),
                                    end = Offset(x + size.height * 0.85f, 0f),
                                    strokeWidth = stripeStroke
                                )
                                x += step
                            }
                        }
                    }
                }
            }
    )
}

@Composable
fun Wallet3DIllustration(modifier: Modifier = Modifier) {
    val infinite = rememberInfiniteTransition(label = "wallet3d")
    val floatY by infinite.animateFloat(
        initialValue = -3f,
        targetValue = 3f,
        animationSpec = infiniteRepeatable(
            animation = tween(2400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "floatY"
    )

    Box(
        modifier = modifier
            .size(96.dp)
            .graphicsLayer { translationY = floatY.dp.toPx() }
            .drawWithCache {
                val cx = size.width / 2f
                val cy = size.height / 2f
                val glowBrush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFFFF9F1C).copy(alpha = 0.45f),
                        Color(0xFF8B5CF6).copy(alpha = 0.22f),
                        Color.Transparent
                    ),
                    center = Offset(cx, cy),
                    radius = size.width * 0.58f
                )
                val purpleCardBrush = Brush.linearGradient(
                    listOf(Color(0xFFA78BFA), Color(0xFF6D28D9))
                )
                val coralCardBrush = Brush.linearGradient(
                    listOf(Color(0xFFFF7849), Color(0xFFFF4D6D))
                )
                val walletBodyBrush = Brush.linearGradient(
                    listOf(Color(0xFFFDE047), Color(0xFFF59E0B), Color(0xFFEA580C))
                )
                val cardSize = Size(48.dp.toPx(), 32.dp.toPx())
                val bodySize = Size(68.dp.toPx(), 45.dp.toPx())
                val claspSize = Size(30.dp.toPx(), 18.dp.toPx())

                onDrawBehind {
                    drawCircle(brush = glowBrush, radius = size.width * 0.58f, center = Offset(cx, cy))
                    rotate(degrees = -12f, pivot = Offset(cx, cy)) {
                        drawRoundRect(
                            brush = purpleCardBrush,
                            topLeft = Offset(cx - 26.dp.toPx(), cy - 32.dp.toPx()),
                            size = cardSize,
                            cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx())
                        )
                    }
                    rotate(degrees = 7f, pivot = Offset(cx, cy)) {
                        drawRoundRect(
                            brush = coralCardBrush,
                            topLeft = Offset(cx - 18.dp.toPx(), cy - 28.dp.toPx()),
                            size = cardSize,
                            cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx())
                        )
                    }
                    drawRoundRect(
                        brush = walletBodyBrush,
                        topLeft = Offset(cx - 34.dp.toPx(), cy - 15.dp.toPx()),
                        size = bodySize,
                        cornerRadius = CornerRadius(14.dp.toPx(), 14.dp.toPx())
                    )
                    drawRoundRect(
                        color = Color.White.copy(alpha = 0.28f),
                        topLeft = Offset(cx - 30.dp.toPx(), cy - 12.dp.toPx()),
                        size = Size(60.dp.toPx(), 6.dp.toPx()),
                        cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
                    )
                    drawRoundRect(
                        brush = purpleCardBrush,
                        topLeft = Offset(cx + 8.dp.toPx(), cy - 1.dp.toPx()),
                        size = claspSize,
                        cornerRadius = CornerRadius(9.dp.toPx(), 9.dp.toPx())
                    )
                    drawCircle(
                        color = Color(0xFFFDE047),
                        radius = 4.dp.toPx(),
                        center = Offset(cx + 17.dp.toPx(), cy + 8.dp.toPx())
                    )
                    drawCircle(
                        color = Color(0xFFFDE047),
                        radius = 2.2.dp.toPx(),
                        center = Offset(cx - 38.dp.toPx(), cy - 22.dp.toPx())
                    )
                    drawCircle(
                        color = Color(0xFFA78BFA),
                        radius = 2.dp.toPx(),
                        center = Offset(cx + 36.dp.toPx(), cy - 24.dp.toPx())
                    )
                }
            }
    )
}

@Composable
fun AnimatedWavePulseRing(
    modifier: Modifier = Modifier,
    centerContent: @Composable BoxScope.() -> Unit
) {
    val infinite = rememberInfiniteTransition(label = "waveRing")
    val angle by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(9000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "waveRot"
    )

    Box(modifier = modifier.size(144.dp), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val baseR = size.minDimension * 0.36f
            val colors = listOf(
                Color(0xFFA78BFA).copy(alpha = 0.45f),
                Color(0xFFFBBF24).copy(alpha = 0.42f),
                Color(0xFFF472B6).copy(alpha = 0.38f)
            )
            colors.forEachIndexed { idx, col ->
                val path = Path()
                val phaseOffset = angle * (if (idx % 2 == 0) 1f else -1.2f) + idx * 45f
                val steps = 54
                for (i in 0..steps) {
                    val theta = (i.toFloat() / steps) * 2f * PI.toFloat()
                    val wave = sin(theta * (4 + idx) + phaseOffset * PI.toFloat() / 180f) * 5.dp.toPx()
                    val r = baseR + wave + (idx * 2.dp.toPx())
                    val x = center.x + r * cos(theta)
                    val y = center.y + r * sin(theta)
                    if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                }
                path.close()
                drawPath(
                    path = path,
                    color = col,
                    style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
                )
            }
        }
        centerContent()
    }
}

data class DockNavItem(
    val id: String,
    val label: String,
    val icon: ImageVector
)

@Composable
fun FloatingPillBottomDock(
    items: List<DockNavItem>,
    selectedId: String,
    onSelect: (String) -> Unit,
    onCreateClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalHesabPalette.current
    val dockShape = remember { RoundedCornerShape(36.dp) }
    val itemShape = remember { RoundedCornerShape(24.dp) }
    val plusBrush = remember(palette.heroPurpleStart, palette.heroGoldEnd) {
        Brush.linearGradient(listOf(palette.heroPurpleStart, palette.heroGoldEnd))
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = dockShape,
            color = palette.dockBackground,
            shadowElevation = 14.dp,
            border = androidx.compose.foundation.BorderStroke(
                width = 1.dp,
                color = Color.White.copy(alpha = if (palette.isDark) 0.14f else 0.08f)
            )
        ) {
            Row(
                modifier = Modifier
                    .padding(horizontal = 8.dp, vertical = 7.dp)
                    .animateContentSize(
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioNoBouncy,
                            stiffness = Spring.StiffnessMediumLow
                        )
                    ),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(plusBrush)
                        .bounceClick(0.90f, onClick = onCreateClick),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "ثبت سریع",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Spacer(modifier = Modifier.width(2.dp))

                items.forEach { item ->
                    val selected = item.id == selectedId
                    val pillColor = if (selected) palette.dockActivePill else Color.Transparent
                    val contentColor = if (selected) palette.dockActiveIcon else palette.dockInactiveIcon

                    Row(
                        modifier = Modifier
                            .clip(itemShape)
                            .background(pillColor)
                            .bounceClick(0.94f) { onSelect(item.id) }
                            .padding(
                                horizontal = if (selected) 12.dp else 10.dp,
                                vertical = 9.dp
                            ),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = item.icon,
                            contentDescription = item.label,
                            tint = contentColor,
                            modifier = Modifier.size(20.dp)
                        )
                        AnimatedVisibility(visible = selected) {
                            Row {
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = item.label,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = contentColor,
                                    maxLines = 1
                                )
                            }
                        }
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
        bitmap = ReceiptManager.loadReceiptBitmap(imagePath, maxSize = 240)
    }

    val palette = LocalHesabPalette.current
    val shape = remember { RoundedCornerShape(12.dp) }
    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(palette.surfaceElevated)
            .border(1.dp, palette.cardBorder, shape)
            .bounceClick(onClick = onClick),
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
    val scale by animateFloatAsState(
        targetValue = if (zoomed) 1.75f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy),
        label = "zoom"
    )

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
                            scaleX = scale
                            scaleY = scale
                        }
                        .pointerInput(Unit) {
                            detectTapGestures(onTap = { zoomed = !zoomed })
                        }
                )
            }

            Text(
                text = "برای بزرگنمایی روی تصویر ضربه بزنید",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.78f),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 16.dp)
            )
        }
    }
}
