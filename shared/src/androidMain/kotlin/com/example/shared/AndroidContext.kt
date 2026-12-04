package com.example.shared

import android.content.Context

/** App sets this once (Application.onCreate). Not a secret. */
object AndroidContext {
    @Volatile var appContext: Context? = null
}
