package com.hesabketab.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.hesabketab.app.data.model.CurrencyUnit
import com.hesabketab.app.ui.theme.GoldAccent
import com.hesabketab.app.ui.theme.LocalHesabPalette
import com.hesabketab.app.ui.theme.VioletAccent
import com.hesabketab.app.ui.viewmodel.CategoryBreakdown
import com.hesabketab.app.ui.viewmodel.DailySpendingItem
import com.hesabketab.app.ui.viewmodel.MonthlyTrendItem
import com.hesabketab.app.util.Formatters

private val VioletDonutShades = listOf(
    Color(0xFF5324D4),
    Color(0xFF7B4DFF),
    Color(0xFFA78BFA),
    Color(0xFFD6CAFA),
    Color(0xFF8B5CF6)
)

/**
 * Side-by-side Spending Overview Donut + 4-item purple dot breakdown matching Screen 1.
 */
@Composable
fun SpendingOverviewCardContent(
    breakdown: List<CategoryBreakdown>,
    totalExpense: Long,
    currencyUnit: CurrencyUnit,
    persianDigits: Boolean,
    monthLabel: String,
    modifier: Modifier = Modifier
) {
    val palette = LocalHesabPalette.current
    val compactCenter = remember(totalExpense, currencyUnit, persianDigits) {
        Formatters.formatNumber(totalExpense * currencyUnit.multiplier, persianDigits)
    }

    val topItems = remember(breakdown) {
        if (breakdown.size <= 4) {
            breakdown.mapIndexed { idx, item ->
                Triple(item.category.name, (item.percentage * 100).toInt(), VioletDonutShades[idx % VioletDonutShades.size])
            }
        } else {
            val firstThree = breakdown.take(3).mapIndexed { idx, item ->
                Triple(item.category.name, (item.percentage * 100).toInt(), VioletDonutShades[idx])
            }
            val otherPct = (100 - firstThree.sumOf { it.second }).coerceAtLeast(0)
            firstThree + Triple("سایر", otherPct, VioletDonutShades[3])
        }
    }

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Legend list matching Screen 1 right/opposite side
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            if (topItems.isEmpty()) {
                Text(
                    text = "هنوز هزینه‌ای ثبت نشده",
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.textSecondary
                )
            } else {
                topItems.forEach { (name, pct, dotColor) ->
                    val pctStr = if (persianDigits) Formatters.toPersianDigits("$pct%") else "$pct%"
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(dotColor)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = name,
                                style = MaterialTheme.typography.bodyMedium,
                                color = palette.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = pctStr,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = palette.textPrimary
                        )
                    }
                }
            }
        }

        // Hollow violet ring chart matching Screen 1 Donut
        Box(
            modifier = Modifier.size(116.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.size(106.dp)) {
                val strokeWidth = 15.dp.toPx()
                if (topItems.isEmpty() || totalExpense <= 0L) {
                    drawArc(
                        color = palette.surfaceElevated,
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                } else {
                    var startAngle = -90f
                    topItems.forEach { (_, pct, segColor) ->
                        val ratio = (pct / 100f).coerceAtLeast(0.03f)
                        val sweep = ratio * 360f
                        drawArc(
                            color = segColor,
                            startAngle = startAngle,
                            sweepAngle = (sweep - 3f).coerceAtLeast(2f),
                            useCenter = false,
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
                        )
                        startAngle += sweep
                    }
                }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = compactCenter,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = palette.textPrimary,
                    maxLines = 1
                )
                Text(
                    text = monthLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.textSecondary,
                    maxLines = 1
                )
            }
        }
    }
}

/**
 * 7-bar rounded gradient capsule chart matching "Total Spending" on Screen 2 (Analytics).
 */
