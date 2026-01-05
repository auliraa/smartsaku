package com.example.smartsaku.ui.screens

import android.graphics.Bitmap
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.BorderStroke
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.draw.clip
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import kotlinx.coroutines.launch
import com.example.smartsaku.R
import com.example.smartsaku.domain.model.Expense
import com.example.smartsaku.domain.model.ParsedReceipt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScanReceiptScreen(
    onBack: () -> Unit,
    onExpenseSaved: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ScanReceiptViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    // Handle successful save
    LaunchedEffect(uiState.expenseSaved) {
        if (uiState.expenseSaved) {
            snackbarHostState.showSnackbar(
                message = "Pengeluaran berhasil disimpan!",
                duration = SnackbarDuration.Short
            )
            viewModel.dismissSuccess()
            onExpenseSaved()
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        containerColor = colorResource(R.color.background_light)
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
        // Top bar
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = colorResource(R.color.background_light),
            shadowElevation = 2.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Back",
                        tint = colorResource(R.color.text_primary)
                    )
                }

                Text(
                    text = "Scan Struk",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = colorResource(R.color.text_primary)
                )

                Spacer(modifier = Modifier.width(48.dp)) // Balance the back button
            }
        }

        // Main content
        when {
            uiState.isScanning -> {
                CameraPreview(
                    onImageCaptured = viewModel::onImageCaptured,
                    modifier = Modifier.fillMaxSize()
                )
            }

            uiState.isProcessing -> {
                ProcessingScreen(
                    capturedImage = uiState.capturedImage,
                    modifier = Modifier.fillMaxSize()
                )
            }

            uiState.isReviewMode && uiState.editableExpense != null -> {
                ReviewScreen(
                    expense = uiState.editableExpense!!,
                    parsedReceipt = uiState.parsedReceipt,
                    capturedImage = uiState.capturedImage,
                    onExpenseUpdate = viewModel::updateExpense,
                    onSave = viewModel::saveExpense,
                    onRetakePhoto = viewModel::retakePhoto,
                    isSaving = uiState.isSaving,
                    modifier = Modifier.fillMaxSize()
                )
            }

            else -> {
                WelcomeScreen(
                    onStartScanning = viewModel::startScanning,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        }

        // Error handling
        uiState.error?.let { error ->
            LaunchedEffect(error) {
                snackbarHostState.showSnackbar(error)
                viewModel.dismissError()
            }
        }
    }
}

@Composable
private fun CameraPreview(
    onImageCaptured: (Bitmap) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val scope = rememberCoroutineScope()
    val cameraCapture = remember { com.example.smartsaku.utils.CameraCapture(context) }
    var currentImageUri by remember { mutableStateOf<android.net.Uri?>(null) }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.TakePicture()
    ) { success ->
        if (success && currentImageUri != null) {
            scope.launch {
                try {
                    val bitmap = cameraCapture.loadBitmapFromUri(currentImageUri!!)
                    if (bitmap != null) {
                        onImageCaptured(bitmap)
                    } else {
                        // Handle case where bitmap loading failed
                        println("Failed to load bitmap from URI")
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                    // Handle error gracefully - could show error message
                }
            }
        }
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let {
            scope.launch {
                try {
                    val bitmap = cameraCapture.loadBitmapFromUri(it)
                    if (bitmap != null) {
                        onImageCaptured(bitmap)
                    } else {
                        println("Failed to load bitmap from gallery URI")
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            try {
                val imageFile = cameraCapture.createImageFile()
                val imageUri = cameraCapture.createImageUri(imageFile)
                currentImageUri = imageUri
                cameraLauncher.launch(imageUri)
            } catch (e: Exception) {
                // Handle error
            }
        }
    }

    Box(
        modifier = modifier.background(Color.Black)
    ) {
        // Gallery upload button in top right corner
        IconButton(
            onClick = {
                galleryLauncher.launch("image/*")
            },
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(16.dp)
                .background(
                    Color.Black.copy(alpha = 0.5f),
                    shape = androidx.compose.foundation.shape.CircleShape
                )
                .size(48.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Image,
                contentDescription = "Upload from Gallery",
                tint = Color.White,
                modifier = Modifier.size(24.dp)
            )
        }

        // Main camera content
        Column(
            modifier = Modifier.align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Posisikan struk dalam frame",
                style = MaterialTheme.typography.titleMedium,
                color = Color.White
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "atau pilih gambar dari galeri",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.7f)
            )

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = {
                    cameraPermissionLauncher.launch(android.Manifest.permission.CAMERA)
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = colorResource(R.color.primary_blue)
                )
            ) {
                Icon(
                    imageVector = Icons.Default.Camera,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                    tint = Color.White
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Ambil Foto",
                    color = Color.White
                )
            }
        }
    }
}


