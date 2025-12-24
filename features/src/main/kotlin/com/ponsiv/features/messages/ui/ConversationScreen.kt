package com.ponsiv.features.messages.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ponsiv.core.model.DirectMessage
import com.ponsiv.core.model.MessageThread
import com.ponsiv.features.shared.AppViewModel
import com.ponsiv.ui.components.common.PonsivAsyncImage
import com.ponsiv.ui.components.product.ProductCardSmall
import com.ponsiv.ui.components.theme.PonsivColors
import com.ponsiv.ui.components.theme.PonsivRadii
import com.ponsiv.ui.components.theme.PonsivSpacing
import java.util.UUID

@Composable
fun ConversationScreen(
    threadId: String,
    appViewModel: AppViewModel,
    onBack: () -> Unit,
    onOpenDetails: (String, Boolean) -> Unit,
    onOpenProduct: (String) -> Unit,
    onOpenLook: (String) -> Unit
) {
    val state by appViewModel.state.collectAsState()
    val thread = state.messageThreads.firstOrNull { it.id == threadId }
    val currentUser = state.user
    var text by remember { mutableStateOf("") }

    LaunchedEffect(threadId) {
        appViewModel.markThreadAsRead(threadId)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PonsivColors.Background)
    ) {
        TopAppBar(
            title = {
                Text(
                    threadDisplayName(thread, currentUser?.id, appViewModel),
                    fontWeight = FontWeight.Bold
                )
            },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                }
            },
            actions = {
                if (thread != null) {
                    IconButton(onClick = { onOpenDetails(thread.id, thread.isGroup) }) {
                        Icon(Icons.Default.Info, contentDescription = "Detalles")
                    }
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = PonsivColors.Surface
            )
        )

        if (thread != null && currentUser != null) {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = PonsivSpacing.l),
                verticalArrangement = Arrangement.spacedBy(PonsivSpacing.s)
            ) {
                items(thread.messages, key = { it.id }) { message ->
                    MessageBubble(
                        message = message,
                        isMine = message.senderID == currentUser.id,
                        appViewModel = appViewModel,
                        onOpenProduct = onOpenProduct,
                        onOpenLook = onOpenLook
                    )
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(PonsivSpacing.l),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                modifier = Modifier.weight(1f),
                placeholder = { Text("Escribe un mensaje") }
            )
            IconButton(
                onClick = {
                    if (text.isNotBlank()) {
                        appViewModel.sendMessage(threadId, text.trim())
                        text = ""
                    }
                }
            ) {
                Icon(Icons.Default.Send, contentDescription = "Enviar")
            }
        }
    }
}

@Composable
private fun MessageBubble(
    message: DirectMessage,
    isMine: Boolean,
    appViewModel: AppViewModel,
    onOpenProduct: (String) -> Unit,
    onOpenLook: (String) -> Unit
) {
    val alignment = if (isMine) Alignment.CenterEnd else Alignment.CenterStart
    Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = alignment) {
        Column(
            modifier = Modifier
                .clip(RoundedCornerShape(PonsivRadii.m))
                .background(if (isMine) PonsivColors.AccentMuted else PonsivColors.Surface)
                .padding(PonsivSpacing.s)
        ) {
            if (message.productID != null) {
                val product = appViewModel.state.value.products.firstOrNull { it.id == message.productID }
                if (product != null) {
                    ProductCardSmall(product = product, onClick = { onOpenProduct(product.id) })
                    Spacer(modifier = Modifier.size(PonsivSpacing.xs))
                }
            }

            if (message.lookID != null) {
                val look = appViewModel.state.value.looks.firstOrNull { it.id == message.lookID }
                if (look != null) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(PonsivRadii.s))
                            .background(PonsivColors.SurfaceMuted)
                            .padding(PonsivSpacing.s)
                            .fillMaxWidth()
                    ) {
                        PonsivAsyncImage(
                            imageUrl = appViewModel.lookCover(look) ?: look.coverPath,
                            contentDescription = look.title,
                            modifier = Modifier
                                .size(60.dp)
                                .clip(RoundedCornerShape(PonsivRadii.xs)),
                            contentScale = ContentScale.Crop
                        )
                        Spacer(modifier = Modifier.size(PonsivSpacing.s))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(look.title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                            Text("${look.referencedProductIDs.size} productos", color = PonsivColors.SecondaryText)
                        }
                    }
                    Spacer(modifier = Modifier.size(PonsivSpacing.xs))
                }
            }

            if (!message.text.isNullOrBlank()) {
                Text(message.text, style = MaterialTheme.typography.bodyMedium)
            }

            if (message.imageKey != null) {
                Spacer(modifier = Modifier.size(PonsivSpacing.xs))
                PonsivAsyncImage(
                    imageUrl = appViewModel.assetURL(message.imageKey) ?: message.imageKey,
                    contentDescription = "Imagen compartida",
                    modifier = Modifier
                        .size(180.dp)
                        .clip(RoundedCornerShape(PonsivRadii.s)),
                    contentScale = ContentScale.Crop
                )
            }
        }
    }
}

private fun threadDisplayName(thread: MessageThread?, currentUserID: UUID?, appViewModel: AppViewModel): String {
    if (thread == null) return "Conversación"
    if (!thread.name.isNullOrBlank()) return thread.name ?: "Conversación"
    val participants = thread.participantIDs.filter { it != currentUserID }
    val names = participants.mapNotNull { appViewModel.userById(it)?.name }
    return names.ifEmpty { listOf("Conversación") }.joinToString(", ")
}
