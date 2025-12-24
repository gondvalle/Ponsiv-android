package com.ponsiv.features.profile.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ponsiv.features.shared.AppViewModel

@Composable
fun EditProfileScreen(
    appViewModel: AppViewModel,
    onDone: () -> Unit
) {
    val user = appViewModel.state.value.user
    var name by remember { mutableStateOf(user?.name ?: "") }
    var bio by remember { mutableStateOf(user?.bio ?: "") }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Editar perfil")
        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Nombre") }
        )
        OutlinedTextField(
            value = bio,
            onValueChange = { bio = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Bio") }
        )
        Button(onClick = {
            appViewModel.updateProfile(name, bio)
            onDone()
        }, modifier = Modifier.padding(top = 16.dp)) {
            Text("Guardar")
        }
    }
}
