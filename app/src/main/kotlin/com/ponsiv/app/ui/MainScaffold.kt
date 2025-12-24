package com.ponsiv.app.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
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
import com.ponsiv.features.feed.ui.LikedFeedScreen
import com.ponsiv.features.looks.ui.CreateLookScreen
import com.ponsiv.features.looks.ui.LookDetailScreen
import com.ponsiv.features.looks.ui.LookEditScreen
import com.ponsiv.features.looks.ui.LookInfoScreen
import com.ponsiv.features.looks.ui.LooksFeedScreen
import com.ponsiv.features.looks.ui.LooksScreen
import com.ponsiv.features.messages.ui.ConversationScreen
import com.ponsiv.features.messages.ui.DirectConversationDetailsScreen
import com.ponsiv.features.messages.ui.GroupDetailsScreen
import com.ponsiv.features.messages.ui.GroupParticipantsScreen
import com.ponsiv.features.messages.ui.MessagesScreen
import com.ponsiv.features.messages.ui.SharedPhotosScreen
import com.ponsiv.features.messages.ui.SharedProductsScreen
import com.ponsiv.features.profile.ui.BrandProfileScreen
import com.ponsiv.features.profile.ui.EditProfileScreen
import com.ponsiv.features.profile.ui.FollowListScreen
import com.ponsiv.features.profile.ui.ProfileScreen
import com.ponsiv.features.profile.ui.ProfileShareScreen
import com.ponsiv.features.profile.ui.PublicProfileScreen
import com.ponsiv.features.settings.ui.SettingsScreen
import com.ponsiv.features.profile.ui.WardrobeDetailScreen
import com.ponsiv.features.profile.ui.WardrobeEditScreen
import com.ponsiv.features.product.ui.ProductDetailScreen
import com.ponsiv.features.shared.AppState
import com.ponsiv.features.shared.AppViewModel
import com.ponsiv.features.shared.FollowListKind
import com.ponsiv.ui.components.BottomBarView
import com.ponsiv.ui.components.MainTab
import java.util.UUID
import kotlinx.coroutines.launch

