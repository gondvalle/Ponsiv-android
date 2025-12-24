package com.ponsiv.features.profile.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.ponsiv.core.model.Look
import com.ponsiv.core.model.User
import com.ponsiv.features.shared.AppState
import com.ponsiv.ui.components.common.EmptyState
import com.ponsiv.ui.components.common.PonsivAsyncImage
import com.ponsiv.ui.components.navigation.PonsivTopBar
import com.ponsiv.ui.components.theme.PonsivColors
import com.ponsiv.ui.components.theme.PonsivRadii
import com.ponsiv.ui.components.theme.PonsivSpacing

enum class ProfileTab {
    LOOKS,
    WARDROBE,
    ORDERS
}

@Composable
fun ProfileScreen(
    appState: AppState,
    onEditProfile: () -> Unit,
    onSettings: () -> Unit,
    onLogout: () -> Unit,
    onLookClick: (Look) -> Unit,
    onProductClick: (String) -> Unit,
    onFollowersClick: () -> Unit,
    onFollowingClick: () -> Unit
) {
    val user = appState.user ?: return

    var selectedTab by remember { mutableStateOf(ProfileTab.LOOKS) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PonsivColors.Background)
    ) {
        // Top bar
        PonsivTopBar(
            title = "@${user.handle}",
            centerTitle = true,
            actions = {
                IconButton(onClick = onSettings) {
                    Icon(Icons.Default.Settings, contentDescription = "Configuración")
                }
            }
        )

        // Profile header
        ProfileHeader(
            user = user,
            looksCount = appState.looksByUser(user.id.toString()).size,
            followersCount = 0, // TODO: Load from state
            followingCount = 0, // TODO: Load from state
            onEditProfile = onEditProfile,
            onFollowersClick = onFollowersClick,
            onFollowingClick = onFollowingClick
        )

        // Tabs
        TabRow(
            selectedTabIndex = selectedTab.ordinal,
            containerColor = PonsivColors.Surface,
            contentColor = PonsivColors.Accent
        ) {
            Tab(
                selected = selectedTab == ProfileTab.LOOKS,
                onClick = { selectedTab = ProfileTab.LOOKS },
                icon = { Icon(Icons.Outlined.Favorite, contentDescription = "Looks") }
            )
            Tab(
                selected = selectedTab == ProfileTab.WARDROBE,
                onClick = { selectedTab = ProfileTab.WARDROBE },
                icon = { Icon(Icons.Outlined.Checkroom, contentDescription = "Armario") }
            )
            Tab(
                selected = selectedTab == ProfileTab.ORDERS,
                onClick = { selectedTab = ProfileTab.ORDERS },
                icon = { Icon(Icons.Outlined.Receipt, contentDescription = "Pedidos") }
            )
        }

        // Tab content
        when (selectedTab) {
            ProfileTab.LOOKS -> {
                val userLooks = appState.looksByUser(user.id.toString())
                if (userLooks.isEmpty()) {
                    EmptyState(
                        title = "No tienes looks",
                        subtitle = "Crea tu primer look para compartirlo",
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(3),
                        contentPadding = PaddingValues(PonsivSpacing.xs),
                        horizontalArrangement = Arrangement.spacedBy(PonsivSpacing.xs),
                        verticalArrangement = Arrangement.spacedBy(PonsivSpacing.xs)
                    ) {
                        items(userLooks) { look ->
                            PonsivAsyncImage(
                                imageUrl = look.coverPath,
                                contentDescription = look.title,
                                modifier = Modifier
                                    .aspectRatio(1f)
                                    .clickable { onLookClick(look) },
                                contentScale = ContentScale.Crop
                            )
                        }
                    }
                }
            }
            ProfileTab.WARDROBE -> {
                val wardrobeProducts = appState.wardrobeProductIDs.mapNotNull { appState.productById(it) }
                if (wardrobeProducts.isEmpty()) {
                    EmptyState(
                        title = "Tu armario está vacío",
                        subtitle = "Guarda productos que te gusten",
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(3),
                        contentPadding = PaddingValues(PonsivSpacing.xs),
                        horizontalArrangement = Arrangement.spacedBy(PonsivSpacing.xs),
                        verticalArrangement = Arrangement.spacedBy(PonsivSpacing.xs)
                    ) {
                        items(wardrobeProducts) { product ->
                            PonsivAsyncImage(
                                imageUrl = product.imagePaths.firstOrNull(),
                                contentDescription = product.title,
                                modifier = Modifier
                                    .aspectRatio(1f)
                                    .clickable { onProductClick(product.id) },
                                contentScale = ContentScale.Crop
                            )
                        }
                    }
                }
            }
            ProfileTab.ORDERS -> {
                if (appState.orders.isEmpty()) {
                    EmptyState(
                        title = "No tienes pedidos",
                        subtitle = "Tus compras aparecerán aquí",
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    // TODO: Implement orders list
                }
            }
        }
    }
}

@Composable
private fun ProfileHeader(
    user: User,
    looksCount: Int,
    followersCount: Int,
    followingCount: Int,
    onEditProfile: () -> Unit,
    onFollowersClick: () -> Unit,
    onFollowingClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(PonsivColors.Surface)
            .padding(PonsivSpacing.l),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Avatar
        if (user.avatarPath != null) {
            PonsivAsyncImage(
                imageUrl = user.avatarPath,
                contentDescription = user.name,
                modifier = Modifier
                    .size(80.dp)
                    .clip(CircleShape),
                contentScale = ContentScale.Crop
            )
        } else {
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(CircleShape)
                    .background(PonsivColors.AccentMuted),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = user.initials,
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.Bold
                    ),
                    color = PonsivColors.PrimaryText
                )
            }
        }

        Spacer(modifier = Modifier.height(PonsivSpacing.m))

        // Name
        Text(
            text = user.name,
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
        )

        // Bio
        if (!user.bio.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(PonsivSpacing.xs))
            Text(
                text = user.bio,
                style = MaterialTheme.typography.bodyMedium,
                color = PonsivColors.SecondaryText,
                textAlign = TextAlign.Center
            )
        }

        Spacer(modifier = Modifier.height(PonsivSpacing.l))

        // Stats
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            StatItem(value = looksCount.toString(), label = "Looks")
            StatItem(
                value = followersCount.toString(),
                label = "Seguidores",
                onClick = onFollowersClick
            )
            StatItem(
                value = followingCount.toString(),
                label = "Siguiendo",
                onClick = onFollowingClick
            )
        }

        Spacer(modifier = Modifier.height(PonsivSpacing.l))

        // Edit profile button
        OutlinedButton(
            onClick = onEditProfile,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(PonsivRadii.s)
        ) {
            Text("Editar perfil")
        }
    }
}

@Composable
private fun StatItem(
    value: String,
    label: String,
    onClick: (() -> Unit)? = null
) {
    Column(
        modifier = Modifier
            .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier)
            .padding(PonsivSpacing.s),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = PonsivColors.SecondaryText
        )
    }
}
