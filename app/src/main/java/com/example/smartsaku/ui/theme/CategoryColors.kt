package com.example.smartsaku.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import com.example.smartsaku.R

/**
 * Theme-adaptive category colors using new vibrant color palette
 */
@Composable
fun getCategoryColor(categoryName: String): Color {
    return when (categoryName) {
        "Hiburan" -> Color(0xFF2D87BB)           // Blue
        "Belanja" -> Color(0xFFF66D44)           // Orange-red
        "Kesehatan" -> Color(0xFF64C2A6)         // Teal
        "Makanan & Minuman" -> Color(0xFFFEAE65) // Yellow-orange
        "Pendidikan" -> Color(0xFFAADEA7)        // Green
        "Tagihan" -> Color(0xFFE6F69D)           // Light green
        "Transportasi" -> Color(0xFF2D87BB)      // Blue
        "Tabungan" -> Color(0xFF64C2A6)          // Teal (for investment activities)
        "Lainnya" -> Color(0xFFF66D44)           // Orange-red
        else -> Color(0xFF6B7280)                // Default gray
    }
}

/**
 * Static color mapping for non-Composable contexts using new vibrant color palette
 * Note: These colors won't adapt to theme changes
 */
object StaticCategoryColors {
    fun getColor(categoryName: String): Color {
        return when (categoryName) {
            "Hiburan" -> Color(0xFF2D87BB)           // Blue
            "Belanja" -> Color(0xFFF66D44)           // Orange-red
            "Kesehatan" -> Color(0xFF64C2A6)         // Teal
            "Makanan & Minuman" -> Color(0xFFFEAE65) // Yellow-orange
            "Pendidikan" -> Color(0xFFAADEA7)        // Green
            "Tagihan" -> Color(0xFFE6F69D)           // Light green
            "Transportasi" -> Color(0xFF2D87BB)      // Blue
            "Tabungan" -> Color(0xFF64C2A6)          // Teal (for investment activities)
            "Lainnya" -> Color(0xFFF66D44)           // Orange-red
            else -> Color(0xFF6B7280)                // Default gray
        }
    }
}