@Composable
fun MainScaffold(
    appState: AppState,
    appViewModel: AppViewModel
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    var sharedProducts by remember { mutableStateOf<List<com.ponsiv.core.model.Product>>(emptyList()) }
    var sharedPhotos by remember { mutableStateOf<List<String>>(emptyList()) }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val showBottomBar = routeToTab(currentRoute) != null

    Scaffold(
        bottomBar = {
            AnimatedVisibility(
                visible = showBottomBar,
                enter = slideInVertically { it },
                exit = slideOutVertically { it }
            ) {
                BottomBarView(
                    selected = routeToTab(currentRoute) ?: MainTab.FEED,
                    cartCount = appState.cart.quantities.values.sum(),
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
                }, onOpenBrand = { brand ->
                    navController.navigate("brandProfile/$brand")
                })
            }
            composable("product/{${AppDestination.PRODUCT_ARG}}") { backStack ->
                val id = backStack.arguments?.getString(AppDestination.PRODUCT_ARG)
                val product = appState.products.firstOrNull { it.id == id }
                if (product != null) {
                    ProductDetailScreen(
                        product = product,
                        isInWardrobe = appViewModel.isInWardrobe(product.id),
                        isLiked = appViewModel.isLiked(product.id),
                        onBack = { navController.popBackStack() },
                        onAddToCart = { appViewModel.addToCart(product.id) },
                        onToggleWardrobe = { appViewModel.toggleWardrobe(product) },
                        onToggleLike = { appViewModel.toggleLike(product) },
                        onBrandClick = { navController.navigate("brandProfile/${product.brand}") },
                        onShare = {
                            val sendIntent = android.content.Intent().apply {
                                action = android.content.Intent.ACTION_SEND
                                putExtra(android.content.Intent.EXTRA_TEXT, "${product.brand} · ${product.title}")
                                type = "text/plain"
                            }
                            val shareIntent = android.content.Intent.createChooser(sendIntent, null)
                            context.startActivity(shareIntent)
                        }
                    )
                }
            }
            composable("lookDetail/{${AppDestination.LOOK_ARG}}?fromProfile={${AppDestination.FROM_PROFILE_ARG}}") { backStack ->
                val lookId = backStack.arguments?.getString(AppDestination.LOOK_ARG) ?: return@composable
                val looks = appState.looks
                LookDetailScreen(
                    looks = looks,
                    startLookId = lookId,
                    appViewModel = appViewModel,
                    onOpenInfo = { navController.navigate("lookInfo/${it.id}") },
                    onOpenProfile = { userId -> navController.navigate("userProfile/$userId") },
                    onOpenProduct = { productId -> navController.navigate("product/$productId") },
                    onOpenComments = { look ->
                        navController.navigate("comments/${look.id}/LOOK")
                    }
                )
            }
            composable("lookInfo/{${AppDestination.LOOK_ARG}}") { backStack ->
                val lookId = backStack.arguments?.getString(AppDestination.LOOK_ARG) ?: return@composable
                val look = appState.looks.firstOrNull { it.id == lookId } ?: return@composable
                val products = look.referencedProductIDs.mapNotNull { id -> appState.products.firstOrNull { it.id == id } }
                LookInfoScreen(
                    look = look,
                    coverUrl = appViewModel.lookCover(look),
                    galleryUrls = appViewModel.lookGallery(look),
                    products = products,
                    onSelectProduct = { product -> navController.navigate("product/${product.id}") }
                )
            }
            composable("lookEdit/{${AppDestination.LOOK_ARG}}") { backStack ->
                val lookId = backStack.arguments?.getString(AppDestination.LOOK_ARG) ?: return@composable
                val look = appState.looks.firstOrNull { it.id == lookId } ?: return@composable
                LookEditScreen(look = look, appViewModel = appViewModel, onSaved = { navController.popBackStack() })
            }
            composable(AppDestination.Explore.route) {
                ExploreScreen(
                    onOpenProduct = { id -> navController.navigate("product/$id") },
                    onAddToCart = { id ->
                        appViewModel.addToCart(id)
                    },
                    appViewModel = appViewModel
                )
            }
            composable(AppDestination.Looks.route) {
                LooksScreen(
                    onEditLook = { id -> navController.navigate("lookEdit/$id") },
                    onOpenLookInfo = { id -> navController.navigate("lookInfo/$id") },
                    onCreateLook = { navController.navigate(AppDestination.CreateLook.route) }
                )
            }
            composable(AppDestination.Profile.route) {
                ProfileScreen(
                    appViewModel = appViewModel,
                    onEditProfile = { navController.navigate(AppDestination.EditProfile.route) },
                    onShareProfile = {
                        val userId = appState.user?.id?.toString() ?: return@ProfileScreen
                        navController.navigate("profileShare/$userId")
                    },
                    onOpenFollowers = {
                        val userId = appState.user?.id?.toString() ?: return@ProfileScreen
                        navController.navigate("followList/followers/$userId")
                    },
                    onOpenFollowing = {
                        val userId = appState.user?.id?.toString() ?: return@ProfileScreen
                        navController.navigate("followList/following/$userId")
                    },
                    onOpenSettings = { navController.navigate("settings") },
                    onOpenWardrobe = { wardrobeId ->
                        navController.navigate("wardrobe/$wardrobeId?isAll=false")
                    },
                    onOpenLookInfo = { lookId ->
                        navController.navigate("lookInfo/$lookId")
                    }
                )
            }
            composable(AppDestination.Cart.route) {
                CartScreen(appViewModel = appViewModel)
            }
            composable(AppDestination.Messages.route) {
                MessagesScreen(appViewModel = appViewModel, onOpenThread = { threadId ->
                    navController.navigate("conversation/$threadId")
                })
            }
            composable("conversation/{${AppDestination.THREAD_ARG}}") { backStack ->
                val threadId = backStack.arguments?.getString(AppDestination.THREAD_ARG) ?: return@composable
                ConversationScreen(
                    threadId = threadId,
                    appViewModel = appViewModel,
                    onBack = { navController.popBackStack() },
                    onOpenDetails = { id, isGroup ->
                        if (isGroup) {
                            navController.navigate("groupDetail/$id")
                        } else {
                            navController.navigate("directConversationDetail/$id")
                        }
                    },
                    onOpenProduct = { id -> navController.navigate("product/$id") },
                    onOpenLook = { id -> navController.navigate("lookInfo/$id") }
                )
            }
            composable("groupDetail/{${AppDestination.THREAD_ARG}}") { backStack ->
                val threadId = backStack.arguments?.getString(AppDestination.THREAD_ARG) ?: return@composable
                GroupDetailsScreen(
                    threadId = threadId,
                    appViewModel = appViewModel,
                    onOpenParticipants = { navController.navigate("groupParticipants/$threadId") },
                    onOpenSharedProducts = {
                        sharedProducts = appViewModel.state.value.messageThreads
                            .firstOrNull { it.id == threadId }
                            ?.messages
                            ?.mapNotNull { msg ->
                                msg.productID?.let { id -> appState.products.firstOrNull { it.id == id } }
                            }
                            ?.distinctBy { it.id }
                            .orEmpty()
                        navController.navigate(AppDestination.SharedProducts.route)
                    },
                    onOpenSharedPhotos = {
                        sharedPhotos = appViewModel.state.value.messageThreads
                            .firstOrNull { it.id == threadId }
                            ?.messages
                            ?.mapNotNull { it.imageKey }
                            ?.distinct()
                            .orEmpty()
                        navController.navigate(AppDestination.SharedPhotos.route)
                    },
                    onLeaveGroup = { navController.popBackStack() }
                )
            }
            composable("directConversationDetail/{${AppDestination.THREAD_ARG}}") { backStack ->
                val threadId = backStack.arguments?.getString(AppDestination.THREAD_ARG) ?: return@composable
                DirectConversationDetailsScreen(
                    threadId = threadId,
                    appViewModel = appViewModel,
                    onOpenSharedProducts = {
                        sharedProducts = appViewModel.state.value.messageThreads
                            .firstOrNull { it.id == threadId }
                            ?.messages
                            ?.mapNotNull { msg ->
                                msg.productID?.let { id -> appState.products.firstOrNull { it.id == id } }
                            }
                            ?.distinctBy { it.id }
                            .orEmpty()
                        navController.navigate(AppDestination.SharedProducts.route)
                    },
                    onOpenSharedPhotos = {
                        sharedPhotos = appViewModel.state.value.messageThreads
                            .firstOrNull { it.id == threadId }
                            ?.messages
                            ?.mapNotNull { it.imageKey }
                            ?.distinct()
                            .orEmpty()
                        navController.navigate(AppDestination.SharedPhotos.route)
                    }
                )
            }
            composable("groupParticipants/{${AppDestination.THREAD_ARG}}") { backStack ->
                val threadId = backStack.arguments?.getString(AppDestination.THREAD_ARG) ?: return@composable
                GroupParticipantsScreen(threadId = threadId, onOpenMember = { id ->
                    navController.navigate("userProfile/$id")
                })
            }
            composable(AppDestination.SharedProducts.route) {
                SharedProductsScreen(products = sharedProducts, appViewModel = appViewModel, onOpenProduct = { id ->
                    navController.navigate("product/$id")
                })
            }
            composable(AppDestination.SharedPhotos.route) {
                SharedPhotosScreen(urls = sharedPhotos, appViewModel = appViewModel)
            }
            composable("comments/{${AppDestination.COMMENT_TARGET_ARG}}/{${AppDestination.COMMENT_TYPE_ARG}}") { backStack ->
                val targetId = backStack.arguments?.getString(AppDestination.COMMENT_TARGET_ARG) ?: return@composable
                val type = backStack.arguments?.getString(AppDestination.COMMENT_TYPE_ARG) ?: "PRODUCT"
                CommentThreadScreen(targetId = targetId, type = com.ponsiv.core.model.Comment.ResourceType.valueOf(type))
            }
            composable("createLook") {
                CreateLookScreen(
                    appViewModel = appViewModel,
                    onLookCreated = { navController.popBackStack() }
                )
            }
            composable("userProfile/{${AppDestination.USER_ARG}}") { backStack ->
                val userId = backStack.arguments?.getString(AppDestination.USER_ARG) ?: return@composable
                PublicProfileScreen(
                    userId = userId,
                    appViewModel = appViewModel,
                    onOpenFollowers = { navController.navigate("followList/followers/$userId") },
                    onMessage = { targetId ->
                        scope.launch {
                            val thread = appViewModel.ensureDirectThread(UUID.fromString(targetId))
                            if (thread != null) {
                                navController.navigate("conversation/${thread.id}")
                            } else {
                                navController.navigate(AppDestination.Messages.route)
                            }
                        }
                    },
                    onOpenLookInfo = { look ->
                        navController.navigate("lookInfo/${look.id}")
                    }
                )
            }
            composable("brandProfile/{${AppDestination.BRAND_ARG}}") { backStack ->
                val brand = backStack.arguments?.getString(AppDestination.BRAND_ARG) ?: return@composable
                BrandProfileScreen(
                    brand = brand,
                    appViewModel = appViewModel,
                    onMessage = { navController.navigate(AppDestination.Messages.route) },
                    onOpenProducts = { id -> navController.navigate("product/$id") }
                )
            }
            composable("followList/{${AppDestination.FOLLOW_KIND_ARG}}/{${AppDestination.USER_ARG}}") { backStack ->
                val kind = backStack.arguments?.getString(AppDestination.FOLLOW_KIND_ARG) ?: "followers"
                val userId = backStack.arguments?.getString(AppDestination.USER_ARG) ?: return@composable
                val parsed = if (kind == "following") {
                    FollowListKind.Following(UUID.fromString(userId))
                } else {
                    FollowListKind.Followers(UUID.fromString(userId))
                }
                FollowListScreen(kind = parsed, onSelectUser = { id ->
                    navController.navigate("userProfile/$id")
                }, appViewModel = appViewModel)
            }
            composable("editProfile") {
                EditProfileScreen(appViewModel = appViewModel, onDone = { navController.popBackStack() })
            }
            composable("profileShare/{${AppDestination.USER_ARG}}") { backStack ->
                val userId = backStack.arguments?.getString(AppDestination.USER_ARG) ?: return@composable
                ProfileShareScreen(userId = userId)
            }
            composable("looksFeed/{${AppDestination.LOOK_ARG}}?fromProfile={${AppDestination.FROM_PROFILE_ARG}}") { backStack ->
                LooksFeedScreen(
                    appViewModel = appViewModel,
                    onOpenLook = { id -> navController.navigate("lookInfo/$id") },
                    onOpenProfile = { id -> navController.navigate("userProfile/$id") },
                    onOpenProduct = { id -> navController.navigate("product/$id") },
                    onOpenComments = { id -> navController.navigate("comments/$id/LOOK") }
                )
            }
            composable("likedFeed/{${AppDestination.OWNER_ARG}}/{${AppDestination.START_ARG}}") { backStack ->
                val ownerId = backStack.arguments?.getString(AppDestination.OWNER_ARG) ?: return@composable
                val items = appViewModel.likedResources(UUID.fromString(ownerId))
                LikedFeedScreen(
                    items = items,
                    appViewModel = appViewModel,
                    onOpenProduct = { id -> navController.navigate("product/$id") },
                    onOpenLook = { id -> navController.navigate("lookInfo/$id") }
                )
            }
            composable("wardrobe/{${AppDestination.WARDROBE_ARG}}?isAll={${AppDestination.IS_ALL_ARG}}") { backStack ->
                val wardrobeId = backStack.arguments?.getString(AppDestination.WARDROBE_ARG) ?: return@composable
                val wardrobe = appState.wardrobesByUser[appState.user?.id]?.firstOrNull { it.id.toString() == wardrobeId } ?: return@composable
                val products = wardrobe.productIDs.mapNotNull { id -> appState.products.firstOrNull { it.id == id } }
                WardrobeDetailScreen(
                    wardrobe = wardrobe,
                    products = products,
                    appViewModel = appViewModel,
                    onOpenProduct = { id -> navController.navigate("product/$id") }
                )
            }
            composable("editWardrobe/{${AppDestination.WARDROBE_ARG}}?isAll={${AppDestination.IS_ALL_ARG}}") { backStack ->
                val wardrobeId = backStack.arguments?.getString(AppDestination.WARDROBE_ARG) ?: return@composable
                val wardrobe = appState.wardrobesByUser[appState.user?.id]?.firstOrNull { it.id.toString() == wardrobeId } ?: return@composable
                WardrobeEditScreen(wardrobe = wardrobe, appViewModel = appViewModel, onClose = { navController.popBackStack() })
            }
            composable("settings") {
                SettingsScreen(
                    onBack = { navController.popBackStack() },
                    onEditProfile = { navController.navigate(AppDestination.EditProfile.route) },
                    onNotifications = {},
                    onPrivacy = {},
                    onHelp = {},
                    onAbout = {},
                    onLogout = { appViewModel.logout() }
                )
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
