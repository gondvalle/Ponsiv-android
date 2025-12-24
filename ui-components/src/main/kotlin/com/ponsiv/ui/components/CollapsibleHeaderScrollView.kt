package com.ponsiv.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.layout.onSizeChanged
import kotlin.math.min

@Composable
fun CollapsibleHeaderScrollView(
    header: @Composable () -> Unit,
    content: @Composable () -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()
    var headerHeightPx by remember { mutableStateOf(0) }
    val density = LocalDensity.current
    val offset = min(scrollState.value, headerHeightPx)
    val collapseFraction = if (headerHeightPx == 0) 0f else offset.toFloat() / headerHeightPx
    val headerHeightDp = with(density) { headerHeightPx.toDp() }

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .verticalScroll(scrollState)
                .padding(top = headerHeightDp)
        ) {
            content()
        }
        Box(
            modifier = Modifier
                .graphicsLayer(
                    translationY = -offset.toFloat(),
                    alpha = 1f - collapseFraction * 0.3f
                )
                .onSizeChanged { headerHeightPx = it.height }
        ) {
            header()
        }
    }
}
