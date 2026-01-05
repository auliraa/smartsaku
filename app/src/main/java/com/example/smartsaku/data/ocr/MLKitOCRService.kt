package com.example.smartsaku.data.ocr

import android.graphics.Bitmap
import com.example.smartsaku.data.ai.AIService
import com.example.smartsaku.domain.model.*
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.tasks.await
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine

class MLKitOCRService(
    private val aiService: AIService
) : OCRService {

    private val textRecognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)

    override suspend fun recognizeText(bitmap: Bitmap): Result<OCRResult> {
        return try {
            // Validate bitmap
            if (bitmap.isRecycled) {
                return Result.failure(IllegalArgumentException("Bitmap is recycled"))
            }

            val image = InputImage.fromBitmap(bitmap, 0)
            val result = textRecognizer.process(image).await()

            val extractedText = result.text
            val confidence = if (result.textBlocks.isNotEmpty()) {
                // ML Kit doesn't provide confidence, so we estimate based on text length
                if (extractedText.length > 10) 0.8f else 0.5f
            } else {
                0.0f
            }

            val ocrResult = OCRResult(
                extractedText = extractedText,
                confidence = confidence
            )

            Result.success(ocrResult)
        } catch (e: Exception) {
            e.printStackTrace()
            Result.failure(e)
        }
    }

    override suspend fun parseReceipt(ocrResult: OCRResult): Result<ParsedReceipt> {
        return try {
            // Use AI service to parse the OCR text into structured data
            val receiptParsingResult = parseReceiptWithAI(ocrResult.extractedText)

            receiptParsingResult.fold(
                onSuccess = { parsedReceipt ->
                    Result.success(parsedReceipt.copy(
                        rawText = ocrResult.extractedText,
                        confidence = ocrResult.confidence
                    ))
                },
                onFailure = { error ->
                    Result.failure(error)
                }
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private suspend fun parseReceiptWithAI(text: String): Result<ParsedReceipt> {
        return try {
            // Parse the receipt text using AI to extract structured data
            val aiResult = aiService.parseExpense(text)

            aiResult.fold(
                onSuccess = { aiExpenseResult ->
                    if (aiExpenseResult != null) {
                        val parsedReceipt = ParsedReceipt(
                            merchantName = aiExpenseResult.expense.note.ifEmpty { extractMerchantName(text) },
                            totalAmount = aiExpenseResult.expense.amount,
                            date = extractDate(text),
                            category = aiExpenseResult.expense.category,
                            confidence = aiExpenseResult.confidence.toFloat(),
                            rawText = text
                        )
                        Result.success(parsedReceipt)
                    } else {
                        // If AI couldn't parse, create a basic receipt with extracted total
                        val extractedAmount = extractTotalAmount(text)
                        val parsedReceipt = ParsedReceipt(
                            merchantName = extractMerchantName(text),
                            totalAmount = extractedAmount,
                            date = extractDate(text),
                            category = "Lainnya",
                            confidence = 0.3f,
                            rawText = text
                        )
                        Result.success(parsedReceipt)
                    }
                },
                onFailure = { error ->
                    Result.failure(error)
                }
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun extractMerchantName(text: String): String {
        val lines = text.split("\n").filter { it.trim().isNotEmpty() }

        // Skip lines that look like system/header info
        val filteredLines = lines.filter { line ->
            val cleanLine = line.trim().uppercase()
            // Skip lines that contain common receipt header patterns
            !cleanLine.matches(Regex("""^\d+\s*POS\d*$""")) && // POS system info like "1 POS1"
            !cleanLine.matches(Regex("""^CHECK\s*NO\s*:.*""")) && // Check number
            !cleanLine.matches(Regex("""^\d{4,}\s*.*""")) && // Long numbers
            !cleanLine.contains("WWW.") && // Website URLs
            !cleanLine.contains("HTTP") && // URLs
            !cleanLine.matches(Regex("""^\(\d+\)$""")) && // Phone area codes in parentheses
            !cleanLine.matches(Regex("""^JL\..*""")) && // Indonesian street addresses starting with "JL."
            cleanLine.length >= 3 && // Must be at least 3 characters
            cleanLine.length <= 50 // Not too long
        }

        // Find the most likely merchant name (usually contains letters and possibly some symbols)
        val merchantCandidate = filteredLines.find { line ->
            val cleanLine = line.trim()
            // Look for lines that contain mostly letters and common business symbols
            cleanLine.matches(Regex(""".*[A-Za-z]{2,}.*""")) && // Contains at least 2 consecutive letters
            !cleanLine.matches(Regex("""^\d+\s.*""")) // Doesn't start with numbers
        }

        return merchantCandidate?.trim()?.take(50) ?:
               filteredLines.firstOrNull()?.trim()?.take(50) ?:
               "Toko"
    }

    private fun extractDate(text: String): String {
        // Simple date extraction - look for common date patterns
        val dateRegex = Regex("""\d{1,2}[-/]\d{1,2}[-/]\d{2,4}|\d{1,2}\s+(Jan|Feb|Mar|Apr|May|Jun|Jul|Aug|Sep|Oct|Nov|Dec)\s+\d{2,4}""")
        val match = dateRegex.find(text)
        return match?.value ?: ""
    }

    private fun extractTotalAmount(text: String): Double {
        // Look for common total patterns in Indonesian receipts
        val totalPatterns = listOf(
            Regex("""(?i)total\s*:?\s*(?:rp\.?\s*)?([0-9,]+(?:\.[0-9]{2})?)"""),
            Regex("""(?i)jumlah\s*:?\s*(?:rp\.?\s*)?([0-9,]+(?:\.[0-9]{2})?)"""),
            Regex("""(?i)(?:rp\.?\s*)?([0-9,]+(?:\.[0-9]{2})?)\s*(?:total|jumlah)"""),
            Regex("""(?:rp\.?\s*)?([0-9,]+(?:\.[0-9]{2})?)(?=\s*$)""") // Amount at end of line
        )

        for (pattern in totalPatterns) {
            val match = pattern.find(text)
            if (match != null) {
                val amountStr = match.groupValues[1].replace(",", "")
                try {
                    return amountStr.toDouble()
                } catch (e: NumberFormatException) {
                    continue
                }
            }
        }

        return 0.0
    }

    fun close() {
        textRecognizer.close()
    }
}