package com.example.nutriscan.ui.scan.ui_elements

import com.example.nutriscan.domain.models.MealType
import com.example.nutriscan.domain.models.Nutriments
import com.example.nutriscan.ui.scan.state_holder.ScanMode
import com.example.nutriscan.ui.scan.state_holder.ScanState

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.FlashOff
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.nutriscan.R
import com.example.nutriscan.ui.components.ScannerOverlay
import com.example.nutriscan.ui.theme.DarkScannerBg
import com.example.nutriscan.ui.theme.PrimaryGreen
import java.time.LocalDate
import java.util.concurrent.Executors

/**
 * Écran du scanner en direct utilisant CameraX et ML Kit :
 * - Mode Code-barres : détection instantanée de codes EAN/UPC avec ML Kit Barcode Scanning.
 * - Mode Tableau OCR : reconnaissance optique de caractères des tableaux nutritionnels avec ML Kit Text Recognition.
 */
@Composable
fun BarcodeScannerScreen(
    state: ScanState,
    onBarcodeDetected: (String) -> Unit,
    onNutritionOcrDetected: (Nutriments, String) -> Unit,
    onSetScanMode: (ScanMode) -> Unit,
    onToggleTorch: () -> Unit,
    onClearOcrResult: () -> Unit,
    onSaveOcrToDiary: (foodName: String, grams: Double, mealType: MealType, date: String, correctedNutriments: Nutriments?, onComplete: () -> Unit) -> Unit,
    onNavigateToMealScan: () -> Unit,
    onNavigateToSearch: () -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    onNavigateToScanHistory: () -> Unit = {}
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val currentOnBarcodeDetected by rememberUpdatedState(onBarcodeDetected)
    val currentOnNutritionOcrDetected by rememberUpdatedState(onNutritionOcrDetected)
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasCameraPermission = isGranted
    }

    LaunchedEffect(Unit) {
        if (!hasCameraPermission) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(DarkScannerBg)
    ) {
        if (hasCameraPermission) {
            var camera by remember { mutableStateOf<Camera?>(null) }
            val cameraExecutor = remember { Executors.newSingleThreadExecutor() }

            val barcodeAnalyzer = remember {
                BarcodeAnalyzer { barcode ->
                    currentOnBarcodeDetected(barcode)
                }
            }

            val ocrAnalyzer = remember {
                NutritionLabelOcrAnalyzer { nutriments, rawText ->
                    currentOnNutritionOcrDetected(nutriments, rawText)
                }
            }

            var activeImageAnalysis by remember { mutableStateOf<ImageAnalysis?>(null) }

            AndroidView(
                factory = { ctx ->
                    val previewView = PreviewView(ctx).apply {
                        scaleType = PreviewView.ScaleType.FILL_CENTER
                    }
                    val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
                    cameraProviderFuture.addListener({
                        val cameraProvider = cameraProviderFuture.get()

                        val preview = Preview.Builder().build().also {
                            it.setSurfaceProvider(previewView.surfaceProvider)
                        }

                        val imageAnalysis = ImageAnalysis.Builder()
                            .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                            .build()

                        val initialAnalyzer = if (state.scanMode == ScanMode.BARCODE) barcodeAnalyzer else ocrAnalyzer
                        imageAnalysis.setAnalyzer(cameraExecutor, initialAnalyzer)
                        activeImageAnalysis = imageAnalysis

                        val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA

                        try {
                            cameraProvider.unbindAll()
                            camera = cameraProvider.bindToLifecycle(
                                lifecycleOwner,
                                cameraSelector,
                                preview,
                                imageAnalysis
                            )
                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
                    }, ContextCompat.getMainExecutor(ctx))

                    previewView
                },
                modifier = Modifier.fillMaxSize()
            )

            // Changement dynamique de l'analyseur en fonction du mode de scan sélectionné
            LaunchedEffect(state.scanMode) {
                activeImageAnalysis?.let { analysis ->
                    if (state.scanMode == ScanMode.BARCODE) {
                        barcodeAnalyzer.resumeScanning()
                        ocrAnalyzer.pauseScanning()
                        analysis.setAnalyzer(cameraExecutor, barcodeAnalyzer)
                    } else {
                        ocrAnalyzer.resumeScanning()
                        barcodeAnalyzer.pauseScanning()
                        analysis.setAnalyzer(cameraExecutor, ocrAnalyzer)
                    }
                }
            }

            // Gestion de la lampe torche
            LaunchedEffect(state.isTorchEnabled) {
                camera?.cameraControl?.enableTorch(state.isTorchEnabled)
            }

            DisposableEffect(Unit) {
                onDispose {
                    cameraExecutor.shutdown()
                }
            }

            // Viseur et instruction contextuelle selon le mode
            val instruction = if (state.scanMode == ScanMode.BARCODE) {
                stringResource(R.string.align_barcode)
            } else {
                stringResource(R.string.frame_nutrition_table)
            }
            val ocrAddedText = stringResource(R.string.ocr_added_toast)

            ScannerOverlay(
                instructionText = instruction,
                modifier = Modifier.fillMaxSize()
            )

            // Barre supérieure : retour et torche
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 44.dp, start = 16.dp, end = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onNavigateBack,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.5f))
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.back),
                        tint = Color.White
                    )
                }

                Text(
                    text = if (state.scanMode == ScanMode.BARCODE) {
                        stringResource(R.string.scan_barcode_title)
                    } else {
                        stringResource(R.string.scan_ocr_title)
                    },
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = Color.White
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    IconButton(
                        onClick = onNavigateToScanHistory,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.5f))
                    ) {
                        Icon(
                            imageVector = Icons.Default.History,
                            contentDescription = stringResource(R.string.scanned_products_title),
                            tint = Color.White
                        )
                    }

                    IconButton(
                        onClick = onToggleTorch,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(
                                if (state.isTorchEnabled) PrimaryGreen else Color.Black.copy(alpha = 0.5f)
                            )
                    ) {
                        Icon(
                            imageVector = if (state.isTorchEnabled) Icons.Default.FlashOn else Icons.Default.FlashOff,
                            contentDescription = null,
                            tint = Color.White
                        )
                    }
                }
            }

            // Sélecteur de mode : Code-barres vs Tableau OCR (puces centrées sous la barre)
            Row(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 100.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color.Black.copy(alpha = 0.6f))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    onClick = { onSetScanMode(ScanMode.BARCODE) },
                    shape = RoundedCornerShape(16.dp),
                    color = if (state.scanMode == ScanMode.BARCODE) PrimaryGreen else Color.Transparent
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.QrCodeScanner,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.mode_barcode),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White
                        )
                    }
                }

                Surface(
                    onClick = { onSetScanMode(ScanMode.NUTRITION_OCR) },
                    shape = RoundedCornerShape(16.dp),
                    color = if (state.scanMode == ScanMode.NUTRITION_OCR) PrimaryGreen else Color.Transparent
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Description,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.mode_ocr),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White
                        )
                    }
                }
            }

            // Actions inférieures rapides (Photo plat IA & Recherche manuelle)
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 24.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    onClick = onNavigateToMealScan,
                    shape = RoundedCornerShape(16.dp),
                    color = Color.Black.copy(alpha = 0.65f),
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        modifier = Modifier.padding(vertical = 12.dp, horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.CameraAlt,
                            contentDescription = null,
                            tint = PrimaryGreen,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.meal_photo),
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = Color.White
                        )
                    }
                }

                Spacer(modifier = Modifier.width(16.dp))

                Surface(
                    onClick = onNavigateToSearch,
                    shape = RoundedCornerShape(16.dp),
                    color = Color.Black.copy(alpha = 0.65f),
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        modifier = Modifier.padding(vertical = 12.dp, horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.search),
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = Color.White
                        )
                    }
                }
            }

            // Boîte de dialogue résultat OCR lorsque des valeurs nutritionnelles sont détectées
            state.ocrNutriments?.let { nutriments ->
                NutritionOcrResultDialog(
                    nutriments = nutriments,
                    onDismiss = {
                        onClearOcrResult()
                        ocrAnalyzer.resumeScanning()
                    },
                    onSaveToDiary = { name, grams, mealType, correctedNutriments ->
                        val today = LocalDate.now().toString()
                        onSaveOcrToDiary(
                            name,
                            grams,
                            mealType,
                            today,
                            correctedNutriments
                        ) {
                            ocrAnalyzer.resumeScanning()
                            scope.launch {
                                snackbarHostState.showSnackbar(ocrAddedText)
                            }
                        }
                    }
                )
            }
        } else {
            // État permission caméra non accordée
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Default.QrCodeScanner,
                    contentDescription = null,
                    tint = PrimaryGreen,
                    modifier = Modifier.size(72.dp)
                )
                Spacer(modifier = Modifier.height(20.dp))
                Text(
                    text = stringResource(R.string.camera_required),
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = stringResource(R.string.camera_rationale),
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.7f),
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(24.dp))
                Button(
                    onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen)
                ) {
                    Text(stringResource(R.string.allow_camera))
                }
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 84.dp, start = 16.dp, end = 16.dp)
        )
    }
}
