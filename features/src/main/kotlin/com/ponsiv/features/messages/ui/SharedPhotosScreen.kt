package com.ponsiv.features.messages.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ponsiv.features.shared.AppViewModel
import com.ponsiv.ui.components.common.PonsivAsyncImage

@Composable
fun SharedPhotosScreen(
    urls: List<String>,
    appViewModel: AppViewModel
) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Fotos compartidas")
        LazyColumn {
            items(urls, key = { it }) { url ->
                PonsivAsyncImage(
                    imageUrl = appViewModel.assetURL(url) ?: url,
                    contentDescription = "Foto compartida",
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }
        }
    }
}
