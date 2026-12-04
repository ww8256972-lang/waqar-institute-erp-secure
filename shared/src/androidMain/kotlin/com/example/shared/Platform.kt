package com.example.shared

import android.os.Build

actual object Platform {
    actual val name: String = "Android"
    actual val osVersion: String = Build.VERSION.RELEASE ?: "unknown"
    actual val isIos: Boolean = false
    actual val isAndroid: Boolean = true
    actual val deviceModel: String = "${Build.MANUFACTURER} ${Build.MODEL}".trim()
}
