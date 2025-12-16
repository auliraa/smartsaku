package com.example.smartsaku.ui.screens

import android.Manifest
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.Image
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.height
import androidx.compose.ui.res.painterResource
import com.example.smartsaku.R
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.smartsaku.ui.components.ChatBubble
import com.example.smartsaku.ui.components.ChatInput
import com.example.smartsaku.utils.CameraCapture
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: ChatViewModel = viewModel()
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val messages by viewModel.messages.collectAsState()
    val isTyping by viewModel.isTyping.collectAsState()
    val scannedText by viewModel.scannedText.collectAsState()
    val isProcessingOCR by viewModel.isProcessingOCR.collectAsState()
    val listState = rememberLazyListState()

    var currentImageUri by remember { mutableStateOf<Uri?>(null) }
    // Temporarily disabled camera functionality
    // val cameraCapture = remember { CameraCapture(context) }

    // Camera permission launcher - temporarily disabled
    /*val cameraPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            // Permission granted, take photo
            try {
                val imageFile = cameraCapture.createImageFile()
                val imageUri = cameraCapture.createImageUri(imageFile)
                currentImageUri = imageUri
            } catch (e: Exception) {
                scope.launch {
                    snackbarHostState.showSnackbar("Gagal membuka kamera: ${e.message}")
                }
            }
        } else {
            scope.launch {
                snackbarHostState.showSnackbar("Izin kamera diperlukan untuk scan struk")
            }
        }
    }*/

    // Camera launcher - temporarily disabled
    /*val cameraLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { success ->
        if (success && currentImageUri != null) {
            scope.launch {
                val bitmap = cameraCapture.loadBitmapFromUri(currentImageUri!!)
                if (bitmap != null) {
                    viewModel.processReceiptImage(bitmap)
                } else {
                    snackbarHostState.showSnackbar("Gagal memproses gambar")
                }
            }
        } else {
            scope.launch {
                snackbarHostState.showSnackbar("Gagal mengambil foto")
            }
        }
    }*/

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    /*LaunchedEffect(currentImageUri) {
        currentImageUri?.let { uri ->
            cameraLauncher.launch(uri)
        }
    }*/

    Scaffold(
        topBar = {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = colorResource(R.color.surface_white)
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                TopAppBar(
                    title = {
                        Column(
                            modifier = Modifier.padding(vertical = 8.dp)
                        ) {
                            val isDarkMode = isSystemInDarkTheme()
                            val logo = if (isDarkMode) {
                                R.drawable.logo_dark
                            } else {
                                R.drawable.logo_light
                            }

                            Image(
                                painter = painterResource(id = logo),
                                contentDescription = "Smart Saku Logo",
                                modifier = Modifier.height(48.dp),
                            )
                            Text(
                                text = when {
                                    isProcessingOCR -> "Memproses gambar..."
                                    isTyping -> "Mengetik..."
                                    else -> "Asisten Keuangan AI"
                                },
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    color = colorResource(R.color.text_secondary)
                                )
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = colorResource(R.color.surface_white)
                    )
                )
            }
        },
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState)
        },
        containerColor = colorResource(R.color.background_light)
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                state = listState
            ) {
                items(messages) { message ->
                    ChatBubble(message = message)
                }

                if (isTyping || isProcessingOCR) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.padding(start = 16.dp),
                                color = colorResource(R.color.primary_blue)
                            )
                        }
                    }
                }
            }

            ChatInput(
                onSendMessage = { message ->
                    viewModel.sendMessage(message)
                    viewModel.clearScannedText()
                },
                onScanReceipt = {
                    // Camera temporarily disabled
                    scope.launch {
                        snackbarHostState.showSnackbar("Fitur kamera sementara dinonaktifkan")
                    }
                },
                scannedText = scannedText
            )
        }
    }
}
