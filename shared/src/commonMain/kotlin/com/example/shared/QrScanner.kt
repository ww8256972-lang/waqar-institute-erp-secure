package com.example.shared

import androidx.compose.runtime.Composable

/** QR scan result. */
sealed interface QrScanResult {
    data class Success(val rawValue: String) : QrScanResult
    data class Error(val message: String) : QrScanResult
    data object Cancelled : QrScanResult
}

/**
 * QR scanning. Android `actual` uses CameraX + ML Kit barcode (existing module, preserved);
 * iOS `actual` uses AVFoundation capture + Vision (VNDetectBarcodesRequest). No mocks.
 * iOS parity NOT TESTED. Camera permission must be granted; otherwise [QrScanResult.Error].
 */
expect object QrScanner {
    /** Whether camera is available + permitted. */
    fun isAvailable(): Boolean

    /** One-shot scan a QR code. */
    suspend fun scanOnce(): QrScanResult
}

/**
 * Compose QR scanner view. `actual` per platform renders a live preview and emits raw QR payloads.
 * Android: CameraX Preview + ML Kit. iOS: AVCaptureVideoPreviewLayer + Vision. NOT TESTED on iOS.
 */
@Composable
expect fun QrScannerView(
    onQrScanned: (String) -> Unit,
    onError: (String) -> Unit = {},
    modifier: androidx.compose.ui.Modifier = androidx.compose.ui.Modifier,
)
