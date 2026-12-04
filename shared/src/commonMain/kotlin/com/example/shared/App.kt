package com.example.shared

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 * Shared Compose Multiplatform root. NOT TESTED on iOS.
 * Android `app` keeps its existing full UI unchanged; relocating existing screens here is a staged,
 * CI-verified phase (see docs/plans). This shell proves commonMain Compose compiles for Android + iOS.
 */
@Composable
fun App() {
    MaterialTheme {
        Surface(modifier = Modifier.fillMaxSize()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Waqar Computer Institute", style = MaterialTheme.typography.headlineSmall)
                Text("Platform: ${Platform.name}", style = MaterialTheme.typography.bodyMedium)
                Text("KMP + Compose Multiplatform", style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}
