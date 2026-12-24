package com.hesabketab.app.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.hesabketab.app.data.model.CurrencyUnit
import com.hesabketab.app.ui.theme.GoldAccent
import com.hesabketab.app.ui.theme.LocalHesabPalette
import com.hesabketab.app.ui.theme.VioletAccent
import com.hesabketab.app.ui.viewmodel.CategoryBreakdown
import com.hesabketab.app.ui.viewmodel.MonthlyTrendItem
import com.hesabketab.app.util.Formatters

@Composable
fun ExpenseDonutChart(
    breakdown: List<CategoryBreakdown>,
    totalExpense: Long,
    currencyUnit: CurrencyUnit,
    persianDigits: Boolean,
    modifier: Modifier = Modifier
) {
    val palette = LocalHesabPalette.current
    var targetSweep by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(breakdown, totalExpense) { targetSweep = 1f }
    val progress by animateFloatAsState(
        targetValue = targetSweep,
        animationSpec = tween(durationMillis = 750, easing = FastOutSlowInEasing),
        label = "donutAnim"
    )

    Box(
        modifier = modifier.size(196.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(174.dp)) {
            val strokeWidth = 26.dp.toPx()
            if (breakdown.isEmpty() || totalExpense <= 0L) {
                drawArc(
                    color = palette.surfaceElevated,
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )
            } else {
                var startAngle = -90f
                breakdown.forEach { item ->
                    val sweep = (item.percentage * 360f * progress).coerceAtLeast(2f)
                    drawArc(
                        color = Color(item.category.colorHex),
                        startAngle = startAngle,
                        sweepAngle = (sweep - 2f).coerceAtLeast(1f),
                        useCenter = false,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                    startAngle += item.percentage * 360f * progress
                }
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "جمع هزینه",
                style = MaterialTheme.typography.labelMedium,
                color = palette.textSecondary
            )
            Text(
                text = Formatters.formatMoney(totalExpense, currencyUnit, persianDigits),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = palette.textPrimary
            )
        }
    }
}

@Composable
fun SmoothSplineChart(
    trend: List<MonthlyTrendItem>,
    currencyUnit: CurrencyUnit,
    persianDigits: Boolean,
    modifier: Modifier = Modifier
) {
    val palette = LocalHesabPalette.current
    var target by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(trend) { target = 1f }
    val anim by animateFloatAsState(
        targetValue = target,
        animationSpec = tween(durationMillis = 820, easing = FastOutSlowInEasing),
        label = "splineAnim"
    )
    var selectedIdx by remember { mutableIntStateOf(-1) }

    val maxVal = remember(trend) {
        trend.maxOfOrNull { maxOf(it.income, it.expense) }?.coerceAtLeast(1L) ?: 1L
    }
    val dashEffect = remember { PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f) }

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                LegendDot(color = palette.incomeColor, label = "روند واریزی")
                LegendDot(color = palette.expenseColor, label = "روند خرج")
            }
            AnimatedVisibility(visible = selectedIdx in trend.indices) {
                if (selectedIdx in trend.indices) {
                    val m = trend[selectedIdx]
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = palette.surfaceElevated
                    ) {
                        Text(
                            text = "${m.monthLabel}: +${Formatters.formatNumber(m.income * currencyUnit.multiplier, persianDigits)} / −${Formatters.formatNumber(m.expense * currencyUnit.multiplier, persianDigits)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = palette.textPrimary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }
        }

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(145.dp)
                .pointerInput(trend) {
                    detectTapGestures { offset ->
                        if (trend.isNotEmpty()) {
                            val idx = ((offset.x / size.width) * trend.size).toInt().coerceIn(0, trend.lastIndex)
                            selectedIdx = if (selectedIdx == idx) -1 else idx
                        }
                    }
                }
        ) {
            val gridColor = palette.cardBorder.copy(alpha = 0.8f)
            repeat(4) { i ->
                val y = size.height * (i / 3f)
                drawLine(
                    color = gridColor,
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = 1.dp.toPx(),
                    pathEffect = dashEffect
                )
            }

            if (trend.size >= 2) {
                val padX = 14.dp.toPx()
                val usableW = size.width - padX * 2
                val stepX = usableW / (trend.size - 1)

                fun buildPoints(selector: (MonthlyTrendItem) -> Long): List<Offset> {
                    return trend.mapIndexed { idx, item ->
                        val ratio = selector(item).toFloat() / maxVal.toFloat()
                        val y = size.height - (ratio * anim * (size.height - 20.dp.toPx())) - 8.dp.toPx()
                        Offset(padX + idx * stepX, y)
                    }
                }

                if (selectedIdx in trend.indices) {
                    val x = padX + selectedIdx * stepX
                    drawLine(
                        color = palette.primaryAccent.copy(alpha = 0.4f),
                        start = Offset(x, 0f),
                        end = Offset(x, size.height),
                        strokeWidth = 1.5.dp.toPx()
                    )
                }

                fun drawSpline(pts: List<Offset>, lineColor: Color) {
                    val path = Path().apply {
                        moveTo(pts.first().x, pts.first().y)
                        for (i in 0 until pts.size - 1) {
                            val p0 = pts[i]
                            val p1 = pts[i + 1]
                            val midX = (p0.x + p1.x) / 2f
                            cubicTo(midX, p0.y, midX, p1.y, p1.x, p1.y)
                        }
                    }

                    val fillPath = Path().apply {
                        addPath(path)
                        lineTo(pts.last().x, size.height)
                        lineTo(pts.first().x, size.height)
                        close()
                    }
                    drawPath(
                        path = fillPath,
                        brush = Brush.verticalGradient(
                            listOf(lineColor.copy(alpha = 0.24f), Color.Transparent)
                        )
                    )
                    drawPath(
                        path = path,
                        color = lineColor,
                        style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                    )
                    pts.forEachIndexed { idx, pt ->
                        val r = if (idx == selectedIdx) 6.5.dp.toPx() else 4.8.dp.toPx()
                        drawCircle(color = palette.surface, radius = r, center = pt)
                        drawCircle(color = lineColor, radius = r - 1.6.dp.toPx(), center = pt)
                    }
                }

                drawSpline(buildPoints { it.income }, palette.incomeColor)
                drawSpline(buildPoints { it.expense }, palette.expenseColor)
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
        Row(modifier = Modifier.fillMaxWidth()) {
            trend.forEachIndexed { idx, item ->
                Text(
                    text = item.monthLabel,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = if (idx == selectedIdx) FontWeight.Bold else FontWeight.Medium,
                    color = if (idx == selectedIdx) palette.primaryAccent else palette.textSecondary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f),
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
fun MultiColorCapsuleBarChart(
    trend: List<MonthlyTrendItem>,
    currencyUnit: CurrencyUnit,
    persianDigits: Boolean,
    modifier: Modifier = Modifier
) {
    val palette = LocalHesabPalette.current
    var target by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(trend) { target = 1f }
    val anim by animateFloatAsState(
        targetValue = target,
        animationSpec = tween(durationMillis = 750, easing = FastOutSlowInEasing),
        label = "barAnim"
    )
    var selectedIdx by remember { mutableIntStateOf(-1) }

    val barColors = remember(palette) {
        listOf(
            Color(0xFF64748B),
            palette.expenseColor,
            GoldAccent,
            palette.incomeColor,
            VioletAccent,
            palette.transferColor
        )
    }

    val maxExpense = remember(trend) { trend.maxOfOrNull { it.expense }?.coerceAtLeast(1L) ?: 1L }
    val lastVal = trend.lastOrNull()?.expense ?: 0L
    val prevVal = trend.getOrNull(trend.size - 2)?.expense ?: 0L
    val deltaPct = if (prevVal > 0L) (((lastVal - prevVal).toFloat() / prevVal) * 100f).toInt() else 0

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "حجم هزینه ۶ ماه اخیر",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = palette.textPrimary
            )
            if (selectedIdx in trend.indices) {
                val m = trend[selectedIdx]
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = palette.primaryAccent.copy(alpha = 0.16f)
                ) {
                    Text(
                        text = "${m.monthLabel}: ${Formatters.formatMoney(m.expense, currencyUnit, persianDigits)}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = palette.primaryAccent,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            } else if (prevVal > 0L) {
                val sign = if (deltaPct >= 0) "+" else ""
                val badgeStr = "$sign$deltaPct%"
                val badgeColor = if (deltaPct <= 0) palette.incomeColor else palette.expenseColor
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = badgeColor.copy(alpha = 0.16f)
                ) {
                    Text(
                        text = if (persianDigits) Formatters.toPersianDigits(badgeStr) else badgeStr,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = badgeColor,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)
                .pointerInput(trend) {
                    detectTapGestures { offset ->
                        if (trend.isNotEmpty()) {
                            val idx = ((offset.x / size.width) * trend.size).toInt().coerceIn(0, trend.lastIndex)
                            selectedIdx = if (selectedIdx == idx) -1 else idx
                        }
                    }
                }
        ) {
            val count = trend.size.coerceAtLeast(1)
            val slotW = size.width / count
            val barW = (slotW * 0.56f).coerceAtMost(32.dp.toPx())
            val radius = CornerRadius(12.dp.toPx(), 12.dp.toPx())

            trend.forEachIndexed { idx, item ->
                val x = slotW * idx + (slotW - barW) / 2f
                drawRoundRect(
                    color = palette.surfaceElevated,
                    topLeft = Offset(x, 0f),
                    size = Size(barW, size.height),
                    cornerRadius = radius
                )

                val ratio = (item.expense.toFloat() / maxExpense.toFloat()).coerceIn(0f, 1f)
                val barH = (ratio * anim * size.height).coerceAtLeast(if (item.expense > 0) 14.dp.toPx() else 6.dp.toPx())
                val color = barColors[idx % barColors.size]
                val alpha = if (selectedIdx == -1 || selectedIdx == idx) 1f else 0.45f
                drawRoundRect(
                    color = (if (item.expense > 0) color else color.copy(alpha = 0.25f)).copy(alpha = alpha),
                    topLeft = Offset(x, size.height - barH),
                    size = Size(barW, barH),
                    cornerRadius = radius
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
        Row(modifier = Modifier.fillMaxWidth()) {
            trend.forEachIndexed { idx, item ->
                Text(
                    text = item.monthLabel,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = if (idx == selectedIdx) FontWeight.Bold else FontWeight.Medium,
                    color = if (idx == selectedIdx) palette.primaryAccent else palette.textSecondary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f),
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
fun SpendingHealthGauge(
    monthlyIncome: Long,
    monthlyExpense: Long,
    persianDigits: Boolean,
    modifier: Modifier = Modifier
) {
    val palette = LocalHesabPalette.current
    val rawRatio = when {
        monthlyIncome <= 0L && monthlyExpense > 0L -> 1f
        monthlyIncome <= 0L -> 0.15f
        else -> (monthlyExpense.toFloat() / monthlyIncome.toFloat()).coerceIn(0f, 1.15f)
    }

    val animRatio by animateFloatAsState(
        targetValue = rawRatio.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 820, easing = FastOutSlowInEasing),
        label = "gaugeNeedle"
    )

    val statusText = when {
        monthlyIncome <= 0L && monthlyExpense == 0L -> "آماده ثبت تراکنش"
        rawRatio <= 0.45f -> "وضعیت مالی عالی و متعادل"
        rawRatio <= 0.75f -> "خرج متعادل در محدوده امن"
        rawRatio <= 0.98f -> "نزدیک به مرز درآمد ماه"
        else -> "هزینه بیشتر از درآمد ماه!"
    }
    val statusColor = when {
        rawRatio <= 0.55f -> palette.incomeColor
        rawRatio <= 0.85f -> GoldAccent
        else -> palette.expenseColor
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(148.dp),
            contentAlignment = Alignment.BottomCenter
        ) {
            Canvas(modifier = Modifier.size(width = 230.dp, height = 136.dp)) {
                val strokeW = 28.dp.toPx()
                val arcSize = Size(size.width - strokeW, size.width - strokeW)
                val topLeft = Offset(strokeW / 2f, size.height - arcSize.height / 2f - 8.dp.toPx())

                val segments = listOf(
                    palette.incomeColor,
                    GoldAccent,
                    palette.expenseColor,
                    VioletAccent
                )
                val gap = 4f
                val segSweep = (180f - gap * (segments.size - 1)) / segments.size
                segments.forEachIndexed { i, color ->
                    drawArc(
                        color = color,
                        startAngle = 180f + i * (segSweep + gap),
                        sweepAngle = segSweep,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeW, cap = StrokeCap.Butt)
                    )
                }

                val pivot = Offset(
                    topLeft.x + arcSize.width / 2f,
                    topLeft.y + arcSize.height / 2f
                )
                val needleDeg = -90f + (animRatio * 180f)
                rotate(degrees = needleDeg, pivot = pivot) {
                    val needlePath = Path().apply {
                        moveTo(pivot.x - 5.dp.toPx(), pivot.y)
                        lineTo(pivot.x, pivot.y - arcSize.height * 0.34f)
                        lineTo(pivot.x + 5.dp.toPx(), pivot.y)
                        close()
                    }
                    drawPath(needlePath, color = palette.textPrimary)
                }
                drawCircle(
                    color = palette.textPrimary,
                    radius = 9.dp.toPx(),
                    center = pivot
                )
                drawCircle(
                    color = palette.surface,
                    radius = 4.dp.toPx(),
                    center = pivot
                )
            }
        }

        val pct = (rawRatio * 100).toInt().coerceAtMost(999)
        val pctStr = if (persianDigits) Formatters.toPersianDigits("$pct%") else "$pct%"
        Text(
            text = "نسبت خرج به درآمد: $pctStr",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = statusColor
        )
        Text(
            text = statusText,
            style = MaterialTheme.typography.bodyMedium,
            color = palette.textSecondary
        )
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    val palette = LocalHesabPalette.current
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(9.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = palette.textSecondary
        )
    }
}
