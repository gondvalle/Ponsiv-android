package com.ponsiv.features.cart.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.ponsiv.features.cart.viewmodel.CartViewModel

@Composable
fun CartScreen(
    viewModel: CartViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        state.cart.quantities.forEach { (productId, quantity) ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            ) {
                Text("Producto $productId")
                Text("x$quantity", modifier = Modifier.padding(start = 8.dp))
                Button(onClick = { viewModel.increment(productId) }, modifier = Modifier.padding(start = 8.dp)) {
                    Text("+")
                }
                Button(onClick = { viewModel.decrement(productId) }, modifier = Modifier.padding(start = 4.dp)) {
                    Text("-")
                }
            }
        }
        Text("Total de artículos: ${state.cart.itemCount}")
    }
}
