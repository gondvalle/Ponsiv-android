package com.ponsiv.ui.components.common

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.ponsiv.ui.components.theme.PonsivColors
import com.ponsiv.ui.components.theme.PonsivRadii
import com.ponsiv.ui.components.theme.PonsivSpacing

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SizeSelectionSheet(
    sizes: List<String>,
    selectedSize: String?,
    onSizeSelected: (String) -> Unit,
    onDismiss: () -> Unit,
    sheetState: SheetState = rememberModalBottomSheetState()
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = PonsivColors.Surface,
        shape = RoundedCornerShape(topStart = PonsivRadii.l, topEnd = PonsivRadii.l)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = PonsivSpacing.l)
                .padding(bottom = PonsivSpacing.xl)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Seleccionar talla",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold
                    ),
                    color = PonsivColors.PrimaryText
                )

                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Cerrar",
                        tint = PonsivColors.SecondaryText
                    )
                }
            }

            Spacer(modifier = Modifier.height(PonsivSpacing.l))

            // Size grid
            Column(
                verticalArrangement = Arrangement.spacedBy(PonsivSpacing.s)
            ) {
                sizes.chunked(4).forEach { rowSizes ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(PonsivSpacing.s)
                    ) {
                        rowSizes.forEach { size ->
                            val isSelected = size == selectedSize

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1.5f)
                                    .clip(RoundedCornerShape(PonsivRadii.s))
                                    .background(
                                        if (isSelected) PonsivColors.Accent
                                        else PonsivColors.SurfaceMuted
                                    )
                                    .clickable { onSizeSelected(size) },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = size,
                                    style = MaterialTheme.typography.bodyLarge.copy(
                                        fontWeight = FontWeight.Medium
                                    ),
                                    color = if (isSelected) PonsivColors.Surface
                                    else PonsivColors.PrimaryText
                                )
                            }
                        }

                        // Fill remaining space if row is not complete
                        repeat(4 - rowSizes.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T> SelectionSheet(
    title: String,
    items: List<T>,
    selectedItems: Set<T>,
    onItemSelected: (T) -> Unit,
    onDismiss: () -> Unit,
    itemContent: @Composable (T, Boolean) -> Unit,
    sheetState: SheetState = rememberModalBottomSheetState()
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = PonsivColors.Surface,
        shape = RoundedCornerShape(topStart = PonsivRadii.l, topEnd = PonsivRadii.l)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = PonsivSpacing.l)
                .padding(bottom = PonsivSpacing.xl)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold
                    ),
                    color = PonsivColors.PrimaryText
                )

                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Cerrar",
                        tint = PonsivColors.SecondaryText
                    )
                }
            }

            Spacer(modifier = Modifier.height(PonsivSpacing.l))

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(PonsivSpacing.s)
            ) {
                items(items) { item ->
                    val isSelected = selectedItems.contains(item)

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(PonsivRadii.s))
                            .clickable { onItemSelected(item) }
                            .padding(PonsivSpacing.m),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        itemContent(item, isSelected)

                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = "Seleccionado",
                                tint = PonsivColors.Success
                            )
                        }
                    }
                }
            }
        }
    }
}
