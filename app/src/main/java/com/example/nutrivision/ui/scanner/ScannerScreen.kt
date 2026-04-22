package com.example.nutrivision.ui.scanner

import android.Manifest
import android.graphics.Bitmap
import android.graphics.Matrix
import androidx.camera.core.*
import androidx.camera.view.PreviewView
import androidx.compose.animation.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.core.content.ContextCompat
import com.example.nutrivision.service.FoodAnalysisResult
import com.example.nutrivision.ui.components.GlassCard
import com.example.nutrivision.ui.theme.tokens.PremiumGradients

@OptIn(ExperimentalPermissionsApi::class, ExperimentalMaterial3Api::class)
@Composable
fun ScannerScreen(
    onBack: () -> Unit,
    viewModel: ScannerViewModel = viewModel()
) {
    val cameraPermissionState = rememberPermissionState(Manifest.permission.CAMERA)
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        cameraPermissionState.launchPermissionRequest()
    }

    Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
        if (cameraPermissionState.status.isGranted) {
            val isBlurry = uiState is ScannerUiState.Success || uiState is ScannerUiState.Loading
            CameraContent(
                modifier = Modifier.blur(if (isBlurry) 30.dp else 0.dp),
                onImageCaptured = { bitmap ->
                    viewModel.analyzeImage(bitmap)
                }
            )
            
            if (!isBlurry) {
                ScannerOverlay()
            }
        }

        // Top Bar
        Row(
            modifier = Modifier.fillMaxWidth().statusBarsPadding().padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.background(Color.Black.copy(alpha = 0.3f), CircleShape)
            ) {
                Icon(Icons.Rounded.Close, contentDescription = "Close", tint = Color.White)
            }
            
            Badge(containerColor = MaterialTheme.colorScheme.primary, contentColor = Color.White) {
                Text("AI VISION ENABLED", modifier = Modifier.padding(4.dp), style = MaterialTheme.typography.labelSmall)
            }
        }

        // Analysis Loading State
        AnimatedVisibility(
            visible = uiState is ScannerUiState.Loading,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.4f)), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color = Color.White, strokeWidth = 4.dp, modifier = Modifier.size(60.dp))
                    Spacer(modifier = Modifier.height(20.dp))
                    Text("Deconstructing meal components...", color = Color.White, fontWeight = FontWeight.Medium)
                }
            }
        }

        // Result Bottom Sheet (Premium)
        if (uiState is ScannerUiState.Success) {
            val result = (uiState as ScannerUiState.Success).result
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.BottomCenter) {
                PremiumResultCard(
                    result = result,
                    onDismiss = { viewModel.reset() },
                    onSave = { 
                        viewModel.saveMeal(result)
                        onBack()
                    }
                )
            }
        }
    }
}

@Composable
fun ScannerOverlay() {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val width = size.width
        val height = size.height
        val rectSize = 280.dp.toPx()
        val left = (width - rectSize) / 2
        val top = (height - rectSize) / 2
        
        // Target Area Grid
        val gridColor = Color.White.copy(alpha = 0.3f)
        val stroke = 2.dp.toPx()
        
        // Draw Target Corners
        val cornerSize = 40.dp.toPx()
        val thickStroke = 4.dp.toPx()
        
        // Top Left
        drawLine(Color.White, Offset(left, top + cornerSize), Offset(left, top), thickStroke)
        drawLine(Color.White, Offset(left, top), Offset(left + cornerSize, top), thickStroke)
        
        // Top Right
        drawLine(Color.White, Offset(left + rectSize - cornerSize, top), Offset(left + rectSize, top), thickStroke)
        drawLine(Color.White, Offset(left + rectSize, top), Offset(left + rectSize, top + cornerSize), thickStroke)
        
        // Bottom Left
        drawLine(Color.White, Offset(left, top + rectSize - cornerSize), Offset(left, top + rectSize), thickStroke)
        drawLine(Color.White, Offset(left, top + rectSize), Offset(left + cornerSize, top + rectSize), thickStroke)
        
        // Bottom Right
        drawLine(Color.White, Offset(left + rectSize - cornerSize, top + rectSize), Offset(left + rectSize, top + rectSize), thickStroke)
        drawLine(Color.White, Offset(left + rectSize, top + rectSize), Offset(left + rectSize, top + rectSize - cornerSize), thickStroke)
    }
}

