package com.ponsiv.features.looks.ui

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
import com.ponsiv.core.model.Look
import com.ponsiv.features.shared.AppViewModel

@Composable
fun LookEditScreen(
    look: Look,
    appViewModel: AppViewModel,
    onSaved: () -> Unit
) {
    var title by remember { mutableStateOf(look.title) }
    var description by remember { mutableStateOf(look.description ?: "") }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Editar look")
        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Título") }
        )
        OutlinedTextField(
            value = description,
            onValueChange = { description = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Descripción") }
        )
        Button(
            onClick = {
                val updated = look.copy(title = title, description = description.ifBlank { null })
                appViewModel.updateLook(updated)
                onSaved()
            },
            modifier = Modifier.padding(top = 16.dp)
        ) {
            Text("Guardar cambios")
        }
    }
}
