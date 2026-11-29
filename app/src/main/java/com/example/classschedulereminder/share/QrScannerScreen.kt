package com.example.classschedulereminder.share

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.findViewTreeLifecycleOwner
import com.example.classschedulereminder.ui.components.showToast
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicLong

/**
 * Full-screen QR scanner that runs entirely inside the app (CameraX + bundled
 * ML Kit model), so it keeps working on phones where the Google code scanner
 * module is not installed.
 *
 * Only QR codes produced by this app are accepted; any other QR keeps the
 * camera running and shows a short hint instead.
 */
@ExperimentalGetImage
@Composable
internal fun QrScannerScreen(
    onQrCode: (String) -> Unit,
    onInvalidCode: () -> Unit,
    onClose: () -> Unit
) {
    val context = LocalContext.current
    val view = LocalView.current
    val lifecycleOwner = remember(view) {
        view.findViewTreeLifecycleOwner() ?: (context as? LifecycleOwner)
    }
    val currentOnQrCode by rememberUpdatedState(onQrCode)
    val currentOnInvalidCode by rememberUpdatedState(onInvalidCode)

    var granted by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { allowed -> granted = allowed }

    LaunchedEffect(Unit) {
        if (!granted) permissionLauncher.launch(Manifest.permission.CAMERA)
    }

    BackHandler(onBack = onClose)

    // Dark camera background needs light status bar icons while scanning.
    DisposableEffect(context) {
        val activity = context as? android.app.Activity
        val controller = activity?.window?.let {
            WindowCompat.getInsetsController(it, it.decorView)
        }
        val previous = controller?.isAppearanceLightStatusBars
        controller?.isAppearanceLightStatusBars = false
        onDispose {
            if (previous != null) controller?.isAppearanceLightStatusBars = previous
        }
    }

    Box(Modifier.fillMaxSize().background(Color.Black)) {
        if (granted && lifecycleOwner != null) {
            CameraPreview(
                lifecycleOwner = lifecycleOwner,
                onQrCode = { currentOnQrCode(it) },
                onInvalidCode = { currentOnInvalidCode() },
                onCameraError = {
                    showToast(context, "Camera could not start. Try again.")
                }
            )
            ScanOverlay()
        } else {
            PermissionCard(
                onRequest = { permissionLauncher.launch(Manifest.permission.CAMERA) },
                onOpenSettings = { openAppSettings(context) },
                onClose = onClose
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onClose, modifier = Modifier.size(48.dp)) {
                Icon(Icons.Default.Close, contentDescription = "Close scanner", tint = Color.White)
            }
            Spacer(Modifier.width(4.dp))
            Text(
                "Scan friend's QR",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp
            )
        }
    }
}

