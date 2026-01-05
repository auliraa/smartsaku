package com.example.smartsaku.ui.screens

import android.widget.Space
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.text.DecimalFormat
import java.text.NumberFormat
import com.example.smartsaku.domain.model.Expense
import androidx.compose.foundation.background
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.clickable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlin.math.abs
import com.example.smartsaku.R
import com.example.smartsaku.domain.model.*
import com.example.smartsaku.ui.components.charts.*
import com.example.smartsaku.ui.components.BudgetRuleExplainerModal

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun ReportScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ReportViewModel = viewModel()
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()

    var selectedTabIndex by remember { mutableIntStateOf(0) }
    val tabs = listOf("Kategori", "Tren", "Budget")

    LaunchedEffect(Unit) {
        viewModel.initializeData()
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
                    .padding(horizontal = 16.dp, vertical = 20.dp)
                    .padding(top = 32.dp),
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

                PeriodDropdown(
                    selectedPeriod = uiState.selectedPeriod,
                    onPeriodSelected = { period ->
                        viewModel.updateSelectedPeriod(period)
                    }
                )
            }
        }

        TabRow(
            selectedTabIndex = selectedTabIndex,
            modifier = Modifier.fillMaxWidth(),
            indicator = { tabPositions ->
                TabRowDefaults.Indicator(
                    modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTabIndex]),
                    color = colorResource(R.color.primary_blue)
                )
            },
            containerColor = colorResource(R.color.background_light),
            contentColor = colorResource(R.color.primary_blue)
        ) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTabIndex == index,
                    onClick = { selectedTabIndex = index },
                    text = {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = if (selectedTabIndex == index) FontWeight.SemiBold else FontWeight.Normal
                            ),
                            color = if (selectedTabIndex == index)
                                colorResource(R.color.text_primary)
                            else
                                colorResource(R.color.text_secondary)
                        )
                    }
                )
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
                            text = "Loading...",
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
                            tint = colorResource(R.color.error_red)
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
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colorResource(R.color.primary_blue),
                                contentColor = colorResource(R.color.text_on_primary)
                            )
                        ) {
                            Text("Try Again")
                        }
                    }
                }
            }

            else -> {
                when (selectedTabIndex) {
                    0 -> CategoriesTab(
                        pieChartData = uiState.pieChartData,
                        totalExpenses = viewModel.getTotalExpenses(),
                        budgetReport = uiState.budgetReport,
                        recentExpenses = uiState.recentExpenses
                    )
                    1 -> TrendsTab(
                        lineChartData = uiState.lineChartData
                    )
                    2 -> BudgetTab(
                        budgetReport = uiState.budgetReport,
                        onIncomeUpdate = { viewModel.updateMonthlyIncome(it) },
                        getBudgetAllocations = { viewModel.getBudgetAllocations() }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun CategoriesTab(
    pieChartData: List<PieChartData>,
    totalExpenses: Double,
    budgetReport: BudgetReport?,
    recentExpenses: List<Expense>
) {
    var isCategorySectionExpanded by remember { mutableStateOf(true) }

    // Animated values
    val bottomPadding by animateDpAsState(
        targetValue = if (isCategorySectionExpanded) 300.dp else 100.dp,
        animationSpec = tween(durationMillis = 300),
        label = "bottomPadding"
    )

    val sheetHeight by animateFloatAsState(
        targetValue = if (isCategorySectionExpanded) 0.6f else 0f,
        animationSpec = tween(durationMillis = 300),
        label = "sheetHeight"
    )

    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        // Main content - Chart and legend
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = bottomPadding)
        ) {
            // Chart section
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(310.dp)
                    .padding(horizontal = 24.dp, vertical = 24.dp),
                contentAlignment = Alignment.Center
            ) {
                PieChart(
                    data = pieChartData,
                    centerTitle = "Total",
                    centerValue = "Rp ${String.format("%,.0f", totalExpenses)}",
                    modifier = Modifier.fillMaxSize()
                )
            }

            AnimatedVisibility(
                visible = !isCategorySectionExpanded,
                enter = expandVertically(animationSpec = tween(300)),
                exit = shrinkVertically(animationSpec = tween(300))
            ) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    stickyHeader {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            color = colorResource(R.color.background_light)
                        ) {
                            Text(
                                text = "Transaksi Terbaru",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = colorResource(R.color.text_primary),
                                modifier = Modifier.padding(bottom = 8.dp, top = 8.dp)
                            )
                        }
                    }

                    items(recentExpenses) { expense ->
                        TransactionHistoryItem(
                            name = expense.note,
                            categoryName = expense.category,
                            amount = expense.amount,
                            createdAt = formatDateFromISO(expense.createdAt ?: "")
                        )
                    }
                }
            }
        }

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .let { modifier ->
                    if (isCategorySectionExpanded) {
                        modifier.fillMaxHeight(0.6f)
                    } else {
                        modifier.height(100.dp)
                    }
                }
                .shadow(
                    elevation = 8.dp,
                    shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)
                )
                .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)),
            color = colorResource(R.color.background_100)
        ) {
            Column(
                modifier = Modifier.fillMaxSize()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .pointerInput(Unit) {
                            detectDragGestures { _, dragAmount ->
                                val threshold = 30.dp.toPx()
                                if (abs(dragAmount.y) > threshold) {
                                    if (dragAmount.y < 0 && !isCategorySectionExpanded) {
                                        // Swipe up to expand
                                        isCategorySectionExpanded = true
                                    } else if (dragAmount.y > 0 && isCategorySectionExpanded) {
                                        // Swipe down to collapse
                                        isCategorySectionExpanded = false
                                    }
                                }
                            }
                        }
                        .padding(horizontal = 24.dp, vertical = 12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .width(40.dp)
                            .height(4.dp)
                            .background(
                                colorResource(R.color.text_primary).copy(alpha = 0.3f),
                                RoundedCornerShape(2.dp)
                            )
                            .align(Alignment.CenterHorizontally)
                    )



                    Text(
                        text = "Kategori",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = colorResource(R.color.text_primary)
                    )
                }

                AnimatedVisibility(
                    visible = isCategorySectionExpanded,
                    enter = expandVertically(animationSpec = tween(300)),
                    exit = shrinkVertically(animationSpec = tween(300))
                ) {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp).background(color = colorResource(R.color.background_100)),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        items(pieChartData.chunked(2)) { rowItems ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(120.dp),
                                horizontalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                rowItems.forEach { item ->
                                    CategoryCard(
                                        category = item.label,
                                        amount = item.value,
                                        percentage = ((item.value / totalExpenses) * 100).toInt(),
                                        color = item.color,
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxHeight()
                                    )
                                }
                                repeat(2 - rowItems.size) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TransactionHistoryItem(
    name: String,
    categoryName: String,
    amount: Double,
    createdAt: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = colorResource(R.color.background_50)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = name,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Medium
                    ),
                    color = colorResource(R.color.text_primary)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = categoryName,
                    style = MaterialTheme.typography.bodySmall,
                    color = colorResource(R.color.text_secondary)
                )
            }

            // Amount and date
            Column(
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    text = "-Rp ${String.format("%,.0f", amount)}",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Medium
                    ),
                    color = colorResource(R.color.error_red)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = formatDate(createdAt),
                    style = MaterialTheme.typography.bodySmall,
                    color = colorResource(R.color.text_secondary)
                )
            }
        }
    }
}

