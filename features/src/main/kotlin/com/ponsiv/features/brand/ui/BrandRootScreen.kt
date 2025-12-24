package com.ponsiv.features.brand.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ponsiv.features.shared.AppViewModel
import com.ponsiv.ui.components.theme.PonsivColors
import com.ponsiv.ui.components.theme.PonsivSpacing

@Composable
fun BrandRootScreen(
    brand: String,
    appViewModel: AppViewModel
) {
    val state by appViewModel.state.collectAsState()
    val brandOrders = state.orders.filter { it.brand.equals(brand, ignoreCase = true) }
    val totalOrders = brandOrders.size
    val shipped = brandOrders.count { it.status.name.contains("Shipped", ignoreCase = true) }
    val delivered = brandOrders.count { it.status.name.contains("Delivered", ignoreCase = true) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(PonsivColors.Background)
            .padding(PonsivSpacing.l),
        verticalArrangement = Arrangement.spacedBy(PonsivSpacing.m)
    ) {
        item {
            Text("Panel de marca", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Text(brand, style = MaterialTheme.typography.titleMedium, color = PonsivColors.SecondaryText)
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(PonsivSpacing.m)) {
                StatCard(label = "Pedidos", value = totalOrders.toString(), modifier = Modifier.weight(1f))
                StatCard(label = "Enviados", value = shipped.toString(), modifier = Modifier.weight(1f))
                StatCard(label = "Entregados", value = delivered.toString(), modifier = Modifier.weight(1f))
            }
        }

        item {
            Text("Pedidos recientes", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(4.dp))
        }

        items(brandOrders, key = { it.id }) { order ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(PonsivSpacing.m)) {
                    Text(order.title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                    Text("Talla ${order.size}", color = PonsivColors.SecondaryText)
                    Text("Estado: ${order.status.label}", color = PonsivColors.Accent)
                }
            }
        }
    }
}

@Composable
private fun StatCard(label: String, value: String, modifier: Modifier = Modifier) {
    Card(modifier = modifier) {
        Column(modifier = Modifier.padding(PonsivSpacing.m)) {
            Text(value, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text(label, style = MaterialTheme.typography.labelMedium, color = PonsivColors.SecondaryText)
        }
    }
}
