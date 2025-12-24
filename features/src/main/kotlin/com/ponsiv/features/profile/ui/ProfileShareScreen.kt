package com.ponsiv.features.profile.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ponsiv.ui.components.ShareSheet

@Composable
fun ProfileShareScreen(userId: String) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Compartir perfil")
        ShareSheet(message = "Perfil Ponsiv: $userId")
    }
}