private fun formatDate(createdAt: String): String {
    // Simple date formatting - extract just the date part
    return try {
        val parts = createdAt.split(" at ")
        if (parts.size >= 1) {
            parts[0] // Return just "December 13, 2025"
        } else {
            createdAt
        }
    } catch (e: Exception) {
        createdAt
    }
}

@Composable
private fun TrendsTab(
    lineChartData: List<LineChartData>
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(320.dp),
            colors = CardDefaults.cardColors(
                containerColor = colorResource(R.color.background_50).copy(0f)
            ),
        ) {
            Column(
                modifier = Modifier.padding(20.dp)
            ) {
                LineChart(
                    data = lineChartData,
                    title = "Tren Pengeluaran Harian",
                    lineColor = colorResource(R.color.primary_blue),
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Insight Pengeluaran",
            style = MaterialTheme.typography.titleLarge.copy(
                fontWeight = FontWeight.SemiBold
            ),
            color = colorResource(R.color.text_primary)
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (lineChartData.isNotEmpty()) {
            val avgSpending = lineChartData.map { it.value }.average()
            val maxSpending = lineChartData.maxByOrNull { it.value }
            val minSpending = lineChartData.minByOrNull { it.value }

            InsightCard(
                title = "Rata-rata pengeluaran harian",
                value = "Rp ${String.format("%,.0f", avgSpending)}",
                icon = Icons.Default.TrendingFlat
            )

            Spacer(modifier = Modifier.height(12.dp))

            maxSpending?.let {
                InsightCard(
                    title = "Hari dengan pengeluaran terbesar",
                    value = "Rp ${String.format("%,.0f", it.value)} on ${it.date}",
                    icon = Icons.Default.TrendingUp
                )
            }
        }
    }
}

@Composable
private fun BudgetTab(
    budgetReport: BudgetReport?,
    onIncomeUpdate: (Double) -> Unit,
    getBudgetAllocations: () -> Map<BudgetType, BudgetAllocation>
) {
    var showIncomeInput by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 16.dp)
    ) {
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = colorResource(R.color.background_50)
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                BudgetOverviewSection(
                    budgetReport = budgetReport,
                    onIncomeUpdate = onIncomeUpdate,
                    showIncomeInput = showIncomeInput,
                    onShowIncomeInputChange = { showIncomeInput = it }
                )
            }
        }

        if (budgetReport?.totalIncome != null && budgetReport.totalIncome > 0) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp)
                        .background(
                            colorResource(R.color.background_200).copy(0.5f),
                            RoundedCornerShape(12.dp)
                        )
                        .padding(24.dp)
                ) {
                    Text(
                        text = "Aturan 50/30/20 Budget",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = colorResource(R.color.text_primary),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    val allocations = getBudgetAllocations().entries.toList()
                    val chunkedAllocations = allocations.chunked(2)

                    chunkedAllocations.forEachIndexed { index, rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            rowItems.forEach { (budgetType, allocation) ->
                                BudgetProgressCard(
                                    budgetAllocation = allocation,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(280.dp)
                                )
                            }
                            repeat(2 - rowItems.size) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }

                        if (index < chunkedAllocations.size - 1) {
                            Spacer(modifier = Modifier.height(12.dp))
                        }
                    }
                }
            }
        }
    }
}

