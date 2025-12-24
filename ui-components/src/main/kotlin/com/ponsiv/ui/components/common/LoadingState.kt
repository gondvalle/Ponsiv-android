package com.ponsiv.ui.components.common

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.ponsiv.ui.components.theme.PonsivColors
import com.ponsiv.ui.components.theme.PonsivSpacing

@Composable
fun LoadingScreen(
    modifier: Modifier = Modifier,
    message: String = "Cargando..."
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            CircularProgressIndicator(
                color = PonsivColors.Accent,
                strokeWidth = 3.dp
            )

            Spacer(modifier = Modifier.height(PonsivSpacing.l))

            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = PonsivColors.SecondaryText
            )
        }
    }
}

@Composable
fun ErrorScreen(
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(PonsivSpacing.xl)
        ) {
            Text(
                text = "Error",
                style = MaterialTheme.typography.headlineSmall,
                color = PonsivColors.PrimaryText
            )

            Spacer(modifier = Modifier.height(PonsivSpacing.m))

            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = PonsivColors.SecondaryText,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(PonsivSpacing.xl))

            Button(
                onClick = onRetry,
                colors = ButtonDefaults.buttonColors(
                    containerColor = PonsivColors.Accent,
                    contentColor = PonsivColors.Surface
                )
            ) {
                Text("Reintentar")
            }
        }
    }
}

@Composable
fun EmptyState(
    title: String,
    subtitle: String? = null,
    action: (@Composable () -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(PonsivSpacing.xl)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = PonsivColors.PrimaryText,
                textAlign = TextAlign.Center
            )

            if (subtitle != null) {
                Spacer(modifier = Modifier.height(PonsivSpacing.s))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = PonsivColors.SecondaryText,
                    textAlign = TextAlign.Center
                )
            }

            if (action != null) {
                Spacer(modifier = Modifier.height(PonsivSpacing.xl))
                action()
            }
        }
    }
}
