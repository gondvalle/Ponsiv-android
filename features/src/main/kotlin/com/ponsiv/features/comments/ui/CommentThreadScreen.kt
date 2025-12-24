package com.ponsiv.features.comments.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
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
import androidx.hilt.navigation.compose.hiltViewModel
import com.ponsiv.core.model.Comment
import com.ponsiv.core.model.FormatterUtils
import com.ponsiv.features.comments.viewmodel.CommentsViewModel
import com.ponsiv.ui.components.common.PonsivAsyncImage
import com.ponsiv.ui.components.theme.PonsivColors
import com.ponsiv.ui.components.theme.PonsivRadii
import com.ponsiv.ui.components.theme.PonsivSpacing

@Composable
fun CommentThreadScreen(
    targetId: String,
    type: Comment.ResourceType,
    viewModel: CommentsViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    var text by remember { mutableStateOf("") }

    LaunchedEffect(targetId, type) { viewModel.load(targetId, type) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PonsivColors.Background)
    ) {
        TopAppBar(
            title = { Text("Comentarios", fontWeight = FontWeight.Bold) },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = PonsivColors.Surface
            )
        )
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = PonsivSpacing.l),
            verticalArrangement = Arrangement.spacedBy(PonsivSpacing.s)
        ) {
            items(state.comments, key = { it.id }) { comment ->
                CommentRow(
                    comment = comment,
                    isLiked = state.likedCommentIDs.contains(comment.id.toString()),
                    likesCount = state.likeCounts[comment.id.toString()] ?: 0,
                    onLikeClick = { viewModel.toggleLike(targetId, type, comment.id.toString()) }
                )
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(PonsivColors.Surface)
                .padding(PonsivSpacing.m),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                modifier = Modifier.weight(1f),
                placeholder = { Text("Escribe un comentario...") },
                shape = androidx.compose.foundation.shape.RoundedCornerShape(PonsivRadii.l),
                maxLines = 3
            )
            Spacer(modifier = Modifier.size(PonsivSpacing.s))
            IconButton(
                onClick = {
                    if (text.isNotBlank()) {
                        viewModel.addComment(targetId, type, text.trim())
                        text = ""
                    }
                },
                enabled = text.isNotBlank()
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Send,
                    contentDescription = "Enviar",
                    tint = if (text.isNotBlank()) PonsivColors.Accent else PonsivColors.SecondaryText
                )
            }
        }
    }
}

@Composable
private fun CommentRow(comment: Comment) {
    CommentRow(comment, isLiked = false, likesCount = 0, onLikeClick = {})
}

@Composable
private fun CommentRow(
    comment: Comment,
    isLiked: Boolean,
    likesCount: Int,
    onLikeClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(PonsivColors.Surface, shape = androidx.compose.foundation.shape.RoundedCornerShape(PonsivRadii.m))
            .padding(PonsivSpacing.m),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (comment.author.avatarPath != null) {
            PonsivAsyncImage(
                imageUrl = comment.author.avatarPath,
                contentDescription = comment.author.name,
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape),
                contentScale = ContentScale.Crop
            )
        } else {
            Spacer(modifier = Modifier.size(44.dp))
        }
        Spacer(modifier = Modifier.size(PonsivSpacing.m))
        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(PonsivSpacing.s)
            ) {
                Text(comment.author.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Text(
                    FormatterUtils.formatRelativeDate(comment.createdAt),
                    style = MaterialTheme.typography.bodySmall,
                    color = PonsivColors.SecondaryText
                )
            }
            Text(comment.message, style = MaterialTheme.typography.bodyMedium, color = PonsivColors.PrimaryText)
            if (likesCount > 0) {
                Text(
                    "$likesCount me gusta",
                    style = MaterialTheme.typography.bodySmall,
                    color = PonsivColors.SecondaryText
                )
            }
        }
        IconButton(onClick = onLikeClick) {
            Icon(
                imageVector = if (isLiked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                contentDescription = "Me gusta",
                tint = if (isLiked) PonsivColors.Destructive else PonsivColors.SecondaryText
            )
        }
    }
}
