package com.example.smartsaku.data.repository

import com.example.smartsaku.domain.model.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.*

class ExpenseRepository {
    // Simple in-memory storage for now
    private val expenses = mutableListOf<Expense>()

    suspend fun createExpense(expense: Expense): Result<Expense> {
        val expenseWithId = expense.copy(id = UUID.randomUUID().toString())
        expenses.add(expenseWithId)
        return Result.success(expenseWithId)
    }

    fun getExpenses(): Flow<Result<List<Expense>>> = flow {
        emit(Result.success(expenses.toList()))
    }

    suspend fun getExpenseById(id: String): Result<Expense> {
        val expense = expenses.find { it.id == id }
        return if (expense != null) {
            Result.success(expense)
        } else {
            Result.failure(Exception("Expense not found"))
        }
    }

    suspend fun updateExpense(expense: Expense): Result<Expense> {
        val index = expenses.indexOfFirst { it.id == expense.id }
        return if (index != -1) {
            expenses[index] = expense
            Result.success(expense)
        } else {
            Result.failure(Exception("Expense not found"))
        }
    }

    suspend fun deleteExpense(id: String): Result<Unit> {
        val removed = expenses.removeIf { it.id == id }
        return if (removed) {
            Result.success(Unit)
        } else {
            Result.failure(Exception("Expense not found"))
        }
    }

    // Data aggregation functions for charts and reports
    suspend fun getTotalExpensesByCategory(): Map<String, Double> {
        return expenses.groupBy { it.category }
            .mapValues { (_, expenses) -> expenses.sumOf { it.amount } }
    }

    suspend fun getTotalExpensesByBudgetType(): Map<BudgetType, Double> {
        return expenses.groupBy { expense ->
            BudgetCategory.fromString(expense.category)?.budgetType ?: BudgetType.WANTS
        }.mapValues { (_, expenses) -> expenses.sumOf { it.amount } }
    }

    suspend fun getExpensesByDateRange(
        startDate: String,
        endDate: String
    ): List<Expense> {
        return expenses.filter { expense ->
            expense.createdAt?.let { dateStr ->
                try {
                    val expenseDate = LocalDateTime.parse(dateStr, DateTimeFormatter.ISO_LOCAL_DATE_TIME)
                    val start = LocalDateTime.parse(startDate, DateTimeFormatter.ISO_LOCAL_DATE_TIME)
                    val end = LocalDateTime.parse(endDate, DateTimeFormatter.ISO_LOCAL_DATE_TIME)
                    expenseDate.isAfter(start) && expenseDate.isBefore(end)
                } catch (e: Exception) {
                    false
                }
            } ?: false
        }
    }

    suspend fun getMonthlyExpenseData(): List<MonthlyData> {
        val monthlyMap = expenses.mapNotNull { expense ->
            expense.createdAt?.let { dateStr ->
                try {
                    val date = LocalDateTime.parse(dateStr, DateTimeFormatter.ISO_LOCAL_DATE_TIME)
                    val monthKey = "${date.year}-${date.monthValue.toString().padStart(2, '0')}"
                    monthKey to expense
                } catch (e: Exception) {
                    null
                }
            }
        }.groupBy { it.first }
            .mapValues { (_, pairs) -> pairs.map { it.second } }

        return monthlyMap.map { (monthKey, monthExpenses) ->
            val parts = monthKey.split("-")
            val year = parts[0].toInt()
            val month = parts[1].toInt()
            val monthName = getMonthName(month)

            val budgetTypeBreakdown = monthExpenses.groupBy { expense ->
                BudgetCategory.fromString(expense.category)?.budgetType ?: BudgetType.WANTS
            }.mapValues { (_, expenses) -> expenses.sumOf { it.amount } }

            MonthlyData(
                month = monthName,
                year = year,
                totalSpent = monthExpenses.sumOf { it.amount },
                budgetTypeBreakdown = budgetTypeBreakdown
            )
        }.sortedBy { "${it.year}-${getMonthNumber(it.month)}" }
    }

    suspend fun getCategoryBreakdownForChart(): List<PieChartData> {
        val categoryTotals = getTotalExpensesByCategory()
        val totalAmount = categoryTotals.values.sum()

        return categoryTotals.map { (category, amount) ->
            PieChartData(
                label = category,
                value = amount,
                color = getCategoryColor(category)
            )
        }
    }

    /**
     * Get static color for expense categories
     * Theme adaptation will be handled at the UI level
     */
    private fun getCategoryColor(categoryName: String): androidx.compose.ui.graphics.Color {
        return com.example.smartsaku.ui.theme.StaticCategoryColors.getColor(categoryName)
    }

    suspend fun getDailySpendingData(): List<LineChartData> {
        return expenses.mapNotNull { expense ->
            expense.createdAt?.let { dateStr ->
                try {
                    val date = LocalDateTime.parse(dateStr, DateTimeFormatter.ISO_LOCAL_DATE_TIME)
                    val dateKey = date.format(DateTimeFormatter.ISO_LOCAL_DATE)
                    dateKey to expense.amount
                } catch (e: Exception) {
                    null
                }
            }
        }.groupBy { it.first }
            .mapValues { (_, pairs) -> pairs.sumOf { it.second } }
            .map { (date, amount) ->
                LineChartData(date = date, value = amount)
            }.sortedBy { it.date }
    }

    private fun getMonthName(month: Int): String {
        return when (month) {
            1 -> "Januari"
            2 -> "Februari"
            3 -> "Maret"
            4 -> "April"
            5 -> "Mei"
            6 -> "Juni"
            7 -> "Juli"
            8 -> "Agustus"
            9 -> "September"
            10 -> "Oktober"
            11 -> "November"
            12 -> "Desember"
            else -> "Unknown"
        }
    }

    private fun getMonthNumber(monthName: String): String {
        return when (monthName) {
            "Januari" -> "01"
            "Februari" -> "02"
            "Maret" -> "03"
            "April" -> "04"
            "Mei" -> "05"
            "Juni" -> "06"
            "Juli" -> "07"
            "Agustus" -> "08"
            "September" -> "09"
            "Oktober" -> "10"
            "November" -> "11"
            "Desember" -> "12"
            else -> "01"
        }
    }
}
