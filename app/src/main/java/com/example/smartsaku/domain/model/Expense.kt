package com.example.smartsaku.domain.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Expense(
    val id: String,
    @SerialName("user_id")
    val userId: String,
    val amount: Double,
    val category: String,
    val note: String,
    @SerialName("created_at")
    val createdAt: String? = null
)
