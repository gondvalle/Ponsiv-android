package com.ponsiv.features.cart.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.shape.RoundedCornerShape
import com.ponsiv.core.model.FormatterUtils
import com.ponsiv.core.model.Product
import com.ponsiv.features.shared.AppViewModel
import com.ponsiv.ui.components.common.PonsivAsyncImage
import com.ponsiv.ui.components.theme.PonsivColors
import com.ponsiv.ui.components.theme.PonsivRadii
import com.ponsiv.ui.components.theme.PonsivSpacing

@Composable
fun CartScreen(
    appViewModel: AppViewModel
) {
    val state by appViewModel.state.collectAsState()
    val products = state.products.associateBy { it.id }
    val cartItems = state.cart.quantities.mapNotNull { (id, qty) ->
        products[id]?.let { CartItem(it, qty) }
    }
    val total = state.cart.total(state.products)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PonsivColors.Background)
            .padding(PonsivSpacing.l),
        verticalArrangement = Arrangement.spacedBy(PonsivSpacing.m)
    ) {
        Text("Carrito", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(PonsivSpacing.s)
        ) {
            items(cartItems, key = { it.product.id }) { item ->
                CartItemRow(
                    item = item,
                    onIncrement = { appViewModel.addToCart(item.product.id) },
                    onDecrement = { appViewModel.removeFromCart(item.product.id) }
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(PonsivColors.Surface)
                .padding(PonsivSpacing.m)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Total", style = MaterialTheme.typography.titleMedium)
                Text(
                    FormatterUtils.formatPrice(total),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.size(PonsivSpacing.s))
            Button(
                onClick = { appViewModel.placeOrder() },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = PonsivColors.Accent,
                    contentColor = PonsivColors.Surface
                ),
                enabled = cartItems.isNotEmpty()
            ) {
                Text("Finalizar compra")
            }
        }
    }
}

private data class CartItem(
    val product: Product,
    val quantity: Int
)

@Composable
private fun CartItemRow(
    item: CartItem,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = androidx.compose.foundation.shape.RoundedCornerShape(PonsivRadii.m)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(PonsivSpacing.m),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PonsivAsyncImage(
                imageUrl = item.product.imagePaths.firstOrNull(),
                contentDescription = item.product.title,
                modifier = Modifier
                    .size(72.dp)
                    .background(PonsivColors.SurfaceMuted, shape = RoundedCornerShape(PonsivRadii.s))
            )
            Spacer(modifier = Modifier.size(PonsivSpacing.m))
            Column(modifier = Modifier.weight(1f)) {
                Text(item.product.brand, style = MaterialTheme.typography.labelSmall, color = PonsivColors.SecondaryText)
                Text(item.product.title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                Text(item.product.displayPrice, style = MaterialTheme.typography.bodyMedium)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onDecrement) {
                    Icon(Icons.Default.Remove, contentDescription = "Quitar")
                }
                Text(item.quantity.toString(), style = MaterialTheme.typography.titleMedium)
                IconButton(onClick = onIncrement) {
                    Icon(Icons.Default.Add, contentDescription = "Agregar")
                }
            }
        }
    }
}
