package com.muscleplay.app.feature.diet

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Paint
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Camera
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.FlashOff
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.FlipCameraAndroid
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.muscleplay.app.feature.diet.data.MealDao
import com.muscleplay.app.feature.diet.model.DietaryPreference
import com.muscleplay.app.feature.diet.model.LoggedMealEntity
import com.muscleplay.app.feature.diet.model.MacroInfo
import com.muscleplay.app.feature.diet.model.Recipe
import com.muscleplay.app.feature.diet.model.SyncStatus
import com.muscleplay.app.feature.diet.vision.AndroidFoodDetector
import com.muscleplay.app.feature.diet.vision.FoodDetection
import com.muscleplay.app.feature.diet.vision.FoodFrameAnalyzer
import java.util.concurrent.Executors
import android.net.Uri
import android.util.Log
import androidx.activity.result.PickVisualMediaRequest
import androidx.compose.runtime.rememberCoroutineScope
import com.muscleplay.app.feature.diet.vision.GalleryImageDecoder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private val OrangePrimary = Color(0xFFFF5722)
private val OrangeSecondary = Color(0xFFFF9800)
private val DarkBackground = Color(0xFF0F0F17)

@Composable
actual fun IngredientScannerScreen(
    mealDao: MealDao,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var cameraGranted by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context, Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        )
    }
    val coroutineScope = rememberCoroutineScope()

    var isGalleryAnalyzing by remember {
        mutableStateOf(false)
    }

    var isFlashOn by remember { mutableStateOf(false) }
    var camera by remember { mutableStateOf<Camera?>(null) }
    var lensFacing by remember { mutableIntStateOf(CameraSelector.LENS_FACING_BACK) }
    var detectedIngredients by remember { mutableStateOf<List<String>?>(null) }
    var generatedRecipes by remember { mutableStateOf<List<Recipe>?>(null) }
    var selectedRecipeForDetail by remember { mutableStateOf<Recipe?>(null) }
    var snackbarMessage by remember { mutableStateOf<String?>(null) }
    var liveDetections by remember { mutableStateOf<List<FoodDetection>>(emptyList()) }
    var detectorStatus by remember { mutableStateOf("Loading food detector…") }


    val snackbarHostState = remember { SnackbarHostState() }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        cameraGranted = granted
    }

    val previewView = remember {
        PreviewView(context).apply {
            scaleType = PreviewView.ScaleType.FILL_CENTER
        }
    }

    LaunchedEffect(Unit) {
        if (!cameraGranted) permissionLauncher.launch(Manifest.permission.CAMERA)
    }

    LaunchedEffect(snackbarMessage) {
        snackbarMessage?.let {
            snackbarHostState.showSnackbar(it)
            snackbarMessage = null
        }
    }

    LaunchedEffect(isFlashOn, camera) {
        camera?.let { boundCamera ->
            if (boundCamera.cameraInfo.hasFlashUnit()) {
                boundCamera.cameraControl.enableTorch(isFlashOn)
            }
        }
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null && !isGalleryAnalyzing) {
            isGalleryAnalyzing = true
            coroutineScope.launch {
                try {
                    // Independent detector avoids races with camera disposal.
                    val ingredients = withContext(Dispatchers.IO) {
                        val bitmap = GalleryImageDecoder.decode(context, uri)
                        try {
                            AndroidFoodDetector(context).use { detector ->
                                detector.detect(bitmap)
                                    .map { it.label.trim() }
                                    .filter { it.isNotEmpty() }
                                    .distinctBy { it.lowercase() }
                            }
                        } finally {
                            bitmap.recycle()
                        }
                    }
                    if (ingredients.isEmpty()) {
                        snackbarMessage = "No ingredients detected in the selected image."
                    } else {
                        detectedIngredients = ingredients
                    }
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Log.e("IngredientScanner", "Gallery detection failed", e)
                    snackbarMessage = "Unable to analyze the selected image."
                } finally {
                    isGalleryAnalyzing = false
                }
            }
        }
    }

    if (!cameraGranted) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(DarkBackground)
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.CameraAlt,
                    contentDescription = null,
                    tint = OrangePrimary,
                    modifier = Modifier.size(64.dp)
                )
                Text(
                    text = "Camera Permission Required",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    text = "MusclePlay AI Chef needs camera access to scan your fridge ingredients.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.7f)
                )
                Button(
                    onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) },
                    shape = RoundedCornerShape(20.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = OrangePrimary)
                ) {
                    Text("Grant Permission", fontWeight = FontWeight.Bold)
                }
                TextButton(onClick = onBack) {
                    Text("Back to Diet Home", color = Color.White.copy(alpha = 0.6f))
                }
            }
        }
        return
    }

    DisposableEffect(previewView, lifecycleOwner, lensFacing) {
        var disposed = false
        var cameraProvider: ProcessCameraProvider? = null
        var previewUseCase: Preview? = null
        var analysisUseCase: ImageAnalysis? = null
        var detectorInstance: AndroidFoodDetector? = null
        var analyzerExecutor: java.util.concurrent.ExecutorService? = null
        val providerFuture = ProcessCameraProvider.getInstance(context)
        providerFuture.addListener({
            if (!disposed) try {
                val provider = providerFuture.get()
                cameraProvider = provider
                val preview = Preview.Builder().build().also {
                    it.surfaceProvider = previewView.surfaceProvider
                }
                previewUseCase = preview
                val analysisExecutor = Executors.newSingleThreadExecutor()
                analyzerExecutor = analysisExecutor
                val detector = AndroidFoodDetector(context)
                detectorInstance = detector
                val analysis = ImageAnalysis.Builder()
                    .setBackpressureStrategy(
                        ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST
                    )
                    .setOutputImageFormat(
                        ImageAnalysis.OUTPUT_IMAGE_FORMAT_RGBA_8888
                    )
                    .build()
                analysisUseCase = analysis
                analysis.setAnalyzer(
                    analysisExecutor, FoodFrameAnalyzer(
                        detector = detector,
                        onDetections = { results ->
                            ContextCompat.getMainExecutor(context).execute {
                                if (disposed) return@execute
                                liveDetections = results
                                detectorStatus =
                                    if (results.isEmpty()) "Looking for food…" else "${results.size} items detected"
                            }
                        },
                        onError = { error ->
                            ContextCompat.getMainExecutor(context).execute {
                                if (disposed) return@execute
                                detectorStatus = error.message ?: "Detection error"
                            }
                        }
                    ))
                val cameraSelector = CameraSelector.Builder()
                    .requireLensFacing(lensFacing)
                    .build()

                val boundCamera =
                    provider.bindToLifecycle(lifecycleOwner, cameraSelector, preview, analysis)
                camera = boundCamera
                detectorStatus = "Food detector running"
                if (boundCamera.cameraInfo.hasFlashUnit()) {
                    boundCamera.cameraControl.enableTorch(isFlashOn)
                }
                // Keep analysis/detector/executor alive for this binding and release them together.
                cameraProvider = provider

            } catch (e: Exception) {
                detectorStatus = "Detector setup failed: ${e.message ?: "model unavailable"}"
                e.printStackTrace()
            }
        }, ContextCompat.getMainExecutor(context))

        onDispose {
            disposed = true
            analysisUseCase?.clearAnalyzer()
            val useCases = listOfNotNull(previewUseCase, analysisUseCase)
            if (useCases.isNotEmpty()) {
                cameraProvider?.unbind(*useCases.toTypedArray())
            }
            val detectorToClose = detectorInstance
            val executor = analyzerExecutor
            if (executor != null) {
                executor.execute { detectorToClose?.close() }
                executor.shutdown()
            } else {
                detectorToClose?.close()
            }
            liveDetections = emptyList()
            camera = null
        }
    }

    Box(modifier = Modifier.fillMaxSize().clipToBounds().background(DarkBackground)) {
        // Camera Viewfinder
        AndroidView(factory = { previewView }, modifier = Modifier.matchParentSize())

        // Bounding boxes mapped using a center-crop (PreviewView FILL_CENTER) approximation.
        FoodDetectionOverlay(detections = liveDetections, modifier = Modifier.matchParentSize())

        // Live food detection status and labels.
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(horizontal = 18.dp)
                .offset(y = 80.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(color = Color.Black.copy(alpha = 0.60f), shape = RoundedCornerShape(18.dp)) {
                Text(
                    detectorStatus,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                    fontSize = 12.sp
                )
            }
            if (liveDetections.isNotEmpty()) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    liveDetections.take(5).forEach { item ->
                        Surface(
                            color = OrangePrimary.copy(alpha = 0.90f),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Text(
                                "${item.label} • ${(item.confidence * 100).toInt()}%",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }
        }

        // Top Controls Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.5f))
            ) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = Color.White
                )
            }

            Surface(
                color = Color.Black.copy(alpha = 0.6f),
                shape = RoundedCornerShape(20.dp),
                border = androidx.compose.foundation.BorderStroke(
                    1.dp,
                    OrangePrimary.copy(alpha = 0.5f)
                )
            ) {
                Text(
                    text = "AI FRIDGE SCANNER",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = OrangeSecondary,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    letterSpacing = 1.2.sp
                )
            }

            IconButton(
                onClick = { isFlashOn = !isFlashOn },
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.5f))
            ) {
                Icon(
                    imageVector = if (isFlashOn) Icons.Default.FlashOn else Icons.Default.FlashOff,
                    contentDescription = "Flash Toggle",
                    tint = if (isFlashOn) OrangeSecondary else Color.White
                )
            }
        }

        // Shutter & Controls Bottom Bar
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 24.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(32.dp)
            ) {
                // Switch Camera Button
                IconButton(
                    enabled = !isGalleryAnalyzing,
                    onClick = {
                        lensFacing = if (lensFacing == CameraSelector.LENS_FACING_BACK) {
                            CameraSelector.LENS_FACING_FRONT
                        } else {
                            CameraSelector.LENS_FACING_BACK
                        }
                    },
                    modifier = Modifier
                        .size(50.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.5f))
                ) {
                    Icon(
                        Icons.Default.FlipCameraAndroid,
                        contentDescription = "Switch Camera",
                        tint = Color.White
                    )
                }

                // Shutter Capture Button
                Box(
                    modifier = Modifier
                        .size(76.dp)
                        .clip(CircleShape)
                        .background(
                            brush = Brush.linearGradient(
                                colors = listOf(OrangePrimary, OrangeSecondary)
                            )
                        )
                        .border(4.dp, Color.White, CircleShape)
                        .clip(CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    IconButton(
                        enabled = !isGalleryAnalyzing,
                        onClick = {
                            val captured =
                                liveDetections.map { it.label.trim() }.filter { it.isNotEmpty() }
                                    .distinct()
                            if (captured.isNotEmpty()) {
                                detectedIngredients = captured
                            } else {
                                snackbarMessage =
                                    "No food detected yet. Hold food in view and try again."
                            }
                        },
                        modifier = Modifier.fillMaxSize()
                    ) {
                        Icon(
                            imageVector = Icons.Default.Camera,
                            contentDescription = "Scan Ingredients",
                            tint = Color.White,
                            modifier = Modifier.size(36.dp)
                        )
                    }
                }

                // Photo Picker Button
                IconButton(
                    enabled = !isGalleryAnalyzing,
                    onClick = {
                        galleryLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    modifier = Modifier
                        .size(50.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.5f))
                ) {
                    Icon(
                        Icons.Default.PhotoLibrary,
                        contentDescription = "Gallery",
                        tint = Color.White
                    )
                }
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier.align(Alignment.BottomCenter)
                .navigationBarsPadding().padding(bottom = 112.dp)
        )

        if (isGalleryAnalyzing) {
            AlertDialog(
                onDismissRequest = {},
                containerColor = Color(0xFF181824),
                title = { Text("Analyzing ingredients…", color = Color.White) },
                text = {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        CircularProgressIndicator(color = OrangePrimary)
                        Text("Identifying food in your image", color = Color.White)
                    }
                },
                confirmButton = {}
            )
        }

        // Detection Review BottomSheet
        detectedIngredients?.let { ingredients ->
            DetectionReviewBottomSheet(
                initialIngredients = ingredients,
                onDismiss = { detectedIngredients = null },
                onGenerateRecipes = { verifiedList ->
                    detectedIngredients = null
                    generatedRecipes = verifiedList.mapIndexed { idx, ing ->
                        Recipe(
                            id = "ai_rec_$idx",
                            title = "AI Chef $ing Special",
                            prepTimeMinutes = 15,
                            difficulty = "Easy",
                            macros = MacroInfo(420 + idx * 30, 32 + idx * 4, 38, 12),
                            dietType = DietaryPreference.ALL,
                            ingredients = verifiedList,
                            instructions = listOf(
                                "Prepare ${verifiedList.joinToString(", ")}.",
                                "Cook on medium heat for 15 minutes.",
                                "Serve warm."
                            )
                        )
                    }
                    snackbarMessage = "Generated ${generatedRecipes?.size} AI Chef recipes!"
                }
            )
        }

        // Generated Recipes Popup Dialog
        generatedRecipes?.let { recipes ->
            AlertDialog(
                onDismissRequest = { generatedRecipes = null },
                shape = RoundedCornerShape(28.dp),
                containerColor = Color(0xFF181824),
                title = {
                    Text(
                        text = "AI Chef Recommended Recipes 👨‍🍳",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                },
                text = {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        recipes.forEach { recipe ->
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp)),
                                color = Color.White.copy(alpha = 0.08f),
                                onClick = { selectedRecipeForDetail = recipe }
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Text(
                                        text = recipe.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "${recipe.macros.calories} kcal • ${recipe.macros.proteinGrams}g Protein • ${recipe.prepTimeMinutes} mins",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = OrangeSecondary
                                    )
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = { generatedRecipes = null },
                        colors = ButtonDefaults.buttonColors(containerColor = OrangePrimary)
                    ) {
                        Text("Done")
                    }
                }
            )
        }

        // Recipe Detail Dialog
        selectedRecipeForDetail?.let { recipe ->
            RecipeDetailDialog(
                recipe = recipe,
                onDismiss = { selectedRecipeForDetail = null },
                onLogMeal = { loggedRecipe ->
                    val newMeal = LoggedMealEntity(
                        id = "meal_scan_${System.currentTimeMillis()}",
                        name = loggedRecipe.title,
                        calories = loggedRecipe.macros.calories,
                        proteinGrams = loggedRecipe.macros.proteinGrams,
                        carbsGrams = loggedRecipe.macros.carbsGrams,
                        fatsGrams = loggedRecipe.macros.fatsGrams,
                        timestampIso = "Today",
                        syncStatus = SyncStatus.PENDING_UPLOAD
                    )
                    mealDao.insertMeal(newMeal)
                    snackbarMessage = "Logged ${loggedRecipe.title} to Today's Meals!"
                }
            )
        }
    }
}


