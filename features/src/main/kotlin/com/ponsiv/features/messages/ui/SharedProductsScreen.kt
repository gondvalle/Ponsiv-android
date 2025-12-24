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
import com.ponsiv.core.model.Product
import com.ponsiv.features.shared.AppViewModel
import com.ponsiv.ui.components.ProductSlideView

@Composable
fun SharedProductsScreen(
    products: List<Product>,
    appViewModel: AppViewModel,
    onOpenProduct: (String) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Productos compartidos")
        LazyColumn {
            items(products, key = { it.id }) { product ->
                ProductSlideView(
                    product = product,
                    isLiked = appViewModel.isLiked(product.id),
                    onToggleLike = { appViewModel.toggleLike(product) },
                    onAddToCart = { appViewModel.addToCart(product.id) },
                    onOpenDetail = { onOpenProduct(product.id) }
                )
            }
        }
    }
}
