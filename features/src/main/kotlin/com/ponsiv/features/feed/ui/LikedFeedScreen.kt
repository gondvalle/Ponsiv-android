package com.ponsiv.features.feed.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ponsiv.features.shared.LikedResource
import com.ponsiv.features.shared.AppViewModel
import com.ponsiv.ui.components.LookFeedSlideView
import com.ponsiv.ui.components.ProductSlideView

@Composable
fun LikedFeedScreen(
    items: List<LikedResource>,
    appViewModel: AppViewModel,
    onOpenProduct: (String) -> Unit,
    onOpenLook: (String) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Likes")
        LazyColumn {
            items(items, key = { item ->
                when (item) {
                    is LikedResource.ProductItem -> "p-${item.product.id}"
                    is LikedResource.LookItem -> "l-${item.look.id}"
                }
            }) { item ->
                when (item) {
                    is LikedResource.ProductItem -> {
                        ProductSlideView(
                            product = item.product,
                            isLiked = appViewModel.isLiked(item.product.id),
                            onToggleLike = { appViewModel.toggleLike(item.product) },
                            onAddToCart = { appViewModel.addToCart(item.product.id) },
                            onOpenDetail = { onOpenProduct(item.product.id) }
                        )
                    }
                    is LikedResource.LookItem -> {
                        LookFeedSlideView(look = item.look) { onOpenLook(item.look.id) }
                    }
                }
            }
        }
    }
}
