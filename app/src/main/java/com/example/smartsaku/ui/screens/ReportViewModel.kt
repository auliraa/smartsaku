package com.example.smartsaku.ui.screens

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.smartsaku.data.budget.BudgetAnalyzer
import com.example.smartsaku.data.repository.FirestoreExpenseRepository
import com.example.smartsaku.domain.model.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class ReportUiState(
    val isLoading: Boolean = true,
    val budgetReport: BudgetReport? = null,
    val pieChartData: List<PieChartData> = emptyList(),
    val lineChartData: List<LineChartData> = emptyList(),
    val selectedPeriod: PeriodType = PeriodType.MONTHLY,
    val monthlyIncome: Double = 5000000.0, // Default 5M IDR per month
    val error: String? = null
)

class ReportViewModel(
    private val expenseRepository: FirestoreExpenseRepository = FirestoreExpenseRepository(),
    private val budgetAnalyzer: BudgetAnalyzer = BudgetAnalyzer()
) : ViewModel() {

    private val _uiState = MutableStateFlow(ReportUiState())
    val uiState: StateFlow<ReportUiState> = _uiState.asStateFlow()

    init {
        loadReportData()
    }

    fun loadReportData() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)

            try {
                // Get all data first
                var expenses: List<Expense> = emptyList()

                // Collect expenses
                expenseRepository.getExpenses().collect { result ->
                    result.fold(
                        onSuccess = { expenseList ->
                            expenses = expenseList

                            // Generate budget report
                            val budgetReport = budgetAnalyzer.analyzeBudget(
                                expenses = expenses,
                                monthlyIncome = _uiState.value.monthlyIncome
                            )

                            // Get chart data (these are suspend functions)
                            val pieChartData = expenseRepository.getCategoryBreakdownForChart()
                            val lineChartData = expenseRepository.getDailySpendingData()

                            _uiState.value = _uiState.value.copy(
                                isLoading = false,
                                budgetReport = budgetReport,
                                pieChartData = pieChartData,
                                lineChartData = lineChartData
                            )
                        },
                        onFailure = { exception ->
                            _uiState.value = _uiState.value.copy(
                                isLoading = false,
                                error = exception.message ?: "Terjadi kesalahan saat memuat data laporan"
                            )
                        }
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message ?: "Terjadi kesalahan saat memuat data laporan"
                )
            }
        }
    }

    fun updateMonthlyIncome(newIncome: Double) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(monthlyIncome = newIncome)
            loadReportData() // Refresh with new income
        }
    }

    fun clearIncome() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(monthlyIncome = 0.0)
            loadReportData() // Refresh without income
        }
    }

    fun updateSelectedPeriod(period: PeriodType) {
        _uiState.value = _uiState.value.copy(selectedPeriod = period)
        // TODO: Implement period-specific data loading
        loadReportData()
    }

    fun refreshData() {
        loadReportData()
    }

    fun dismissError() {
        _uiState.value = _uiState.value.copy(error = null)
    }

    // Helper functions for UI
    fun getTotalExpenses(): Double {
        return _uiState.value.budgetReport?.totalExpenses ?: 0.0
    }

    fun getBudgetAllocations(): Map<BudgetType, BudgetAllocation> {
        return _uiState.value.budgetReport?.budgetAllocations ?: emptyMap()
    }

    fun getRecommendations(): List<BudgetRecommendation> {
        return _uiState.value.budgetReport?.recommendations ?: emptyList()
    }

    fun getHighPriorityRecommendations(): List<BudgetRecommendation> {
        return getRecommendations().filter { it.priority == RecommendationPriority.HIGH }
    }

    fun getCategoryBreakdown(): Map<BudgetCategory, Double> {
        return _uiState.value.budgetReport?.categoryBreakdown ?: emptyMap()
    }

    fun getBudgetComplianceScore(): Float {
        val allocations = getBudgetAllocations()
        if (allocations.isEmpty()) return 0f

        val scores = allocations.values.map { allocation ->
            when (allocation.status) {
                BudgetStatus.GOOD -> 1.0f
                BudgetStatus.WARNING -> 0.7f
                BudgetStatus.NEAR_LIMIT -> 0.5f
                BudgetStatus.OVER_BUDGET -> 0.0f
            }
        }

        return scores.average().toFloat()
    }

    fun getTotalSavingsRate(): Double {
        val savingsAllocation = getBudgetAllocations()[BudgetType.SAVINGS]
        return savingsAllocation?.percentage ?: 0.0
    }

    fun isOverallBudgetHealthy(): Boolean {
        val allocations = getBudgetAllocations()
        return allocations.values.none { it.status == BudgetStatus.OVER_BUDGET }
    }
}