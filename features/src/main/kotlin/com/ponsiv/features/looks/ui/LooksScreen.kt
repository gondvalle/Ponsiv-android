package com.ponsiv.features.looks.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.ponsiv.features.looks.viewmodel.LooksViewModel
import com.ponsiv.ui.components.LookFeedSlideView

@Composable
fun LooksScreen(
    onEditLook: (String) -> Unit,
    onOpenLookInfo: (String) -> Unit,
    onCreateLook: () -> Unit,
    viewModel: LooksViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Button(onClick = onCreateLook) {
            Text("Crear look")
        }
        LazyColumn {
            items(state.looks, key = { it.id }) { look ->
                LookFeedSlideView(look = look) { onOpenLookInfo(look.id) }
            }
        }
    }
}