@Composable
private fun ProcessingScreen(
    capturedImage: Bitmap?,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        capturedImage?.let { bitmap ->
            Image(
                bitmap = bitmap.asImageBitmap(),
                contentDescription = "Captured Receipt",
                modifier = Modifier
                    .size(200.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .border(2.dp, colorResource(R.color.primary_blue), RoundedCornerShape(12.dp))
            )

            Spacer(modifier = Modifier.height(32.dp))
        }

        CircularProgressIndicator(
            color = colorResource(R.color.primary_blue),
            modifier = Modifier.size(48.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Memproses struk...",
            style = MaterialTheme.typography.titleMedium,
            color = colorResource(R.color.text_primary)
        )

        Text(
            text = "Mengenali teks dan menganalisis data",
            style = MaterialTheme.typography.bodyMedium,
            color = colorResource(R.color.text_secondary),
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun WelcomeScreen(
    onStartScanning: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    val context = androidx.compose.ui.platform.LocalContext.current
    val cameraCapture = remember { com.example.smartsaku.utils.CameraCapture(context) }
    val viewModel: ScanReceiptViewModel = viewModel()

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let {
            scope.launch {
                try {
                    val bitmap = cameraCapture.loadBitmapFromUri(it)
                    if (bitmap != null) {
                        viewModel.onImageCaptured(bitmap)
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
    }
    Column(
        modifier = modifier.padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.Receipt,
            contentDescription = "Receipt",
            modifier = Modifier.size(120.dp),
            tint = colorResource(R.color.primary_blue)
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Scan Struk Belanja",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = colorResource(R.color.text_primary),
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Ambil foto struk atau upload dari galeri, lalu biarkan AI menganalisis pengeluaran secara otomatis",
            style = MaterialTheme.typography.bodyLarge,
            color = colorResource(R.color.text_secondary),
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 32.dp)
        )

        Spacer(modifier = Modifier.height(48.dp))

        // Primary option: Take photo with camera
        Button(
            onClick = onStartScanning,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = colorResource(R.color.primary_blue),
                contentColor = colorResource(R.color.text_on_primary)
            )
        ) {
            Icon(
                imageVector = Icons.Default.Camera,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
                tint = colorResource(R.color.text_on_primary)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Ambil Foto Struk",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Medium,
                color = colorResource(R.color.text_on_primary)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Secondary option: Upload from gallery
        OutlinedButton(
            onClick = {
                galleryLauncher.launch("image/*")
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = colorResource(R.color.primary_blue)
            ),
            border = BorderStroke(1.dp, colorResource(R.color.primary_blue))
        ) {
            Icon(
                imageVector = Icons.Default.Image,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
                tint = colorResource(R.color.primary_blue)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Upload dari Galeri",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Medium,
                color = colorResource(R.color.primary_blue)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Helper text
        Text(
            text = "💡 Tip: Pastikan struk terlihat jelas dan tidak terpotong",
            style = MaterialTheme.typography.bodySmall,
            color = colorResource(R.color.text_secondary),
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 16.dp)
        )
    }
}

// Include ReviewScreen directly in this file since it's a private component
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ReviewScreen(
    expense: Expense,
    parsedReceipt: ParsedReceipt?,
    capturedImage: Bitmap?,
    onExpenseUpdate: (Expense) -> Unit,
    onSave: () -> Unit,
    onRetakePhoto: () -> Unit,
    isSaving: Boolean,
    modifier: Modifier = Modifier
) {
    var editedExpense by remember { mutableStateOf(expense) }
    var showCategoryDialog by remember { mutableStateOf(false) }

    val categories = listOf(
        "Makanan & Minuman",
        "Transportasi",
        "Belanja",
        "Hiburan",
        "Tagihan",
        "Kesehatan",
        "Pendidikan",
        "Tabungan",
        "Lainnya"
    )

    LaunchedEffect(editedExpense) {
        onExpenseUpdate(editedExpense)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp)
    ) {
        Text(
            text = "Review & Edit",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold,
            color = colorResource(R.color.text_primary)
        )

        Spacer(modifier = Modifier.height(16.dp))
        OutlinedTextField(
            value = editedExpense.note,
            onValueChange = { newNote ->
                editedExpense = editedExpense.copy(note = newNote)
            },
            label = { Text("Nama Pengeluaran") },
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = editedExpense.amount.toString(),
            onValueChange = { newValue ->
                newValue.toDoubleOrNull()?.let { amount ->
                    editedExpense = editedExpense.copy(amount = amount)
                }
            },
            label = { Text("Jumlah (Rp)") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = editedExpense.category,
            onValueChange = { },
            label = { Text("Kategori") },
            modifier = Modifier.fillMaxWidth(),
            readOnly = true,
            trailingIcon = {
                IconButton(onClick = { showCategoryDialog = true }) {
                    Icon(
                        imageVector = Icons.Default.ArrowDropDown,
                        contentDescription = "Select Category"
                    )
                }
            }
        )

        Spacer(modifier = Modifier.height(32.dp))



        // Action buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedButton(
                onClick = onRetakePhoto,
                modifier = Modifier.weight(1f)
            ) {
                Text("Ulang")
            }

            Button(
                onClick = onSave,
                modifier = Modifier.weight(2f),
                enabled = !isSaving,
                colors = ButtonDefaults.buttonColors(
                    containerColor = colorResource(R.color.primary_blue)
                )
            ) {
                if (isSaving) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Menyimpan...")
                } else {
                    Text("Simpan")
                }
            }
        }
    }

    // Simple category cycling for now
    if (showCategoryDialog) {
        val currentIndex = categories.indexOf(editedExpense.category)
        val nextIndex = (currentIndex + 1) % categories.size
        editedExpense = editedExpense.copy(category = categories[nextIndex])
        showCategoryDialog = false
    }
}