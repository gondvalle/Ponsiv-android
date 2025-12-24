package com.ponsiv.ui.components.common

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BrokenImage
import androidx.compose.material.icons.filled.Image
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.ponsiv.ui.components.theme.PonsivColors

@Composable
fun PonsivAsyncImage(
    imageUrl: String?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
    placeholderColor: Color = PonsivColors.SurfaceMuted
) {
    val context = LocalContext.current

    val resolvedUrl = when {
        imageUrl == null -> null
        imageUrl.startsWith("http://") || imageUrl.startsWith("https://") -> imageUrl
        imageUrl.startsWith("file://") || imageUrl.startsWith("file:") -> imageUrl
        imageUrl.startsWith("asset://") -> "file:///android_asset/${imageUrl.removePrefix("asset://")}"
        else -> "file:///android_asset/$imageUrl"
    }

    SubcomposeAsyncImage(
        model = ImageRequest.Builder(context)
            .data(resolvedUrl)
            .crossfade(true)
            .build(),
        contentDescription = contentDescription,
        modifier = modifier,
        contentScale = contentScale,
        loading = {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(placeholderColor),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                    color = MaterialTheme.colorScheme.primary,
                    strokeWidth = 2.dp
                )
            }
        },
        error = {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(placeholderColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.BrokenImage,
                    contentDescription = "Error loading image",
                    tint = PonsivColors.SecondaryText,
                    modifier = Modifier.size(32.dp)
                )
            }
        }
    )
}

@Composable
fun PonsivPlaceholderImage(
    modifier: Modifier = Modifier,
    backgroundColor: Color = PonsivColors.SurfaceMuted
) {
    Box(
        modifier = modifier.background(backgroundColor),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Default.Image,
            contentDescription = "Placeholder",
            tint = PonsivColors.SecondaryText,
            modifier = Modifier.size(32.dp)
        )
    }
}
