package com.example.shared

import android.view.ViewGroup
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.common.InputImage
import java.util.concurrent.Executors

/** Android `actual`. CameraX + ML Kit barcode. Preserve existing QR module. NOT TESTED in shared. */
actual object QrScanner {
    actual fun isAvailable(): Boolean = true
    actual suspend fun scanOnce(): QrScanResult = QrScanResult.Error("Use QrScannerView for camera scanning") // NOT TESTED
}

/** Android Compose QR view. CameraX Preview + ML Kit ImageAnalysis. Camera permission required. NOT TESTED. */
@Composable
actual fun QrScannerView(onQrScanned: (String) -> Unit, onError: (String) -> Unit, modifier: Modifier) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    AndroidView(
        modifier = modifier,
        factory = { ctx ->
            val previewView = PreviewView(ctx).apply { layoutParams = ViewGroup.LayoutParams(MATCH_PARENT, MATCH_PARENT) }
            val executor = ContextCompat.getMainExecutor(ctx)
            val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
            cameraProviderFuture.addListener({
                val cameraProvider = cameraProviderFuture.get()
                val preview = Preview.Builder().build().also { it.setSurfaceProvider(previewView.surfaceProvider) }
                val scanner = BarcodeScanning.getClient()
                val analysis = ImageAnalysis.Builder()
                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST).build()
                analysis.setAnalyzer(Executors.newSingleThreadExecutor()) { imageProxy ->
                    val media = imageProxy.image
                    if (media != null) {
                        val image = InputImage.fromMediaImage(media, imageProxy.imageInfo.rotationDegrees)
                        scanner.process(image)
                            .addOnSuccessListener { barcodes ->
                                barcodes.firstOrNull()?.rawValue?.let { onQrScanned(it) }
                            }
                            .addOnFailureListener { onError(it.message ?: "scan error") }
                            .addOnCompleteListener { imageProxy.close() }
                    } else imageProxy.close()
                }
                runCatching {
                    cameraProvider.unbindAll()
                    cameraProvider.bindToLifecycle(lifecycleOwner, CameraSelector.DEFAULT_BACK_CAMERA, preview, analysis)
                }.onFailure { onError(it.message ?: "camera error") }
            }, executor)
            previewView
        },
    )
}

private const val MATCH_PARENT = ViewGroup.LayoutParams.MATCH_PARENT
