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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import com.ponsiv.features.shared.AppViewModel
import com.ponsiv.ui.components.CollapsibleHeaderScrollView
import com.ponsiv.ui.components.LookFeedSlideView
import com.ponsiv.ui.components.common.PonsivAsyncImage
import com.ponsiv.ui.components.theme.PonsivColors
import com.ponsiv.ui.components.theme.PonsivRadii
import com.ponsiv.ui.components.theme.PonsivSpacing
import java.util.UUID

@Composable
fun PublicProfileScreen(
    userId: String,
    appViewModel: AppViewModel,
    onOpenFollowers: () -> Unit,
    onMessage: (String) -> Unit,
    onOpenLookInfo: (Look) -> Unit
) {
    val state by appViewModel.state.collectAsState()
    val user = appViewModel.userById(UUID.fromString(userId))
    val looks = user?.let { appViewModel.looksFor(it.id) } ?: emptyList()
    val isFollowing = user?.let { appViewModel.isFollowing(it.id) } == true

    CollapsibleHeaderScrollView(
        modifier = Modifier
            .fillMaxSize()
            .background(PonsivColors.Background),
        header = {
            if (user != null) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(PonsivColors.Surface)
                        .padding(PonsivSpacing.l)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (user.avatarPath != null) {
                            PonsivAsyncImage(
                                imageUrl = user.avatarPath,
                                contentDescription = user.name,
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
                                    text = user.name.take(1).uppercase(),
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = PonsivColors.PrimaryText
                                )
                            }
                        }

                        Spacer(modifier = Modifier.size(PonsivSpacing.m))

                        Column {
                            Text(user.name, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                            user.bio?.let {
                                Text(it, style = MaterialTheme.typography.bodyMedium, color = PonsivColors.SecondaryText)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.size(PonsivSpacing.m))

                    Row(horizontalArrangement = Arrangement.spacedBy(PonsivSpacing.l)) {
                        StatChip(
                            label = "Looks",
                            value = looks.size.toString(),
                            onClick = {}
                        )
                        StatChip(
                            label = "Seguidores",
                            value = user.id.let { appViewModel.followersCount(it) }.toString(),
                            onClick = onOpenFollowers
                        )
                        StatChip(
                            label = "Siguiendo",
                            value = user.id.let { appViewModel.followingCount(it) }.toString(),
                            onClick = onOpenFollowers
                        )
                    }

                    Spacer(modifier = Modifier.size(PonsivSpacing.m))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(PonsivSpacing.s)
                    ) {
                        Button(
                            onClick = { appViewModel.setFollow(!isFollowing, user.id) },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isFollowing) PonsivColors.SurfaceMuted else PonsivColors.Accent,
                                contentColor = if (isFollowing) PonsivColors.PrimaryText else PonsivColors.Surface
                            )
                        ) {
                            Text(if (isFollowing) "Siguiendo" else "Seguir")
                        }
                        Button(
                            onClick = { onMessage(user.id.toString()) },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = PonsivColors.SurfaceMuted,
                                contentColor = PonsivColors.PrimaryText
                            )
                        ) {
                            Text("Mensaje")
                        }
                    }
                }
            }
        },
        content = {
            Column(verticalArrangement = Arrangement.spacedBy(PonsivSpacing.m)) {
                Text(
                    text = "Looks",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(horizontal = PonsivSpacing.l)
                )

                looks.forEach { look ->
                    LookFeedSlideView(look = look) { onOpenLookInfo(look) }
                }
            }
        }
    )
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
