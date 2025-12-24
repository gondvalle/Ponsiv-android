package com.ponsiv.features.looks.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.ponsiv.core.model.Product
import com.ponsiv.features.shared.AppState
import com.ponsiv.ui.components.common.PonsivAsyncImage
import com.ponsiv.ui.components.theme.PonsivColors
import com.ponsiv.ui.components.theme.PonsivRadii
import com.ponsiv.ui.components.theme.PonsivSpacing

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SelectProductsScreen(
    appState: AppState,
    initialSelectedIds: List<String>,
    onBack: () -> Unit,
    onConfirm: (List<String>) -> Unit
) {
    var selectedIds by remember { mutableStateOf(initialSelectedIds.toSet()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PonsivColors.Background)
    ) {
        TopAppBar(
            title = {
                Text(
                    text = "Seleccionar productos",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold
                    )
                )
            },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                }
            },
            actions = {
                TextButton(
                    onClick = { onConfirm(selectedIds.toList()) }
                ) {
                    Text(
                        text = "Listo (${selectedIds.size})",
                        color = PonsivColors.Accent
                    )
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = PonsivColors.Surface
            )
        )

        // Products grid
        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            contentPadding = PaddingValues(PonsivSpacing.m),
            horizontalArrangement = Arrangement.spacedBy(PonsivSpacing.s),
            verticalArrangement = Arrangement.spacedBy(PonsivSpacing.s)
        ) {
            items(appState.products) { product ->
                SelectableProductItem(
                    product = product,
                    isSelected = selectedIds.contains(product.id),
                    onToggle = {
                        selectedIds = if (selectedIds.contains(product.id)) {
                            selectedIds - product.id
                        } else {
                            selectedIds + product.id
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun SelectableProductItem(
    product: Product,
    isSelected: Boolean,
    onToggle: () -> Unit
) {
    Box(
        modifier = Modifier
            .aspectRatio(0.75f)
            .clip(RoundedCornerShape(PonsivRadii.s))
            .clickable { onToggle() }
            .then(
                if (isSelected) {
                    Modifier.border(
                        width = 3.dp,
                        color = PonsivColors.Accent,
                        shape = RoundedCornerShape(PonsivRadii.s)
                    )
                } else {
                    Modifier
                }
            )
    ) {
        PonsivAsyncImage(
            imageUrl = product.imagePaths.firstOrNull(),
            contentDescription = product.title,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        // Selection indicator
        if (isSelected) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(PonsivSpacing.xs)
                    .size(24.dp)
                    .clip(RoundedCornerShape(PonsivRadii.xs))
                    .background(PonsivColors.Accent),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = "Seleccionado",
                    tint = PonsivColors.Surface,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        // Product info overlay
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .background(
                    brush = androidx.compose.ui.graphics.Brush.verticalGradient(
                        colors = listOf(
                            androidx.compose.ui.graphics.Color.Transparent,
                            androidx.compose.ui.graphics.Color.Black.copy(alpha = 0.7f)
                        )
                    )
                )
                .padding(PonsivSpacing.xs)
        ) {
            Column {
                Text(
                    text = product.brand,
                    style = MaterialTheme.typography.labelSmall,
                    color = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.8f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = product.displayPrice,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold
                    ),
                    color = androidx.compose.ui.graphics.Color.White
                )
            }
        }
    }
}
