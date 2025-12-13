package com.example.smartsaku.domain.model

import android.annotation.SuppressLint
import kotlinx.serialization.Serializable
import java.time.LocalDate

@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class BudgetReport(
    val totalIncome: Double,
    val totalExpenses: Double,
    val budgetAllocations: Map<BudgetType, BudgetAllocation>,
    val categoryBreakdown: Map<BudgetCategory, Double>,
    val monthlyTrend: List<MonthlyData>,
    val recommendations: List<BudgetRecommendation>,
    val period: ReportPeriod
)

@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class BudgetAllocation(
    val budgetType: BudgetType,
    val allocated: Double, // Amount that should be spent (income * percentage)
    val spent: Double,     // Amount actually spent
    val remaining: Double, // allocated - spent
    val percentage: Double // spent / allocated
) {
    val isOverBudget: Boolean get() = spent > allocated
    val status: BudgetStatus get() = when {
        percentage <= 0.7 -> BudgetStatus.GOOD
        percentage <= 0.9 -> BudgetStatus.WARNING
        percentage <= 1.0 -> BudgetStatus.NEAR_LIMIT
        else -> BudgetStatus.OVER_BUDGET
    }
}

@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class MonthlyData(
    val month: String,
    val year: Int,
    val totalSpent: Double,
    val budgetTypeBreakdown: Map<BudgetType, Double>
)

@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class BudgetRecommendation(
    val title: String,
    val description: String,
    val priority: RecommendationPriority,
    val category: BudgetCategory? = null,
    val suggestedAction: String
)

@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class ReportPeriod(
    val startDate: String, // ISO date string
    val endDate: String,   // ISO date string
    val type: PeriodType
)

enum class BudgetStatus {
    GOOD, WARNING, NEAR_LIMIT, OVER_BUDGET
}

enum class RecommendationPriority {
    HIGH, MEDIUM, LOW
}

enum class PeriodType {
    WEEKLY, MONTHLY, QUARTERLY, YEARLY
}

// Chart data models (UI-only, not serializable)
data class PieChartData(
    val label: String,
    val value: Double,
    val color: androidx.compose.ui.graphics.Color
)

data class LineChartData(
    val date: String,
    val value: Double
)

data class BarChartData(
    val category: String,
    val value: Double,
    val color: androidx.compose.ui.graphics.Color
)