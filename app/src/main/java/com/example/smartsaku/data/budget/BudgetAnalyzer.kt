package com.example.smartsaku.data.budget

import com.example.smartsaku.domain.model.*
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

class BudgetAnalyzer {

    suspend fun analyzeBudgetForPeriod(
        expenses: List<Expense>,
        monthlyIncome: Double = 0.0,
        period: PeriodType
    ): BudgetReport {
        // Use the provided expenses directly (they're already filtered by period)
        val periodExpenses = expenses

        // Calculate total expenses by budget type
        val budgetTypeExpenses = calculateBudgetTypeExpenses(periodExpenses)

        // Adjust income based on period
        val periodIncome = adjustIncomeForPeriod(monthlyIncome, period)

        // Create budget allocations based on 50/30/20 rule (only if income is provided)
        val budgetAllocations = if (periodIncome > 0) {
            createBudgetAllocations(periodIncome, budgetTypeExpenses)
        } else {
            emptyMap()
        }

        // Calculate category breakdown
        val categoryBreakdown = calculateCategoryBreakdown(periodExpenses)

        // Get trend data appropriate for the period
        val monthlyTrend = calculateTrendForPeriod(expenses, period)

        // Generate AI recommendations
        val recommendations = if (periodIncome > 0) {
            generateRecommendations(budgetAllocations, categoryBreakdown)
        } else {
            generateCategoryRecommendations(categoryBreakdown, periodExpenses.sumOf { it.amount })
        }

        val now = LocalDateTime.now()
        val (startDate, endDate) = getPeriodDates(period, now)

        return BudgetReport(
            totalIncome = periodIncome,
            totalExpenses = periodExpenses.sumOf { it.amount },
            budgetAllocations = budgetAllocations,
            categoryBreakdown = categoryBreakdown,
            monthlyTrend = monthlyTrend,
            recommendations = recommendations,
            period = ReportPeriod(
                startDate = startDate,
                endDate = endDate,
                type = period
            )
        )
    }

