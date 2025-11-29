package com.example.smartsaku.data.remote

import com.example.smartsaku.domain.model.Expense
import io.github.jan.supabase.gotrue.auth
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Columns
import io.github.jan.supabase.postgrest.query.filter.FilterOperator
import kotlinx.datetime.Clock

class ExpenseRemoteDataSource {
    private val supabase = SupabaseClient.client

    suspend fun createExpense(expense: Expense): Result<Expense> {
        return try {
            val userId = supabase.auth.currentUserOrNull()?.id
                ?: return Result.failure(Exception("User not authenticated"))

            val expenseToInsert = expense.copy(
                userId = userId,
                createdAt = Clock.System.now().toString()
            )

            val result = supabase.from("expenses")
                .insert(expenseToInsert) {
                    select(Columns.ALL)
                }
                .decodeSingle<Expense>()

            Result.success(result)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getExpenses(): Result<List<Expense>> {
        return try {
            val userId = supabase.auth.currentUserOrNull()?.id
                ?: return Result.failure(Exception("User not authenticated"))

            val expenses = supabase.from("expenses")
                .select()
                .decodeList<Expense>()
                .filter { it.userId == userId }
                .sortedByDescending { it.createdAt }

            Result.success(expenses)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getExpenseById(id: String): Result<Expense> {
        return try {
            val expense = supabase.from("expenses")
                .select()
                .decodeList<Expense>()
                .first { it.id == id }

            Result.success(expense)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateExpense(expense: Expense): Result<Expense> {
        return try {
            val result = supabase.from("expenses")
                .update(expense) {
                    select(Columns.ALL)
                }
                .decodeSingle<Expense>()

            Result.success(result)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteExpense(id: String): Result<Unit> {
        return try {
            supabase.from("expenses")
                .delete()

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
