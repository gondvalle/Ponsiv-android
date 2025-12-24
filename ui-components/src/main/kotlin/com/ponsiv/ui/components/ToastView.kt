package com.ponsiv.ui.components

import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember

@Composable
fun ToastHost(message: String?) {
    val hostState = remember { SnackbarHostState() }
    LaunchedEffect(message) {
        if (message != null) {
            hostState.showSnackbar(message, duration = SnackbarDuration.Short)
        }
    }
    SnackbarHost(hostState = hostState) { data ->
        Snackbar { Text(data.visuals.message) }
    }
}
