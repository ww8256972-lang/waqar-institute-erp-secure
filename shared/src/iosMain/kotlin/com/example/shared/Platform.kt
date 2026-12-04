package com.example.shared

import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.alloc
import kotlinx.cinterop.memScoped
import kotlinx.cinterop.ptr
import kotlinx.cinterop.toKString
import platform.Foundation.NSProcessInfo
import platform.UIKit.UIDevice

// iOS `actual`. NOT TESTED here (no Xcode/Kotlin-Native on this device).
actual object Platform {
    actual val name: String = "iOS"
    actual val osVersion: String = NSProcessInfo.processInfo.operatingSystemVersionString
    actual val isIos: Boolean = true
    actual val isAndroid: Boolean = false

    @OptIn(ExperimentalForeignApi::class)
    actual val deviceModel: String = memScoped {
        // UIDevice.currentDevice.model is a safe read-only value (e.g. "iPhone", "iPad").
        UIDevice.currentDevice.model
    }
}