// Helper Components
@Composable
private fun BudgetOverviewSection(
    budgetReport: BudgetReport?,
    onIncomeUpdate: (Double) -> Unit,
    showIncomeInput: Boolean,
    onShowIncomeInputChange: (Boolean) -> Unit
) {
    var incomeText by remember { mutableStateOf("") }
    var showBudgetRuleModal by remember { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current

    // Show modal when user turns on income input for the first time
    LaunchedEffect(showIncomeInput) {
        if (showIncomeInput && (budgetReport?.totalIncome == null || budgetReport.totalIncome <= 0)) {
            showBudgetRuleModal = true
        }
    }

    // Update input field when budget report changes
    LaunchedEffect(budgetReport?.totalIncome) {
        if (budgetReport?.totalIncome != null && budgetReport.totalIncome > 0) {
            incomeText = String.format("%.0f", budgetReport.totalIncome)
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = colorResource(R.color.card_background).copy(alpha = 0f)
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "Ringkasan Keuangan Bulan Ini",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.SemiBold
                ),
                color = colorResource(R.color.text_primary)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Show different UI based on whether income has been set
            if (budgetReport?.totalIncome != null && budgetReport.totalIncome > 0) {
                // Income has been set - show edit button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Pendapatan Bulanan",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.Medium
                        ),
                        color = colorResource(R.color.text_primary)
                    )

                    TextButton(
                        onClick = {
                            onShowIncomeInputChange(true)
                        },
                        colors = ButtonDefaults.textButtonColors(
                            contentColor = colorResource(R.color.primary_blue)
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Edit income",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Edit",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontWeight = FontWeight.Medium
                            )
                        )
                    }
                }
            } else {
                // Income not set - show toggle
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
                        color = colorResource(R.color.text_primary)
                    )

                    Switch(
                        checked = showIncomeInput,
                        onCheckedChange = {
                            onShowIncomeInputChange(it)
                            if (!it) {
                                incomeText = ""
                                onIncomeUpdate(0.0)
                            }
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = colorResource(R.color.primary_blue),
                            checkedTrackColor = colorResource(R.color.text_primary),
                            uncheckedThumbColor = colorResource(R.color.text_hint),
                            uncheckedTrackColor = colorResource(R.color.text_hint).copy(alpha = 0.3f)
                        )
                    )
                }
            }

            if (showIncomeInput) {
                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = incomeText,
                        onValueChange = { newValue ->
                            val cleanInput = removeFormatting(newValue)
                            incomeText = formatNumberWithSeparators(cleanInput)
                        },
                        label = { Text("Pendapatan (Rp)") },
                        placeholder = { Text("Contoh: 5,000,000") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.AttachMoney,
                                contentDescription = "Money",
                                tint = colorResource(R.color.text_primary)
                            )
                        },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number
                        ),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )

                    Button(
                        onClick = {
                            try {
                                val cleanValue = removeFormatting(incomeText)
                                if (cleanValue.isNotEmpty()) {
                                    val income = cleanValue.toDouble()
                                    onIncomeUpdate(income)
                                    // Hide the input field after applying
                                    onShowIncomeInputChange(false)
                                    incomeText = ""
                                    // Clear focus from the input field
                                    focusManager.clearFocus()
                                }
                            } catch (e: NumberFormatException) {
                            }
                        },
                        modifier = Modifier.align(Alignment.CenterVertically),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colorResource(R.color.primary_blue),
                            contentColor = colorResource(R.color.text_on_primary)
                        )
                    ) {
                        Text("Apply",  style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold))
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (budgetReport != null) {
                if (budgetReport.totalIncome > 0) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        FinancialMetricItem(
                            label = "Pendapatan",
                            value = "Rp ${String.format("%,.0f", budgetReport.totalIncome)}",
                            icon = Icons.Default.TrendingUp,
                            color = colorResource(R.color.background_200)
                        )

                        FinancialMetricItem(
                            label = "Pengeluaran",
                            value = "Rp ${String.format("%,.0f", budgetReport.totalExpenses)}",
                            icon = Icons.Default.TrendingDown,
                            color = colorResource(R.color.background_200)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    val savingsAmount = budgetReport.totalIncome - budgetReport.totalExpenses
                    val savingsRate = if (budgetReport.totalIncome > 0) {
                        (savingsAmount / budgetReport.totalIncome) * 100
                    } else 0.0
                } else {
                    FinancialMetricItem(
                        label = "Total Pengeluaran Bulan Ini",
                        value = "Rp ${String.format("%,.0f", budgetReport.totalExpenses)}",
                        icon = Icons.Default.TrendingDown,
                        color = colorResource(R.color.primary_blue),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }

    // Budget Rule Explainer Modal
    BudgetRuleExplainerModal(
        isVisible = showBudgetRuleModal,
        onDismiss = {
            showBudgetRuleModal = false
        },
        onGetStarted = {
            showBudgetRuleModal = false
        }
    )
}

@Composable
private fun QuickStatCard(
    title: String,
    value: String,
    color: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.headlineSmall.copy(
                fontWeight = FontWeight.SemiBold,
                color = color
            )
        )
        Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium.copy(
                color = colorResource(R.color.text_secondary)
            )
        )
    }
}

