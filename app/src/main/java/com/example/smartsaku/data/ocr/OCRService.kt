package com.example.smartsaku.data.ocr

import android.graphics.Bitmap
import kotlinx.coroutines.delay

class OCRService {

    suspend fun recognizeText(bitmap: Bitmap): Result<String> {
        return try {
            // Temporary placeholder - OCR disabled due to 16KB alignment issues
            delay(500) // Simulate processing time
            Result.success("OCR temporarily disabled")
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun close() {
        // No-op for now
    }
}