package com.example.smartsaku.data.ai

import android.annotation.SuppressLint
import com.aallam.openai.api.chat.ChatCompletion
import com.aallam.openai.api.chat.ChatCompletionRequest
import com.aallam.openai.api.chat.ChatMessage
import com.aallam.openai.api.chat.ChatRole
import com.aallam.openai.api.model.ModelId
import com.aallam.openai.client.OpenAI
import com.example.smartsaku.domain.model.Expense
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.util.UUID

class OpenAIService(
    private val apiKey: String
) : AIService {

    private val openAI = OpenAI(apiKey)
    private val json = Json { ignoreUnknownKeys = true }

    override suspend fun parseExpense(text: String): Result<AIExpenseResult?> {
        return try {
            val prompt = buildExpenseParsingPrompt(text)
            val response = openAI.chatCompletion(
                ChatCompletionRequest(
                    model = ModelId("gpt-3.5-turbo"),
                    messages = listOf(
                        ChatMessage(
                            role = ChatRole.System,
                            content = EXPENSE_PARSING_SYSTEM_PROMPT
                        ),
                        ChatMessage(
                            role = ChatRole.User,
                            content = prompt
                        )
                    ),
                    temperature = 0.3,
                    maxTokens = 200
                )
            )

            val content = response.choices.firstOrNull()?.message?.content
            if (content.isNullOrBlank()) {
                return Result.success(null)
            }

            val aiResponse = json.decodeFromString<AIParseResponse>(content)

            if (!aiResponse.isExpense) {
                return Result.success(null)
            }

            val expense = Expense(
                id = UUID.randomUUID().toString(),
                amount = aiResponse.amount ?: 0.0,
                category = aiResponse.category ?: "Lainnya",
                note = text
            )

            val result = AIExpenseResult(
                expense = expense,
                confidence = aiResponse.confidence ?: 0.0,
                reasoning = aiResponse.reasoning
            )

            Result.success(result)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun generateResponse(
        expense: Expense?,
        originalText: String,
        totalExpenses: Double
    ): Result<String> {
        return try {
            val prompt = buildResponsePrompt(expense, originalText, totalExpenses)
            val response = openAI.chatCompletion(
                ChatCompletionRequest(
                    model = ModelId("gpt-3.5-turbo"),
                    messages = listOf(
                        ChatMessage(
                            role = ChatRole.System,
                            content = RESPONSE_GENERATION_SYSTEM_PROMPT
                        ),
                        ChatMessage(
                            role = ChatRole.User,
                            content = prompt
                        )
                    ),
                temperature = 0.7,
                    maxTokens = 150
                )
            )

            val content = response.choices.firstOrNull()?.message?.content
                ?: "Pengeluaran berhasil dicatat!"

            Result.success(content)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun buildExpenseParsingPrompt(text: String): String {
        return """
        Analisis teks berikut untuk menentukan apakah ini adalah catatan pengeluaran:

        "$text"

        Berikan respons dalam format JSON yang tepat.
        """.trimIndent()
    }

    private fun buildResponsePrompt(expense: Expense?, originalText: String, totalExpenses: Double): String {
        return if (expense != null) {
            """
            Buatkan respons yang ramah dan natural untuk pengeluaran yang berhasil dicatat:

            Input pengguna: "$originalText"
            Kategori: ${expense.category}
            Nominal: ${expense.amount}
            Total pengeluaran hari ini: $totalExpenses

            Buat respons yang:
            - Mengkonfirmasi pengeluaran berhasil dicatat
            - Menyebutkan kategori dan nominal
            - Memberikan tips atau insight keuangan yang relevan
            - Maksimal 2-3 kalimat
            - Gunakan bahasa Indonesia yang natural dan ramah
            """.trimIndent()
        } else {
            """
            Buatkan respons yang membantu untuk input yang tidak bisa diparsing:

            Input pengguna: "$originalText"

            Berikan bantuan yang:
            - Menjelaskan bahwa input tidak bisa dipahami sebagai pengeluaran
            - Memberikan contoh format yang benar
            - Tetap ramah dan membantu
            - Maksimal 2-3 kalimat
            - Gunakan bahasa Indonesia
            """.trimIndent()
        }
    }

    companion object {
        private const val EXPENSE_PARSING_SYSTEM_PROMPT = """
        Kamu adalah asisten keuangan yang ahli dalam memahami bahasa Indonesia informal untuk mencatat pengeluaran.

        Tugasmu adalah menganalisis teks input dan menentukan apakah itu catatan pengeluaran, lalu mengekstrak informasi yang relevan.

        Kategori yang tersedia:
        - Makanan & Minuman: makanan, minuman, restoran, cafe, dll
        - Transportasi: ojol, taksi, bensin, parkir, tol, dll
        - Belanja: shopping, beli barang, pakaian, dll
        - Hiburan: nonton, game, olahraga, dll
        - Tagihan: listrik, air, internet, pulsa, dll
        - Kesehatan: obat, dokter, rumah sakit, dll
        - Pendidikan: buku, kursus, sekolah, dll
        - Lainnya: kategori yang tidak masuk di atas

        Format respon JSON:
        {
          "isExpense": boolean,
          "amount": number atau null,
          "category": string atau null,
          "confidence": number (0.0-1.0),
          "reasoning": string
        }

        Contoh format yang harus dipahami:
        - "beli mie ayam 13000" -> amount: 13000, category: "Makanan & Minuman"
        - "transport ojol 25k" -> amount: 25000, category: "Transportasi"
        - "belanja bulanan 500.000" -> amount: 500000, category: "Belanja"
        - "bayar listrik 150rb" -> amount: 150000, category: "Tagihan"
        """

        private const val RESPONSE_GENERATION_SYSTEM_PROMPT = """
        Kamu adalah Smart Saku, asisten keuangan yang ramah dan membantu.

        Tugasmu adalah memberikan respons yang natural, informatif, dan mendorong kebiasaan financial yang baik.

        Gaya komunikasi:
        - Ramah dan personal
        - Gunakan bahasa Indonesia yang natural
        - Berikan tips atau insight yang relevan
        - Singkat tapi informatif
        - Sesekali berikan motivasi atau pujian
        """
    }

    @SuppressLint("UnsafeOptInUsageError")
    @Serializable
    private data class AIParseResponse(
        val isExpense: Boolean,
        val amount: Double? = null,
        val category: String? = null,
        val confidence: Double? = null,
        val reasoning: String? = null
    )
}