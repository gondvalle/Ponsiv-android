package com.ponsiv.features.profile.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ponsiv.features.shared.AppViewModel

@Composable
fun SettingsScreen(
    appViewModel: AppViewModel
) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Ajustes")
        Button(onClick = { appViewModel.logout() }, modifier = Modifier.padding(top = 8.dp)) {
            Text("Cerrar sesión")
        }
    }
}