@ExperimentalGetImage
@Composable
private fun CameraPreview(
    lifecycleOwner: LifecycleOwner,
    onQrCode: (String) -> Unit,
    onInvalidCode: () -> Unit,
    onCameraError: () -> Unit
) {
    val context = LocalContext.current
    val currentOnQrCode by rememberUpdatedState(onQrCode)
    val currentOnInvalidCode by rememberUpdatedState(onInvalidCode)
    val currentOnCameraError by rememberUpdatedState(onCameraError)

    val previewView = remember {
        PreviewView(context).apply {
            scaleType = PreviewView.ScaleType.FILL_CENTER
            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
        }
    }
    val executor = remember { Executors.newSingleThreadExecutor() }
    val scanner = remember {
        BarcodeScanning.getClient(
            BarcodeScannerOptions.Builder()
                .setBarcodeFormats(Barcode.FORMAT_QR_CODE)
                .build()
        )
    }
    val mainHandler = remember { Handler(Looper.getMainLooper()) }
    val handled = remember { AtomicBoolean(false) }
    val lastWarning = remember { AtomicLong(0L) }

    DisposableEffect(lifecycleOwner, previewView) {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
        val disposed = AtomicBoolean(false)
        var provider: ProcessCameraProvider? = null
        var analysis: ImageAnalysis? = null

        val analyzer = ImageAnalysis.Analyzer { imageProxy ->
            val mediaImage = imageProxy.image
            if (mediaImage == null || handled.get()) {
                imageProxy.close()
                return@Analyzer
            }
            try {
                val input = InputImage.fromMediaImage(
                    mediaImage, imageProxy.imageInfo.rotationDegrees
                )
                scanner.process(input)
                    .addOnSuccessListener { barcodes ->
                        val raw = barcodes
                            .firstOrNull { it.format == Barcode.FORMAT_QR_CODE }
                            ?.rawValue
                            ?.trim()
                        if (raw.isNullOrEmpty()) return@addOnSuccessListener
                        if (QrCode.isAppCode(raw)) {
                            if (handled.compareAndSet(false, true)) {
                                mainHandler.post { currentOnQrCode(raw) }
                            }
                        } else {
                            val now = SystemClock.elapsedRealtime()
                            val previous = lastWarning.get()
                            if (now - previous > 2500 && lastWarning.compareAndSet(previous, now)) {
                                mainHandler.post { currentOnInvalidCode() }
                            }
                        }
                    }
                    .addOnCompleteListener { imageProxy.close() }
            } catch (e: Exception) {
                imageProxy.close()
            }
        }

        cameraProviderFuture.addListener({
            if (disposed.get()) return@addListener
            try {
                val cameraProvider = cameraProviderFuture.get()
                provider = cameraProvider
                val preview = Preview.Builder().build().also {
                    it.surfaceProvider = previewView.surfaceProvider
                }
                val imageAnalysis = ImageAnalysis.Builder()
                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                    .build()
                    .also { it.setAnalyzer(executor, analyzer) }
                analysis = imageAnalysis

                val selector = try {
                    if (cameraProvider.hasCamera(CameraSelector.DEFAULT_BACK_CAMERA)) {
                        CameraSelector.DEFAULT_BACK_CAMERA
                    } else {
                        CameraSelector.DEFAULT_FRONT_CAMERA
                    }
                } catch (e: Exception) {
                    CameraSelector.DEFAULT_BACK_CAMERA
                }

                cameraProvider.unbindAll()
                cameraProvider.bindToLifecycle(
                    lifecycleOwner, selector, preview, imageAnalysis
                )
            } catch (e: Exception) {
                if (!disposed.get()) mainHandler.post { currentOnCameraError() }
            }
        }, ContextCompat.getMainExecutor(context))

        onDispose {
            disposed.set(true)
            try {
                analysis?.clearAnalyzer()
            } catch (_: Exception) {
            }
            try {
                provider?.unbindAll()
            } catch (_: Exception) {
            }
            scanner.close()
            executor.shutdown()
        }
    }

    AndroidView(
        factory = { previewView },
        modifier = Modifier.fillMaxSize()
    )
}

@Composable
private fun ScanOverlay() {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(260.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .border(3.dp, Color.White, RoundedCornerShape(24.dp))
            )
            Spacer(Modifier.height(22.dp))
            Text(
                "Point the camera at the Class Reminder QR code",
                color = Color.White,
                fontSize = 14.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(Color.Black.copy(alpha = 0.55f))
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            )
            Spacer(Modifier.height(6.dp))
            Text(
                "Only QR codes from this app are accepted",
                color = Color.White.copy(alpha = 0.75f),
                fontSize = 12.sp,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun PermissionCard(
    onRequest: () -> Unit,
    onOpenSettings: () -> Unit,
    onClose: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    Box(Modifier.fillMaxSize().padding(28.dp), contentAlignment = Alignment.Center) {
        Card(
            colors = CardDefaults.cardColors(containerColor = scheme.surface),
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    "Camera permission needed",
                    color = scheme.onSurface,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    textAlign = TextAlign.Center
                )
                Text(
                    "Allow camera access so you can scan a friend's Class Reminder QR code.",
                    color = scheme.onSurfaceVariant,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(4.dp))
                Button(onClick = onRequest, modifier = Modifier.fillMaxWidth().height(48.dp)) {
                    Text("Allow camera")
                }
                TextButton(onClick = onOpenSettings) { Text("Open app settings") }
                TextButton(onClick = onClose) { Text("Cancel") }
            }
        }
    }
}

private fun openAppSettings(context: Context) {
    try {
        context.startActivity(
            Intent(
                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                Uri.parse("package:${context.packageName}")
            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
    } catch (e: Exception) {
        showToast(context, "Could not open settings")
    }
}
