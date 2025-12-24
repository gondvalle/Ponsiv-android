package com.ponsiv.ui.components.product

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.ponsiv.core.model.Product
import com.ponsiv.ui.components.common.PonsivAsyncImage
import com.ponsiv.ui.components.theme.PonsivColors
import com.ponsiv.ui.components.theme.PonsivRadii
import com.ponsiv.ui.components.theme.PonsivSpacing

@Composable
fun ProductCard(
    product: Product,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .clip(RoundedCornerShape(PonsivRadii.m))
            .clickable { onClick() },
        shape = RoundedCornerShape(PonsivRadii.m),
        colors = CardDefaults.cardColors(
            containerColor = PonsivColors.Surface
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {
        Column {
            // Product Image
            PonsivAsyncImage(
                imageUrl = product.imagePaths.firstOrNull(),
                contentDescription = product.title,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(0.75f),
                contentScale = ContentScale.Crop
            )

            // Product Info
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(PonsivSpacing.m)
            ) {
                Text(
                    text = product.brand,
                    style = MaterialTheme.typography.labelMedium,
                    color = PonsivColors.SecondaryText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(PonsivSpacing.xs))

                Text(
                    text = product.title,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Medium
                    ),
                    color = PonsivColors.PrimaryText,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(PonsivSpacing.s))

                Text(
                    text = product.displayPrice,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold
                    ),
                    color = PonsivColors.PrimaryText
                )
            }
        }
    }
}

@Composable
fun ProductCardSmall(
    product: Product,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(PonsivRadii.s))
            .background(PonsivColors.Surface)
            .clickable { onClick() }
            .padding(PonsivSpacing.s),
        verticalAlignment = Alignment.CenterVertically
    ) {
        PonsivAsyncImage(
            imageUrl = product.imagePaths.firstOrNull(),
            contentDescription = product.title,
            modifier = Modifier
                .size(60.dp)
                .clip(RoundedCornerShape(PonsivRadii.xs)),
            contentScale = ContentScale.Crop
        )

        Spacer(modifier = Modifier.width(PonsivSpacing.m))

        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = product.brand,
                style = MaterialTheme.typography.labelSmall,
                color = PonsivColors.SecondaryText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = product.title,
                style = MaterialTheme.typography.bodyMedium,
                color = PonsivColors.PrimaryText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = product.displayPrice,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.Bold
                ),
                color = PonsivColors.PrimaryText
            )
        }
    }
}
