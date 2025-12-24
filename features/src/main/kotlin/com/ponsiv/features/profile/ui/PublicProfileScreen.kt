package com.ponsiv.features.profile.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.ponsiv.features.profile.viewmodel.ProfileViewModel
import com.ponsiv.ui.components.RemoteImageView

@Composable
fun PublicProfileScreen(
    viewModel: ProfileViewModel = hiltViewModel(),
    onOpenFollowers: () -> Unit
) {
    val state by viewModel.state.collectAsState()
    val user = state.user
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        if (user != null) {
            RemoteImageView(url = user.avatarPath, modifier = Modifier.fillMaxSize())
            Text(user.name, style = MaterialTheme.typography.headlineMedium)
            user.bio?.let { Text(it, style = MaterialTheme.typography.bodyMedium) }
        }
        Button(onClick = onOpenFollowers, modifier = Modifier.padding(top = 16.dp)) {
            Text("Seguidores (${state.followers.size})")
        }
    }
}
