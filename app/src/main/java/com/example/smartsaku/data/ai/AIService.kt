package com.example.smartsaku.data.ai

import com.example.smartsaku.domain.model.*

interface AIService {
    suspend fun parseExpense(text: String): Result<AIExpenseResult?>
    suspend fun generateResponse(expense: Expense?, originalText: String, totalExpenses: Double): Result<String>
    suspend fun generateBudgetRecommendations(budgetReport: BudgetReport): Result<List<BudgetRecommendation>>
    suspend fun categorizeBudgetType(categoryName: String): Result<BudgetType>
    suspend fun generateFinancialInsights(
        totalIncome: Double,
        totalExpenses: Double,
        budgetAllocations: Map<BudgetType, BudgetAllocation>,
        monthlyTrend: List<MonthlyData>
    ): Result<String>
}

data class AIExpenseResult(
    val expense: Expense,
    val confidence: Double,
    val reasoning: String? = null
)