@Composable
private fun FoodDetectionOverlay(
    detections: List<FoodDetection>,
    modifier: Modifier = Modifier,
) {
    Canvas(
        modifier = modifier.clipToBounds()
    ) {
        if (detections.isEmpty()) return@Canvas

        val viewportWidth = size.width
        val viewportHeight = size.height

        if (viewportWidth <= 0f || viewportHeight <= 0f) {
            return@Canvas
        }

        val stroke = 3.dp.toPx()
        val padding = 8.dp.toPx()
        val cornerRadius = 6.dp.toPx()

        val rectPaint = Paint().apply {
            color = OrangePrimary.toArgb()
            style = Paint.Style.STROKE
            strokeWidth = stroke
            isAntiAlias = true
        }

        val labelPaint = Paint().apply {
            color = android.graphics.Color.WHITE
            textSize = 14.sp.toPx()
            isAntiAlias = true
            style = Paint.Style.FILL
        }

        val bgPaint = Paint().apply {
            color = OrangePrimary.toArgb()
            style = Paint.Style.FILL
            isAntiAlias = true
        }

        val canvas = drawContext.canvas.nativeCanvas

        canvas.save()

        try {
            canvas.clipRect(
                0f,
                0f,
                viewportWidth,
                viewportHeight
            )

            detections.forEach { detection ->

                val sourceWidth = detection.frameWidth
                    .toFloat()
                    .coerceAtLeast(1f)

                val sourceHeight = detection.frameHeight
                    .toFloat()
                    .coerceAtLeast(1f)

                // Match PreviewView.ScaleType.FILL_CENTER
                val scale = maxOf(
                    viewportWidth / sourceWidth,
                    viewportHeight / sourceHeight
                )

                val cropX =
                    (sourceWidth * scale - viewportWidth) / 2f

                val cropY =
                    (sourceHeight * scale - viewportHeight) / 2f

                val rawLeft = detection.left * scale - cropX
                val rawTop = detection.top * scale - cropY
                val rawRight = detection.right * scale - cropX
                val rawBottom = detection.bottom * scale - cropY

                // Ignore detections completely outside the preview.
                if (
                    rawRight <= 0f ||
                    rawBottom <= 0f ||
                    rawLeft >= viewportWidth ||
                    rawTop >= viewportHeight
                ) {
                    return@forEach
                }

                // Keep the entire stroke inside the preview.
                val inset = stroke / 2f

                if (
                    viewportWidth <= stroke ||
                    viewportHeight <= stroke
                ) {
                    return@forEach
                }

                val left = rawLeft.coerceIn(
                    inset,
                    viewportWidth - inset
                )

                val top = rawTop.coerceIn(
                    inset,
                    viewportHeight - inset
                )

                val right = rawRight.coerceIn(
                    inset,
                    viewportWidth - inset
                )

                val bottom = rawBottom.coerceIn(
                    inset,
                    viewportHeight - inset
                )

                if (right <= left || bottom <= top) {
                    return@forEach
                }

                // Draw the bounded rectangle.
                canvas.drawRect(
                    left,
                    top,
                    right,
                    bottom,
                    rectPaint
                )

                val confidence =
                    (detection.confidence * 100).toInt()

                val fullLabel =
                    "${detection.label} $confidence%"

                val availableTextWidth =
                    (viewportWidth - padding * 2)
                        .coerceAtLeast(0f)

                val label = android.text.TextUtils.ellipsize(
                    fullLabel,
                    android.text.TextPaint(labelPaint),
                    availableTextWidth,
                    android.text.TextUtils.TruncateAt.END
                ).toString()

                val labelWidth = (
                        labelPaint.measureText(label) + padding * 2
                        ).coerceAtMost(viewportWidth)

                val fontMetrics = labelPaint.fontMetrics

                val labelHeight = (
                        fontMetrics.descent -
                                fontMetrics.ascent + padding * 2
                        ).coerceAtMost(viewportHeight)

                // Prevent horizontal label overflow.
                val labelLeft = left.coerceIn(
                    0f,
                    (viewportWidth - labelWidth)
                        .coerceAtLeast(0f)
                )

                // Place the label above the box when possible.
                val preferredLabelTop =
                    if (top >= labelHeight) {
                        top - labelHeight
                    } else {
                        top
                    }

                val labelTop = preferredLabelTop.coerceIn(
                    0f,
                    (viewportHeight - labelHeight)
                        .coerceAtLeast(0f)
                )

                canvas.drawRoundRect(
                    labelLeft,
                    labelTop,
                    labelLeft + labelWidth,
                    labelTop + labelHeight,
                    cornerRadius,
                    cornerRadius,
                    bgPaint
                )

                canvas.drawText(
                    label,
                    labelLeft + padding,
                    labelTop + padding - fontMetrics.ascent,
                    labelPaint
                )
            }
        } finally {
            canvas.restore()
        }
    }
}
