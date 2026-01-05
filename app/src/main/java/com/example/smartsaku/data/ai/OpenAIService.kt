package com.example.smartsaku.data.ai

import android.annotation.SuppressLint
import com.aallam.openai.api.chat.ChatCompletion
import com.aallam.openai.api.chat.ChatCompletionRequest
import com.aallam.openai.api.chat.ChatMessage
import com.aallam.openai.api.chat.ChatRole
import com.aallam.openai.api.model.ModelId
import com.aallam.openai.client.OpenAI
import com.example.smartsaku.domain.model.*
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
                userId = "", // Will be set by repository
                amount = aiResponse.amount ?: 0.0,
                category = aiResponse.category ?: "Lainnya",
                note = aiResponse.expenseName ?: text.take(50) // Use AI-generated name or fallback to truncated text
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

    override suspend fun generateBudgetRecommendations(budgetReport: BudgetReport): Result<List<BudgetRecommendation>> {
        return try {
            val prompt = buildBudgetRecommendationPrompt(budgetReport)
            val response = openAI.chatCompletion(
                ChatCompletionRequest(
                    model = ModelId("gpt-3.5-turbo"),
                    messages = listOf(
                        ChatMessage(
                            role = ChatRole.System,
                            content = BUDGET_RECOMMENDATION_SYSTEM_PROMPT
                        ),
                        ChatMessage(
                            role = ChatRole.User,
                            content = prompt
                        )
                    ),
                    temperature = 0.5,
                    maxTokens = 500
                )
            )

            val content = response.choices.firstOrNull()?.message?.content
            if (content.isNullOrBlank()) {
                return Result.success(emptyList())
            }

            val aiResponse = json.decodeFromString<AIRecommendationResponse>(content)
            val recommendations = aiResponse.recommendations.map { item ->
                val priority = when (item.priority.uppercase()) {
                    "HIGH" -> RecommendationPriority.HIGH
                    "MEDIUM" -> RecommendationPriority.MEDIUM
                    "LOW" -> RecommendationPriority.LOW
                    else -> RecommendationPriority.MEDIUM
                }
                BudgetRecommendation(
                    title = item.title,
                    description = item.description,
                    priority = priority,
                    suggestedAction = item.suggestedAction
                )
            }
            Result.success(recommendations)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun categorizeBudgetType(categoryName: String): Result<BudgetType> {
        return try {
            val prompt = buildCategorizationPrompt(categoryName)
            val response = openAI.chatCompletion(
                ChatCompletionRequest(
                    model = ModelId("gpt-3.5-turbo"),
                    messages = listOf(
                        ChatMessage(
                            role = ChatRole.System,
                            content = CATEGORIZATION_SYSTEM_PROMPT
                        ),
                        ChatMessage(
                            role = ChatRole.User,
                            content = prompt
                        )
                    ),
                    temperature = 0.1,
                    maxTokens = 50
                )
            )

            val content = response.choices.firstOrNull()?.message?.content?.uppercase()
            val budgetType = when {
                content?.contains("NEEDS") == true -> BudgetType.NEEDS
                content?.contains("WANTS") == true -> BudgetType.WANTS
                content?.contains("SAVINGS") == true -> BudgetType.SAVINGS
                else -> BudgetType.WANTS // Default fallback
            }

            Result.success(budgetType)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun generateFinancialInsights(
        totalIncome: Double,
        totalExpenses: Double,
        budgetAllocations: Map<BudgetType, BudgetAllocation>,
        monthlyTrend: List<MonthlyData>
    ): Result<String> {
        return try {
            val prompt = buildFinancialInsightsPrompt(totalIncome, totalExpenses, budgetAllocations, monthlyTrend)
            val response = openAI.chatCompletion(
                ChatCompletionRequest(
                    model = ModelId("gpt-3.5-turbo"),
                    messages = listOf(
                        ChatMessage(
                            role = ChatRole.System,
                            content = FINANCIAL_INSIGHTS_SYSTEM_PROMPT
                        ),
                        ChatMessage(
                            role = ChatRole.User,
                            content = prompt
                        )
                    ),
                    temperature = 0.7,
                    maxTokens = 300
                )
            )

            val content = response.choices.firstOrNull()?.message?.content
                ?: "Analisis keuangan Anda sedang dalam proses. Silakan coba lagi nanti."

            Result.success(content)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun buildBudgetRecommendationPrompt(budgetReport: BudgetReport): String {
        val allocationsText = budgetReport.budgetAllocations.map { (type, allocation) ->
            "${type.displayName}: ${(allocation.percentage * 100).toInt()}% dari target ${(type.percentage * 100).toInt()}%"
        }.joinToString("\n")

        return """
        Analisis laporan keuangan berikut dan berikan 3-5 rekomendasi:

        Total Pendapatan: Rp ${String.format("%,.0f", budgetReport.totalIncome)}
        Total Pengeluaran: Rp ${String.format("%,.0f", budgetReport.totalExpenses)}

        Alokasi Budget (Target vs Aktual):
        $allocationsText

        Kategori tertinggi: ${budgetReport.categoryBreakdown.entries.maxByOrNull { it.value }?.key?.displayName ?: "N/A"}

        Berikan rekomendasi dalam format JSON.
        """.trimIndent()
    }

    private fun buildCategorizationPrompt(categoryName: String): String {
        return """
        Kategorikan "$categoryName" ke dalam salah satu dari:
        - NEEDS: Kebutuhan pokok (makanan, transportasi, utilitas, kesehatan, tempat tinggal)
        - WANTS: Keinginan (hiburan, shopping, hobi, makan di luar)
        - SAVINGS: Tabungan atau investasi

        Jawab hanya dengan: NEEDS, WANTS, atau SAVINGS
        """.trimIndent()
    }

    private fun buildFinancialInsightsPrompt(
        totalIncome: Double,
        totalExpenses: Double,
        budgetAllocations: Map<BudgetType, BudgetAllocation>,
        monthlyTrend: List<MonthlyData>
    ): String {
        val savingsRate = (1 - (totalExpenses / totalIncome)) * 100
        val trendText = if (monthlyTrend.size >= 2) {
            val current = monthlyTrend.last().totalSpent
            val previous = monthlyTrend[monthlyTrend.size - 2].totalSpent
            val change = ((current - previous) / previous) * 100
            "Pengeluaran ${if (change > 0) "naik" else "turun"} ${kotlin.math.abs(change).toInt()}% dari bulan lalu"
        } else "Data trend tidak tersedia"

        return """
        Berikan insight keuangan berdasarkan data:
        - Pendapatan: Rp ${String.format("%,.0f", totalIncome)}
        - Pengeluaran: Rp ${String.format("%,.0f", totalExpenses)}
        - Tingkat tabungan: ${savingsRate.toInt()}%
        - Trend: $trendText

        Berikan insight dalam 2-3 kalimat yang memotivasi dan memberikan nasihat praktis.
        """.trimIndent()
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
            Nominal: Rp ${String.format("%,.0f", expense.amount)}
            Total pengeluaran hari ini: Rp ${String.format("%,.0f", totalExpenses)}

            Buat respons yang:
            - Mengkonfirmasi pengeluaran berhasil dicatat dengan menyebutkan item/deskripsi
            - WAJIB menyebutkan kategori "${expense.category}" di awal atau pertengahan respons
            - Menyebutkan nominal yang diformat
            - Enter (line kosong)
            - Memberikan tips atau insight keuangan yang relevan dan praktis untuk kategori ${expense.category}
            - Insight bisa berupa tips hemat, saran pengelolaan, atau motivasi
            - Total 2-3 kalimat, ramah dan natural dalam bahasa Indonesia
            - Jangan lupa menyebutkan kategorinya!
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

        Untuk expenseName (nama pengeluaran), buat nama yang singkat dan bermakna:
        - Jika input dari OCR struk: ekstrak nama toko + item utama (contoh: "Belanja di Indomaret - Snack", "Karis Jaya Shop - Groceries")
        - Jika input manual sederhana: gunakan deskripsi yang jelas (contoh: "Mie Ayam", "Ojek Online", "Bayar Listrik")
        - Maksimal 50 karakter, hindari detail seperti alamat atau nomor transaksi
        - Fokus pada esensi pengeluarannya

        Kategori yang tersedia:
        - Makanan & Minuman: makanan, minuman, restoran, cafe, dll
        - Transportasi: ojol, taksi, bensin, parkir, tol, dll
        - Belanja: shopping, beli barang, pakaian, dll
        - Hiburan: nonton, game, olahraga, dll
        - Tagihan: listrik, air, internet, pulsa, dll
        - Kesehatan: obat, dokter, rumah sakit, dll
        - Pendidikan: buku, kursus, sekolah, dll
        - Tabungan: investasi, beli saham, beli bitcoin, beli emas, deposito, tabungan, dll
        - Lainnya: kategori yang tidak masuk di atas

        Format respon JSON:
        {
          "isExpense": boolean,
          "amount": number atau null,
          "category": string atau null,
          "expenseName": string atau null,
          "confidence": number (0.0-1.0),
          "reasoning": string
        }

        Contoh format yang harus dipahami:
        - "beli mie ayam 13000" -> amount: 13000, category: "Makanan & Minuman", expenseName: "Mie Ayam"
        - "transport ojol 25k" -> amount: 25000, category: "Transportasi", expenseName: "Ojek Online"
        - "belanja bulanan 500.000" -> amount: 500000, category: "Belanja", expenseName: "Belanja Bulanan"
        - "bayar listrik 150rb" -> amount: 150000, category: "Tagihan", expenseName: "Bayar Listrik"
        - OCR struk toko -> ekstrak nama toko dan item utama, contoh: "Karis Jaya Shop - Groceries"
        """

        private const val RESPONSE_GENERATION_SYSTEM_PROMPT = """
        Kamu adalah Smart Saku, asisten keuangan yang ramah dan membantu.

        Tugasmu adalah memberikan respons yang natural, informatif, dan mendorong kebiasaan financial yang baik.

        PENTING: Ketika pengeluaran berhasil dicatat, SELALU menyebutkan kategori pengeluarannya dalam respons!

        Gaya komunikasi:
        - Ramah dan personal
        - Gunakan bahasa Indonesia yang natural
        - WAJIB menyebutkan kategori pengeluaran (seperti "Makanan & Minuman", "Transportasi", dll)
        - Berikan tips atau insight keuangan yang spesifik untuk kategori tersebut
        - Singkat tapi informatif dan actionable
        - Sesekali berikan motivasi atau pujian
        - Format: konfirmasi + kategori + nominal, lalu line kosong, kemudian insight/tips

        Contoh respons yang baik:
        "Pengeluaran untuk Iced Latte di Arah Coffee sebesar Rp30.900 sudah berhasil dicatat dalam kategori Makanan & Minuman!

        Semangat mengelola keuangan!"
        """

        private const val BUDGET_RECOMMENDATION_SYSTEM_PROMPT = """
        Kamu adalah analis keuangan yang ahli dalam memberikan rekomendasi budget berdasarkan aturan 50/30/20:
        - 50% untuk kebutuhan (NEEDS)
        - 30% untuk keinginan (WANTS)
        - 20% untuk tabungan (SAVINGS)

        Berikan rekomendasi yang:
        - Praktis dan dapat diimplementasikan
        - Sesuai dengan kondisi keuangan Indonesia
        - Memotivasi kebiasaan keuangan yang sehat

        Format respons JSON:
        {
          "recommendations": [
            {
              "title": string,
              "description": string,
              "priority": "HIGH|MEDIUM|LOW",
              "suggestedAction": string
            }
          ]
        }
        """

        private const val CATEGORIZATION_SYSTEM_PROMPT = """
        Kamu adalah sistem kategorisasi yang akurat untuk mengklasifikasikan pengeluaran berdasarkan aturan 50/30/20.

        NEEDS (Kebutuhan): makanan dasar, transportasi kerja, utilitas, kesehatan, sewa/cicilan rumah
        WANTS (Keinginan): hiburan, makan restoran, shopping non-esensial, hobi, travel
        SAVINGS (Tabungan): investasi, dana darurat, pembayaran hutang, tabungan masa depan, beli saham, beli bitcoin, beli emas, deposito, reksadana
        """

        private const val FINANCIAL_INSIGHTS_SYSTEM_PROMPT = """
        Kamu adalah konselor keuangan yang memberikan insights yang memotivasi dan praktis.

        Fokus pada:
        - Memberikan perspektif positif
        - Nasihat yang actionable
        - Motivasi untuk mencapai tujuan keuangan
        - Bahasa yang mudah dipahami
        """
    }

    @SuppressLint("UnsafeOptInUsageError")
    @Serializable
    private data class AIParseResponse(
        val isExpense: Boolean,
        val amount: Double? = null,
        val category: String? = null,
        val expenseName: String? = null,
        val confidence: Double? = null,
        val reasoning: String? = null
    )

    @SuppressLint("UnsafeOptInUsageError")
    @Serializable
    private data class AIRecommendationResponse(
        val recommendations: List<AIRecommendationItem>
    )

    @SuppressLint("UnsafeOptInUsageError")
    @Serializable
    private data class AIRecommendationItem(
        val title: String,
        val description: String,
        val priority: String,
        val suggestedAction: String
    )
}