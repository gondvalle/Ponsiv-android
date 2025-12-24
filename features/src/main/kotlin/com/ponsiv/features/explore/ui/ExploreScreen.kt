package com.ponsiv.features.explore.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import com.ponsiv.features.shared.AppViewModel
import com.ponsiv.features.explore.viewmodel.ExploreViewModel
import com.ponsiv.ui.components.ProductSlideView

@Composable
fun ExploreScreen(
    onOpenProduct: (String) -> Unit,
    onAddToCart: (String) -> Unit,
    appViewModel: AppViewModel,
    viewModel: ExploreViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    Column(modifier = Modifier.fillMaxSize()) {
        OutlinedTextField(
            value = state.query,
            onValueChange = viewModel::onQueryChange,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Buscar productos") }
        )
        LazyColumn(modifier = Modifier.fillMaxSize()) {
            items(state.products, key = { it.id }) { product ->
                ProductSlideView(
                    product = product,
                    isLiked = appViewModel.isLiked(product.id),
                    onToggleLike = { appViewModel.toggleLike(product) },
                    onAddToCart = { onAddToCart(product.id) },
                    onOpenDetail = { onOpenProduct(product.id) }
                )
            }
        }
    }
}
