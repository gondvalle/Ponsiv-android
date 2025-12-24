package com.ponsiv.features.profile.ui

import androidx.compose.foundation.background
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
import com.ponsiv.core.model.Wardrobe
import com.ponsiv.features.shared.AppViewModel
import com.ponsiv.ui.components.ProductSlideView
import com.ponsiv.ui.components.theme.PonsivColors
import com.ponsiv.ui.components.theme.PonsivSpacing

@Composable
fun WardrobeDetailScreen(
    wardrobe: Wardrobe,
    products: List<Product>,
    appViewModel: AppViewModel,
    onOpenProduct: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PonsivColors.Background)
            .padding(PonsivSpacing.l)
    ) {
        Text(text = wardrobe.name, style = androidx.compose.material3.MaterialTheme.typography.titleLarge)
        Text(
            text = "${products.size} productos",
            color = PonsivColors.SecondaryText,
            modifier = Modifier.padding(bottom = PonsivSpacing.s)
        )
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
