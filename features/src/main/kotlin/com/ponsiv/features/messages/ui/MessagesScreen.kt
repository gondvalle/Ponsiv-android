package com.ponsiv.features.messages.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import com.ponsiv.features.messages.viewmodel.MessagesViewModel

@Composable
fun MessagesScreen(
    onOpenThread: (String) -> Unit,
    viewModel: MessagesViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    Column(modifier = Modifier.fillMaxSize()) {
        LazyColumn {
            items(state.threads, key = { it.id }) { thread ->
                Text(
                    text = thread.name ?: "Chat",
                    modifier = Modifier
                        .fillMaxSize()
                        .clickable { onOpenThread(thread.id) }
                )
            }
        }
    }
}
