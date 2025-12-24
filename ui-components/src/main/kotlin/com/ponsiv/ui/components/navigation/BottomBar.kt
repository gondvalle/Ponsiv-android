package com.ponsiv.ui.components.navigation

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ponsiv.ui.components.theme.PonsivColors

enum class MainTab(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    FEED("Feed", Icons.Filled.Home, Icons.Outlined.Home),
    EXPLORE("Explorar", Icons.Filled.Search, Icons.Outlined.Search),
    LOOKS("Looks", Icons.Filled.Favorite, Icons.Outlined.FavoriteBorder),
    CART("Carrito", Icons.Filled.ShoppingCart, Icons.Outlined.ShoppingCart),
    PROFILE("Perfil", Icons.Filled.Person, Icons.Outlined.Person)
}

@Composable
fun PonsivBottomBar(
    selectedTab: MainTab,
    onTabSelected: (MainTab) -> Unit,
    cartItemCount: Int = 0,
    modifier: Modifier = Modifier
) {
    NavigationBar(
        modifier = modifier,
        containerColor = PonsivColors.Surface,
        contentColor = PonsivColors.PrimaryText,
        tonalElevation = 0.dp
    ) {
        MainTab.entries.forEach { tab ->
            val isSelected = selectedTab == tab

            NavigationBarItem(
                selected = isSelected,
                onClick = { onTabSelected(tab) },
                icon = {
                    if (tab == MainTab.CART && cartItemCount > 0) {
                        BadgedBox(
                            badge = {
                                Badge(
                                    containerColor = PonsivColors.Destructive,
                                    contentColor = PonsivColors.Surface
                                ) {
                                    Text(
                                        text = if (cartItemCount > 99) "99+" else cartItemCount.toString(),
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        ) {
                            Icon(
                                imageVector = if (isSelected) tab.selectedIcon else tab.unselectedIcon,
                                contentDescription = tab.label
                            )
                        }
                    } else {
                        Icon(
                            imageVector = if (isSelected) tab.selectedIcon else tab.unselectedIcon,
                            contentDescription = tab.label
                        )
                    }
                },
                label = {
                    Text(
                        text = tab.label,
                        fontSize = 11.sp,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = PonsivColors.Accent,
                    selectedTextColor = PonsivColors.Accent,
                    unselectedIconColor = PonsivColors.SecondaryText,
                    unselectedTextColor = PonsivColors.SecondaryText,
                    indicatorColor = PonsivColors.Surface
                )
            )
        }
    }
}
