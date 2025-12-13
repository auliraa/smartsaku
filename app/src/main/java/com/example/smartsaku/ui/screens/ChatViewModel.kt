package com.example.smartsaku.ui.screens

import android.content.Context
import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.smartsaku.BuildConfig
import com.example.smartsaku.data.ai.AIService
import com.example.smartsaku.data.ai.OpenAIService
import com.example.smartsaku.data.ocr.OCRService
import com.example.smartsaku.data.repository.FirestoreExpenseRepository
import com.example.smartsaku.domain.model.Expense
import com.example.smartsaku.domain.model.Message
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale
import java.util.UUID

class ChatViewModel(
    private val expenseRepository: FirestoreExpenseRepository = FirestoreExpenseRepository(),
    private val aiService: AIService? = if (BuildConfig.OPENAI_API_KEY.isNotBlank())
        OpenAIService(BuildConfig.OPENAI_API_KEY) else null,
    private val ocrService: OCRService = OCRService()
) : ViewModel() {
    private val _messages = MutableStateFlow<List<Message>>(emptyList())
    val messages: StateFlow<List<Message>> = _messages.asStateFlow()

    private val _isTyping = MutableStateFlow(false)
    val isTyping: StateFlow<Boolean> = _isTyping.asStateFlow()

    private val _expenses = MutableStateFlow<List<Expense>>(emptyList())
    val expenses: StateFlow<List<Expense>> = _expenses.asStateFlow()

    private val _scannedText = MutableStateFlow<String?>(null)
    val scannedText: StateFlow<String?> = _scannedText.asStateFlow()

    private val _isProcessingOCR = MutableStateFlow(false)
    val isProcessingOCR: StateFlow<Boolean> = _isProcessingOCR.asStateFlow()

    init {
        sendWelcomeMessage()
        loadExpenses()
    }

    private fun loadExpenses() {
        viewModelScope.launch {
            expenseRepository.getExpenses().collect { result ->
                result.onSuccess { expenses ->
                    _expenses.value = expenses
                }
            }
        }
    }

    private fun sendWelcomeMessage() {
        val welcomeMessage = Message(
            id = UUID.randomUUID().toString(),
            text = "Halo! Saya Smart Saku, asisten keuangan Anda.\n\nKetik pengeluaran Anda dengan bebas, contoh:\n• beli mie ayam 13000\n• transport ojol 25k\n• belanja bulanan 500000",
            isFromUser = false
        )
        _messages.value = listOf(welcomeMessage)
    }

    fun sendMessage(text: String) {
        if (text.isBlank()) return

        val userMessage = Message(
            id = UUID.randomUUID().toString(),
            text = text,
            isFromUser = true
        )

        _messages.value = _messages.value + userMessage

        viewModelScope.launch {
            _isTyping.value = true
            delay(800)

            // Try AI parsing first, fallback to rule-based parsing
            val expense = parseExpenseWithAI(text) ?: parseExpenseRuleBased(text)
            val totalExpenses = _expenses.value.sumOf { it.amount }

            val responseText = if (expense != null) {
                // Save to Firestore
                val result = expenseRepository.createExpense(expense)
                result.onSuccess { savedExpense ->
                    _expenses.value = _expenses.value + savedExpense
                }

                result.fold(
                    onSuccess = {
                        // Try to generate AI response, fallback to simple response
                        generateAIResponse(expense, text, totalExpenses + expense.amount)
                            ?: generateSuccessResponse(expense)
                    },
                    onFailure = {
                        "Gagal menyimpan pengeluaran: ${it.message}\n\nPastikan Anda sudah login."
                    }
                )
            } else {
                // Generate AI response for unrecognized input
                generateAIResponse(null, text, totalExpenses)
                    ?: "Maaf, saya tidak bisa mengenali pengeluaran dari pesan Anda. Coba ketik dengan format:\n\n<deskripsi> <nominal>\n\nContoh: beli nasi goreng 15000"
            }

            val aiMessage = Message(
                id = UUID.randomUUID().toString(),
                text = responseText,
                isFromUser = false
            )

            _messages.value = _messages.value + aiMessage
            _isTyping.value = false
        }
    }

    private suspend fun parseExpenseWithAI(text: String): Expense? {
        return try {
            aiService?.let { service ->
                val result = service.parseExpense(text)
                result.getOrNull()?.expense
            }
        } catch (e: Exception) {
            null // Fallback to rule-based parsing
        }
    }

    private suspend fun generateAIResponse(expense: Expense?, originalText: String, totalExpenses: Double): String? {
        return try {
            aiService?.let { service ->
                val result = service.generateResponse(expense, originalText, totalExpenses)
                result.getOrNull()
            }
        } catch (e: Exception) {
            null // Fallback to simple response
        }
    }

    private fun parseExpenseRuleBased(text: String): Expense? {
        val lowerText = text.lowercase()

        val amount = extractAmount(lowerText) ?: return null

        val category = detectCategory(lowerText)

        return Expense(
            id = UUID.randomUUID().toString(),
            userId = "", // Will be set by repository
            amount = amount,
            category = category,
            note = text
        )
    }

    private fun extractAmount(text: String): Double? {
        val patterns = listOf(
            Regex("""(\d+)k\b"""),
            Regex("""(\d+\.\d{3}(?:\.\d{3})*)"""),
            Regex("""\b(\d{4,})\b""")
        )

        for (pattern in patterns) {
            val match = pattern.find(text)
            if (match != null) {
                val value = match.groupValues[1]
                return when {
                    text.contains("k") -> value.toDoubleOrNull()?.times(1000)
                    value.contains(".") -> value.replace(".", "").toDoubleOrNull()
                    else -> value.toDoubleOrNull()
                }
            }
        }

        return null
    }

    private fun detectCategory(text: String): String {
        val categories = mapOf(
            "Makanan & Minuman" to listOf("makan", "minum", "kopi", "nasi", "ayam", "sate", "bakso", "mie", "burger", "pizza", "snack", "jajan", "restoran", "warteg", "cafe"),
            "Transportasi" to listOf("transport", "bensin", "ojol", "gojek", "grab", "taxi", "parkir", "tol", "busway", "kereta", "motor", "mobil"),
            "Belanja" to listOf("belanja", "beli", "shopping", "pakaian", "baju", "celana", "sepatu", "tas", "supermarket", "minimarket", "alfamart", "indomaret"),
            "Hiburan" to listOf("hiburan", "nonton", "bioskop", "game", "main", "karaoke", "gym", "olahraga"),
            "Tagihan" to listOf("listrik", "air", "internet", "wifi", "pulsa", "token", "bayar", "tagihan"),
            "Kesehatan" to listOf("obat", "dokter", "rumah sakit", "klinik", "apotek", "vitamin"),
            "Pendidikan" to listOf("buku", "kursus", "les", "sekolah", "kuliah", "pelatihan")
        )

        for ((category, keywords) in categories) {
            if (keywords.any { text.contains(it) }) {
                return category
            }
        }

        return "Lainnya"
    }

    private fun generateSuccessResponse(expense: Expense): String {
        val formattedAmount = NumberFormat.getCurrencyInstance(Locale("id", "ID"))
            .format(expense.amount)

        return "Pengeluaran berhasil dicatat!\n\n" +
                "Kategori: ${expense.category}\n" +
                "Nominal: $formattedAmount\n" +
                "Catatan: ${expense.note}\n\n" +
                "Total pengeluaran hari ini: ${formatTotalExpenses()}"
    }

    private fun formatTotalExpenses(): String {
        val total = _expenses.value.sumOf { it.amount }
        return NumberFormat.getCurrencyInstance(Locale("id", "ID")).format(total)
    }

    fun processReceiptImage(bitmap: Bitmap) {
        viewModelScope.launch {
            _isProcessingOCR.value = true
            try {
                val result = ocrService.recognizeText(bitmap)
                result.fold(
                    onSuccess = { recognizedText ->
                        if (recognizedText.isNotBlank()) {
                            // Clean up the recognized text
                            val cleanedText = cleanupReceiptText(recognizedText)
                            _scannedText.value = cleanedText
                        } else {
                            // Show error message if no text found
                            val errorMessage = Message(
                                id = UUID.randomUUID().toString(),
                                text = "Tidak dapat mendeteksi teks dari gambar. Pastikan foto struk jelas dan terang.",
                                isFromUser = false
                            )
                            _messages.value = _messages.value + errorMessage
                        }
                    },
                    onFailure = { exception ->
                        // Show error message
                        val errorMessage = Message(
                            id = UUID.randomUUID().toString(),
                            text = "Gagal memproses gambar: ${exception.message}",
                            isFromUser = false
                        )
                        _messages.value = _messages.value + errorMessage
                    }
                )
            } finally {
                _isProcessingOCR.value = false
            }
        }
    }

    private fun cleanupReceiptText(rawText: String): String {
        // Remove excessive whitespace and format the text nicely
        return rawText
            .lines()
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .joinToString(" ")
            .replace(Regex("\\s+"), " ")
            .trim()
    }

    fun clearScannedText() {
        _scannedText.value = null
    }

    override fun onCleared() {
        super.onCleared()
        ocrService.close()
    }
}