    suspend fun analyzeBudget(
        expenses: List<Expense>,
        monthlyIncome: Double = 0.0
    ): BudgetReport {
        val now = LocalDateTime.now()
        val startOfMonth = now.withDayOfMonth(1).withHour(0).withMinute(0).withSecond(0)
        val endOfMonth = now.withDayOfMonth(now.toLocalDate().lengthOfMonth()).withHour(23).withMinute(59).withSecond(59)

        // Filter expenses for current month
        val currentMonthExpenses = filterExpensesByMonth(expenses, now.year, now.monthValue)

        // Calculate total expenses by budget type
        val budgetTypeExpenses = calculateBudgetTypeExpenses(currentMonthExpenses)

        // Create budget allocations based on 50/30/20 rule (only if income is provided)
        val budgetAllocations = if (monthlyIncome > 0) {
            createBudgetAllocations(monthlyIncome, budgetTypeExpenses)
        } else {
            emptyMap()
        }

        // Calculate category breakdown
        val categoryBreakdown = calculateCategoryBreakdown(currentMonthExpenses)

        // Get monthly trend data (last 6 months)
        val monthlyTrend = calculateMonthlyTrend(expenses, 6)

        // Generate AI recommendations (only for budget analysis if income provided)
        val recommendations = if (monthlyIncome > 0) {
            generateRecommendations(budgetAllocations, categoryBreakdown)
        } else {
            generateCategoryRecommendations(categoryBreakdown, currentMonthExpenses.sumOf { it.amount })
        }

        return BudgetReport(
            totalIncome = monthlyIncome,
            totalExpenses = currentMonthExpenses.sumOf { it.amount },
            budgetAllocations = budgetAllocations,
            categoryBreakdown = categoryBreakdown,
            monthlyTrend = monthlyTrend,
            recommendations = recommendations,
            period = ReportPeriod(
                startDate = startOfMonth.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME),
                endDate = endOfMonth.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME),
                type = PeriodType.MONTHLY
            )
        )
    }

    private fun filterExpensesByMonth(expenses: List<Expense>, year: Int, month: Int): List<Expense> {
        return expenses.filter { expense ->
            expense.createdAt?.let { dateStr ->
                try {
                    val date = LocalDateTime.parse(dateStr, DateTimeFormatter.ISO_LOCAL_DATE_TIME)
                    date.year == year && date.monthValue == month
                } catch (e: Exception) {
                    false
                }
            } ?: false
        }
    }

    private fun calculateBudgetTypeExpenses(expenses: List<Expense>): Map<BudgetType, Double> {
        return expenses.groupBy { expense ->
            BudgetCategory.fromString(expense.category)?.budgetType ?: BudgetType.WANTS
        }.mapValues { (_, expenseList) ->
            expenseList.sumOf { it.amount }
        }
    }

    private fun createBudgetAllocations(
        monthlyIncome: Double,
        actualExpenses: Map<BudgetType, Double>
    ): Map<BudgetType, BudgetAllocation> {
        return BudgetType.values().associateWith { budgetType ->
            val allocated = monthlyIncome * budgetType.percentage
            val spent = actualExpenses[budgetType] ?: 0.0
            val remaining = allocated - spent
            val percentage = if (allocated > 0) spent / allocated else 0.0

            BudgetAllocation(
                budgetType = budgetType,
                allocated = allocated,
                spent = spent,
                remaining = remaining,
                percentage = percentage
            )
        }
    }

    private fun calculateCategoryBreakdown(expenses: List<Expense>): Map<BudgetCategory, Double> {
        return expenses.groupBy { expense ->
            BudgetCategory.fromString(expense.category) ?: BudgetCategory.SHOPPING
        }.mapValues { (_, expenseList) ->
            expenseList.sumOf { it.amount }
        }
    }

    private fun calculateMonthlyTrend(expenses: List<Expense>, monthsBack: Int): List<MonthlyData> {
        val now = LocalDateTime.now()
        val monthlyData = mutableListOf<MonthlyData>()

        for (i in monthsBack - 1 downTo 0) {
            val targetDate = now.minusMonths(i.toLong())
            val monthExpenses = filterExpensesByMonth(expenses, targetDate.year, targetDate.monthValue)

            val budgetTypeBreakdown = calculateBudgetTypeExpenses(monthExpenses)

            monthlyData.add(
                MonthlyData(
                    month = getMonthName(targetDate.monthValue),
                    year = targetDate.year,
                    totalSpent = monthExpenses.sumOf { it.amount },
                    budgetTypeBreakdown = budgetTypeBreakdown
                )
            )
        }

        return monthlyData
    }

    private fun generateRecommendations(
        budgetAllocations: Map<BudgetType, BudgetAllocation>,
        categoryBreakdown: Map<BudgetCategory, Double>
    ): List<BudgetRecommendation> {
        val recommendations = mutableListOf<BudgetRecommendation>()

        // Check budget type violations
        budgetAllocations.forEach { (budgetType, allocation) ->
            when (allocation.status) {
                BudgetStatus.OVER_BUDGET -> {
                    recommendations.add(
                        BudgetRecommendation(
                            title = "Budget Terlampaui: ${budgetType.displayName}",
                            description = "Anda telah melebihi anggaran ${budgetType.displayName} sebesar ${String.format("%.0f", allocation.spent - allocation.allocated)}.",
                            priority = RecommendationPriority.HIGH,
                            suggestedAction = "Kurangi pengeluaran pada kategori ${budgetType.displayName} untuk bulan depan."
                        )
                    )
                }
                BudgetStatus.NEAR_LIMIT -> {
                    recommendations.add(
                        BudgetRecommendation(
                            title = "Mendekati Batas: ${budgetType.displayName}",
                            description = "Anggaran ${budgetType.displayName} hampir habis (${(allocation.percentage * 100).toInt()}%).",
                            priority = RecommendationPriority.MEDIUM,
                            suggestedAction = "Pantau pengeluaran dengan ketat untuk sisa bulan ini."
                        )
                    )
                }
                BudgetStatus.GOOD -> {
                    if (allocation.percentage < 0.5) {
                        recommendations.add(
                            BudgetRecommendation(
                                title = "Peluang ${budgetType.displayName}",
                                description = "Anda memiliki sisa anggaran yang baik untuk ${budgetType.displayName}.",
                                priority = RecommendationPriority.LOW,
                                suggestedAction = if (budgetType == BudgetType.SAVINGS)
                                    "Pertimbangkan untuk menambah tabungan atau investasi."
                                else "Anggaran terkontrol dengan baik."
                            )
                        )
                    }
                }
                else -> { /* Warning status - no specific action needed */ }
            }
        }

        // Check highest spending categories
        val topCategories = categoryBreakdown.entries.sortedByDescending { it.value }.take(3)
        topCategories.forEachIndexed { index, (category, amount) ->
            if (index == 0 && category.budgetType == BudgetType.WANTS) {
                recommendations.add(
                    BudgetRecommendation(
                        title = "Kategori Pengeluaran Tertinggi",
                        description = "${category.displayName} adalah kategori pengeluaran terbesar Anda bulan ini.",
                        priority = RecommendationPriority.MEDIUM,
                        category = category,
                        suggestedAction = "Evaluasi apakah pengeluaran ini sesuai dengan prioritas keuangan Anda."
                    )
                )
            }
        }

        // General 50/30/20 rule recommendations
        val savingsAllocation = budgetAllocations[BudgetType.SAVINGS]
        if (savingsAllocation != null && savingsAllocation.percentage < 0.8) {
            recommendations.add(
                BudgetRecommendation(
                    title = "Tingkatkan Tabungan",
                    description = "Target tabungan 20% belum tercapai. Saat ini ${(savingsAllocation.percentage * 100).toInt()}%.",
                    priority = RecommendationPriority.HIGH,
                    suggestedAction = "Otomatiskan tabungan di awal bulan untuk mencapai target 20%."
                )
            )
        }

        return recommendations.sortedByDescending { it.priority }
    }

    private fun generateCategoryRecommendations(
        categoryBreakdown: Map<BudgetCategory, Double>,
        totalExpenses: Double
    ): List<BudgetRecommendation> {
        val recommendations = mutableListOf<BudgetRecommendation>()

        if (totalExpenses == 0.0) {
            return emptyList()
        }

        // Find top spending category
        val topCategory = categoryBreakdown.maxByOrNull { it.value }
        topCategory?.let { (category, amount) ->
            val percentage = (amount / totalExpenses) * 100
            if (percentage > 40) {
                recommendations.add(
                    BudgetRecommendation(
                        title = "Dominasi Kategori ${category.displayName}",
                        description = "Kategori ${category.displayName} menyerap ${percentage.toInt()}% dari total pengeluaran. Pertimbangkan untuk mengoptimalkan pengeluaran di kategori ini.",
                        priority = RecommendationPriority.MEDIUM,
                        category = category,
                        suggestedAction = "Review dan evaluasi pengeluaran dalam kategori ${category.displayName}."
                    )
                )
            }
        }

        // Category diversification recommendation
        val categoryCount = categoryBreakdown.size
        if (categoryCount <= 2) {
            recommendations.add(
                BudgetRecommendation(
                    title = "Diversifikasi Pengeluaran",
                    description = "Pengeluaran Anda terkonsentrasi pada ${categoryCount} kategori. Tracking yang lebih detail dapat memberikan insight lebih baik.",
                    priority = RecommendationPriority.LOW,
                    suggestedAction = "Coba kategorikan pengeluaran dengan lebih spesifik."
                )
            )
        }

        // Budget planning recommendation
        if (totalExpenses > 0) {
            recommendations.add(
                BudgetRecommendation(
                    title = "Perencanaan Budget",
                    description = "Total pengeluaran: Rp ${String.format("%,.0f", totalExpenses)}. Dengan menambahkan data pendapatan, Anda bisa mendapat analisis budget 50/30/20.",
                    priority = RecommendationPriority.HIGH,
                    suggestedAction = "Aktifkan input pendapatan untuk analisis budget yang lebih komprehensif."
                )
            )
        }

        return recommendations.sortedByDescending { it.priority }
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

    private fun adjustIncomeForPeriod(monthlyIncome: Double, period: PeriodType): Double {
        return when (period) {
            PeriodType.WEEKLY -> monthlyIncome / 4.0 // Approximate weekly income
            PeriodType.MONTHLY -> monthlyIncome
            PeriodType.YEARLY -> monthlyIncome * 12.0
            PeriodType.QUARTERLY -> monthlyIncome * 3.0
        }
    }

    private fun calculateTrendForPeriod(expenses: List<Expense>, period: PeriodType): List<MonthlyData> {
        return when (period) {
            PeriodType.WEEKLY, PeriodType.MONTHLY -> {
                // For weekly/monthly, show recent monthly trend
                calculateMonthlyTrend(expenses, 3)
            }
            PeriodType.YEARLY -> {
                // For yearly, show monthly breakdown of current year
                calculateMonthlyTrend(expenses, 12)
            }
            PeriodType.QUARTERLY -> {
                // For quarterly, show monthly breakdown of current quarter
                calculateMonthlyTrend(expenses, 3)
            }
        }
    }

    private fun getPeriodDates(period: PeriodType, now: LocalDateTime): Pair<String, String> {
        val formatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME

        return when (period) {
            PeriodType.WEEKLY -> {
                val startOfWeek = now.minusDays(7)
                Pair(startOfWeek.format(formatter), now.format(formatter))
            }
            PeriodType.MONTHLY -> {
                val startOfMonth = now.withDayOfMonth(1).withHour(0).withMinute(0).withSecond(0)
                val endOfMonth = now.withDayOfMonth(now.toLocalDate().lengthOfMonth()).withHour(23).withMinute(59).withSecond(59)
                Pair(startOfMonth.format(formatter), endOfMonth.format(formatter))
            }
            PeriodType.YEARLY -> {
                val startOfYear = now.withDayOfYear(1).withHour(0).withMinute(0).withSecond(0)
                val endOfYear = now.withMonth(12).withDayOfMonth(31).withHour(23).withMinute(59).withSecond(59)
                Pair(startOfYear.format(formatter), endOfYear.format(formatter))
            }
            PeriodType.QUARTERLY -> {
                val quarter = (now.monthValue - 1) / 3
                val startMonth = quarter * 3 + 1
                val startOfQuarter = now.withMonth(startMonth).withDayOfMonth(1).withHour(0).withMinute(0).withSecond(0)
                val endOfQuarter = startOfQuarter.plusMonths(3).minusDays(1).withHour(23).withMinute(59).withSecond(59)
                Pair(startOfQuarter.format(formatter), endOfQuarter.format(formatter))
            }
        }
    }
}