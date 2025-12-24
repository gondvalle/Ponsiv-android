package com.ponsiv.features.messages.ui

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.ponsiv.core.model.MessageThread
import com.ponsiv.features.shared.AppViewModel
import com.ponsiv.ui.components.common.PonsivAsyncImage
import com.ponsiv.ui.components.theme.PonsivColors
import com.ponsiv.ui.components.theme.PonsivSpacing
import java.util.UUID

@Composable
fun MessagesScreen(
    appViewModel: AppViewModel,
    onOpenThread: (String) -> Unit
) {
    val state by appViewModel.state.collectAsState()
    val threads = state.messageThreads
    val currentUser = state.user

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PonsivColors.Background)
    ) {
        TopAppBar(
            title = { Text("Mensajes", fontWeight = FontWeight.Bold) },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = PonsivColors.Surface
            )
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(PonsivSpacing.s)
        ) {
            items(threads, key = { it.id }) { thread ->
                MessageThreadRow(
                    thread = thread,
                    currentUserID = currentUser?.id,
                    isUnread = state.unreadThreadIDs.contains(thread.id),
                    resolveName = { id -> appViewModel.userById(id)?.name },
                    resolveAvatar = { id -> appViewModel.userById(id)?.avatarPath },
                    onOpenThread = { onOpenThread(thread.id) }
                )
            }
        }
    }
}

@Composable
private fun MessageThreadRow(
    thread: MessageThread,
    currentUserID: UUID?,
    isUnread: Boolean,
    resolveName: (UUID) -> String?,
    resolveAvatar: (UUID) -> String?,
    onOpenThread: () -> Unit
) {
    val participants = thread.participantIDs.filter { it != currentUserID }
    val displayName = thread.name ?: participants.joinToString(", ") { resolveName(it) ?: "Usuario" }
    val lastMessage = thread.lastMessage
    val preview = when {
        lastMessage?.productID != null -> "Producto compartido"
        lastMessage?.lookID != null -> "Look compartido"
        lastMessage?.imageKey != null -> "Foto"
        lastMessage?.text?.isNotBlank() == true -> lastMessage.text
        else -> "Nuevo mensaje"
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onOpenThread() }
            .padding(horizontal = PonsivSpacing.l, vertical = PonsivSpacing.s),
        verticalAlignment = Alignment.CenterVertically
    ) {
    val avatarUrl = thread.avatarKey
        ?: participants.firstOrNull()?.let { resolveAvatar(it) }
    if (avatarUrl != null) {
        PonsivAsyncImage(
            imageUrl = avatarUrl,
            contentDescription = displayName,
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape),
            contentScale = ContentScale.Crop
        )
    } else {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(PonsivColors.SurfaceMuted),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = displayName.take(1).uppercase(),
                    style = MaterialTheme.typography.titleMedium,
                    color = PonsivColors.PrimaryText
                )
            }
        }

        Spacer(modifier = Modifier.size(PonsivSpacing.m))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = displayName.ifBlank { "Chat" },
                style = MaterialTheme.typography.titleMedium,
                fontWeight = if (isUnread) FontWeight.Bold else FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = preview,
                style = MaterialTheme.typography.bodySmall,
                color = PonsivColors.SecondaryText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        if (isUnread) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(PonsivColors.Accent)
            )
        } else {
            Spacer(modifier = Modifier.size(10.dp))
        }
    }
}
