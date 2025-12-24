package com.ponsiv.features.looks.ui

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import com.ponsiv.features.looks.viewmodel.LooksViewModel
import com.ponsiv.features.shared.AppViewModel
import com.ponsiv.ui.components.look.LookSlide
import com.ponsiv.ui.components.theme.PonsivColors

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun LooksFeedScreen(
    appViewModel: AppViewModel,
    onOpenLook: (String) -> Unit,
    onOpenProfile: (String) -> Unit,
    onOpenProduct: (String) -> Unit,
    onOpenComments: (String) -> Unit,
    viewModel: LooksViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    val looks = state.looks
    val pagerState = rememberPagerState(pageCount = { looks.size.coerceAtLeast(1) })
    val context = LocalContext.current

    VerticalPager(
        state = pagerState,
        modifier = Modifier.background(PonsivColors.Background)
    ) { page ->
        val look = looks[page]
        LookSlide(
            look = look,
            isLiked = appViewModel.isLookLiked(look.id),
            onLikeClick = { appViewModel.toggleLookLike(look) },
            onLookClick = { onOpenLook(look.id) },
            onAuthorClick = { onOpenProfile(look.userId) },
            onProductTagClick = { onOpenProduct(it) },
            onCommentClick = { onOpenComments(look.id) },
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
