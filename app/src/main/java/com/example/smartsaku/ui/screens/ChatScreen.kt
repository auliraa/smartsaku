package com.example.smartsaku.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.Image
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.platform.LocalContext
import com.example.smartsaku.R
import com.example.smartsaku.domain.model.Message
import com.example.smartsaku.utils.CameraCapture
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(
    onMenuClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ChatViewModel = viewModel(),
    scanReceiptViewModel: ScanReceiptViewModel = viewModel()
) {
    var showInfoDialog by remember { mutableStateOf(false) }
    var messageText by remember { mutableStateOf("") }
    var isProcessingOCR by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val cameraCapture = remember { CameraCapture(context) }

    val messages by viewModel.messages.collectAsState()
    val isTyping by viewModel.isTyping.collectAsState()
    val scanReceiptState by scanReceiptViewModel.uiState.collectAsState()
    val listState = rememberLazyListState()

    // Gallery launcher
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let {
            scope.launch {
                try {
                    isProcessingOCR = true
                    val bitmap = cameraCapture.loadBitmapFromUri(it)
                    bitmap?.let { bmp ->
                        // Process the image through OCR
                        scanReceiptViewModel.onImageCaptured(bmp)
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                    isProcessingOCR = false
                }
            }
        }
    }

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    // Handle OCR completion and populate input field
    LaunchedEffect(scanReceiptState.ocrResult) {
        scanReceiptState.ocrResult?.let { ocrResult ->
            if (ocrResult.extractedText.isNotBlank()) {
                messageText = ocrResult.extractedText
                isProcessingOCR = false
                // Reset the OCR state after using the result
                scanReceiptViewModel.resetOcrResult()
            }
        }
    }

    // Handle OCR processing state
    LaunchedEffect(scanReceiptState.isProcessing) {
        if (!scanReceiptState.isProcessing && isProcessingOCR) {
            isProcessingOCR = false
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colorResource(R.color.background_light))
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = colorResource(R.color.background_100),
            shadowElevation = 2.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onMenuClick) {
                    Icon(
                        imageVector = Icons.Default.Menu,
                        contentDescription = "Menu",
                        tint = colorResource(R.color.text_primary)
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Column(modifier = Modifier.weight(1f)) {
                    val isDarkMode = isSystemInDarkTheme()
                    val logo = if (isDarkMode) {
                        R.drawable.logo_light
                    } else {
                        R.drawable.logo_dark
                    }

                    Image(
                        painter = painterResource(id = logo),
                        contentDescription = "Smartsaku Logo",
                        modifier = Modifier.height(36.dp)
                    )
                    Text(
                        text = "Hari ini",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = colorResource(R.color.text_secondary),
                        )
                    )
                }

                IconButton(onClick = { showInfoDialog = true }) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = "Info",
                        tint = colorResource(R.color.text_secondary)
                    )
                }
            }
        }

        // Messages
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(vertical = 16.dp),
            state = listState
        ) {
            items(messages) { message ->
                ChatMessageItem(message = message)
            }

            if (isTyping) {
                item {
                    TypingIndicator()
                }
            }
        }

        // Message Input
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = colorResource(R.color.surface_white),
            shadowElevation = 8.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                IconButton(
                    onClick = {
                        galleryLauncher.launch("image/*")
                    },
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Select image from gallery",
                        tint = colorResource(R.color.primary_blue)
                    )
                }

                OutlinedTextField(
                    value = messageText,
                    onValueChange = { messageText = it },
                    placeholder = {
                        Text(
                            text = if (isProcessingOCR || scanReceiptState.isProcessing) {
                                "Memproses gambar struk..."
                            } else {
                                "Ketik pengeluaran Anda..."
                            },
                            color = colorResource(R.color.text_secondary)
                        )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 8.dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color.Transparent,
                        unfocusedBorderColor = Color.Transparent,
                        focusedContainerColor = colorResource(R.color.background_light),
                        unfocusedContainerColor = colorResource(R.color.background_light)
                    )
                )

                IconButton(
                    onClick = {
                        if (messageText.isNotBlank()) {
                            viewModel.sendMessage(messageText)
                            messageText = ""
                        }
                    },
                    modifier = Modifier.size(40.dp),
                    enabled = messageText.isNotBlank()
                ) {
                    Icon(
                        imageVector = Icons.Default.Send,
                        contentDescription = "Send",
                        tint = if (messageText.isNotBlank())
                            colorResource(R.color.primary_blue)
                        else
                            colorResource(R.color.text_secondary)
                    )
                }
            }
        }
    }

    // Info Dialog
    if (showInfoDialog) {
        AlertDialog(
            onDismissRequest = { showInfoDialog = false },
            title = {
                Text(
                    text = "Tentang Smart Saku",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.SemiBold
                    )
                )
            },
            text = {
                Text(
                    text = "Anda sedang mengobrol dengan asisten AI Smartsaku yang akan membantu menganalisis dan mengkategorikan pengeluaran Anda secara otomatis",
                    style = MaterialTheme.typography.bodyMedium,
                    lineHeight = 20.sp
                )
            },
            confirmButton = {
                TextButton(
                    onClick = { showInfoDialog = false }
                ) {
                    Text(
                        text = "Mengerti",
                        color = colorResource(R.color.primary_blue)
                    )
                }
            },
            containerColor = colorResource(R.color.surface_white),
            shape = RoundedCornerShape(16.dp)
        )
    }
}

