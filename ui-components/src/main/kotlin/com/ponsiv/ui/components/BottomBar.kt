package com.ponsiv.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Style
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetScaffoldState
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector

enum class MainTab(val label: String, val icon: ImageVector) {
    FEED("Feed", Icons.Default.Home),
    EXPLORE("Explorar", Icons.Default.Explore),
    LOOKS("Looks", Icons.Default.Style),
    PROFILE("Perfil", Icons.Default.Person),
    CART("Carrito", Icons.Default.ShoppingBag)
}

@Composable
fun BottomBarView(
    selected: MainTab,
    cartCount: Int,
    onTabSelected: (MainTab) -> Unit
) {
    BottomAppBar(containerColor = MaterialTheme.colorScheme.surface) {
        MainTab.values().forEach { tab ->
            val content: @Composable () -> Unit = {
                Icon(imageVector = tab.icon, contentDescription = tab.label)
            }
            IconButton(onClick = { onTabSelected(tab) }) {
                if (tab == MainTab.CART && cartCount > 0) {
                    BadgedBox(badge = { Text(cartCount.toString()) }) { content() }
                } else {
                    content()
                }
            }
        }
    }
}
