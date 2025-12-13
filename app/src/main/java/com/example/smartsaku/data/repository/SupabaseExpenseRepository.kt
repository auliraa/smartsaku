package com.example.smartsaku.data.repository

import com.example.smartsaku.data.database.SupabaseConfig
import com.example.smartsaku.domain.model.*
// import io.github.jan.supabase.gotrue.auth  // Auth disabled for now
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Columns
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

class SupabaseExpenseRepository {

    // TODO: Replace with actual user authentication
    private val currentUserId = "00000000-0000-0000-0000-000000000001" // Valid UUID format

    suspend fun createExpense(expense: Expense): Result<Expense> {
        return try {
            val expenseWithUserId = expense.copy(
                userId = currentUserId,
                createdAt = LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)
            )

            val insertedExpense = SupabaseConfig.client
                .from("expenses")
                .insert(expenseWithUserId)
                .decodeSingle<Expense>()

            Result.success(insertedExpense)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun getExpenses(): Flow<Result<List<Expense>>> = flow {
        try {
            // Using hardcoded user ID for now

            val expenses = SupabaseConfig.client
                .from("expenses")
                .select(Columns.ALL) {
                    filter {
                        eq("user_id", currentUserId)
                    }
                    order("created_at", Order.DESCENDING)
                }
                .decodeList<Expense>()

            emit(Result.success(expenses))
        } catch (e: Exception) {
            emit(Result.failure(e))
        }
    }

    suspend fun getExpenseById(id: String): Result<Expense> {
        return try {
            // Using hardcoded user ID for now

            val expense = SupabaseConfig.client
                .from("expenses")
                .select(Columns.ALL) {
                    filter {
                        eq("id", id)
                        eq("user_id", currentUserId)
                    }
                }
                .decodeSingle<Expense>()

            Result.success(expense)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateExpense(expense: Expense): Result<Expense> {
        return try {
            // Using hardcoded user ID for now

            val updatedExpense = SupabaseConfig.client
                .from("expenses")
                .update({
                    set("amount", expense.amount)
                    set("category", expense.category)
                    set("note", expense.note)
                }) {
                    filter {
                        eq("id", expense.id)
                        eq("user_id", currentUserId)
                    }
                }
                .decodeSingle<Expense>()

            Result.success(updatedExpense)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteExpense(id: String): Result<Unit> {
        return try {
            // Using hardcoded user ID for now

            SupabaseConfig.client
                .from("expenses")
                .delete {
                    filter {
                        eq("id", id)
                        eq("user_id", currentUserId)
                    }
                }

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Data aggregation functions for charts and reports
    suspend fun getTotalExpensesByCategory(): Map<String, Double> {
        return try {
            // Using hardcoded user ID for now

            val expenses = SupabaseConfig.client
                .from("expenses")
                .select(Columns.list("category", "amount")) {
                    filter {
                        eq("user_id", currentUserId)
                    }
                }
                .decodeList<Map<String, Any>>()

            expenses.groupBy { it["category"] as String }
                .mapValues { (_, expenseList) ->
                    expenseList.sumOf { (it["amount"] as Number).toDouble() }
                }
        } catch (e: Exception) {
            emptyMap()
        }
    }

    suspend fun getTotalExpensesByBudgetType(): Map<BudgetType, Double> {
        return try {
            val categoryTotals = getTotalExpensesByCategory()
            categoryTotals.map { (category, amount) ->
                val budgetCategory = BudgetCategory.fromString(category)
                val budgetType = budgetCategory?.budgetType ?: BudgetType.WANTS
                budgetType to amount
            }.groupBy({ it.first }, { it.second })
                .mapValues { (_, amounts) -> amounts.sum() }
        } catch (e: Exception) {
            emptyMap()
        }
    }

    suspend fun getExpensesByDateRange(startDate: String, endDate: String): List<Expense> {
        return try {
            // Using hardcoded user ID for now

            val expenses = SupabaseConfig.client
                .from("expenses")
                .select(Columns.ALL) {
                    filter {
                        eq("user_id", currentUserId)
                        gte("created_at", startDate)
                        lte("created_at", endDate)
                    }
                }
                .decodeList<Expense>()

            expenses
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun getMonthlyExpenseData(): List<MonthlyData> {
        return try {
            // Using hardcoded user ID for now

            val expenses = SupabaseConfig.client
                .from("expenses")
                .select(Columns.ALL) {
                    filter {
                        eq("user_id", currentUserId)
                    }
                    order("created_at", Order.ASCENDING)
                }
                .decodeList<Expense>()

            // Process expenses to group by month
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

            monthlyMap.map { (monthKey, monthExpenses) ->
                val parts = monthKey.split("-")
                val year = parts[0].toInt()
                val month = parts[1].toInt()
                val monthName = getMonthName(month)

                val budgetTypeBreakdown = monthExpenses.groupBy { expense ->
                    BudgetCategory.fromString(expense.category)?.budgetType ?: BudgetType.WANTS
                }.mapValues { (_, expenseList) -> expenseList.sumOf { it.amount } }

                MonthlyData(
                    month = monthName,
                    year = year,
                    totalSpent = monthExpenses.sumOf { it.amount },
                    budgetTypeBreakdown = budgetTypeBreakdown
                )
            }.sortedBy { "${it.year}-${getMonthNumber(it.month)}" }
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun getCategoryBreakdownForChart(): List<PieChartData> {
        val categoryTotals = getTotalExpensesByCategory()

        return categoryTotals.map { (category, amount) ->
            val budgetCategory = BudgetCategory.fromString(category)
            PieChartData(
                label = category,
                value = amount,
                color = budgetCategory?.budgetType?.color ?: androidx.compose.ui.graphics.Color.Gray
            )
        }
    }

    suspend fun getDailySpendingData(): List<LineChartData> {
        return try {
            // Using hardcoded user ID for now

            val expenses = SupabaseConfig.client
                .from("expenses")
                .select(Columns.list("created_at", "amount")) {
                    filter {
                        eq("user_id", currentUserId)
                    }
                    order("created_at", Order.ASCENDING)
                }
                .decodeList<Map<String, Any>>()

            expenses.mapNotNull { expense ->
                val dateStr = expense["created_at"] as? String
                val amount = (expense["amount"] as? Number)?.toDouble()
                if (dateStr != null && amount != null) {
                    try {
                        val date = LocalDateTime.parse(dateStr, DateTimeFormatter.ISO_LOCAL_DATE_TIME)
                        val dateKey = date.format(DateTimeFormatter.ISO_LOCAL_DATE)
                        dateKey to amount
                    } catch (e: Exception) {
                        null
                    }
                } else null
            }.groupBy { it.first }
                .mapValues { (_, pairs) -> pairs.sumOf { it.second } }
                .map { (date, amount) ->
                    LineChartData(date = date, value = amount)
                }.sortedBy { it.date }
        } catch (e: Exception) {
            emptyList()
        }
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