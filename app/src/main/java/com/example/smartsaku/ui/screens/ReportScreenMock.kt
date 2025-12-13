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
fun ReportScreenMock(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ReportViewModelMock = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    // Load mock data on first composition
    LaunchedEffect(Unit) {
        viewModel.loadMockData()
    }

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
                    text = "Laporan Keuangan (Mock Data)",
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
                            text = "Memuat data mock...",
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
                        Text(
                            text = uiState.error!!,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.Red,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(onClick = { viewModel.refreshData() }) {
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
                    // Budget Overview
                    item {
                        MockBudgetOverviewSection(
                            budgetReport = uiState.budgetReport,
                            onIncomeUpdate = { viewModel.updateMonthlyIncome(it) }
                        )
                    }

                    // 50/30/20 Progress Cards - handled separately to avoid Canvas conflicts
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
                        }

                        // Render BudgetProgressCards as separate items to reduce Canvas load
                        viewModel.getBudgetAllocations().entries.forEach { (budgetType, allocation) ->
                            item {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    BudgetProgressCard(
                                        budgetAllocation = allocation,
                                        modifier = Modifier.width(180.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Charts - split into separate items for better Canvas management
                    item {
                        Text(
                            text = "Analisis Pengeluaran (Mock Data)",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = colorResource(R.color.text_primary)
                        )
                    }

                    // Pie Chart as separate item
                    item {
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
                                    data = uiState.pieChartData,
                                    centerTitle = "Total",
                                    centerValue = "Rp ${String.format("%,.0f", viewModel.getTotalExpenses())}",
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }

                    // Line Chart as separate item
                    item {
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
                                    data = uiState.lineChartData,
                                    title = "Trend Pengeluaran Harian",
                                    lineColor = colorResource(R.color.primary_blue),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }

                    // Recommendations
                    item {
                        MockRecommendationsSection(
                            recommendations = viewModel.getRecommendations()
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MockBudgetOverviewSection(
    budgetReport: BudgetReport?,
    onIncomeUpdate: (Double) -> Unit
) {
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
                text = "Ringkasan Keuangan (Mock Data)",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.SemiBold
                ),
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(16.dp))

            if (budgetReport != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    MockFinancialMetricItem(
                        label = "Pendapatan",
                        value = "Rp ${String.format("%,.0f", budgetReport.totalIncome)}",
                        icon = Icons.Default.TrendingUp,
                        color = Color(0xFF4CAF50)
                    )

                    MockFinancialMetricItem(
                        label = "Pengeluaran",
                        value = "Rp ${String.format("%,.0f", budgetReport.totalExpenses)}",
                        icon = Icons.Default.TrendingDown,
                        color = Color(0xFFE53E3E)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                val savings = budgetReport.totalIncome - budgetReport.totalExpenses
                MockFinancialMetricItem(
                    label = "Tabungan",
                    value = "Rp ${String.format("%,.0f", savings)}",
                    icon = Icons.Default.Savings,
                    color = if (savings >= 0) Color(0xFF4CAF50) else Color(0xFFE53E3E),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun MockFinancialMetricItem(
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
private fun MockRecommendationsSection(
    recommendations: List<BudgetRecommendation>
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Rekomendasi AI (Mock Data)",
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.SemiBold
            ),
            color = colorResource(R.color.text_primary)
        )

        recommendations.forEach { recommendation ->
            MockRecommendationCard(recommendation = recommendation)
        }
    }
}

@Composable
private fun MockRecommendationCard(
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