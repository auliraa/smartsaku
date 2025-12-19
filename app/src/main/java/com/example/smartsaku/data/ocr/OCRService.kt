package com.example.smartsaku.data.ocr

import android.graphics.Bitmap
import com.example.smartsaku.domain.model.OCRResult
import com.example.smartsaku.domain.model.ParsedReceipt

interface OCRService {
    suspend fun recognizeText(bitmap: Bitmap): Result<OCRResult>
    suspend fun parseReceipt(ocrResult: OCRResult): Result<ParsedReceipt>
}