package com.example.smartsaku.data.ai

import com.example.smartsaku.domain.model.Expense

interface AIService {
    suspend fun parseExpense(text: String): Result<AIExpenseResult?>
    suspend fun generateResponse(expense: Expense?, originalText: String, totalExpenses: Double): Result<String>
}

data class AIExpenseResult(
    val expense: Expense,
    val confidence: Double,
    val reasoning: String? = null
)