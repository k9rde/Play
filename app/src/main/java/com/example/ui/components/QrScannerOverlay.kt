package com.example.ui.components

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import android.util.Size
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.OptIn
import androidx.camera.core.CameraSelector
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.core.resolutionselector.ResolutionSelector
import androidx.camera.core.resolutionselector.ResolutionStrategy
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.audio.LocalUiSound
import com.example.audio.UiSoundType
import com.example.ui.theme.AmberGold
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.NeonTeal
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoseImposter
import com.example.ui.theme.SoftIce
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean

fun extractRoomCodeFromLinkOrQr(rawValue: String?): String? {
    if (rawValue.isNullOrBlank()) return null
    val trimmed = rawValue.trim()
    val codeRegex = Regex("^[A-Z0-9]{4}$")
    if (codeRegex.matches(trimmed.uppercase())) return trimmed.uppercase()

    runCatching {
        val uri = Uri.parse(trimmed)
        uri.getQueryParameter("room")?.trim()?.uppercase()?.let { q ->
            if (codeRegex.matches(q)) return q
        }
        val lastSeg = uri.lastPathSegment?.trim()?.uppercase()
        if (lastSeg != null && codeRegex.matches(lastSeg)) return lastSeg
    }

    val embedded = Regex("[?&/]room[=/]([A-Za-z0-9]{4})").find(trimmed)?.groupValues?.getOrNull(1)?.uppercase()
    if (embedded != null && codeRegex.matches(embedded)) return embedded
    return null
}

fun extractRoomCodeFromIntent(intent: Intent?): String? {
    val uriString = intent?.data?.toString() ?: return null
    return extractRoomCodeFromLinkOrQr(uriString)
}

