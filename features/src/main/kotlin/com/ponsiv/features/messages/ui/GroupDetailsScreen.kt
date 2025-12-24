package com.ponsiv.features.messages.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ponsiv.features.shared.AppViewModel
import com.ponsiv.ui.components.theme.PonsivColors
import com.ponsiv.ui.components.theme.PonsivSpacing

@Composable
fun GroupDetailsScreen(
    threadId: String,
    appViewModel: AppViewModel,
    onOpenParticipants: () -> Unit,
    onOpenSharedProducts: () -> Unit,
    onOpenSharedPhotos: () -> Unit,
    onLeaveGroup: () -> Unit
) {
    val state by appViewModel.state.collectAsState()
    val thread = state.messageThreads.firstOrNull { it.id == threadId }
    val sharedProducts = thread?.messages?.mapNotNull { it.productID }?.distinct().orEmpty()
    val sharedPhotos = thread?.messages?.mapNotNull { it.imageKey }?.distinct().orEmpty()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PonsivColors.Background)
            .padding(PonsivSpacing.l),
        verticalArrangement = Arrangement.spacedBy(PonsivSpacing.m)
    ) {
        Text("Detalles del grupo", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text(thread?.name ?: "Grupo sin nombre", color = PonsivColors.SecondaryText)

        Row(horizontalArrangement = Arrangement.spacedBy(PonsivSpacing.s)) {
            Button(
                onClick = onOpenParticipants,
                colors = ButtonDefaults.buttonColors(containerColor = PonsivColors.SurfaceMuted)
            ) {
                Text("Participantes")
            }
            Button(
                onClick = onOpenSharedProducts,
                colors = ButtonDefaults.buttonColors(containerColor = PonsivColors.SurfaceMuted)
            ) {
                Text("Productos (${sharedProducts.size})")
            }
            Button(
                onClick = onOpenSharedPhotos,
                colors = ButtonDefaults.buttonColors(containerColor = PonsivColors.SurfaceMuted)
            ) {
                Text("Fotos (${sharedPhotos.size})")
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = onLeaveGroup,
            colors = ButtonDefaults.buttonColors(containerColor = PonsivColors.Destructive)
        ) {
            Text("Salir del grupo", color = PonsivColors.Surface)
        }
    }
}
