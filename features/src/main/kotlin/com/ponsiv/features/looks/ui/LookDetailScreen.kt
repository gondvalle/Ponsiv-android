package com.ponsiv.features.looks.ui

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.ponsiv.core.model.Look
import com.ponsiv.features.shared.AppViewModel
import com.ponsiv.ui.components.look.LookSlide
import com.ponsiv.ui.components.theme.PonsivColors

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun LookDetailScreen(
    looks: List<Look>,
    startLookId: String,
    appViewModel: AppViewModel,
    onOpenInfo: (Look) -> Unit,
    onOpenProfile: (String) -> Unit,
    onOpenProduct: (String) -> Unit,
    onOpenComments: (Look) -> Unit
) {
    val ordered = remember(looks) { looks.sortedByDescending { it.createdAt } }
    val initialIndex = ordered.indexOfFirst { it.id == startLookId }.coerceAtLeast(0)
    val pagerState = rememberPagerState(
        initialPage = initialIndex,
        pageCount = { ordered.size.coerceAtLeast(1) }
    )
    val context = LocalContext.current

    VerticalPager(
        state = pagerState,
        modifier = Modifier.background(PonsivColors.Background)
    ) { page ->
        val look = ordered[page]
        LookSlide(
            look = look,
            isLiked = appViewModel.isLookLiked(look.id),
            onLikeClick = { appViewModel.toggleLookLike(look) },
            onLookClick = { onOpenInfo(look) },
            onAuthorClick = { onOpenProfile(look.userId) },
            onProductTagClick = { productId -> onOpenProduct(productId) },
            onCommentClick = { onOpenComments(look) },
            onShareClick = {
                val sendIntent = android.content.Intent().apply {
                    action = android.content.Intent.ACTION_SEND
                    putExtra(android.content.Intent.EXTRA_TEXT, "Look: ${look.title}")
                    type = "text/plain"
                }
                val shareIntent = android.content.Intent.createChooser(sendIntent, null)
                context.startActivity(shareIntent)
            }
        )
    }
}
