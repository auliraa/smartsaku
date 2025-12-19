package com.example.smartsaku.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import com.example.smartsaku.R

/**
 * Theme-adaptive category colors using new color scheme
 */
@Composable
fun getCategoryColor(categoryName: String): Color {
    return when (categoryName) {
        "Hiburan" -> colorResource(R.color.primary_600)         // Primary blue
        "Belanja" -> colorResource(R.color.secondary_500)       // Secondary coral/orange
        "Kesehatan" -> colorResource(R.color.accent_600)        // Accent yellow
        "Makanan & Minuman" -> colorResource(R.color.primary_400) // Lighter primary
        "Pendidikan" -> colorResource(R.color.secondary_300)    // Lighter secondary
        "Tagihan" -> colorResource(R.color.accent_400)          // Lighter accent
        "Transportasi" -> colorResource(R.color.primary_500)    // Primary color
        "Tabungan" -> colorResource(R.color.accent_500)         // Accent yellow (for investment)
        "Lainnya" -> colorResource(R.color.secondary_400)       // Secondary color
        else -> colorResource(R.color.text_hint)                // Default gray
    }
}

/**
 * Static color mapping for non-Composable contexts using new color scheme
 * Note: These colors won't adapt to theme changes - uses light mode colors
 */
object StaticCategoryColors {
    fun getColor(categoryName: String): Color {
        return when (categoryName) {
            "Hiburan" -> Color(0xFF110ebe)          // Primary 600 - light mode
            "Belanja" -> Color(0xFFed3a12)          // Secondary 500 - light mode
            "Kesehatan" -> Color(0xFFbdb10f)        // Accent 600 - light mode
            "Makanan & Minuman" -> Color(0xFF4441f1) // Primary 400 - light mode
            "Pendidikan" -> Color(0xFFf48971)       // Secondary 300 - light mode
            "Tagihan" -> Color(0xFFf0e442)          // Accent 400 - light mode
            "Transportasi" -> Color(0xFF1612ed)     // Primary 500 - light mode
            "Tabungan" -> Color(0xFFecdd13)         // Accent 500 - light mode
            "Lainnya" -> Color(0xFFf16141)          // Secondary 400 - light mode
            else -> Color(0xFF7a7899)               // Text hint - light mode
        }
    }
}