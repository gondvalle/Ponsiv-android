package com.ponsiv.features.looks.ui

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.ViewStream
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.ponsiv.core.model.Look
import com.ponsiv.features.shared.AppState
import com.ponsiv.ui.components.common.EmptyState
import com.ponsiv.ui.components.common.PonsivAsyncImage
import com.ponsiv.ui.components.look.LookSlide
import com.ponsiv.ui.components.theme.PonsivColors
import com.ponsiv.ui.components.theme.PonsivRadii
import com.ponsiv.ui.components.theme.PonsivSpacing

enum class LooksViewMode {
    GRID,
    FEED
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun LooksScreen(
    appState: AppState,
    onLookClick: (Look) -> Unit,
    onCreateLook: () -> Unit,
    onAuthorClick: (String) -> Unit,
    onToggleLike: (String) -> Unit
) {
    var viewMode by remember { mutableStateOf(LooksViewMode.GRID) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PonsivColors.Background)
    ) {
        if (appState.looks.isEmpty()) {
            EmptyState(
                title = "No hay looks todavía",
                subtitle = "Sé el primero en crear un look",
                action = {
                    Button(
                        onClick = onCreateLook,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PonsivColors.Accent
                        )
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null)
                        Spacer(Modifier.width(PonsivSpacing.s))
                        Text("Crear Look")
                    }
                }
            )
        } else {
            Column {
                // Header with view mode toggle
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = PonsivSpacing.l, vertical = PonsivSpacing.m),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Looks",
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontWeight = FontWeight.Bold
                        )
                    )

                    Row {
                        IconButton(onClick = { viewMode = LooksViewMode.GRID }) {
                            Icon(
                                imageVector = Icons.Default.GridView,
                                contentDescription = "Vista cuadrícula",
                                tint = if (viewMode == LooksViewMode.GRID)
                                    PonsivColors.Accent else PonsivColors.SecondaryText
                            )
                        }
                        IconButton(onClick = { viewMode = LooksViewMode.FEED }) {
                            Icon(
                                imageVector = Icons.Default.ViewStream,
                                contentDescription = "Vista feed",
                                tint = if (viewMode == LooksViewMode.FEED)
                                    PonsivColors.Accent else PonsivColors.SecondaryText
                            )
                        }
                    }
                }

                when (viewMode) {
                    LooksViewMode.GRID -> {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(2),
                            contentPadding = PaddingValues(PonsivSpacing.l),
                            horizontalArrangement = Arrangement.spacedBy(PonsivSpacing.m),
                            verticalArrangement = Arrangement.spacedBy(PonsivSpacing.m)
                        ) {
                            items(appState.looks) { look ->
                                LookGridCard(
                                    look = look,
                                    onClick = { onLookClick(look) }
                                )
                            }
                        }
                    }
                    LooksViewMode.FEED -> {
                        val pagerState = rememberPagerState(pageCount = { appState.looks.size })

                        VerticalPager(
                            state = pagerState,
                            modifier = Modifier.fillMaxSize()
                        ) { page ->
                            val look = appState.looks[page]

                            LookSlide(
                                look = look,
                                isLiked = appState.isProductLiked(look.id),
                                onLikeClick = { onToggleLike(look.id) },
                                onLookClick = { onLookClick(look) },
                                onAuthorClick = { onAuthorClick(look.userId) },
                                onProductTagClick = { }
                            )
                        }
                    }
                }
            }
        }

        // FAB for creating looks
        FloatingActionButton(
            onClick = onCreateLook,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(PonsivSpacing.l),
            containerColor = PonsivColors.Accent,
            contentColor = PonsivColors.Surface
        ) {
            Icon(Icons.Default.Add, contentDescription = "Crear look")
        }
    }
}

@Composable
private fun LookGridCard(
    look: Look,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(0.7f)
            .clickable { onClick() },
        shape = RoundedCornerShape(PonsivRadii.m),
        colors = CardDefaults.cardColors(containerColor = PonsivColors.Surface)
    ) {
        Box {
            PonsivAsyncImage(
                imageUrl = look.coverPath,
                contentDescription = look.title,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )

            // Gradient overlay
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(80.dp)
                    .align(Alignment.BottomCenter)
                    .background(
                        brush = androidx.compose.ui.graphics.Brush.verticalGradient(
                            colors = listOf(
                                androidx.compose.ui.graphics.Color.Transparent,
                                androidx.compose.ui.graphics.Color.Black.copy(alpha = 0.7f)
                            )
                        )
                    )
            )

            // Info
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(PonsivSpacing.s)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (look.author.avatarPath != null) {
                        PonsivAsyncImage(
                            imageUrl = look.author.avatarPath,
                            contentDescription = look.author.name,
                            modifier = Modifier
                                .size(20.dp)
                                .clip(CircleShape),
                            contentScale = ContentScale.Crop
                        )
                        Spacer(Modifier.width(PonsivSpacing.xs))
                    }
                    Text(
                        text = look.author.name,
                        style = MaterialTheme.typography.labelSmall,
                        color = androidx.compose.ui.graphics.Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    text = look.title,
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                    color = androidx.compose.ui.graphics.Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
