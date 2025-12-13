package com.example.smartsaku.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.smartsaku.domain.model.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import androidx.compose.ui.graphics.Color

data class ReportUiStateMock(
    val isLoading: Boolean = false,
    val budgetReport: BudgetReport? = null,
    val pieChartData: List<PieChartData> = emptyList(),
    val lineChartData: List<LineChartData> = emptyList(),
    val selectedPeriod: PeriodType = PeriodType.MONTHLY,
    val monthlyIncome: Double = 5000000.0,
    val error: String? = null
)

class ReportViewModelMock : ViewModel() {

    private val _uiState = MutableStateFlow(ReportUiStateMock())
    val uiState: StateFlow<ReportUiStateMock> = _uiState.asStateFlow()

    init {
        // Start with empty state
        _uiState.value = ReportUiStateMock(isLoading = false)
    }

    fun loadMockData() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)

            // Simulate loading delay
            kotlinx.coroutines.delay(1000)

            // Create mock data
            val mockPieChartData = listOf(
                PieChartData("Makanan", 1500000.0, Color(0xFF4CAF50)),
                PieChartData("Transportasi", 800000.0, Color(0xFF2196F3)),
                PieChartData("Hiburan", 600000.0, Color(0xFF9C27B0)),
                PieChartData("Belanja", 400000.0, Color(0xFFFF9800))
            )

            val mockLineChartData = listOf(
                LineChartData("2023-12-01", 50000.0),
                LineChartData("2023-12-02", 75000.0),
                LineChartData("2023-12-03", 120000.0),
                LineChartData("2023-12-04", 90000.0),
                LineChartData("2023-12-05", 110000.0),
                LineChartData("2023-12-06", 85000.0),
                LineChartData("2023-12-07", 95000.0)
            )

            val mockBudgetAllocations = mapOf(
                BudgetType.NEEDS to BudgetAllocation(
                    budgetType = BudgetType.NEEDS,
                    allocated = 2500000.0,
                    spent = 2300000.0,
                    remaining = 200000.0,
                    percentage = 0.92
                ),
                BudgetType.WANTS to BudgetAllocation(
                    budgetType = BudgetType.WANTS,
                    allocated = 1500000.0,
                    spent = 1000000.0,
                    remaining = 500000.0,
                    percentage = 0.67
                ),
                BudgetType.SAVINGS to BudgetAllocation(
                    budgetType = BudgetType.SAVINGS,
                    allocated = 1000000.0,
                    spent = 0.0,
                    remaining = 1000000.0,
                    percentage = 0.0
                )
            )

            val mockBudgetReport = BudgetReport(
                totalIncome = 5000000.0,
                totalExpenses = 3300000.0,
                budgetAllocations = mockBudgetAllocations,
                categoryBreakdown = emptyMap(),
                monthlyTrend = emptyList(),
                recommendations = listOf(
                    BudgetRecommendation(
                        title = "Kontrol Pengeluaran Kebutuhan",
                        description = "Pengeluaran kebutuhan sudah mendekati 92% dari target 50%",
                        priority = RecommendationPriority.HIGH,
                        suggestedAction = "Review dan kurangi pengeluaran yang tidak esensial"
                    )
                ),
                period = ReportPeriod("2023-12-01", "2023-12-31", PeriodType.MONTHLY)
            )

            _uiState.value = _uiState.value.copy(
                isLoading = false,
                budgetReport = mockBudgetReport,
                pieChartData = mockPieChartData,
                lineChartData = mockLineChartData,
                error = null
            )
        }
    }

    fun getTotalExpenses(): Double {
        return _uiState.value.budgetReport?.totalExpenses ?: 0.0
    }

    fun getBudgetAllocations(): Map<BudgetType, BudgetAllocation> {
        return _uiState.value.budgetReport?.budgetAllocations ?: emptyMap()
    }

    fun getRecommendations(): List<BudgetRecommendation> {
        return _uiState.value.budgetReport?.recommendations ?: emptyList()
    }

    fun refreshData() {
        loadMockData()
    }

    fun updateMonthlyIncome(income: Double) {
        _uiState.value = _uiState.value.copy(monthlyIncome = income)
    }

    fun dismissError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
}