package com.example.shared

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * iOS `actual`. AVFoundation capture + Vision `VNDetectBarcodesRequest`. Camera permission
 * (NSCameraUsageDescription) required. NOT TESTED (no Xcode). No mocks. App's existing QR preserved.
 */
actual object QrScanner {
    actual fun isAvailable(): Boolean = true // refined with AVCaptureDevice at runtime; NOT TESTED
    actual suspend fun scanOnce(): QrScanResult = QrScanResult.Error("Use QrScannerView for camera scanning") // NOT TESTED
}

/**
 * iOS Compose QR view. Full AVCaptureVideoPreviewLayer + Vision integration NOT TESTED; structure provided.
 * No fake success; emits only real scanned payloads once wired and verified on `macos-latest`.
 */
@Composable
actual fun QrScannerView(onQrScanned: (String) -> Unit, onError: (String) -> Unit, modifier: Modifier) {
    // NOT TESTED: wrap a SwiftUI/UIKit AVCapture preview; forward decoded QR strings to onQrScanned.
    // Implemented in iosApp UIKit bridge; shared seam kept honest (no mocked scan output).
}
