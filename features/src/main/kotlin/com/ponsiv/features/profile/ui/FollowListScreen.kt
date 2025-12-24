package com.ponsiv.features.profile.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.ponsiv.features.shared.AppViewModel
import com.ponsiv.features.shared.FollowListKind
import com.ponsiv.ui.components.common.PonsivAsyncImage
import com.ponsiv.ui.components.theme.PonsivColors
import com.ponsiv.ui.components.theme.PonsivSpacing

@Composable
fun FollowListScreen(
    kind: FollowListKind,
    onSelectUser: (String) -> Unit,
    appViewModel: AppViewModel = hiltViewModel()
) {
    val state by appViewModel.state.collectAsState()
    val users = when (kind) {
        is FollowListKind.Followers -> appViewModel.usersFollowers(kind.userId)
        is FollowListKind.Following -> appViewModel.usersFollowing(kind.userId)
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PonsivColors.Background)
            .padding(PonsivSpacing.l)
    ) {
        Text(kind.title, style = androidx.compose.material3.MaterialTheme.typography.titleLarge)
        LazyColumn {
            items(users, key = { it.id }) { user ->
                Row(
                    modifier = Modifier
                        .clickable { onSelectUser(user.id.toString()) }
                        .padding(vertical = PonsivSpacing.s)
                ) {
                    if (user.avatarPath != null) {
                        PonsivAsyncImage(
                            imageUrl = user.avatarPath,
                            contentDescription = user.name,
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Spacer(modifier = Modifier.size(44.dp))
                    }
                    Spacer(modifier = Modifier.size(PonsivSpacing.m))
                    Column {
                        Text(user.name, style = androidx.compose.material3.MaterialTheme.typography.bodyLarge)
                        user.bio?.let { Text(it, color = PonsivColors.SecondaryText) }
                    }
                }
            }
        }
    }
}
