package com.ponsiv.features.looks.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import com.ponsiv.features.looks.viewmodel.LooksViewModel
import com.ponsiv.ui.components.LookFeedSlideView

@Composable
fun LooksFeedScreen(
    onOpenLook: (String) -> Unit,
    viewModel: LooksViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    LazyColumn(modifier = Modifier.fillMaxSize()) {
        items(state.looks, key = { it.id }) { look ->
            LookFeedSlideView(look = look) {
                onOpenLook(look.id)
            }
        }
    }
}
