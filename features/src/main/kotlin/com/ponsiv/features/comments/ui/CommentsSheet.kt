package com.ponsiv.features.comments.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.ponsiv.core.model.Comment
import com.ponsiv.core.model.FormatterUtils
import com.ponsiv.ui.components.common.EmptyState
import com.ponsiv.ui.components.common.PonsivAsyncImage
import com.ponsiv.ui.components.theme.PonsivColors
import com.ponsiv.ui.components.theme.PonsivRadii
import com.ponsiv.ui.components.theme.PonsivSpacing

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommentsSheet(
    comments: List<Comment>,
    currentUserId: String,
    likedCommentIDs: Set<String>,
    likeCounts: Map<String, Int>,
    onClose: () -> Unit,
    onPostComment: (String) -> Unit,
    onLikeComment: (String) -> Unit,
    onAuthorClick: (String) -> Unit
) {
    var commentText by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight(0.75f)
            .background(
                color = PonsivColors.Surface,
                shape = RoundedCornerShape(
                    topStart = PonsivRadii.xl,
                    topEnd = PonsivRadii.xl
                )
            )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = PonsivSpacing.s),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(width = 36.dp, height = 4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(PonsivColors.SecondaryText.copy(alpha = 0.3f))
            )
        }

        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = PonsivSpacing.l, vertical = PonsivSpacing.m),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Comentarios",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold
                )
            )

            IconButton(onClick = onClose) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Cerrar"
                )
            }
        }

        HorizontalDivider(color = PonsivColors.SecondaryText.copy(alpha = 0.15f))

        // Comments list
        if (comments.isEmpty()) {
            EmptyState(
                title = "No hay comentarios",
                subtitle = "Sé el primero en comentar",
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            )
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(vertical = PonsivSpacing.m)
            ) {
                items(comments) { comment ->
                    CommentItem(
                        comment = comment,
                        isLiked = likedCommentIDs.contains(comment.id.toString()),
                        likesCount = likeCounts[comment.id.toString()] ?: 0,
                        onLikeClick = { onLikeComment(comment.id.toString()) },
                        onAuthorClick = { onAuthorClick(comment.author.id.toString()) }
                    )
                }
            }
        }

        HorizontalDivider(color = PonsivColors.SecondaryText.copy(alpha = 0.15f))

        // Input field
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(PonsivSpacing.m)
                .navigationBarsPadding(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = commentText,
                onValueChange = { commentText = it },
                modifier = Modifier.weight(1f),
                placeholder = { Text("Escribe un comentario...") },
                shape = RoundedCornerShape(PonsivRadii.l),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PonsivColors.Accent,
                    unfocusedBorderColor = PonsivColors.SecondaryText.copy(alpha = 0.3f)
                ),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(
                    onSend = {
                        if (commentText.isNotBlank()) {
                            onPostComment(commentText)
                            commentText = ""
                        }
                    }
                ),
                maxLines = 3
            )

            Spacer(modifier = Modifier.width(PonsivSpacing.s))

            IconButton(
                onClick = {
                    if (commentText.isNotBlank()) {
                        onPostComment(commentText)
                        commentText = ""
                    }
                },
                enabled = commentText.isNotBlank()
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Send,
                    contentDescription = "Publicar",
                    tint = if (commentText.isNotBlank()) PonsivColors.Accent else PonsivColors.SecondaryText
                )
            }
        }
    }
}

@Composable
private fun CommentItem(
    comment: Comment,
    isLiked: Boolean,
    likesCount: Int,
    onLikeClick: () -> Unit,
    onAuthorClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = PonsivSpacing.l, vertical = PonsivSpacing.s)
    ) {
        // Author avatar
        if (comment.author.avatarPath != null) {
            PonsivAsyncImage(
                imageUrl = comment.author.avatarPath,
                contentDescription = comment.author.name,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .clickable { onAuthorClick() },
                contentScale = ContentScale.Crop
            )
        } else {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(PonsivColors.AccentMuted)
                    .clickable { onAuthorClick() },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = comment.author.name.take(1).uppercase(),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold
                    ),
                    color = PonsivColors.PrimaryText
                )
            }
        }

        Spacer(modifier = Modifier.width(PonsivSpacing.m))

        Column(modifier = Modifier.weight(1f)) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(PonsivSpacing.s),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = comment.author.name,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.SemiBold
                    ),
                    modifier = Modifier.clickable { onAuthorClick() }
                )

                Text(
                    text = FormatterUtils.formatRelativeDate(comment.createdAt),
                    style = MaterialTheme.typography.bodySmall,
                    color = PonsivColors.SecondaryText
                )
            }

            Spacer(modifier = Modifier.height(PonsivSpacing.xs))

            Text(
                text = comment.message,
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(modifier = Modifier.height(PonsivSpacing.xs))

            // Like count
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(PonsivSpacing.xs)
            ) {
            if (likesCount > 0) {
                Text(
                    text = "$likesCount me gusta",
                    style = MaterialTheme.typography.bodySmall,
                    color = PonsivColors.SecondaryText
                )
            }
        }
        }

        // Like button
        IconButton(
            onClick = onLikeClick,
            modifier = Modifier.size(32.dp)
        ) {
            Icon(
                imageVector = if (isLiked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                contentDescription = "Me gusta",
                tint = if (isLiked) PonsivColors.Destructive else PonsivColors.SecondaryText,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}
