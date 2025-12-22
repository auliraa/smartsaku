package com.example.smartsaku.ui.components

import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.smartsaku.R
import com.example.smartsaku.utils.CameraCapture
import kotlinx.coroutines.launch

@Composable
fun ChatInput(
    onSendMessage: (String) -> Unit,
    onScanReceipt: () -> Unit = {},
    onImageSelected: (Bitmap) -> Unit = {},
    scannedText: String? = null,
    modifier: Modifier = Modifier
) {
    var messageText by remember { mutableStateOf("") }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val cameraCapture = remember { CameraCapture(context) }

    // Gallery launcher
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let {
            scope.launch {
                try {
                    val bitmap = cameraCapture.loadBitmapFromUri(it)
                    bitmap?.let { bmp ->
                        onImageSelected(bmp)
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
    }

    // Update text field when scanned text is received
    LaunchedEffect(scannedText) {
        scannedText?.let {
            messageText = it
        }
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = colorResource(R.color.surface_white)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            OutlinedTextField(
                value = messageText,
                onValueChange = { messageText = it },
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 8.dp),
                placeholder = {
                    Text(
                        "Ketik pengeluaran atau scan struk",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = colorResource(R.color.text_hint)
                        )
                    )
                },
                shape = RoundedCornerShape(20.dp),
                maxLines = 3,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = colorResource(R.color.primary_blue),
                    unfocusedBorderColor = colorResource(R.color.card_stroke),
                    focusedTextColor = colorResource(R.color.text_primary),
                    unfocusedTextColor = colorResource(R.color.text_primary),
                    cursorColor = colorResource(R.color.primary_blue)
                ),
                textStyle = MaterialTheme.typography.bodyLarge
            )

            // Gallery button
            Card(
                onClick = {
                    galleryLauncher.launch("image/*")
                },
                modifier = Modifier.padding(end = 8.dp),
                shape = CircleShape,
                colors = CardDefaults.cardColors(
                    containerColor = colorResource(R.color.accent_green)
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                IconButton(
                    onClick = {
                        galleryLauncher.launch("image/*")
                    },
                    modifier = Modifier.padding(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.PhotoLibrary,
                        contentDescription = "Select image from gallery",
                        tint = colorResource(R.color.text_on_primary)
                    )
                }
            }

            // Camera/Scan button
            Card(
                onClick = onScanReceipt,
                modifier = Modifier.padding(end = 8.dp),
                shape = CircleShape,
                colors = CardDefaults.cardColors(
                    containerColor = colorResource(R.color.primary_blue)
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                IconButton(
                    onClick = onScanReceipt,
                    modifier = Modifier.padding(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.CameraAlt,
                        contentDescription = "Scan receipt",
                        tint = colorResource(R.color.text_on_primary)
                    )
                }
            }

            // Send button
            Card(
                onClick = {
                    if (messageText.isNotBlank()) {
                        onSendMessage(messageText)
                        messageText = ""
                    }
                },
                shape = CircleShape,
                colors = CardDefaults.cardColors(
                    containerColor = if (messageText.isNotBlank()) {
                        colorResource(R.color.primary_blue)
                    } else {
                        colorResource(R.color.surface_light)
                    }
                ),
                elevation = CardDefaults.cardElevation(
                    defaultElevation = if (messageText.isNotBlank()) 6.dp else 2.dp
                )
            ) {
                IconButton(
                    onClick = {
                        if (messageText.isNotBlank()) {
                            onSendMessage(messageText)
                            messageText = ""
                        }
                    },
                    modifier = Modifier.padding(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = "Send message",
                        tint = if (messageText.isNotBlank()) {
                            colorResource(R.color.text_on_primary)
                        } else {
                            colorResource(R.color.text_hint)
                        }
                    )
                }
            }
        }
    }
}
