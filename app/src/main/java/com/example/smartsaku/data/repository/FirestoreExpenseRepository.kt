package com.example.smartsaku.data.repository

import com.example.smartsaku.domain.model.*
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.tasks.await
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.UUID
import com.google.firebase.Timestamp
import java.time.Instant
import java.time.ZoneId

data class FirestoreExpense(
    val amount: Double = 0.0,
    val categoryId: String = "",
    val createdAt: Timestamp = Timestamp.now(),
    val name: String = "",
    val userId: String = ""
)

data class FirestoreCategory(
    val createdAt: Timestamp = Timestamp.now(),
    val name: String = ""
)

data class FirestoreUser(
    val email: String = "",
    val name: String = "",
    val profilePictureUrl: String = "",
    val createdAt: Timestamp = Timestamp.now(),
    val updatedAt: Timestamp = Timestamp.now()
)

class FirestoreExpenseRepository {

    private val firestore: FirebaseFirestore by lazy {
        try {
            FirebaseFirestore.getInstance()
        } catch (e: Exception) {
            throw Exception("Failed to initialize Firestore: ${e.message}", e)
        }
    }

    private val auth: FirebaseAuth by lazy {
        try {
            FirebaseAuth.getInstance()
        } catch (e: Exception) {
            throw Exception("Failed to initialize Firebase Auth: ${e.message}", e)
        }
    }

    private fun getCurrentUserId(): String {
        return auth.currentUser?.uid ?: "anonymous"
    }

