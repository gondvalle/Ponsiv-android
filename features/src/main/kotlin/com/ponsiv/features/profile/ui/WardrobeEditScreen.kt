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
import com.ponsiv.core.model.Wardrobe
import com.ponsiv.features.shared.AppViewModel

@Composable
fun WardrobeEditScreen(
    wardrobe: Wardrobe,
    appViewModel: AppViewModel,
    onClose: () -> Unit
) {
    var name by remember { mutableStateOf(wardrobe.name) }
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Editar armario")
        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Nombre") }
        )
        Button(onClick = {
            val updated = wardrobe.copy(name = name.trim())
            appViewModel.updateWardrobe(updated)
            onClose()
        }, modifier = Modifier.padding(top = 16.dp)) {
            Text("Guardar")
        }
    }
}
