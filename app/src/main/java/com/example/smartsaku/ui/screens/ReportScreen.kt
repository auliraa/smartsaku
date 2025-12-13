package com.example.smartsaku.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.smartsaku.R
import com.example.smartsaku.domain.model.*
import com.example.smartsaku.ui.components.charts.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ReportViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colorResource(R.color.background_light)),
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = colorResource(R.color.background_light),
            shadowElevation = 2.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Back",
                        tint = colorResource(R.color.text_primary)
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Text(
                    text = "Laporan Keuangan",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        color = colorResource(R.color.text_primary)
                    )
                )

                Spacer(modifier = Modifier.weight(1f))

                IconButton(
                    onClick = { viewModel.refreshData() }
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Refresh",
                        tint = colorResource(R.color.text_primary)
                    )
                }
            }
        }

        when {
            uiState.isLoading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CircularProgressIndicator(
                            color = colorResource(R.color.primary_blue)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Memuat laporan keuangan...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colorResource(R.color.text_secondary)
                        )
                    }
                }
            }

            uiState.error != null -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.Error,
                            contentDescription = "Error",
                            modifier = Modifier.size(48.dp),
                            tint = Color(0xFFE53E3E)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = uiState.error!!,
                            style = MaterialTheme.typography.bodyMedium,
                            color = colorResource(R.color.text_secondary),
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = {
                                viewModel.dismissError()
                                viewModel.refreshData()
                            }
                        ) {
                            Text("Coba Lagi")
                        }
                    }
                }
            }

            else -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    contentPadding = PaddingValues(16.dp)
                ) {
                    // Budget Overview Section
                    item {
                        BudgetOverviewSection(
                            budgetReport = uiState.budgetReport,
                            onIncomeUpdate = { viewModel.updateMonthlyIncome(it) }
                        )
                    }

                    // 50/30/20 Progress Cards (only show when income is provided)
                    val budgetReport = uiState.budgetReport
                    if (budgetReport?.totalIncome != null && budgetReport.totalIncome > 0) {
                        item {
                            Text(
                                text = "Alokasi Budget 50/30/20",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = colorResource(R.color.text_primary),
                                modifier = Modifier.padding(bottom = 8.dp)
                            )

                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                contentPadding = PaddingValues(horizontal = 4.dp)
                            ) {
                                items(viewModel.getBudgetAllocations().entries.toList()) { (budgetType, allocation) ->
                                    BudgetProgressCard(
                                        budgetAllocation = allocation,
                                        modifier = Modifier.width(180.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Charts Section
                    item {
                        ChartsSection(
                            pieChartData = uiState.pieChartData,
                            lineChartData = uiState.lineChartData,
                            totalExpenses = viewModel.getTotalExpenses()
                        )
                    }

                    // AI Recommendations Section
                    item {
                        RecommendationsSection(
                            recommendations = viewModel.getRecommendations(),
                            budgetReport = uiState.budgetReport,
                            hasIncomeData = budgetReport?.totalIncome != null && budgetReport.totalIncome > 0
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BudgetOverviewSection(
    budgetReport: BudgetReport?,
    onIncomeUpdate: (Double) -> Unit
) {
    var showIncomeInput by remember { mutableStateOf(false) }
    var incomeText by remember { mutableStateOf("") }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "Ringkasan Keuangan Bulan Ini",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.SemiBold
                ),
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Income Input Section
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Input Pendapatan Bulanan",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Medium
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )

                Switch(
                    checked = showIncomeInput,
                    onCheckedChange = {
                        showIncomeInput = it
                        if (!it) {
                            incomeText = ""
                            onIncomeUpdate(0.0)
                        }
                    }
                )
            }

            if (showIncomeInput) {
                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = incomeText,
                    onValueChange = { newValue ->
                        // Only allow numbers and commas/dots
                        val filtered = newValue.filter { it.isDigit() || it == '.' || it == ',' }
                        incomeText = filtered

                        // Try to parse and update income
                        try {
                            val cleanValue = filtered.replace(",", "").replace(".", "")
                            if (cleanValue.isNotEmpty()) {
                                val income = cleanValue.toDouble()
                                onIncomeUpdate(income)
                            }
                        } catch (e: NumberFormatException) {
                            // Ignore invalid input
                        }
                    },
                    label = { Text("Pendapatan Bulanan (Rp)") },
                    placeholder = { Text("Contoh: 5000000") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.AttachMoney,
                            contentDescription = "Money",
                            tint = colorResource(R.color.primary_blue)
                        )
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Dengan memasukkan pendapatan, Anda dapat melihat analisis budget sesuai dengan 50/30/20 rule",
                    style = MaterialTheme.typography.bodySmall,
                    color = colorResource(R.color.primary_blue)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (budgetReport != null) {
                // Show different content based on whether income is provided
                if (budgetReport.totalIncome > 0 && showIncomeInput) {
                    // Show full financial metrics with income
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        FinancialMetricItem(
                            label = "Pendapatan",
                            value = "Rp ${String.format("%,.0f", budgetReport.totalIncome)}",
                            icon = Icons.Default.TrendingUp,
                            color = Color(0xFF4CAF50)
                        )

                        FinancialMetricItem(
                            label = "Pengeluaran",
                            value = "Rp ${String.format("%,.0f", budgetReport.totalExpenses)}",
                            icon = Icons.Default.TrendingDown,
                            color = Color(0xFFE53E3E)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    val savingsAmount = budgetReport.totalIncome - budgetReport.totalExpenses
                    val savingsRate = if (budgetReport.totalIncome > 0) {
                        (savingsAmount / budgetReport.totalIncome) * 100
                    } else 0.0

                    FinancialMetricItem(
                        label = "Tabungan (${savingsRate.toInt()}%)",
                        value = "Rp ${String.format("%,.0f", savingsAmount)}",
                        icon = Icons.Default.Savings,
                        color = if (savingsAmount >= 0) Color(0xFF4CAF50) else Color(0xFFE53E3E),
                        modifier = Modifier.fillMaxWidth()
                    )
                } else {
                    // Show only expense summary without income context
                    FinancialMetricItem(
                        label = "Total Pengeluaran Bulan Ini",
                        value = "Rp ${String.format("%,.0f", budgetReport.totalExpenses)}",
                        icon = Icons.Default.TrendingDown,
                        color = Color(0xFFE53E3E),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
private fun FinancialMetricItem(
    label: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(20.dp)
        )

        Spacer(modifier = Modifier.width(8.dp))

        Column {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Medium
                ),
                color = color
            )
        }
    }
}

@Composable
private fun ChartsSection(
    pieChartData: List<PieChartData>,
    lineChartData: List<LineChartData>,
    totalExpenses: Double
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Analisis Pengeluaran",
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.SemiBold
            ),
            color = colorResource(R.color.text_primary)
        )

        // Pie Chart
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    text = "Breakdown Kategori",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Medium
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                PieChart(
                    data = pieChartData,
                    centerTitle = "Total",
                    centerValue = "Rp ${String.format("%,.0f", totalExpenses)}",
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // Line Chart
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                LineChart(
                    data = lineChartData,
                    title = "Trend Pengeluaran Harian",
                    lineColor = colorResource(R.color.primary_blue),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun RecommendationsSection(
    recommendations: List<BudgetRecommendation>,
    budgetReport: BudgetReport?,
    hasIncomeData: Boolean
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = if (hasIncomeData) "Rekomendasi AI Budget 50/30/20" else "Insights Pengeluaran",
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.SemiBold
            ),
            color = colorResource(R.color.text_primary)
        )

        if (hasIncomeData) {
            // Show budget-based recommendations when income is available
            if (recommendations.isNotEmpty()) {
                recommendations.forEach { recommendation ->
                    RecommendationCard(recommendation = recommendation)
                }
            } else {
                ExpenseInsightCard(
                    title = "Analisis Budget",
                    description = "Silakan tambahkan beberapa pengeluaran untuk mendapatkan rekomendasi AI yang personalized.",
                    icon = Icons.Default.Analytics
                )
            }
        } else {
            // Show category-based insights when no income data
            budgetReport?.let { report ->
                if (report.totalExpenses > 0) {
                    // Category breakdown insights
                    val topCategory = report.categoryBreakdown.maxByOrNull { it.value }
                    topCategory?.let { (category, amount) ->
                        ExpenseInsightCard(
                            title = "Kategori Pengeluaran Terbesar",
                            description = "${category.displayName} adalah kategori pengeluaran terbesar Anda dengan total Rp ${String.format("%,.0f", amount)} (${((amount / report.totalExpenses) * 100).toInt()}%)",
                            icon = Icons.Default.TrendingUp
                        )
                    }

                    // Spending pattern insight
                    ExpenseInsightCard(
                        title = "Pola Pengeluaran",
                        description = "Total pengeluaran bulan ini: Rp ${String.format("%,.0f", report.totalExpenses)}. Untuk analisis budget yang lebih akurat, pertimbangkan untuk memasukkan data pendapatan.",
                        icon = Icons.Default.Insights
                    )
                } else {
                    ExpenseInsightCard(
                        title = "Mulai Catat Pengeluaran",
                        description = "Belum ada data pengeluaran. Mulai catat pengeluaran Anda untuk mendapatkan insights yang berguna!",
                        icon = Icons.Default.Add
                    )
                }
            }
        }
    }
}

@Composable
private fun RecommendationCard(
    recommendation: BudgetRecommendation,
    modifier: Modifier = Modifier
) {
    val priorityColor = when (recommendation.priority) {
        RecommendationPriority.HIGH -> Color(0xFFE53E3E)
        RecommendationPriority.MEDIUM -> Color(0xFFFF9800)
        RecommendationPriority.LOW -> Color(0xFF4CAF50)
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = recommendation.title,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Medium
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )

                Surface(
                    color = priorityColor.copy(alpha = 0.1f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = when (recommendation.priority) {
                            RecommendationPriority.HIGH -> "Tinggi"
                            RecommendationPriority.MEDIUM -> "Sedang"
                            RecommendationPriority.LOW -> "Rendah"
                        },
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontWeight = FontWeight.Medium
                        ),
                        color = priorityColor,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = recommendation.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "💡 ${recommendation.suggestedAction}",
                style = MaterialTheme.typography.bodySmall.copy(
                    fontWeight = FontWeight.Medium
                ),
                color = colorResource(R.color.primary_blue)
            )
        }
    }
}

@Composable
private fun ExpenseInsightCard(
    title: String,
    description: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = colorResource(R.color.primary_blue),
                modifier = Modifier.size(24.dp)
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Medium
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}