    private fun timestampToISOString(timestamp: Timestamp): String {
        return try {
            val instant = Instant.ofEpochSecond(timestamp.seconds, timestamp.nanoseconds.toLong())
            val localDateTime = LocalDateTime.ofInstant(instant, ZoneId.systemDefault())
            localDateTime.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)
        } catch (e: Exception) {
            LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)
        }
    }

    private fun getExpensesCollection() = firestore.collection("expenses")
    private fun getCategoriesCollection() = firestore.collection("categories")
    private fun getUsersCollection() = firestore.collection("users")

    suspend fun createExpense(expense: Expense): Result<Expense> {
        return try {
            ensureUserExists()

            val categoryId = findOrCreateCategory(expense.category)

            // Extract just the description from the note (remove amount)
            val expenseName = extractExpenseName(expense.note)

            // Create Firestore expense document
            val firestoreExpense = FirestoreExpense(
                amount = expense.amount,
                categoryId = categoryId,
                createdAt = Timestamp.now(),
                name = expenseName,
                userId = getCurrentUserId()
            )

            // Add to Firestore and get the document ID
            val docRef = getExpensesCollection().add(firestoreExpense).await()

            // Return the expense with the generated ID
            val expenseWithId = expense.copy(
                id = docRef.id,
                userId = getCurrentUserId(),
                createdAt = LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)
            )

            Result.success(expenseWithId)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private suspend fun findOrCreateCategory(categoryName: String): String {
        return try {
            // First, try to find existing category
            val existingCategories = getCategoriesCollection()
                .whereEqualTo("name", categoryName)
                .get()
                .await()

            if (!existingCategories.isEmpty) {
                // Return existing category ID
                existingCategories.documents.first().id
            } else {
                val newCategory = FirestoreCategory(
                    name = categoryName,
                    createdAt = Timestamp.now()
                )
                val docRef = getCategoriesCollection().add(newCategory).await()
                docRef.id
            }
        } catch (e: Exception) {
            "default-category"
        }
    }

    private suspend fun ensureUserExists() {
        try {
            val currentUser = auth.currentUser
            if (currentUser != null) {
                val userId = currentUser.uid

                val userDoc = getUsersCollection().document(userId).get().await()

                if (!userDoc.exists()) {
                    val firestoreUser = FirestoreUser(
                        email = currentUser.email ?: "",
                        name = currentUser.displayName ?: currentUser.email?.split("@")?.first() ?: "User",
                        profilePictureUrl = currentUser.photoUrl?.toString() ?: "",
                        createdAt = Timestamp.now(),
                        updatedAt = Timestamp.now()
                    )

                    getUsersCollection().document(userId).set(firestoreUser).await()
                }
            }
        } catch (e: Exception) {
        }
    }

    private fun extractExpenseName(inputText: String): String {

        val patterns = listOf(
            Regex("""\s+\d+k\b""", RegexOption.IGNORE_CASE),
            Regex("""\s+\d+rb\b""", RegexOption.IGNORE_CASE),
            Regex("""\s+\d+ribu\b""", RegexOption.IGNORE_CASE),
            Regex("""\s+\d+\.\d{3}(?:\.\d{3})*\b"""),
            Regex("""\s+\d{4,}\b""")
        )

        var result = inputText.trim()
        for (pattern in patterns) {
            result = pattern.replace(result, "")
        }

        return result.trim().takeIf { it.isNotBlank() } ?: inputText.trim()
    }

    fun getExpenses(): Flow<Result<List<Expense>>> = flow {
        try {
            val snapshot = getExpensesCollection()
                .whereEqualTo("userId", getCurrentUserId())
                .get()
                .await()

            val categoriesSnapshot = getCategoriesCollection().get().await()
            val categoriesMap = categoriesSnapshot.documents.associate { doc ->
                doc.id to (doc.toObject(FirestoreCategory::class.java)?.name ?: "Unknown")
            }

            val expenses = snapshot.documents.mapNotNull { doc ->
                val firestoreExpense = doc.toObject(FirestoreExpense::class.java)
                if (firestoreExpense != null) {
                    val categoryName = categoriesMap[firestoreExpense.categoryId] ?: "Unknown"
                    Expense(
                        id = doc.id,
                        userId = firestoreExpense.userId,
                        amount = firestoreExpense.amount,
                        category = categoryName,
                        note = firestoreExpense.name,
                        createdAt = timestampToISOString(firestoreExpense.createdAt)
                    )
                } else null
            }.sortedByDescending { it.createdAt } // Sort by date in code to avoid composite index

            emit(Result.success(expenses))
        } catch (e: Exception) {
            emit(Result.failure(e))
        }
    }

    suspend fun getExpenseById(id: String): Result<Expense> {
        return try {
            val snapshot = getExpensesCollection()
                .document(id)
                .get()
                .await()

            val firestoreExpense = snapshot.toObject(FirestoreExpense::class.java)
            if (firestoreExpense != null && firestoreExpense.userId == getCurrentUserId()) {

                val categorySnapshot = getCategoriesCollection()
                    .document(firestoreExpense.categoryId)
                    .get()
                    .await()
                val categoryName = categorySnapshot.toObject(FirestoreCategory::class.java)?.name ?: "Unknown"

                val expense = Expense(
                    id = snapshot.id,
                    userId = firestoreExpense.userId,
                    amount = firestoreExpense.amount,
                    category = categoryName,
                    note = firestoreExpense.name,
                    createdAt = firestoreExpense.createdAt.toDate().toString()
                )
                Result.success(expense)
            } else {
                Result.failure(Exception("Expense not found"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateExpense(expense: Expense): Result<Expense> {
        return try {

            val categoryId = findOrCreateCategory(expense.category)

            val firestoreExpense = FirestoreExpense(
                amount = expense.amount,
                categoryId = categoryId,
                createdAt = Timestamp.now(),
                name = expense.note,
                userId = getCurrentUserId()
            )

            getExpensesCollection()
                .document(expense.id)
                .set(firestoreExpense)
                .await()

            Result.success(expense)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteExpense(id: String): Result<Unit> {
        return try {
            getExpensesCollection()
                .document(id)
                .delete()
                .await()

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }


    suspend fun getTotalExpensesByCategory(): Map<String, Double> {
        return try {
            val snapshot = getExpensesCollection()
                .whereEqualTo("userId", getCurrentUserId())
                .get()
                .await()

            val categoriesSnapshot = getCategoriesCollection().get().await()
            val categoriesMap = categoriesSnapshot.documents.associate { doc ->
                doc.id to (doc.toObject(FirestoreCategory::class.java)?.name ?: "Unknown")
            }

            // Group expenses by category and sum amounts
            snapshot.documents.mapNotNull { doc ->
                val firestoreExpense = doc.toObject(FirestoreExpense::class.java)
                if (firestoreExpense != null) {
                    val categoryName = categoriesMap[firestoreExpense.categoryId] ?: "Unknown"
                    categoryName to firestoreExpense.amount
                } else null
            }.groupBy { it.first }
                .mapValues { (_, pairs) -> pairs.sumOf { it.second } }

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
            // Get all user expenses
            val snapshot = getExpensesCollection()
                .whereEqualTo("userId", getCurrentUserId())
                .get()
                .await()

            // Get all categories for mapping
            val categoriesSnapshot = getCategoriesCollection().get().await()
            val categoriesMap = categoriesSnapshot.documents.associate { doc ->
                doc.id to (doc.toObject(FirestoreCategory::class.java)?.name ?: "Unknown")
            }

            // Convert to expenses and filter by date range
            snapshot.documents.mapNotNull { doc ->
                val firestoreExpense = doc.toObject(FirestoreExpense::class.java)
                if (firestoreExpense != null) {
                    val categoryName = categoriesMap[firestoreExpense.categoryId] ?: "Unknown"
                    Expense(
                        id = doc.id,
                        userId = firestoreExpense.userId,
                        amount = firestoreExpense.amount,
                        category = categoryName,
                        note = firestoreExpense.name,
                        createdAt = timestampToISOString(firestoreExpense.createdAt)
                    )
                } else null
            }.filter { expense ->
                expense.createdAt?.let { dateStr ->
                    dateStr >= startDate && dateStr <= endDate
                } ?: false
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun getMonthlyExpenseData(): List<MonthlyData> {
        return try {
            val snapshot = getExpensesCollection()
                .whereEqualTo("userId", getCurrentUserId())
                .get()
                .await()

            // Get all categories for mapping
            val categoriesSnapshot = getCategoriesCollection().get().await()
            val categoriesMap = categoriesSnapshot.documents.associate { doc ->
                doc.id to (doc.toObject(FirestoreCategory::class.java)?.name ?: "Unknown")
            }

            // Convert Firestore expenses to domain expenses
            val expenses = snapshot.documents.mapNotNull { doc ->
                val firestoreExpense = doc.toObject(FirestoreExpense::class.java)
                if (firestoreExpense != null) {
                    val categoryName = categoriesMap[firestoreExpense.categoryId] ?: "Unknown"
                    Expense(
                        id = doc.id,
                        userId = firestoreExpense.userId,
                        amount = firestoreExpense.amount,
                        category = categoryName,
                        note = firestoreExpense.name,
                        createdAt = timestampToISOString(firestoreExpense.createdAt)
                    )
                } else null
            }

            // Process expenses to group by month (same logic as before)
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
        return try {
            val snapshot = getExpensesCollection()
                .whereEqualTo("userId", getCurrentUserId())
                .get()
                .await()

            val expenses = snapshot.documents.mapNotNull { doc ->
                val firestoreExpense = doc.toObject(FirestoreExpense::class.java)
                if (firestoreExpense != null) {
                    Expense(
                        id = doc.id,
                        userId = firestoreExpense.userId,
                        amount = firestoreExpense.amount,
                        category = "", // Category name not needed for daily data
                        note = firestoreExpense.name,
                        createdAt = timestampToISOString(firestoreExpense.createdAt)
                    )
                } else null
            }

            expenses.mapNotNull { expense ->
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