@Composable
private fun CategoryCard(
    category: String,
    amount: Double,
    percentage: Int,
    color: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = colorResource(R.color.background_50)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween // Distribute content evenly
        ) {
            // Top section: Category name with color indicator
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .background(color, RoundedCornerShape(6.dp))
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = category,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Medium
                    ),
                    color = colorResource(R.color.text_primary),
                    maxLines = 2, // Allow wrapping for longer category names
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                )
            }

            // Bottom section: Amount and percentage
            Column {
                Text(
                    text = "Rp ${String.format("%,.0f", amount)}",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = colorResource(R.color.text_primary)
                )

                Text(
                    text = "$percentage%",
                    style = MaterialTheme.typography.bodySmall,
                    color = colorResource(R.color.text_secondary)
                )
            }
        }
    }
}

@Composable
private fun InsightCard(
    title: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = colorResource(R.color.background_50)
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
                tint = colorResource(R.color.text_primary),
                modifier = Modifier.size(24.dp)
            )

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colorResource(R.color.text_secondary)
                )
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Medium
                    ),
                    color = colorResource(R.color.primary_blue)
                )
            }
        }
    }
}



@Composable
private fun FinancialMetricItem(
    label: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: androidx.compose.ui.graphics.Color,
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
                color = colorResource(R.color.text_secondary)
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Medium
                ),
                color = colorResource(R.color.text_primary)
            )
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
        RecommendationPriority.HIGH -> colorResource(R.color.error_red)
        RecommendationPriority.MEDIUM -> colorResource(R.color.warning_yellow)
        RecommendationPriority.LOW -> colorResource(R.color.primary_shade_20)
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = colorResource(R.color.background_50)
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
                color = colorResource(R.color.primary_tint_60)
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
            containerColor = colorResource(R.color.background_50)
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
                tint = colorResource(R.color.text_secondary),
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

