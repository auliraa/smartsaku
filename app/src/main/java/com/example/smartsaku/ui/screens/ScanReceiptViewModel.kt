package com.example.smartsaku.ui.screens

import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.smartsaku.BuildConfig
import com.example.smartsaku.data.ai.OpenAIService
import com.example.smartsaku.data.ocr.MLKitOCRService
import com.example.smartsaku.data.repository.FirestoreExpenseRepository
import com.example.smartsaku.domain.model.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import kotlinx.coroutines.TimeoutCancellationException
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.UUID

data class ScanReceiptUiState(
    val isScanning: Boolean = false,
    val isProcessing: Boolean = false,
    val capturedImage: Bitmap? = null,
    val ocrResult: OCRResult? = null,
    val parsedReceipt: ParsedReceipt? = null,
    val editableExpense: Expense? = null,
    val error: String? = null,
    val isReviewMode: Boolean = false,
    val isSaving: Boolean = false,
    val expenseSaved: Boolean = false
)


class ScanReceiptViewModel : ViewModel() {

    private val aiService = if (BuildConfig.OPENAI_API_KEY.isNotBlank())
        OpenAIService(BuildConfig.OPENAI_API_KEY) else null
    private val ocrService = aiService?.let { MLKitOCRService(it) }
    private val expenseRepository = FirestoreExpenseRepository()

    private val _uiState = MutableStateFlow(ScanReceiptUiState())
    val uiState: StateFlow<ScanReceiptUiState> = _uiState.asStateFlow()

    fun startScanning() {
        _uiState.value = _uiState.value.copy(
            isScanning = true,
            error = null
        )
    }

    fun stopScanning() {
        _uiState.value = _uiState.value.copy(isScanning = false)
    }

    fun onImageCaptured(bitmap: Bitmap) {
        viewModelScope.launch {
            try {
                _uiState.value = _uiState.value.copy(
                    capturedImage = bitmap,
                    isScanning = false,
                    isProcessing = true,
                    error = null
                )

                processImage(bitmap)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isProcessing = false,
                    isScanning = false,
                    error = "Error processing image: ${e.message}"
                )
            }
        }
    }

    private suspend fun processImage(bitmap: Bitmap) {
        try {
            if (ocrService == null) {
                // Create a mock receipt for manual editing when OCR is unavailable
                createMockReceiptForEditing()
                return
            }

            // Add timeout to prevent hanging
            val ocrResult = withTimeout(30000L) { // 30 seconds timeout
                ocrService.recognizeText(bitmap)
            }

            ocrResult.fold(
                onSuccess = { ocr ->
                    _uiState.value = _uiState.value.copy(ocrResult = ocr)

                    parseReceiptWithAI(ocr)
                },
                onFailure = { error ->
                    // Fallback to mock receipt for manual editing
                    createMockReceiptForEditing()
                }
            )
        } catch (e: TimeoutCancellationException) {
            _uiState.value = _uiState.value.copy(
                isProcessing = false,
                error = "OCR processing timed out. Please try again."
            )
        } catch (e: Exception) {
            // Fallback to mock receipt for manual editing
            createMockReceiptForEditing()
        }
    }

    private fun createMockReceiptForEditing() {
        val editableExpense = Expense(
            id = UUID.randomUUID().toString(),
            userId = "", // Will be set by repository
            amount = 0.0, // User will need to enter this
            category = "Lainnya", // User can change this
            note = "Pengeluaran", // Default name when OCR fails
            createdAt = LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)
        )

        _uiState.value = _uiState.value.copy(
            editableExpense = editableExpense,
            isProcessing = false,
            isReviewMode = true
        )
    }

    private suspend fun parseReceiptWithAI(ocrResult: OCRResult) {
        try {
            val parseResult = ocrService?.parseReceipt(ocrResult)

            if (parseResult != null) {
                parseResult.fold(
                    onSuccess = { parsedReceipt ->
                        val editableExpense = Expense(
                            id = UUID.randomUUID().toString(),
                            userId = "", // Will be set by repository
                            amount = parsedReceipt.totalAmount,
                            category = parsedReceipt.category,
                            note = parsedReceipt.merchantName.ifEmpty { "Pengeluaran" },
                            createdAt = LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)
                        )

                        _uiState.value = _uiState.value.copy(
                            parsedReceipt = parsedReceipt,
                            editableExpense = editableExpense,
                            isProcessing = false,
                            isReviewMode = true
                        )
                    },
                    onFailure = { error ->
                        createMockReceiptForEditing()
                    }
                )
            } else {
                createMockReceiptForEditing()
            }
        } catch (e: Exception) {
            createMockReceiptForEditing()
        }
    }

    fun updateExpense(expense: Expense) {
        _uiState.value = _uiState.value.copy(editableExpense = expense)
    }

    fun saveExpense() {
        val expense = _uiState.value.editableExpense ?: return

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isSaving = true, error = null)

            try {
                val result = expenseRepository.createExpense(expense)

                result.fold(
                    onSuccess = { savedExpense ->
                        // Success - show success message
                        _uiState.value = _uiState.value.copy(
                            isSaving = false,
                            isReviewMode = false,
                            expenseSaved = true
                        )
                    },
                    onFailure = { error ->
                        _uiState.value = _uiState.value.copy(
                            isSaving = false,
                            error = "Failed to save expense: ${error.message}"
                        )
                    }
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isSaving = false,
                    error = "Error saving expense: ${e.message}"
                )
            }
        }
    }

    fun retakePhoto() {
        _uiState.value = _uiState.value.copy(
            capturedImage = null,
            ocrResult = null,
            parsedReceipt = null,
            editableExpense = null,
            isReviewMode = false,
            isScanning = true,
            error = null
        )
    }

    fun dismissError() {
        _uiState.value = _uiState.value.copy(error = null)
    }

    fun dismissSuccess() {
        _uiState.value = _uiState.value.copy(expenseSaved = false)
        clearState()
    }

    fun resetOcrResult() {
        _uiState.value = _uiState.value.copy(
            ocrResult = null,
            isProcessing = false,
            isScanning = false,
            capturedImage = null
        )
    }

    private fun clearState() {
        _uiState.value = ScanReceiptUiState()
    }

    override fun onCleared() {
        super.onCleared()
        ocrService?.close()
    }
}