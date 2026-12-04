package com.example.shared

import androidx.compose.ui.window.ComposeUIViewController
import platform.UIKit.UIViewController

/** iOS entry point consumed by `iosApp`. NOT TESTED. */
fun MainViewController(): UIViewController = ComposeUIViewController { App() }