@Composable
private fun PeriodDropdown(
    selectedPeriod: PeriodType,
    onPeriodSelected: (PeriodType) -> Unit,
    modifier: Modifier = Modifier
) {
    val periodOptions = listOf(
        PeriodType.WEEKLY to "Minggu",
        PeriodType.MONTHLY to "Bulan",
        PeriodType.YEARLY to "Tahun"
    )

    val currentIndex = periodOptions.indexOfFirst { it.first == selectedPeriod }

    Surface(
        modifier = modifier
            .clickable {
                // Cycle to next period on click
                val newIndex = if (currentIndex < periodOptions.size - 1) currentIndex + 1 else 0
                onPeriodSelected(periodOptions[newIndex].first)
            }
            .pointerInput(Unit) {
                detectDragGestures { _, dragAmount ->
                    val threshold = 30.dp.toPx()
                    if (abs(dragAmount.x) > threshold) {
                        val newIndex = if (dragAmount.x > 0) {
                            // Swipe right - previous period
                            if (currentIndex > 0) currentIndex - 1 else periodOptions.size - 1
                        } else {
                            // Swipe left - next period
                            if (currentIndex < periodOptions.size - 1) currentIndex + 1 else 0
                        }
                        onPeriodSelected(periodOptions[newIndex].first)
                    }
                }
            }
            .width(120.dp)
            .height(48.dp),
        shape = RoundedCornerShape(8.dp),
        color = colorResource(R.color.background_white),
        shadowElevation = 2.dp,
        border = BorderStroke(
            1.dp,
            colorResource(R.color.primary_tint_60)
        )
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.fillMaxSize()
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Periode",
                    fontSize = 10.sp,
                    color = colorResource(R.color.text_secondary),
                    fontWeight = FontWeight.Normal
                )

                Spacer(modifier = Modifier.height(2.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ChevronLeft,
                        contentDescription = "Previous period",
                        tint = colorResource(R.color.text_secondary).copy(alpha = 0.6f),
                        modifier = Modifier.size(12.dp)
                    )

                    Text(
                        text = periodOptions[currentIndex].second,
                        fontSize = 12.sp,
                        color = colorResource(R.color.text_primary),
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center
                    )

                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = "Next period",
                        tint = colorResource(R.color.text_secondary).copy(alpha = 0.6f),
                        modifier = Modifier.size(12.dp)
                    )
                }
            }
        }
    }
}

private fun formatDateFromISO(isoDate: String): String {
    return try {
        if (isoDate.isBlank()) return "Unknown Date"
        val dateTime = LocalDateTime.parse(isoDate, DateTimeFormatter.ISO_LOCAL_DATE_TIME)
        val formatter = DateTimeFormatter.ofPattern("MMMM dd, yyyy 'at' h:mm:ss a", Locale.ENGLISH)
        dateTime.format(formatter)
    } catch (e: Exception) {
        isoDate.ifBlank { "Unknown Date" }
    }
}

private fun formatNumberWithSeparators(input: String): String {
    val digits = input.filter { it.isDigit() }
    return if (digits.isNotEmpty()) {
        try {
            val number = digits.toLong()
            val formatter = NumberFormat.getNumberInstance(Locale.US)
            formatter.format(number)
        } catch (e: NumberFormatException) {
            digits
        }
    } else {
        ""
    }
}

private fun removeFormatting(input: String): String {
    return input.replace(",", "").replace(".", "").filter { it.isDigit() }
}