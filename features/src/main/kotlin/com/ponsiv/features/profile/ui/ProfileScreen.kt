package com.ponsiv.features.profile.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ponsiv.core.model.Look
import com.ponsiv.core.model.Wardrobe
import com.ponsiv.features.shared.AppViewModel
import com.ponsiv.ui.components.CollapsibleHeaderScrollView
import com.ponsiv.ui.components.LookFeedSlideView
import com.ponsiv.ui.components.common.PonsivAsyncImage
import com.ponsiv.ui.components.theme.PonsivColors
import com.ponsiv.ui.components.theme.PonsivRadii
import com.ponsiv.ui.components.theme.PonsivSpacing

@Composable
fun ProfileScreen(
    appViewModel: AppViewModel,
    onEditProfile: () -> Unit,
    onShareProfile: () -> Unit,
    onOpenFollowers: () -> Unit,
    onOpenFollowing: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenWardrobe: (String) -> Unit,
    onOpenLookInfo: (String) -> Unit
) {
    val state by appViewModel.state.collectAsState()
    val user = state.user
    val looks = user?.let { appViewModel.looksFor(it.id) } ?: emptyList()
    val wardrobes = user?.let { state.wardrobesByUser[it.id].orEmpty() } ?: emptyList()

    CollapsibleHeaderScrollView(
        modifier = Modifier
            .fillMaxSize()
            .background(PonsivColors.Background),
        header = {
            if (user != null) {
                ProfileHeader(
                    name = user.name,
                    bio = user.bio,
                    avatarPath = user.avatarPath,
                    looksCount = looks.size,
                    followersCount = appViewModel.followersCount(user.id),
                    followingCount = appViewModel.followingCount(user.id),
                    onOpenFollowers = onOpenFollowers,
                    onOpenFollowing = onOpenFollowing
                )
            }
        },
        content = {
            Column(verticalArrangement = Arrangement.spacedBy(PonsivSpacing.m)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = PonsivSpacing.l),
                    horizontalArrangement = Arrangement.spacedBy(PonsivSpacing.m)
                ) {
                    Button(
                        onClick = onEditProfile,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PonsivColors.SurfaceMuted,
                            contentColor = PonsivColors.PrimaryText
                        )
                    ) {
                        androidx.compose.material3.Icon(Icons.Default.Edit, contentDescription = null)
                        Spacer(modifier = Modifier.size(PonsivSpacing.xs))
                        Text("Editar")
                    }
                    Button(
                        onClick = onShareProfile,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PonsivColors.Accent,
                            contentColor = PonsivColors.Surface
                        )
                    ) {
                        androidx.compose.material3.Icon(Icons.Default.Share, contentDescription = null)
                        Spacer(modifier = Modifier.size(PonsivSpacing.xs))
                        Text("Compartir")
                    }
                }

                Spacer(modifier = Modifier.size(PonsivSpacing.s))

                Button(
                    onClick = onOpenSettings,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = PonsivSpacing.l),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PonsivColors.SurfaceMuted,
                        contentColor = PonsivColors.PrimaryText
                    )
                ) {
                    Text("Ajustes")
                }

                Text(
                    text = "Wardrobes",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(horizontal = PonsivSpacing.l)
                )

                wardrobes.forEach { wardrobe ->
                    WardrobeRow(
                        wardrobe = wardrobe,
                        onOpen = { onOpenWardrobe(wardrobe.id.toString()) }
                    )
                }

                Text(
                    text = "Looks",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(horizontal = PonsivSpacing.l)
                )

                looks.forEach { look ->
                    LookFeedSlideView(look = look, onOpenLook = { onOpenLookInfo(look.id) })
                }
            }
        }
    )
}

@Composable
private fun ProfileHeader(
    name: String,
    bio: String?,
    avatarPath: String?,
    looksCount: Int,
    followersCount: Int,
    followingCount: Int,
    onOpenFollowers: () -> Unit,
    onOpenFollowing: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(PonsivColors.Surface)
            .padding(PonsivSpacing.l)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (avatarPath != null) {
                PonsivAsyncImage(
                    imageUrl = avatarPath,
                    contentDescription = name,
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape),
                    contentScale = ContentScale.Crop
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(PonsivColors.AccentMuted),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = name.take(1).uppercase(),
                        style = MaterialTheme.typography.headlineSmall,
                        color = PonsivColors.PrimaryText
                    )
                }
            }

            Spacer(modifier = Modifier.size(PonsivSpacing.m))

            Column {
                Text(name, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                bio?.takeIf { it.isNotBlank() }?.let {
                    Text(
                        it,
                        style = MaterialTheme.typography.bodyMedium,
                        color = PonsivColors.SecondaryText
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(PonsivSpacing.m))

        Row(horizontalArrangement = Arrangement.spacedBy(PonsivSpacing.l)) {
            StatChip(label = "Looks", value = looksCount.toString(), onClick = {})
            StatChip(label = "Seguidores", value = followersCount.toString(), onClick = onOpenFollowers)
            StatChip(label = "Siguiendo", value = followingCount.toString(), onClick = onOpenFollowing)
        }
    }
}

@Composable
private fun StatChip(label: String, value: String, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(PonsivRadii.m))
            .background(PonsivColors.SurfaceMuted)
            .clickable { onClick() }
            .padding(horizontal = PonsivSpacing.m, vertical = PonsivSpacing.s),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Text(label, style = MaterialTheme.typography.labelMedium, color = PonsivColors.SecondaryText)
    }
}

@Composable
private fun WardrobeRow(
    wardrobe: Wardrobe,
    onOpen: () -> Unit
) {
    Card(
        modifier = Modifier
            .padding(horizontal = PonsivSpacing.l)
            .fillMaxWidth()
            .clickable { onOpen() },
        shape = RoundedCornerShape(PonsivRadii.m)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(PonsivSpacing.m),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(wardrobe.name, style = MaterialTheme.typography.titleMedium)
                Text(
                    "${wardrobe.productIDs.size} productos",
                    style = MaterialTheme.typography.bodySmall,
                    color = PonsivColors.SecondaryText
                )
            }
            Text("Ver", color = PonsivColors.Accent)
        }
    }
}
