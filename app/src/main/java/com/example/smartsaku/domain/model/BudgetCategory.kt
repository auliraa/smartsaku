package com.example.smartsaku.domain.model

import androidx.compose.ui.graphics.Color

enum class BudgetType(val percentage: Double, val displayName: String) {
    NEEDS(0.50, "Kebutuhan"),
    WANTS(0.30, "Keinginan"),
    SAVINGS(0.20, "Tabungan");

    val color: Color
        get() = when (this) {
            NEEDS -> Color(0xFF10B981)    // Project's success green
            WANTS -> Color(0xFF0338E2)    // Project's primary blue
            SAVINGS -> Color(0xFF577AE6)  // Project's primary tint 60
        }
}

enum class BudgetCategory(val budgetType: BudgetType, val displayName: String) {
    FOOD(BudgetType.NEEDS, "Makanan"),
    TRANSPORTATION(BudgetType.NEEDS, "Transportasi"),
    UTILITIES(BudgetType.NEEDS, "Utilitas"),
    HEALTHCARE(BudgetType.NEEDS, "Kesehatan"),
    RENT(BudgetType.NEEDS, "Sewa/Cicilan"),
    EDUCATION(BudgetType.NEEDS, "Pendidikan"),
    GROCERIES(BudgetType.NEEDS, "Belanja Kebutuhan"),

    // WANTS (30%)
    ENTERTAINMENT(BudgetType.WANTS, "Hiburan"),
    DINING_OUT(BudgetType.WANTS, "Makan di Luar"),
    SHOPPING(BudgetType.WANTS, "Belanja"),
    HOBBIES(BudgetType.WANTS, "Hobi"),
    TRAVEL(BudgetType.WANTS, "Wisata"),
    SUBSCRIPTIONS(BudgetType.WANTS, "Langganan"),

    // SAVINGS (20%)
    EMERGENCY_FUND(BudgetType.SAVINGS, "Dana Darurat"),
    INVESTMENT(BudgetType.SAVINGS, "Investasi"),
    DEBT_PAYMENT(BudgetType.SAVINGS, "Bayar Hutang"),
    FUTURE_GOALS(BudgetType.SAVINGS, "Tujuan Masa Depan");

    companion object {
        fun fromString(category: String): BudgetCategory? {
            return when (category.lowercase()) {
                "makanan & minuman", "makanan", "makanan&minuman" -> FOOD
                "transportasi" -> TRANSPORTATION
                "belanja" -> SHOPPING
                "hiburan" -> ENTERTAINMENT
                "tagihan" -> UTILITIES
                "kesehatan" -> HEALTHCARE
                "pendidikan" -> EDUCATION
                "tabungan" -> EMERGENCY_FUND
                "lainnya" -> ENTERTAINMENT // Default to wants for unspecified categories
                else -> values().find {
                    it.displayName.equals(category, ignoreCase = true) ||
                    it.name.equals(category, ignoreCase = true)
                }
            }
        }

        fun getByBudgetType(type: BudgetType): List<BudgetCategory> {
            return values().filter { it.budgetType == type }
        }
    }
}