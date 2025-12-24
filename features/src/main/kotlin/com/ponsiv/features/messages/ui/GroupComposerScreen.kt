package com.ponsiv.features.messages.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.ponsiv.features.shared.AppViewModel

@Composable
fun GroupComposerScreen(
    onCreate: (List<String>) -> Unit,
    appViewModel: AppViewModel = hiltViewModel()
) {
    val selected = remember { mutableStateListOf<String>() }
    val users = appViewModel.state.value.users
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Crear grupo")
        LazyColumn {
            items(users, key = { it.id }) { user ->
                Text(
                    text = user.name,
                    modifier = Modifier
                        .clickable {
                            val id = user.id.toString()
                            if (selected.contains(id)) selected.remove(id) else selected.add(id)
                        }
                        .padding(vertical = 8.dp)
                )
            }
        }
        Button(onClick = { onCreate(selected.toList()) }, modifier = Modifier.padding(top = 16.dp)) {
            Text("Crear")
        }
    }
}
