package com.ponsiv.features.feed.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import com.ponsiv.features.feed.viewmodel.FeedViewModel
import com.ponsiv.features.shared.AppViewModel
import com.ponsiv.ui.components.ProductSlideView

@Composable
fun FeedScreen(
    appViewModel: AppViewModel,
    viewModel: FeedViewModel = hiltViewModel(),
    onOpenProduct: (String) -> Unit
) {
    val state by viewModel.state.collectAsState()
    LazyColumn(modifier = Modifier.fillMaxSize()) {
        items(state.products, key = { it.id }) { product ->
            val isLiked = state.likedIds.contains(product.id)
            ProductSlideView(
                product = product,
                isLiked = isLiked,
                onToggleLike = { viewModel.toggleLike(product.id) },
                onAddToCart = { appViewModel.addToCart(product) },
                onOpenDetail = { onOpenProduct(product.id) }
            )
        }
    }
}
