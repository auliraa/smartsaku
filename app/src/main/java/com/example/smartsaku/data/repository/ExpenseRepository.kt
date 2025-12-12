package com.example.smartsaku.data.repository

import com.example.smartsaku.domain.model.Expense
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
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
}
