package com.ponsiv.features.messages.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.ponsiv.features.messages.viewmodel.ConversationViewModel

@Composable
fun ConversationScreen(
    threadId: String,
    viewModel: ConversationViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    var text by remember { mutableStateOf("") }

    LaunchedEffect(threadId) { viewModel.load(threadId) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        LazyColumn(modifier = Modifier.weight(1f)) {
            items(state.messages, key = { it.id }) { message ->
                Text("${message.senderId}: ${message.content}")
            }
        }
        OutlinedTextField(
            value = text,
            onValueChange = { text = it },
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            label = { Text("Mensaje") }
        )
        Button(onClick = {
            viewModel.send(threadId, text)
            text = ""
        }) {
            Text("Enviar")
        }
    }
}
