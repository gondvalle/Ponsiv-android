package com.ponsiv.app.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import com.ponsiv.features.brand.ui.BrandRootScreen
import com.ponsiv.features.auth.ui.LoginScreen
import com.ponsiv.features.shared.AppPhase
import com.ponsiv.features.shared.AppViewModel

@Composable
fun RootScreen(
    appViewModel: AppViewModel = hiltViewModel()
) {
    val state by appViewModel.state.collectAsState()
    when (state.phase) {
        AppPhase.LOADING -> LoadingView()
        AppPhase.NEEDS_AUTHENTICATION -> LoginScreen(appViewModel)
        AppPhase.READY -> {
            if (state.brandSession != null) {
                BrandRootScreen(brand = state.brandSession.brandName, appViewModel = appViewModel)
            } else {
                MainScaffold(appState = state, appViewModel = appViewModel)
            }
        }
        AppPhase.FAILED -> ErrorView(state.errorMessage ?: "Error desconocido") { appViewModel.bootstrap() }
    }
}

@Composable
private fun LoadingView() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
    }
}

@Composable
private fun ErrorView(message: String, onRetry: () -> Unit) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(message)
    }
}
