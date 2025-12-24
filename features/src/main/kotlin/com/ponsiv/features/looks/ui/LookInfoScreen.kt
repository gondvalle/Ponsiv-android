package com.ponsiv.features.looks.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.ponsiv.core.model.Look
import com.ponsiv.core.model.Product
import com.ponsiv.ui.components.CollapsibleHeaderScrollView
import com.ponsiv.ui.components.common.PonsivAsyncImage
import com.ponsiv.ui.components.product.ProductCardSmall
import com.ponsiv.ui.components.theme.PonsivColors
import com.ponsiv.ui.components.theme.PonsivRadii
import com.ponsiv.ui.components.theme.PonsivSpacing

@Composable
fun LookInfoScreen(
    look: Look,
    coverUrl: String?,
    galleryUrls: List<String>,
    products: List<Product>,
    onSelectProduct: (Product) -> Unit
) {
    CollapsibleHeaderScrollView(
        modifier = Modifier
            .fillMaxSize()
            .background(PonsivColors.Background),
        header = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(PonsivColors.Surface)
            ) {
                PonsivAsyncImage(
                    imageUrl = coverUrl ?: look.coverPath,
                    contentDescription = look.title,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(380.dp),
                    contentScale = ContentScale.Crop
                )
                Column(modifier = Modifier.padding(PonsivSpacing.l)) {
                    Text(
                        text = look.title,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = look.author.name,
                        style = MaterialTheme.typography.bodyMedium,
                        color = PonsivColors.SecondaryText
                    )
                    look.description?.let {
                        Spacer(modifier = Modifier.height(PonsivSpacing.s))
                        Text(
                            text = it,
                            style = MaterialTheme.typography.bodyMedium,
                            color = PonsivColors.PrimaryText
                        )
                    }
                }
            }
        },
        content = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(PonsivSpacing.m)
            ) {
                if (galleryUrls.isNotEmpty()) {
                    Text(
                        text = "Galería",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(horizontal = PonsivSpacing.l)
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = PonsivSpacing.l),
                        horizontalArrangement = Arrangement.spacedBy(PonsivSpacing.s)
                    ) {
                        items(galleryUrls, key = { it }) { url ->
                            PonsivAsyncImage(
                                imageUrl = url,
                                contentDescription = "Foto del look",
                                modifier = Modifier
                                    .size(160.dp)
                                    .clip(androidx.compose.foundation.shape.RoundedCornerShape(PonsivRadii.m)),
                                contentScale = ContentScale.Crop
                            )
                        }
                    }
                }

                if (products.isNotEmpty()) {
                    Text(
                        text = "Productos",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(horizontal = PonsivSpacing.l)
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(PonsivSpacing.s)) {
                        products.forEach { product ->
                            ProductCardSmall(
                                product = product,
                                onClick = { onSelectProduct(product) },
                                modifier = Modifier.padding(horizontal = PonsivSpacing.l)
                            )
                        }
                    }
                } else {
                    Text(
                        text = "Sin productos asociados",
                        style = MaterialTheme.typography.bodyMedium,
                        color = PonsivColors.SecondaryText,
                        modifier = Modifier.padding(horizontal = PonsivSpacing.l)
                    )
                }
            }
        }
    )
}
