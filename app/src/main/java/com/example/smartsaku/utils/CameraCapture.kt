package com.example.smartsaku.utils

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import androidx.activity.compose.ManagedActivityResultLauncher
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class CameraCapture(private val context: Context) {

    fun createImageFile(): File {
        val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val imageFileName = "RECEIPT_$timeStamp"
        val storageDir = context.getExternalFilesDir("receipts")
        storageDir?.mkdirs()
        return File.createTempFile(imageFileName, ".jpg", storageDir)
    }

    fun createImageUri(imageFile: File): Uri {
        return FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            imageFile
        )
    }

    suspend fun loadBitmapFromUri(uri: Uri): Bitmap? = withContext(Dispatchers.IO) {
        try {
            val inputStream = context.contentResolver.openInputStream(uri)
            val bitmap = BitmapFactory.decodeStream(inputStream)
            inputStream?.close()

            if (bitmap == null) {
                return@withContext null
            }

            val scaledBitmap = scaleBitmapForProcessing(bitmap)

            // Recycle original bitmap if it's different from scaled bitmap
            if (scaledBitmap != bitmap) {
                bitmap.recycle()
            }

            scaledBitmap
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    private fun scaleBitmapForProcessing(bitmap: Bitmap): Bitmap {
        val maxWidth = 1024
        val maxHeight = 1024

        val width = bitmap.width
        val height = bitmap.height

        if (width <= maxWidth && height <= maxHeight) {
            return bitmap
        }

        val scaleWidth = maxWidth.toFloat() / width
        val scaleHeight = maxHeight.toFloat() / height
        val scale = minOf(scaleWidth, scaleHeight)

        val matrix = Matrix()
        matrix.postScale(scale, scale)

        return Bitmap.createBitmap(bitmap, 0, 0, width, height, matrix, true)
    }
}

@Composable
fun rememberCameraLauncher(
    onImageCaptured: (Uri) -> Unit,
    onError: (Exception) -> Unit
): Pair<ManagedActivityResultLauncher<Uri, Boolean>, () -> Unit> {
    val context = LocalContext.current
    val cameraCapture = remember { CameraCapture(context) }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success) {
            // Image captured successfully
        } else {
            onError(Exception("Failed to capture image"))
        }
    }

    val takePicture = remember {
        {
            try {
                val imageFile = cameraCapture.createImageFile()
                val imageUri = cameraCapture.createImageUri(imageFile)
                onImageCaptured(imageUri)
                launcher.launch(imageUri)
            } catch (e: Exception) {
                onError(e)
            }
        }
    }

    return Pair(launcher, takePicture)
}