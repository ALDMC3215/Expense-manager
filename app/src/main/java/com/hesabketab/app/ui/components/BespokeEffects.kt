package com.hesabketab.app.ui.components

import android.graphics.Bitmap
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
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
    scaleDown: Float = 0.95f,
    onClick: () -> Unit
): Modifier = composed {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) scaleDown else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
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
            indication = null,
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
    modifier: Modifier = Modifier
) {
    val animatedVal by animateFloatAsState(
        targetValue = targetAmountInToman.toFloat(),
        animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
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
        modifier = modifier
    )
}

@Composable
fun BentoCard(
    modifier: Modifier = Modifier,
    containerColor: Color? = null,
    cornerRadius: Dp = 22.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val palette = LocalHesabPalette.current
    val bg = containerColor ?: palette.surface
    val mod = modifier
        .clip(RoundedCornerShape(cornerRadius))
        .background(bg)
        .border(1.dp, palette.cardBorder, RoundedCornerShape(cornerRadius))
        .let { if (onClick != null) it.bounceClick(onClick = onClick) else it }

    Box(modifier = mod, content = content)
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
    Box(
        modifier = modifier
            .height(126.dp)
            .shadow(
                elevation = 10.dp,
                shape = RoundedCornerShape(24.dp),
                ambientColor = endColor.copy(alpha = 0.35f),
                spotColor = endColor.copy(alpha = 0.35f)
            )
            .clip(RoundedCornerShape(24.dp))
            .background(Brush.linearGradient(listOf(startColor, endColor)))
            .bounceClick(0.94f, onClick = onClick)
    ) {
        // Subtle geometric lines matching Photo 1 hero cards
        Canvas(modifier = Modifier.fillMaxSize()) {
            val lineColor = Color.White.copy(alpha = 0.14f)
            drawLine(
                color = lineColor,
                start = Offset(size.width * 0.25f, 0f),
                end = Offset(size.width * 0.85f, size.height),
                strokeWidth = 2.dp.toPx()
            )
            drawLine(
                color = lineColor,
                start = Offset(0f, size.height * 0.65f),
                end = Offset(size.width, size.height * 0.2f),
                strokeWidth = 2.dp.toPx()
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.10f),
                radius = size.height * 0.45f,
                center = Offset(size.width * 0.1f, size.height * 0.9f)
            )
        }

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
                    .background(Color.White.copy(alpha = 0.26f)),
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
                    color = Color.White.copy(alpha = 0.88f)
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )
            }
        }
    }
}

@Composable
fun StripedGradientProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
    height: Dp = 14.dp,
    startColor: Color = VioletAccent,
    endColor: Color = GoldAccent
) {
    val palette = LocalHesabPalette.current
    val animProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 800, easing = FastOutSlowInEasing),
        label = "stripedProgress"
    )
    val infinite = rememberInfiniteTransition(label = "stripes")
    val phase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 28f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "stripePhase"
    )

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(CircleShape)
            .background(palette.surfaceElevated)
    ) {
        val fillWidth = size.width * animProgress
        if (fillWidth > 0f) {
            val fillPath = Path().apply {
                addRoundRect(
                    androidx.compose.ui.geometry.RoundRect(
                        left = 0f,
                        top = 0f,
                        right = fillWidth,
                        bottom = size.height,
                        cornerRadius = CornerRadius(size.height / 2f, size.height / 2f)
                    )
                )
            }
            drawPath(
                path = fillPath,
                brush = Brush.horizontalGradient(listOf(startColor, endColor))
            )
            clipPath(fillPath) {
                val step = 14.dp.toPx()
                val offset = phase * (step / 28f)
                var x = -size.height + offset
                while (x < fillWidth + size.height) {
                    drawLine(
                        color = Color.White.copy(alpha = 0.24f),
                        start = Offset(x, size.height),
                        end = Offset(x + size.height * 0.8f, 0f),
                        strokeWidth = 4.dp.toPx()
                    )
                    x += step
                }
            }
        }
    }
}

