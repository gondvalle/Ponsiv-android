package com.ponsiv.app.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.ponsiv.app.ui.navigation.AppDestination
import com.ponsiv.features.cart.ui.CartScreen
import com.ponsiv.features.comments.ui.CommentThreadScreen
import com.ponsiv.features.explore.ui.ExploreScreen
import com.ponsiv.features.feed.ui.FeedScreen
import com.ponsiv.features.feed.ui.ProductDetailScreen
import com.ponsiv.features.looks.ui.CreateLookScreen
import com.ponsiv.features.looks.ui.LooksFeedScreen
import com.ponsiv.features.messages.ui.ConversationScreen
import com.ponsiv.features.messages.ui.MessagesScreen
import com.ponsiv.features.profile.ui.PublicProfileScreen
import com.ponsiv.features.shared.AppState
import com.ponsiv.features.shared.AppViewModel
import com.ponsiv.ui.components.BottomBarView
import com.ponsiv.ui.components.MainTab

@Composable
fun MainScaffold(
    appState: AppState,
    appViewModel: AppViewModel
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    Scaffold(
        bottomBar = {
            BottomBarView(
                selected = routeToTab(currentRoute) ?: MainTab.FEED,
                cartCount = appState.cart.itemCount,
                onTabSelected = { tab ->
                    when (tab) {
                        MainTab.FEED -> navController.navigate(AppDestination.Feed.route) { popUpTo(navController.graph.startDestinationId) { inclusive = false } }
                        MainTab.EXPLORE -> navController.navigate(AppDestination.Explore.route)
                        MainTab.LOOKS -> navController.navigate(AppDestination.Looks.route)
                        MainTab.PROFILE -> navController.navigate(AppDestination.Profile.route)
                        MainTab.CART -> navController.navigate(AppDestination.Cart.route)
                    }
                }
            )
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = AppDestination.Feed.route,
            modifier = Modifier.padding(padding)
        ) {
            composable(AppDestination.Feed.route) {
                FeedScreen(appViewModel = appViewModel, onOpenProduct = { id ->
                    navController.navigate("product/$id")
                })
            }
            composable("product/{${AppDestination.PRODUCT_ARG}}") { backStack ->
                val id = backStack.arguments?.getString(AppDestination.PRODUCT_ARG)
                val product = appState.products.firstOrNull { it.id == id }
                if (product != null) {
                    ProductDetailScreen(
                        product = product,
                        onAddToCart = { appViewModel.addToCart(product) }
                    )
                }
            }
            composable(AppDestination.Explore.route) {
                ExploreScreen(
                    onOpenProduct = { id -> navController.navigate("product/$id") },
                    onAddToCart = { id ->
                        appState.products.firstOrNull { it.id == id }?.let { appViewModel.addToCart(it) }
                    }
                )
            }
            composable(AppDestination.Looks.route) {
                LooksFeedScreen(onOpenLook = { /* TODO detail */ })
            }
            composable(AppDestination.Profile.route) {
                PublicProfileScreen(onOpenFollowers = { /* TODO */ })
            }
            composable(AppDestination.Cart.route) {
                CartScreen()
            }
            composable(AppDestination.Messages.route) {
                MessagesScreen(onOpenThread = { threadId ->
                    navController.navigate("conversation/$threadId")
                })
            }
            composable("conversation/{${AppDestination.THREAD_ARG}}") { backStack ->
                val threadId = backStack.arguments?.getString(AppDestination.THREAD_ARG) ?: return@composable
                ConversationScreen(threadId = threadId)
            }
            composable("comments/{${AppDestination.COMMENT_TARGET_ARG}}/{${AppDestination.COMMENT_TYPE_ARG}}") { backStack ->
                val targetId = backStack.arguments?.getString(AppDestination.COMMENT_TARGET_ARG) ?: return@composable
                val type = backStack.arguments?.getString(AppDestination.COMMENT_TYPE_ARG) ?: "PRODUCT"
                CommentThreadScreen(targetId = targetId, type = com.ponsiv.core.model.Comment.ResourceType.valueOf(type))
            }
            composable("createLook") {
                CreateLookScreen(onLookCreated = { navController.popBackStack() })
            }
        }
    }
}

private fun routeToTab(route: String?): MainTab? = when (route) {
    AppDestination.Feed.route -> MainTab.FEED
    AppDestination.Explore.route -> MainTab.EXPLORE
    AppDestination.Looks.route -> MainTab.LOOKS
    AppDestination.Profile.route -> MainTab.PROFILE
    AppDestination.Cart.route -> MainTab.CART
    else -> null
}