@Composable
fun QrScannerOverlay(
    isEn: Boolean,
    onRoomCodeScanned: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val uiSound = LocalUiSound.current
    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    var cameraDenied by remember { mutableStateOf(false) }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        hasCameraPermission = granted
        cameraDenied = !granted
    }

    BackHandler { onDismiss() }

    LaunchedEffect(Unit) {
        if (!hasCameraPermission) {
            launcher.launch(Manifest.permission.CAMERA)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.88f))
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(16.dp)
            .testTag("qr_scanner_overlay"),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 520.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.QrCodeScanner, contentDescription = null, tint = ElectricCyan)
                    Text(
                        text = if (isEn) "Scan Room QR Code" else "امسح باركود الغرفة",
                        style = MaterialTheme.typography.titleLarge,
                        color = PureWhite,
                    )
                }
                IconButton(
                    onClick = {
                        uiSound.play(UiSoundType.BACK)
                        onDismiss()
                    },
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(PureWhite.copy(alpha = 0.12f)),
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = if (isEn) "Close" else "إغلاق", tint = PureWhite)
                }
            }

            if (hasCameraPermission) {
                CameraQrPreviewFrame(
                    onCodeDetected = { code ->
                        uiSound.play(UiSoundType.PRIMARY)
                        onRoomCodeScanned(code)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(vertical = 18.dp),
                )
            } else {
                LiquidGlassCard(
                    elevated = true,
                    accentColor = if (cameraDenied) RoseImposter else ElectricCyan,
                    contentPadding = PaddingValues(22.dp),
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CameraAlt,
                            contentDescription = null,
                            tint = if (cameraDenied) RoseImposter else ElectricCyan,
                            modifier = Modifier.size(48.dp),
                        )
                        Text(
                            text = if (isEn) {
                                "Camera permission is required to scan your friend's QR code."
                            } else {
                                "نحتاج إذن الكاميرا لمسح باركود الغرفة والانضمام فوراً."
                            },
                            style = MaterialTheme.typography.titleMedium,
                            color = SoftIce,
                            textAlign = TextAlign.Center,
                        )
                        LiquidGlassPrimaryButton(
                            text = if (isEn) "Grant Camera Access" else "السماح للكاميرا",
                            onClick = { launcher.launch(Manifest.permission.CAMERA) },
                            modifier = Modifier.fillMaxWidth(),
                        )
                        if (cameraDenied) {
                            LiquidGlassSecondaryButton(
                                text = if (isEn) "Open App Settings" else "فتح إعدادات التطبيق",
                                onClick = {
                                    runCatching {
                                        val intent = Intent(
                                            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                            Uri.parse("package:${context.packageName}"),
                                        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                        context.startActivity(intent)
                                    }
                                },
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                }
            }

            LiquidGlassCard(
                accentColor = AmberGold,
                contentPadding = PaddingValues(14.dp),
            ) {
                Text(
                    text = if (isEn) {
                        "Point your camera at the 'Invite Friends' QR code on your friend's screen to join automatically."
                    } else {
                        "وجّه الكاميرا نحو باركود (اعزم أصحابك) على جوال صديقك وسيتم إدخالك للغرفة تلقائياً!"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = SoftIce,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@OptIn(ExperimentalGetImage::class)
@Composable
private fun CameraQrPreviewFrame(
    onCodeDetected: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val previewView = remember {
        PreviewView(context).apply {
            scaleType = PreviewView.ScaleType.FILL_CENTER
        }
    }
    val handled = remember { AtomicBoolean(false) }

    val transition = rememberInfiniteTransition(label = "qr_laser")
    val laserY by transition.animateFloat(
        initialValue = 0.15f,
        targetValue = 0.85f,
        animationSpec = infiniteRepeatable(tween(1500), RepeatMode.Reverse),
        label = "qr_laser_y",
    )

    DisposableEffect(lifecycleOwner) {
        val executor = Executors.newSingleThreadExecutor()
        val scanner = BarcodeScanning.getClient(
            BarcodeScannerOptions.Builder()
                .setBarcodeFormats(Barcode.FORMAT_QR_CODE)
                .build()
        )
        val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
        var boundProvider: ProcessCameraProvider? = null

        val listener = Runnable {
            runCatching {
                val provider = cameraProviderFuture.get()
                boundProvider = provider
                val preview = Preview.Builder().build().apply {
                    surfaceProvider = previewView.surfaceProvider
                }
                val resolutionSelector = ResolutionSelector.Builder()
                    .setResolutionStrategy(
                        ResolutionStrategy(
                            Size(960, 720),
                            ResolutionStrategy.FALLBACK_RULE_CLOSEST_HIGHER_THEN_LOWER,
                        )
                    )
                    .build()
                val analysis = ImageAnalysis.Builder()
                    .setResolutionSelector(resolutionSelector)
                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                    .build()

                analysis.setAnalyzer(executor) { imageProxy ->
                    val mediaImage = imageProxy.image
                    if (mediaImage != null && !handled.get()) {
                        val image = InputImage.fromMediaImage(
                            mediaImage,
                            imageProxy.imageInfo.rotationDegrees,
                        )
                        scanner.process(image)
                            .addOnSuccessListener { barcodes ->
                                for (b in barcodes) {
                                    val code = extractRoomCodeFromLinkOrQr(b.rawValue)
                                    if (code != null && handled.compareAndSet(false, true)) {
                                        ContextCompat.getMainExecutor(context).execute {
                                            onCodeDetected(code)
                                        }
                                        break
                                    }
                                }
                            }
                            .addOnCompleteListener {
                                imageProxy.close()
                            }
                    } else {
                        imageProxy.close()
                    }
                }

                provider.unbindAll()
                provider.bindToLifecycle(
                    lifecycleOwner,
                    CameraSelector.DEFAULT_BACK_CAMERA,
                    preview,
                    analysis,
                )
            }
        }
        cameraProviderFuture.addListener(listener, ContextCompat.getMainExecutor(context))

        onDispose {
            runCatching { boundProvider?.unbindAll() }
            runCatching { scanner.close() }
            runCatching { executor.shutdown() }
        }
    }

    val shape = RoundedCornerShape(28.dp)
    Box(
        modifier = modifier
            .clip(shape)
            .background(DeepNavy)
            .border(1.5.dp, ElectricCyan.copy(alpha = 0.5f), shape),
    ) {
        AndroidView(
            factory = { previewView },
            modifier = Modifier.fillMaxSize(),
        )

        Canvas(modifier = Modifier.fillMaxSize()) {
            val boxSide = size.minDimension * 0.68f
            val left = (size.width - boxSide) / 2f
            val top = (size.height - boxSide) / 2f
            val right = left + boxSide
            val bottom = top + boxSide
            val corner = 34f
            val strokeW = 7f

            // Electric Cyan corner reticle brackets
            drawLine(ElectricCyan, Offset(left, top), Offset(left + corner, top), strokeW, StrokeCap.Round)
            drawLine(ElectricCyan, Offset(left, top), Offset(left, top + corner), strokeW, StrokeCap.Round)

            drawLine(ElectricCyan, Offset(right - corner, top), Offset(right, top), strokeW, StrokeCap.Round)
            drawLine(ElectricCyan, Offset(right, top), Offset(right, top + corner), strokeW, StrokeCap.Round)

            drawLine(ElectricCyan, Offset(left, bottom), Offset(left + corner, bottom), strokeW, StrokeCap.Round)
            drawLine(ElectricCyan, Offset(left, bottom - corner), Offset(left, bottom), strokeW, StrokeCap.Round)

            drawLine(ElectricCyan, Offset(right - corner, bottom), Offset(right, bottom), strokeW, StrokeCap.Round)
            drawLine(ElectricCyan, Offset(right, bottom - corner), Offset(right, bottom), strokeW, StrokeCap.Round)

            // Sweeping scan laser
            val yPos = top + (boxSide * laserY)
            drawLine(
                brush = Brush.horizontalGradient(listOf(Color.Transparent, NeonTeal, AmberGold, NeonTeal, Color.Transparent)),
                start = Offset(left + 12f, yPos),
                end = Offset(right - 12f, yPos),
                strokeWidth = 5f,
                cap = StrokeCap.Round,
            )
        }
    }
}