@Composable
fun Wallet3DIllustration(modifier: Modifier = Modifier) {
    val infinite = rememberInfiniteTransition(label = "wallet3d")
    val floatY by infinite.animateFloat(
        initialValue = -4f,
        targetValue = 4f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "floatY"
    )
    val glowAlpha by infinite.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.65f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow"
    )

    Canvas(modifier = modifier.size(104.dp)) {
        val cx = size.width / 2f
        val cy = size.height / 2f + floatY.dp.toPx()

        // Ambient glow behind wallet (like Datara Photo 2)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFFFF9F1C).copy(alpha = glowAlpha),
                    Color(0xFF8B5CF6).copy(alpha = glowAlpha * 0.45f),
                    Color.Transparent
                ),
                center = Offset(cx, cy),
                radius = size.width * 0.62f
            ),
            radius = size.width * 0.62f,
            center = Offset(cx, cy)
        )

        // Back card peeking out of wallet (purple & coral)
        rotate(degrees = -12f, pivot = Offset(cx, cy)) {
            drawRoundRect(
                brush = Brush.linearGradient(listOf(Color(0xFFA78BFA), Color(0xFF6D28D9))),
                topLeft = Offset(cx - 28.dp.toPx(), cy - 34.dp.toPx()),
                size = Size(52.dp.toPx(), 34.dp.toPx()),
                cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx())
            )
        }
        rotate(degrees = 7f, pivot = Offset(cx, cy)) {
            drawRoundRect(
                brush = Brush.linearGradient(listOf(Color(0xFFFF7849), Color(0xFFFF4D6D))),
                topLeft = Offset(cx - 20.dp.toPx(), cy - 30.dp.toPx()),
                size = Size(52.dp.toPx(), 34.dp.toPx()),
                cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx())
            )
        }

        // Main glossy golden-orange wallet body
        drawRoundRect(
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFFFDE047), Color(0xFFF59E0B), Color(0xFFEA580C))
            ),
            topLeft = Offset(cx - 36.dp.toPx(), cy - 16.dp.toPx()),
            size = Size(72.dp.toPx(), 48.dp.toPx()),
            cornerRadius = CornerRadius(14.dp.toPx(), 14.dp.toPx())
        )

        // Gloss highlight strip on top edge
        drawRoundRect(
            color = Color.White.copy(alpha = 0.28f),
            topLeft = Offset(cx - 32.dp.toPx(), cy - 13.dp.toPx()),
            size = Size(64.dp.toPx(), 7.dp.toPx()),
            cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
        )

        // Purple clasp strap on right side (matching Datara 3D wallet)
        drawRoundRect(
            brush = Brush.linearGradient(listOf(Color(0xFFA78BFA), Color(0xFF6D28D9))),
            topLeft = Offset(cx + 8.dp.toPx(), cy - 2.dp.toPx()),
            size = Size(32.dp.toPx(), 20.dp.toPx()),
            cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx())
        )
        drawCircle(
            color = Color(0xFFFDE047),
            radius = 4.5.dp.toPx(),
            center = Offset(cx + 18.dp.toPx(), cy + 8.dp.toPx())
        )

        // Floating sparkles
        drawCircle(
            color = Color(0xFFFDE047),
            radius = 2.5.dp.toPx(),
            center = Offset(cx - 40.dp.toPx(), cy - 24.dp.toPx())
        )
        drawCircle(
            color = Color(0xFFA78BFA),
            radius = 2.dp.toPx(),
            center = Offset(cx + 38.dp.toPx(), cy - 26.dp.toPx())
        )
    }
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

    Box(modifier = modifier.size(150.dp), contentAlignment = Alignment.Center) {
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
                val steps = 72
                for (i in 0..steps) {
                    val theta = (i.toFloat() / steps) * 2f * PI.toFloat()
                    val wave = sin(theta * (4 + idx) + phaseOffset * PI.toFloat() / 180f) * 6.dp.toPx()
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
    val infinite = rememberInfiniteTransition(label = "plusGlow")
    val pulse by infinite.animateFloat(
        initialValue = 1f,
        targetValue = 1.07f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(36.dp),
            color = palette.dockBackground,
            shadowElevation = 18.dp,
            border = androidx.compose.foundation.BorderStroke(
                width = 1.dp,
                color = Color.White.copy(alpha = if (palette.isDark) 0.12f else 0.08f)
            )
        ) {
            Row(
                modifier = Modifier
                    .padding(horizontal = 8.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                // Glowing '+' Create Action Button (matching Photo 1 dock)
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .graphicsLayer {
                            scaleX = pulse
                            scaleY = pulse
                        }
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                listOf(palette.heroPurpleStart, palette.heroGoldEnd)
                            )
                        )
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
                    val pillColor by androidx.compose.animation.animateColorAsState(
                        targetValue = if (selected) palette.dockActivePill else Color.Transparent,
                        animationSpec = tween(260),
                        label = "pillBg"
                    )
                    val contentColor by androidx.compose.animation.animateColorAsState(
                        targetValue = if (selected) palette.dockActiveIcon else palette.dockInactiveIcon,
                        animationSpec = tween(260),
                        label = "pillFg"
                    )

                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(24.dp))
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
    size: Dp = 46.dp,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var bitmap by remember(imagePath) { mutableStateOf<Bitmap?>(null) }
    LaunchedEffect(imagePath) {
        bitmap = ReceiptManager.loadReceiptBitmap(imagePath, maxSize = 300)
    }

    val palette = LocalHesabPalette.current
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(12.dp))
            .background(palette.surfaceElevated)
            .border(1.dp, palette.cardBorder, RoundedCornerShape(12.dp))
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
                modifier = Modifier.size(20.dp)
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
                .background(Color.Black.copy(alpha = 0.92f))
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
                color = Color.White.copy(alpha = 0.7f),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 16.dp)
            )
        }
    }
}
