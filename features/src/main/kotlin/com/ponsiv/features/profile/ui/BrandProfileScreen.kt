package com.ponsiv.features.profile.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ponsiv.features.shared.AppViewModel
import com.ponsiv.ui.components.product.ProductCard
import com.ponsiv.ui.components.theme.PonsivColors
import com.ponsiv.ui.components.theme.PonsivSpacing

@Composable
fun BrandProfileScreen(
    brand: String,
    appViewModel: AppViewModel,
    onMessage: () -> Unit,
    onOpenProducts: (String) -> Unit
) {
    val state by appViewModel.state.collectAsState()
    val products = state.products.filter { it.brand.equals(brand, ignoreCase = true) }
    val followed = appViewModel.isBrandFollowed(brand)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PonsivColors.Background)
            .padding(PonsivSpacing.l)
    ) {
        Text(brand, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(PonsivSpacing.xs))
        Text("${products.size} productos", color = PonsivColors.SecondaryText)

        Spacer(modifier = Modifier.height(PonsivSpacing.m))

        Row(horizontalArrangement = Arrangement.spacedBy(PonsivSpacing.s)) {
            Button(
                onClick = { appViewModel.toggleBrandFollow(brand) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (followed) PonsivColors.SurfaceMuted else PonsivColors.Accent,
                    contentColor = if (followed) PonsivColors.PrimaryText else PonsivColors.Surface
                ),
                modifier = Modifier.weight(1f)
            ) {
                Text(if (followed) "Siguiendo" else "Seguir")
            }
            Button(
                onClick = onMessage,
                colors = ButtonDefaults.buttonColors(
                    containerColor = PonsivColors.SurfaceMuted,
                    contentColor = PonsivColors.PrimaryText
                ),
                modifier = Modifier.weight(1f)
            ) {
                Text("Mensaje")
            }
        }

        Spacer(modifier = Modifier.height(PonsivSpacing.l))

        Text("Catálogo", style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(PonsivSpacing.s))

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            verticalArrangement = Arrangement.spacedBy(PonsivSpacing.m),
            horizontalArrangement = Arrangement.spacedBy(PonsivSpacing.m),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(products, key = { it.id }) { product ->
                ProductCard(
                    product = product,
                    onClick = { onOpenProducts(product.id) }
                )
            }
        }
    }
}
