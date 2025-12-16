package com.example.smartsaku.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import com.example.smartsaku.R

/**
 * Theme-adaptive category colors that work in both light and dark mode
 */
@Composable
fun getCategoryColor(categoryName: String): Color {
    return when (categoryName) {
        "Hiburan" -> colorResource(R.color.primary_blue)
        "Belanja" -> colorResource(R.color.primary_tint_50)
        "Kesehatan" -> colorResource(R.color.primary_tint_60)
        "Makanan & Minuman" -> colorResource(R.color.primary_tint_70)
        "Pendidikan" -> colorResource(R.color.primary_tint_80)
        "Tagihan" -> colorResource(R.color.success_green)
        "Lainnya" -> colorResource(R.color.accent_green)
        "Transportasi" -> Color(0xFF9C27B0) // Purple - keeping as static color as it's not in resources
        else -> colorResource(R.color.text_secondary) // Default fallback
    }
}

/**
 * Static color mapping for non-Composable contexts
 * Note: These colors won't adapt to theme changes
 */
object StaticCategoryColors {
    fun getColor(categoryName: String): Color {
        return when (categoryName) {
            "Hiburan" -> Color(0xFF0338E2)           // Primary blue
            "Belanja" -> Color(0xFF2D59E7)           // Primary tint 50
            "Kesehatan" -> Color(0xFF577AE6)         // Primary tint 60
            "Makanan & Minuman" -> Color(0xFF819CF1) // Primary tint 70
            "Pendidikan" -> Color(0xFFABBDF2)        // Primary tint 80
            "Tagihan" -> Color(0xFF10B981)           // Success green
            "Lainnya" -> Color(0xFF7DD87A)           // Accent green
            "Transportasi" -> Color(0xFF9C27B0)      // Purple
            else -> Color(0xFF6B7280)                // Default gray
        }
    }
}