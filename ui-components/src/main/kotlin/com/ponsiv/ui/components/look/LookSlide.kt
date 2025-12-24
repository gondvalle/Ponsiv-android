package com.ponsiv.ui.components.look

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.IntOffset
import com.ponsiv.core.model.Look
import com.ponsiv.ui.components.common.PonsivAsyncImage
import com.ponsiv.ui.components.theme.PonsivColors
import com.ponsiv.ui.components.theme.PonsivSpacing

@Composable
fun LookSlide(
    look: Look,
    isLiked: Boolean,
    onLikeClick: () -> Unit,
    onLookClick: () -> Unit,
    onAuthorClick: () -> Unit,
    onProductTagClick: (String) -> Unit,
    onCommentClick: () -> Unit,
    onShareClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(PonsivColors.Background)
    ) {
        // Look Cover Image
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .clickable { onLookClick() }
        ) {
            val widthPx = constraints.maxWidth.toFloat()
            val heightPx = constraints.maxHeight.toFloat()

            PonsivAsyncImage(
                imageUrl = look.coverPath,
                contentDescription = look.title,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )

            look.productTags.forEach { tag ->
                val x = (tag.position.x * widthPx).toInt()
                val y = (tag.position.y * heightPx).toInt()
                TagBadge(
                    modifier = Modifier.offset { IntOffset(x, y) },
                    onClick = { onProductTagClick(tag.productID) }
                )
            }
        }

        // Gradient overlay at bottom
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .align(Alignment.BottomCenter)
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.Black.copy(alpha = 0.6f)
                        )
                    )
                )
        )

        // Action buttons on the right
        Column(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = PonsivSpacing.l),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(PonsivSpacing.m)
        ) {
            LookActionButton(
                icon = if (isLiked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                contentDescription = "Me gusta",
                onClick = onLikeClick,
                tint = if (isLiked) Color.Red else Color.White
            )

            LookActionButton(
                icon = Icons.Outlined.Comment,
                contentDescription = "Comentarios",
                onClick = onCommentClick,
                tint = Color.White
            )

            LookActionButton(
                icon = Icons.Outlined.Share,
                contentDescription = "Compartir",
                onClick = onShareClick,
                tint = Color.White
            )
        }

        // Look info at bottom
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(PonsivSpacing.l)
                .padding(bottom = PonsivSpacing.xl)
        ) {
            // Author info
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(PonsivSpacing.l))
                    .clickable { onAuthorClick() }
                    .padding(vertical = PonsivSpacing.xs)
            ) {
                if (look.author.avatarPath != null) {
                    PonsivAsyncImage(
                        imageUrl = look.author.avatarPath,
                        contentDescription = look.author.name,
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape),
                        contentScale = ContentScale.Crop
                    )
                    Spacer(modifier = Modifier.width(PonsivSpacing.s))
                } else {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(PonsivColors.AccentMuted),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = look.author.name.take(1).uppercase(),
                            style = MaterialTheme.typography.titleMedium,
                            color = PonsivColors.PrimaryText
                        )
                    }
                    Spacer(modifier = Modifier.width(PonsivSpacing.s))
                }

                Text(
                    text = look.author.name,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold
                    ),
                    color = Color.White
                )
            }

            Spacer(modifier = Modifier.height(PonsivSpacing.s))

            // Look title
            Text(
                text = look.title,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold
                ),
                color = Color.White,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            if (!look.description.isNullOrEmpty()) {
                Spacer(modifier = Modifier.height(PonsivSpacing.xs))
                Text(
                    text = look.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.8f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Product count
            Spacer(modifier = Modifier.height(PonsivSpacing.s))
            Text(
                text = "${look.referencedProductIDs.size} productos",
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.7f)
            )
        }
    }
}

@Composable
private fun TagBadge(
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .size(20.dp)
            .clip(CircleShape)
            .background(PonsivColors.Accent)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Default.Add,
            contentDescription = "Producto",
            tint = Color.White,
            modifier = Modifier.size(14.dp)
        )
    }
}

@Composable
private fun LookActionButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    tint: Color = Color.White
) {
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(Color.Black.copy(alpha = 0.3f))
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(24.dp)
        )
    }
}
