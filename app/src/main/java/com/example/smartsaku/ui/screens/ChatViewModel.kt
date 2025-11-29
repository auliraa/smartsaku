package com.example.smartsaku.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.smartsaku.data.repository.ExpenseRepository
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
    private val expenseRepository: ExpenseRepository = ExpenseRepository()
) : ViewModel() {
    private val _messages = MutableStateFlow<List<Message>>(emptyList())
    val messages: StateFlow<List<Message>> = _messages.asStateFlow()

    private val _isTyping = MutableStateFlow(false)
    val isTyping: StateFlow<Boolean> = _isTyping.asStateFlow()

    private val _expenses = MutableStateFlow<List<Expense>>(emptyList())
    val expenses: StateFlow<List<Expense>> = _expenses.asStateFlow()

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

            val expense = parseExpense(text)
            val responseText = if (expense != null) {
                // Save to Supabase
                val result = expenseRepository.createExpense(expense)
                result.onSuccess { savedExpense ->
                    _expenses.value = _expenses.value + savedExpense
                }

                result.fold(
                    onSuccess = { generateSuccessResponse(expense) },
                    onFailure = {
                        "Gagal menyimpan pengeluaran: ${it.message}\n\nPastikan Anda sudah login."
                    }
                )
            } else {
                "Maaf, saya tidak bisa mengenali pengeluaran dari pesan Anda. Coba ketik dengan format:\n\n<deskripsi> <nominal>\n\nContoh: beli nasi goreng 15000"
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

    private fun parseExpense(text: String): Expense? {
        val lowerText = text.lowercase()

        val amount = extractAmount(lowerText) ?: return null

        val category = detectCategory(lowerText)

        return Expense(
            id = UUID.randomUUID().toString(),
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
}
