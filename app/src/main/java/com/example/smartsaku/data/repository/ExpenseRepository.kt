package com.example.smartsaku.data.repository

import com.example.smartsaku.data.remote.ExpenseRemoteDataSource
import com.example.smartsaku.domain.model.Expense
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class ExpenseRepository(
    private val remoteDataSource: ExpenseRemoteDataSource = ExpenseRemoteDataSource()
) {

    suspend fun createExpense(expense: Expense): Result<Expense> {
        return remoteDataSource.createExpense(expense)
    }

    fun getExpenses(): Flow<Result<List<Expense>>> = flow {
        emit(remoteDataSource.getExpenses())
    }

    suspend fun getExpenseById(id: String): Result<Expense> {
        return remoteDataSource.getExpenseById(id)
    }

    suspend fun updateExpense(expense: Expense): Result<Expense> {
        return remoteDataSource.updateExpense(expense)
    }

    suspend fun deleteExpense(id: String): Result<Unit> {
        return remoteDataSource.deleteExpense(id)
    }
}
