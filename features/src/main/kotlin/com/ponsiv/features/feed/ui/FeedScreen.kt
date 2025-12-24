package com.ponsiv.features.feed.ui

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.ponsiv.features.shared.AppViewModel
import com.ponsiv.ui.components.product.ProductSlide
import com.ponsiv.ui.components.theme.PonsivColors

enum class FeedFilter(val label: String) {
    ForYou("Para ti"),
    Following("Siguiendo")
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun FeedScreen(
    appViewModel: AppViewModel,
    onOpenProduct: (String) -> Unit,
    onOpenBrand: (String) -> Unit
) {
    val state by appViewModel.state.collectAsState()
    val selectedFilter = remember { mutableStateOf(FeedFilter.ForYou) }
    val followedBrands = state.userPreferences.followedBrands.toSet()
    val context = LocalContext.current

    val baseProducts = state.products
    val filtered = if (selectedFilter.value == FeedFilter.Following) {
        baseProducts.filter { followedBrands.contains(it.brand) }
    } else {
        baseProducts
    }

    val pagerState = rememberPagerState(pageCount = { filtered.size.coerceAtLeast(1) })

    Column(modifier = Modifier.fillMaxSize().background(PonsivColors.Background)) {
        FeedFilterTabs(
            selected = selectedFilter.value,
            onSelect = { selectedFilter.value = it }
        )
        if (filtered.isEmpty()) {
            Column(modifier = Modifier.fillMaxSize().padding(32.dp)) {
                Text("No sigues a ninguna marca", style = MaterialTheme.typography.titleMedium)
                Text("Explora marcas y síguelas para ver sus productos aquí.")
            }
        } else {
            VerticalPager(state = pagerState, modifier = Modifier.fillMaxSize()) { page ->
                val product = filtered[page]
                ProductSlide(
                    product = product,
                    isLiked = appViewModel.isLiked(product.id),
                    isInWardrobe = appViewModel.isInWardrobe(product.id),
                    onLikeClick = { appViewModel.toggleLike(product) },
                    onWardrobeClick = { appViewModel.toggleWardrobe(product) },
                    onAddToCartClick = { appViewModel.addToCart(product.id) },
                    onShareClick = {
                        val sendIntent = android.content.Intent().apply {
                            action = android.content.Intent.ACTION_SEND
                            putExtra(android.content.Intent.EXTRA_TEXT, "${product.brand} · ${product.title}")
                            type = "text/plain"
                        }
                        val shareIntent = android.content.Intent.createChooser(sendIntent, null)
                        context.startActivity(shareIntent)
                    },
                    onProductClick = { onOpenProduct(product.id) },
                    onBrandClick = { onOpenBrand(product.brand) }
                )
            }
        }
    }
}

@Composable
private fun FeedFilterTabs(
    selected: FeedFilter,
    onSelect: (FeedFilter) -> Unit
) {
    Row(modifier = Modifier.padding(16.dp)) {
        FeedFilter.values().forEach { filter ->
            val isSelected = filter == selected
            val color = if (isSelected) PonsivColors.Accent else PonsivColors.SecondaryText
            Text(
                text = filter.label,
                color = color,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier
                    .padding(end = 16.dp)
                    .background(PonsivColors.Surface)
                    .padding(8.dp)
                    .clickable { onSelect(filter) }
            )
        }
    }
}
