package com.ponsiv.features.product.ui

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.ponsiv.core.model.Product
import com.ponsiv.ui.components.common.PonsivAsyncImage
import com.ponsiv.ui.components.theme.PonsivColors
import com.ponsiv.ui.components.theme.PonsivRadii
import com.ponsiv.ui.components.theme.PonsivSpacing

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun ProductDetailScreen(
    product: Product,
    isInWardrobe: Boolean,
    isLiked: Boolean,
    onBack: () -> Unit,
    onAddToCart: () -> Unit,
    onToggleWardrobe: () -> Unit,
    onToggleLike: () -> Unit,
    onBrandClick: () -> Unit,
    onShare: () -> Unit
) {
    var selectedSize by remember { mutableStateOf<String?>(null) }
    var selectedColor by remember { mutableStateOf<String?>(null) }

    val pagerState = rememberPagerState(pageCount = { product.imagePaths.size.coerceAtLeast(1) })

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(PonsivColors.Background)
                .verticalScroll(rememberScrollState())
        ) {
            // Image carousel
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(0.8f)
            ) {
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier.fillMaxSize()
                ) { page ->
                    PonsivAsyncImage(
                        imageUrl = product.imagePaths.getOrNull(page),
                        contentDescription = "${product.title} - imagen ${page + 1}",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                }

                // Back button
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .padding(PonsivSpacing.m)
                        .align(Alignment.TopStart)
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(PonsivColors.Surface.copy(alpha = 0.9f))
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Volver"
                    )
                }

                // Action buttons
                Row(
                    modifier = Modifier
                        .padding(PonsivSpacing.m)
                        .align(Alignment.TopEnd),
                    horizontalArrangement = Arrangement.spacedBy(PonsivSpacing.s)
                ) {
                    IconButton(
                        onClick = onToggleLike,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(PonsivColors.Surface.copy(alpha = 0.9f))
                    ) {
                        Icon(
                            imageVector = if (isLiked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = "Me gusta",
                            tint = if (isLiked) PonsivColors.Destructive else PonsivColors.PrimaryText
                        )
                    }

                    IconButton(
                        onClick = onShare,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(PonsivColors.Surface.copy(alpha = 0.9f))
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Share,
                            contentDescription = "Compartir"
                        )
                    }
                }

                // Page indicator
                if (product.imagePaths.size > 1) {
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = PonsivSpacing.m),
                        horizontalArrangement = Arrangement.spacedBy(PonsivSpacing.xs)
                    ) {
                        repeat(product.imagePaths.size) { index ->
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (index == pagerState.currentPage)
                                            PonsivColors.Accent
                                        else
                                            PonsivColors.Surface.copy(alpha = 0.5f)
                                    )
                            )
                        }
                    }
                }
            }

            // Product info
            Column(
                modifier = Modifier.padding(PonsivSpacing.l)
            ) {
                // Brand
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable { onBrandClick() }
                ) {
                    if (product.logoPath != null) {
                        PonsivAsyncImage(
                            imageUrl = product.logoPath,
                            contentDescription = product.brand,
                            modifier = Modifier
                                .size(24.dp)
                                .clip(RoundedCornerShape(PonsivRadii.xs)),
                            contentScale = ContentScale.Fit
                        )
                        Spacer(modifier = Modifier.width(PonsivSpacing.s))
                    }
                    Text(
                        text = product.brand,
                        style = MaterialTheme.typography.titleMedium,
                        color = PonsivColors.Accent
                    )
                }

                Spacer(modifier = Modifier.height(PonsivSpacing.s))

                // Title
                Text(
                    text = product.title,
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontWeight = FontWeight.Bold
                    )
                )

                Spacer(modifier = Modifier.height(PonsivSpacing.m))

                // Price
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(PonsivSpacing.s)
                ) {
                    Text(
                        text = product.displayPrice,
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.Bold
                        )
                    )

                    if (product.discountPrice != null) {
                        Text(
                            text = product.displayOriginalPrice,
                            style = MaterialTheme.typography.titleMedium.copy(
                                textDecoration = TextDecoration.LineThrough
                            ),
                            color = PonsivColors.SecondaryText
                        )

                        product.discountPercentage?.let { discount ->
                            Surface(
                                shape = RoundedCornerShape(PonsivRadii.xs),
                                color = PonsivColors.Destructive
                            ) {
                                Text(
                                    text = "-${discount}%",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = PonsivColors.Surface,
                                    modifier = Modifier.padding(
                                        horizontal = PonsivSpacing.s,
                                        vertical = PonsivSpacing.xs
                                    )
                                )
                            }
                        }
                    }
                }

                // Sizes
                if (product.sizes.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(PonsivSpacing.xl))

                    Text(
                        text = "Talla",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.SemiBold
                        )
                    )

                    Spacer(modifier = Modifier.height(PonsivSpacing.s))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(PonsivSpacing.s)
                    ) {
                        product.sizes.forEach { size ->
                            FilterChip(
                                selected = selectedSize == size,
                                onClick = { selectedSize = size },
                                label = { Text(size) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = PonsivColors.Accent,
                                    selectedLabelColor = PonsivColors.Surface
                                )
                            )
                        }
                    }
                }

                // Colors
                if (product.colors.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(PonsivSpacing.l))

                    Text(
                        text = "Color",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.SemiBold
                        )
                    )

                    Spacer(modifier = Modifier.height(PonsivSpacing.s))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(PonsivSpacing.s)
                    ) {
                        product.colors.forEach { color ->
                            FilterChip(
                                selected = selectedColor == color,
                                onClick = { selectedColor = color },
                                label = { Text(color) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = PonsivColors.Accent,
                                    selectedLabelColor = PonsivColors.Surface
                                )
                            )
                        }
                    }
                }

                // Description
                if (!product.description.isNullOrEmpty()) {
                    Spacer(modifier = Modifier.height(PonsivSpacing.xl))

                    Text(
                        text = "Descripción",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.SemiBold
                        )
                    )

                    Spacer(modifier = Modifier.height(PonsivSpacing.s))

                    Text(
                        text = product.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = PonsivColors.SecondaryText
                    )
                }

                // Add to wardrobe button
                Spacer(modifier = Modifier.height(PonsivSpacing.xl))

                OutlinedButton(
                    onClick = onToggleWardrobe,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(PonsivRadii.s)
                ) {
                    Icon(
                        imageVector = if (isInWardrobe) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                        contentDescription = null
                    )
                    Spacer(modifier = Modifier.width(PonsivSpacing.s))
                    Text(if (isInWardrobe) "En tu armario" else "Añadir al armario")
                }

                // Spacer for bottom bar
                Spacer(modifier = Modifier.height(100.dp))
            }
        }

        // Bottom bar with add to cart
        Surface(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth(),
            color = PonsivColors.Surface,
            tonalElevation = 8.dp
        ) {
            Row(
                modifier = Modifier
                    .padding(PonsivSpacing.l)
                    .navigationBarsPadding(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Total",
                        style = MaterialTheme.typography.bodySmall,
                        color = PonsivColors.SecondaryText
                    )
                    Text(
                        text = product.displayPrice,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold
                        )
                    )
                }

                Button(
                    onClick = onAddToCart,
                    modifier = Modifier.height(50.dp),
                    shape = RoundedCornerShape(PonsivRadii.s),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PonsivColors.Accent
                    )
                ) {
                    Icon(
                        imageVector = Icons.Outlined.ShoppingCart,
                        contentDescription = null
                    )
                    Spacer(modifier = Modifier.width(PonsivSpacing.s))
                    Text(
                        text = "Añadir al carrito",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                }
            }
        }
    }
}