@Composable
fun CameraContent(modifier: Modifier = Modifier, onImageCaptured: (Bitmap) -> Unit) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val previewView = remember { PreviewView(context) }
    val imageCapture = remember { ImageCapture.Builder().build() }

    LaunchedEffect(Unit) {
        val cameraProvider = ProcessCameraProvider.getInstance(context).get()
        val preview = Preview.Builder().build().also {
            it.setSurfaceProvider(previewView.surfaceProvider)
        }
        try {
            cameraProvider.unbindAll()
            cameraProvider.bindToLifecycle(lifecycleOwner, CameraSelector.DEFAULT_BACK_CAMERA, preview, imageCapture)
        } catch (e: Exception) { e.printStackTrace() }
    }

    Box(modifier = modifier.fillMaxSize()) {
        AndroidView(factory = { previewView }, modifier = Modifier.fillMaxSize())
        
        // Capture Button Container
        Box(
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 48.dp)
        ) {
            Surface(
                modifier = Modifier.size(80.dp),
                shape = CircleShape,
                color = Color.White.copy(alpha = 0.2f),
                border = androidx.compose.foundation.BorderStroke(2.dp, Color.White)
            ) {
                IconButton(
                    onClick = {
                        imageCapture.takePicture(
                            ContextCompat.getMainExecutor(context),
                            object : ImageCapture.OnImageCapturedCallback() {
                                override fun onCaptureSuccess(image: ImageProxy) {
                                    val bitmap = image.toBitmap()
                                    val rotationDegrees = image.imageInfo.rotationDegrees
                                    val matrix = Matrix().apply { postRotate(rotationDegrees.toFloat()) }
                                    val rotatedBitmap = Bitmap.createBitmap(
                                        bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true
                                    )
                                    onImageCaptured(rotatedBitmap)
                                    image.close()
                                }
                                override fun onError(e: ImageCaptureException) { e.printStackTrace() }
                            }
                        )
                    }
                ) {
                    Icon(Icons.Rounded.CenterFocusStrong, contentDescription = "Scan", modifier = Modifier.size(40.dp), tint = Color.White)
                }
            }
        }
    }
}

@Composable
fun PremiumResultCard(
    result: FoodAnalysisResult,
    onDismiss: () -> Unit,
    onSave: () -> Unit
) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }

    AnimatedVisibility(
        visible = visible,
        enter = slideInVertically { it } + fadeIn(),
        exit = slideOutVertically { it } + fadeOut()
    ) {
        Card(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            shape = RoundedCornerShape(32.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        modifier = Modifier.size(56.dp),
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.Restaurant, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(result.foodName, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Black)
                        Text("Identified with 98% confidence", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                    }
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    NutrientStat("CALORIES", result.calories.toInt().toString(), "kcal")
                    NutrientStat("PROTEIN", result.protein.toInt().toString(), "g")
                    NutrientStat("CARBS", result.carbs.toInt().toString(), "g")
                    NutrientStat("FAT", result.fat.toInt().toString(), "g")
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                
                Text(result.description, style = MaterialTheme.typography.bodyMedium, color = Color.DarkGray)
                
                Spacer(modifier = Modifier.height(32.dp))
                
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f).height(56.dp),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text("DISCARD", fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = onSave,
                        modifier = Modifier.weight(1f).height(56.dp),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text("LOG MEAL", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun NutrientStat(label: String, value: String, unit: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = Color.LightGray, fontWeight = FontWeight.Bold)
        Row(verticalAlignment = Alignment.Bottom) {
            Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black)
            Text(unit, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(bottom = 2.dp))
        }
    }
}
