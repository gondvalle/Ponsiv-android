package com.ponsiv.features.messages.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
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
import com.ponsiv.features.shared.AppViewModel
import com.ponsiv.ui.components.common.PonsivAsyncImage
import com.ponsiv.ui.components.theme.PonsivColors
import com.ponsiv.ui.components.theme.PonsivSpacing

@Composable
fun DirectConversationDetailsScreen(
    threadId: String,
    appViewModel: AppViewModel,
    onOpenSharedProducts: () -> Unit,
    onOpenSharedPhotos: () -> Unit
) {
    val state by appViewModel.state.collectAsState()
    val thread = state.messageThreads.firstOrNull { it.id == threadId }
    val current = state.user
    val otherUserID = thread?.participantIDs?.firstOrNull { it != current?.id }
    val otherUser = otherUserID?.let { appViewModel.userById(it) }
    val sharedProducts = thread?.messages?.mapNotNull { it.productID }?.distinct().orEmpty()
    val sharedPhotos = thread?.messages?.mapNotNull { it.imageKey }?.distinct().orEmpty()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PonsivColors.Background)
            .padding(PonsivSpacing.l),
        verticalArrangement = Arrangement.spacedBy(PonsivSpacing.m),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (otherUser != null) {
            if (otherUser.avatarPath != null) {
                PonsivAsyncImage(
                    imageUrl = otherUser.avatarPath,
                    contentDescription = otherUser.name,
                    modifier = Modifier
                        .size(88.dp)
                        .clip(CircleShape),
                    contentScale = ContentScale.Crop
                )
            } else {
                Spacer(modifier = Modifier.size(88.dp))
            }
            Text(otherUser.name, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            otherUser.bio?.let { Text(it, color = PonsivColors.SecondaryText) }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(PonsivSpacing.s)) {
            Button(
                onClick = onOpenSharedProducts,
                colors = ButtonDefaults.buttonColors(containerColor = PonsivColors.SurfaceMuted)
            ) {
                Text("Productos (${sharedProducts.size})")
            }
            Button(
                onClick = onOpenSharedPhotos,
                colors = ButtonDefaults.buttonColors(containerColor = PonsivColors.SurfaceMuted)
            ) {
                Text("Fotos (${sharedPhotos.size})")
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        Text("Archivos compartidos", style = MaterialTheme.typography.titleMedium)
    }
}