@Composable
fun WeeklyExpenseCapsuleChart(
    dailyItems: List<DailySpendingItem>,
    currencyUnit: CurrencyUnit,
    persianDigits: Boolean,
    modifier: Modifier = Modifier
) {
    val palette = LocalHesabPalette.current
    var selectedIdx by remember { mutableIntStateOf(-1) }
    val maxExpense = remember(dailyItems) { dailyItems.maxOfOrNull { it.amount }?.coerceAtLeast(1L) ?: 1L }

    Column(modifier = modifier.fillMaxWidth()) {
        if (selectedIdx in dailyItems.indices) {
            val d = dailyItems[selectedIdx]
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = palette.pastelLavender,
                modifier = Modifier
                    .align(Alignment.End)
                    .padding(bottom = 6.dp)
            ) {
                Text(
                    text = "${d.fullLabel}: ${Formatters.formatMoney(d.amount, currencyUnit, persianDigits)}",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = palette.primaryAccent,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(142.dp)
                .pointerInput(dailyItems) {
                    detectTapGestures { offset ->
                        if (dailyItems.isNotEmpty()) {
                            val idx = ((offset.x / size.width) * dailyItems.size).toInt().coerceIn(0, dailyItems.lastIndex)
                            selectedIdx = if (selectedIdx == idx) -1 else idx
                        }
                    }
                }
        ) {
            val count = dailyItems.size.coerceAtLeast(1)
            val slotW = size.width / count
            val barW = (slotW * 0.50f).coerceAtMost(24.dp.toPx())
            val corner = CornerRadius(barW / 2f, barW / 2f)

            dailyItems.forEachIndexed { idx, item ->
                val x = slotW * idx + (slotW - barW) / 2f
                val ratio = if (item.amount > 0L) (item.amount.toFloat() / maxExpense.toFloat()).coerceIn(0.24f, 1f) else 0.16f
                val barH = size.height * ratio
                val topY = size.height - barH

                val isEmphasized = if (selectedIdx in dailyItems.indices) {
                    idx == selectedIdx
                } else {
                    item.isHighlighted || (item.amount == maxExpense && item.amount > 0L)
                }

                val barBrush = if (item.amount <= 0L) {
                    Brush.verticalGradient(
                        listOf(
                            palette.primaryAccent.copy(alpha = 0.22f),
                            palette.primaryAccent.copy(alpha = 0.08f)
                        ),
                        startY = topY,
                        endY = size.height
                    )
                } else if (isEmphasized) {
                    Brush.verticalGradient(
                        listOf(Color(0xFF5F33E1), Color(0xFF8B5CF6), Color(0xFFC4B5FD)),
                        startY = topY,
                        endY = size.height
                    )
                } else {
                    Brush.verticalGradient(
                        listOf(Color(0xFF845EF7), Color(0xFFC8B8FA)),
                        startY = topY,
                        endY = size.height
                    )
                }

                drawRoundRect(
                    brush = barBrush,
                    topLeft = Offset(x, topY),
                    size = Size(barW, barH),
                    cornerRadius = corner
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        Row(modifier = Modifier.fillMaxWidth()) {
            dailyItems.forEachIndexed { idx, item ->
                val active = idx == selectedIdx || (selectedIdx == -1 && item.isHighlighted)
                Text(
                    text = item.shortLabel,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                    color = if (active) palette.primaryAccent else palette.textSecondary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f),
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
fun ExpenseDonutChart(
    breakdown: List<CategoryBreakdown>,
    totalExpense: Long,
    currencyUnit: CurrencyUnit,
    persianDigits: Boolean,
    modifier: Modifier = Modifier
) {
    val palette = LocalHesabPalette.current
    val totalStr = remember(totalExpense, currencyUnit, persianDigits) {
        Formatters.formatMoney(totalExpense, currencyUnit, persianDigits)
    }

    Box(
        modifier = modifier.size(186.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(164.dp)) {
            val strokeWidth = 22.dp.toPx()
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
                breakdown.forEachIndexed { idx, item ->
                    val sweep = (item.percentage * 360f).coerceAtLeast(2f)
                    drawArc(
                        color = VioletDonutShades[idx % VioletDonutShades.size],
                        startAngle = startAngle,
                        sweepAngle = (sweep - 2f).coerceAtLeast(1f),
                        useCenter = false,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                    startAngle += item.percentage * 360f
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
                text = totalStr,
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
                LegendDot(color = palette.primaryAccent, label = "روند خرج")
            }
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

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(136.dp)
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
                        val y = size.height - (ratio * (size.height - 20.dp.toPx())) - 8.dp.toPx()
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
                            listOf(lineColor.copy(alpha = 0.20f), Color.Transparent)
                        )
                    )
                    drawPath(
                        path = path,
                        color = lineColor,
                        style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                    )
                    pts.forEachIndexed { idx, pt ->
                        val r = if (idx == selectedIdx) 6.dp.toPx() else 4.5.dp.toPx()
                        drawCircle(color = palette.surface, radius = r, center = pt)
                        drawCircle(color = lineColor, radius = r - 1.6.dp.toPx(), center = pt)
                    }
                }

                drawSpline(buildPoints { it.income }, palette.incomeColor)
                drawSpline(buildPoints { it.expense }, palette.primaryAccent)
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
    var selectedIdx by remember { mutableIntStateOf(-1) }
    val maxExpense = remember(trend) { trend.maxOfOrNull { it.expense }?.coerceAtLeast(1L) ?: 1L }

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "روند هزینه ۶ ماه اخیر",
                style = MaterialTheme.typography.titleMedium,
                color = palette.textPrimary
            )
            if (selectedIdx in trend.indices) {
                val m = trend[selectedIdx]
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = palette.pastelLavender
                ) {
                    Text(
                        text = "${m.monthLabel}: ${Formatters.formatMoney(m.expense, currencyUnit, persianDigits)}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = palette.primaryAccent,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(130.dp)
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
            val barW = (slotW * 0.50f).coerceAtMost(26.dp.toPx())
            val radius = CornerRadius(barW / 2f, barW / 2f)

            trend.forEachIndexed { idx, item ->
                val x = slotW * idx + (slotW - barW) / 2f
                val ratio = if (item.expense > 0) (item.expense.toFloat() / maxExpense.toFloat()).coerceIn(0.20f, 1f) else 0.14f
                val barH = size.height * ratio
                val topY = size.height - barH
                val active = idx == selectedIdx || idx == trend.lastIndex
                val brush = Brush.verticalGradient(
                    colors = if (active) {
                        listOf(Color(0xFF5F33E1), Color(0xFF9F7AEA))
                    } else {
                        listOf(Color(0xFF8B5CF6), Color(0xFFD6CAFA))
                    },
                    startY = topY,
                    endY = size.height
                )
                drawRoundRect(
                    brush = brush,
                    topLeft = Offset(x, topY),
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