@Composable
fun ChatMessageItem(
    message: Message,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = if (message.isFromUser) Arrangement.End else Arrangement.Start
    ) {
        if (!message.isFromUser) {
            Spacer(modifier = Modifier.width(40.dp))
        }

        Column(
            modifier = Modifier.widthIn(max = 280.dp),
            horizontalAlignment = if (message.isFromUser) Alignment.End else Alignment.Start
        ) {
            MessageBubble(
                content = message.text,
                isFromUser = message.isFromUser
            )

            Text(
                text = formatTimestamp(message.timestamp),
                style = MaterialTheme.typography.bodySmall.copy(
                    color = colorResource(R.color.text_secondary),
                    fontSize = 11.sp
                ),
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
            )
        }

        if (message.isFromUser) {
            Spacer(modifier = Modifier.width(40.dp))
        }
    }
}

@Composable
fun MessageBubble(
    content: String,
    isFromUser: Boolean,
    modifier: Modifier = Modifier
) {
    val backgroundColor = if (isFromUser) {
        colorResource(R.color.primary_blue)
    } else {
        colorResource(R.color.background_50)
    }

    val textColor = if (isFromUser) {
        colorResource(R.color.text_on_primary)
    } else {
        colorResource(R.color.text_primary)
    }

    Card(
        modifier = modifier,
        shape = RoundedCornerShape(
            topStart = 16.dp,
            topEnd = 16.dp,
            bottomStart = if (isFromUser) 16.dp else 4.dp,
            bottomEnd = if (isFromUser) 4.dp else 16.dp
        ),
        colors = CardDefaults.cardColors(containerColor = backgroundColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Text(
            text = content,
            style = MaterialTheme.typography.bodyMedium.copy(
                color = textColor
            ),
            modifier = Modifier.padding(12.dp)
        )
    }
}

@Composable
fun TypingIndicator(
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Start
    ) {
        Spacer(modifier = Modifier.width(40.dp))

        Card(
            modifier = Modifier.widthIn(max = 100.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = colorResource(R.color.card_background)),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(3) { index ->
                    val animatedAlpha by rememberInfiniteTransition(label = "typing").animateFloat(
                        initialValue = 0.3f,
                        targetValue = 1f,
                        animationSpec = infiniteRepeatable(
                            animation = tween(600, delayMillis = index * 200),
                            repeatMode = RepeatMode.Reverse
                        ),
                        label = "dot_alpha"
                    )

                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .background(
                                color = colorResource(R.color.text_secondary).copy(alpha = animatedAlpha),
                                shape = RoundedCornerShape(3.dp)
                            )
                    )
                }
            }
        }
    }
}

private fun formatTimestamp(timestamp: Long): String {
    val sdf = SimpleDateFormat("HH:mm", Locale.getDefault())
    return sdf.format(Date(timestamp))
}