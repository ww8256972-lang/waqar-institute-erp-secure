package com.example.shared

/** Platform identity shared across targets. `actual` provided per source set. */
expect object Platform {
    /** Human-readable platform name, e.g. "Android" / "iOS". */
    val name: String

    /** OS version string. */
    val osVersion: String

    /** True on iOS (any device/simulator). */
    val isIos: Boolean

    /** True on Android. */
    val isAndroid: Boolean

    /** Device model identifier. */
    val deviceModel: String
}

/** Convenience top-level (no platform APIs leak into commonMain). */
fun platformName(): String = Platform.name
