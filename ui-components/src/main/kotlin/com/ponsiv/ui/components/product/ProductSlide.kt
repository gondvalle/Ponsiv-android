package com.ponsiv.ui.components.product

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ponsiv.core.model.Product
import com.ponsiv.ui.components.common.PonsivAsyncImage
import com.ponsiv.ui.components.theme.PonsivColors
import com.ponsiv.ui.components.theme.PonsivRadii
import com.ponsiv.ui.components.theme.PonsivSpacing

@Composable
fun ProductSlide(
    product: Product,
    isLiked: Boolean,
    isInWardrobe: Boolean,
    onLikeClick: () -> Unit,
    onWardrobeClick: () -> Unit,
    onAddToCartClick: () -> Unit,
    onShareClick: () -> Unit,
    onProductClick: () -> Unit,
    onBrandClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(PonsivColors.Background)
    ) {
        // Product Image
        PonsivAsyncImage(
            imageUrl = product.imagePaths.firstOrNull(),
            contentDescription = product.title,
            modifier = Modifier
                .fillMaxSize()
                .clickable { onProductClick() },
            contentScale = ContentScale.Crop
        )

        // Gradient overlay at bottom
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .align(Alignment.BottomCenter)
                .background(
                    brush = androidx.compose.ui.graphics.Brush.verticalGradient(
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
            ActionButton(
                icon = if (isLiked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                contentDescription = "Me gusta",
                onClick = onLikeClick,
                tint = if (isLiked) Color.Red else Color.White
            )

            ActionButton(
                icon = if (isInWardrobe) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                contentDescription = "Guardar en armario",
                onClick = onWardrobeClick,
                tint = if (isInWardrobe) PonsivColors.AccentMuted else Color.White
            )

            ActionButton(
                icon = Icons.Outlined.ShoppingCart,
                contentDescription = "Añadir al carrito",
                onClick = onAddToCartClick,
                tint = Color.White
            )

            ActionButton(
                icon = Icons.Outlined.Share,
                contentDescription = "Compartir",
                onClick = onShareClick,
                tint = Color.White
            )
        }

        // Product info at bottom
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(PonsivSpacing.l)
                .padding(bottom = PonsivSpacing.xl)
        ) {
            // Brand logo/name
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(PonsivRadii.s))
                    .clickable { onBrandClick() }
                    .padding(vertical = PonsivSpacing.xs)
            ) {
                if (product.logoPath != null) {
                    PonsivAsyncImage(
                        imageUrl = product.logoPath,
                        contentDescription = product.brand,
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape),
                        contentScale = ContentScale.Fit
                    )
                    Spacer(modifier = Modifier.width(PonsivSpacing.s))
                }

                Text(
                    text = product.brand,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold
                    ),
                    color = Color.White
                )
            }

            Spacer(modifier = Modifier.height(PonsivSpacing.xs))

            // Product title
            Text(
                text = product.title,
                style = MaterialTheme.typography.bodyLarge,
                color = Color.White.copy(alpha = 0.9f),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(PonsivSpacing.s))

            // Price
            Text(
                text = product.displayPrice,
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontWeight = FontWeight.Bold
                ),
                color = Color.White
            )
        }
    }
}

@Composable
private fun ActionButton(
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
