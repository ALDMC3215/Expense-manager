package com.hesabketab.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.hesabketab.app.ui.components.BentoCard
import com.hesabketab.app.ui.components.ExpenseDonutChart
import com.hesabketab.app.ui.components.MonthSelectorBar
import com.hesabketab.app.ui.components.MultiColorCapsuleBarChart
import com.hesabketab.app.ui.components.SmoothSplineChart
import com.hesabketab.app.ui.components.SpendingHealthGauge
import com.hesabketab.app.ui.components.StripedGradientProgressBar
import com.hesabketab.app.ui.theme.ExpenseRed
import com.hesabketab.app.ui.theme.IncomeGreen
import com.hesabketab.app.ui.theme.LocalHesabPalette
import com.hesabketab.app.ui.viewmodel.AccountingUiState
import com.hesabketab.app.util.Formatters

@Composable
fun AnalyticsScreen(
    state: AccountingUiState,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalHesabPalette.current

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = "گزارش‌ها و تحلیل مالی",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
                color = palette.textPrimary
            )
        }

        item {
            MonthSelectorBar(
                selectedMonth = state.selectedMonth,
                persianDigits = state.usePersianDigits,
                onPrevious = onPreviousMonth,
                onNext = onNextMonth
            )
        }

        // KPI row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                BentoCard(
                    containerColor = palette.surface,
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "واریزی ماه",
                            style = MaterialTheme.typography.labelMedium,
                            color = palette.textSecondary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = Formatters.formatMoney(
                                state.monthlyIncome,
                                state.currencyUnit,
                                state.usePersianDigits
                            ),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = IncomeGreen
                        )
                    }
                }
                BentoCard(
                    containerColor = palette.surface,
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "خرج ماه",
                            style = MaterialTheme.typography.labelMedium,
                            color = palette.textSecondary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = Formatters.formatMoney(
                                state.monthlyExpense,
                                state.currencyUnit,
                                state.usePersianDigits
                            ),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = ExpenseRed
                        )
                    }
                }
            }
        }

        // Semi-circular Gauge Card (Datara Photo 2!)
        item {
            BentoCard(
                containerColor = palette.surface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "سلامت مخارج و کنترل بودجه",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = palette.textPrimary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    SpendingHealthGauge(
                        monthlyIncome = state.monthlyIncome,
                        monthlyExpense = state.monthlyExpense,
                        persianDigits = state.usePersianDigits
                    )
                }
            }
        }

        // Curved Bezier Spline Chart Card (Datara Photo 2!)
        item {
            BentoCard(
                containerColor = palette.surface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "روند ۶ ماهه دخل و خرج",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = palette.textPrimary
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    SmoothSplineChart(trend = state.monthlyTrend)
                }
            }
        }

        // Multi-Color Rounded Capsule Bar Chart (Datara Photo 2!)
        item {
            BentoCard(
                containerColor = palette.surface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    MultiColorCapsuleBarChart(
                        trend = state.monthlyTrend,
                        persianDigits = state.usePersianDigits
                    )
                }
            }
        }

        // Donut chart card
        item {
            BentoCard(
                containerColor = palette.surface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "سهم دسته‌بندی هزینه‌ها",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = palette.textPrimary,
                        modifier = Modifier.align(Alignment.Start)
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    ExpenseDonutChart(
                        breakdown = state.expenseBreakdown,
                        totalExpense = state.monthlyExpense,
                        currencyUnit = state.currencyUnit,
                        persianDigits = state.usePersianDigits
                    )
                }
            }
        }

        // Breakdown list with striped bars
        if (state.expenseBreakdown.isNotEmpty()) {
            items(state.expenseBreakdown, key = { it.category.id }) { item ->
                val catColor = Color(item.category.colorHex)
                val pct = (item.percentage * 100).toInt()
                val pctText = if (state.usePersianDigits) Formatters.toPersianDigits("$pct%") else "$pct%"

                BentoCard(
                    containerColor = palette.surface,
                    cornerRadius = 18.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(12.dp)
                                        .clip(CircleShape)
                                        .background(catColor)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = item.category.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = palette.textPrimary
                                )
                            }
                            Text(
                                text = "${Formatters.formatMoney(item.totalAmount, state.currencyUnit, state.usePersianDigits)} ($pctText)",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = palette.textPrimary
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        StripedGradientProgressBar(
                            progress = item.percentage,
                            height = 9.dp,
                            startColor = catColor,
                            endColor = catColor.copy(alpha = 0.65f)
                        )
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(92.dp)) }
    }
}
