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
    val recentExpenses: List<Expense> = emptyList(),
    val error: String? = null
)

class ReportViewModel : ViewModel() {

    // Lazy initialization to avoid crashes during construction
    private val expenseRepository: FirestoreExpenseRepository by lazy { FirestoreExpenseRepository() }
    private val budgetAnalyzer: BudgetAnalyzer by lazy { BudgetAnalyzer() }

    private val _uiState = MutableStateFlow(ReportUiState())
    val uiState: StateFlow<ReportUiState> = _uiState.asStateFlow()

    init {
        // Don't load data immediately - wait for explicit call
        _uiState.value = _uiState.value.copy(isLoading = false)
    }

    fun initializeData() {
        // Call this after the screen is fully loaded
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)

            try {
                // Add longer delay to ensure Firebase is completely ready
                kotlinx.coroutines.delay(1000)

                // Try to access repository - this will trigger lazy initialization
                println("Attempting to initialize Firebase repository...")

                // Test if Firebase services are available
                val testResult = expenseRepository.getExpenses()

                // If we get here, Firebase is working
                loadReportData()

            } catch (e: Exception) {
                println("Error initializing ReportViewModel: ${e.message}")
                e.printStackTrace()
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Error initializing Firebase services: ${e.message}"
                )
            }
        }
    }

    fun loadReportData() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)

            try {
                // Add small delay to ensure Firebase is ready
                kotlinx.coroutines.delay(100)

                // Get all data first
                var expenses: List<Expense> = emptyList()

                // Collect expenses with additional error handling
                expenseRepository.getExpenses().collect { result ->
                    result.fold(
                        onSuccess = { expenseList ->
                            try {
                                expenses = expenseList

                                // Generate budget report
                                val budgetReport = budgetAnalyzer.analyzeBudget(
                                    expenses = expenses,
                                    monthlyIncome = _uiState.value.monthlyIncome
                                )

                                // Get chart data (these are suspend functions)
                                val pieChartData = expenseRepository.getCategoryBreakdownForChart()
                                val lineChartData = expenseRepository.getDailySpendingData()

                                // Sort expenses by newest first and take top 5
                                val recentExpenses = expenses
                                    .sortedByDescending { it.createdAt }
                                    .take(5)

                                _uiState.value = _uiState.value.copy(
                                    isLoading = false,
                                    budgetReport = budgetReport,
                                    pieChartData = pieChartData,
                                    lineChartData = lineChartData,
                                    recentExpenses = recentExpenses
                                )
                            } catch (e: Exception) {
                                _uiState.value = _uiState.value.copy(
                                    isLoading = false,
                                    error = "Gagal memproses data laporan: ${e.message}"
                                )
                            }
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
            // Only update if the income actually changed significantly
            val currentIncome = _uiState.value.monthlyIncome
            if (kotlin.math.abs(newIncome - currentIncome) > 1000) { // Only update if difference > 1000
                _uiState.value = _uiState.value.copy(monthlyIncome = newIncome)

                // Don't reload all data, just regenerate the budget report
                val currentState = _uiState.value
                if (currentState.budgetReport != null) {
                    try {
                        // Get current expenses from the repository without reloading
                        val currentExpenses = getCurrentExpenseList()

                        // Regenerate budget report with new income
                        val updatedBudgetReport = budgetAnalyzer.analyzeBudget(
                            expenses = currentExpenses,
                            monthlyIncome = newIncome
                        )

                        _uiState.value = _uiState.value.copy(
                            budgetReport = updatedBudgetReport
                        )
                    } catch (e: Exception) {
                        // If anything fails, fall back to full reload
                        loadReportData()
                    }
                }
            }
        }
    }

    private suspend fun getCurrentExpenseList(): List<Expense> {
        return try {
            var expenses: List<Expense> = emptyList()
            expenseRepository.getExpenses().collect { result ->
                result.fold(
                    onSuccess = { expenseList -> expenses = expenseList },
                    onFailure = { /* Use empty list */ }
                )
            }
            expenses
        } catch (e: Exception) {
            emptyList()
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