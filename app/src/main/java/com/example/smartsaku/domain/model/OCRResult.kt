package com.example.smartsaku.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class OCRResult(
    val extractedText: String,
    val confidence: Float,
    val detectedItems: List<ReceiptItem> = emptyList()
)

@Serializable
data class ReceiptItem(
    val itemName: String,
    val price: Double,
    val quantity: Int = 1,
    val confidence: Float
)

@Serializable
data class ParsedReceipt(
    val merchantName: String = "",
    val totalAmount: Double = 0.0,
    val date: String = "",
    val items: List<ReceiptItem> = emptyList(),
    val category: String = "",
    val confidence: Float = 0.0f,
    val rawText: String = ""
)