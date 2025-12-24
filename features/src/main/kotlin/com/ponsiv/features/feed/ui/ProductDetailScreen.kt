package com.ponsiv.features.feed.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ponsiv.core.model.Product
import com.ponsiv.ui.components.RemoteImageView

@Composable
fun ProductDetailScreen(
    product: Product,
    onAddToCart: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        RemoteImageView(url = product.imagePaths.firstOrNull(), modifier = Modifier.weight(1f))
        Text(product.title, style = MaterialTheme.typography.headlineMedium)
        Text(product.brand, style = MaterialTheme.typography.labelLarge)
        Text(product.displayPrice, style = MaterialTheme.typography.titleMedium)
        product.description?.let {
            Text(it, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 8.dp))
        }
        Button(onClick = onAddToCart, modifier = Modifier.padding(top = 16.dp)) {
            Text("Añadir al carrito")
        }
    }
}
