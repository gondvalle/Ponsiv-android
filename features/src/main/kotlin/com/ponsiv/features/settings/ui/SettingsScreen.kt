package com.ponsiv.features.settings.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ponsiv.ui.components.navigation.PonsivTopBar
import com.ponsiv.ui.components.theme.PonsivColors
import com.ponsiv.ui.components.theme.PonsivRadii
import com.ponsiv.ui.components.theme.PonsivSpacing

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    onEditProfile: () -> Unit,
    onNotifications: () -> Unit,
    onPrivacy: () -> Unit,
    onHelp: () -> Unit,
    onAbout: () -> Unit,
    onLogout: () -> Unit
) {
    var showLogoutDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PonsivColors.Background)
    ) {
        TopAppBar(
            title = {
                Text(
                    text = "Configuración",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold
                    )
                )
            },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = PonsivColors.Surface
            )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(vertical = PonsivSpacing.m)
        ) {
            // Account section
            SettingsSection(title = "Cuenta") {
                SettingsItem(
                    icon = Icons.Outlined.Person,
                    title = "Editar perfil",
                    onClick = onEditProfile
                )
                SettingsItem(
                    icon = Icons.Outlined.Notifications,
                    title = "Notificaciones",
                    onClick = onNotifications
                )
                SettingsItem(
                    icon = Icons.Outlined.Lock,
                    title = "Privacidad",
                    onClick = onPrivacy
                )
            }

            Spacer(modifier = Modifier.height(PonsivSpacing.l))

            // Support section
            SettingsSection(title = "Soporte") {
                SettingsItem(
                    icon = Icons.Outlined.HelpOutline,
                    title = "Centro de ayuda",
                    onClick = onHelp
                )
                SettingsItem(
                    icon = Icons.Outlined.Info,
                    title = "Acerca de",
                    onClick = onAbout
                )
            }

            Spacer(modifier = Modifier.height(PonsivSpacing.l))

            // Session section
            SettingsSection(title = "Sesión") {
                SettingsItem(
                    icon = Icons.Outlined.Logout,
                    title = "Cerrar sesión",
                    onClick = { showLogoutDialog = true },
                    isDestructive = true
                )
            }

            Spacer(modifier = Modifier.height(PonsivSpacing.xl))

            // App version
            Text(
                text = "Ponsiv v1.0.0",
                style = MaterialTheme.typography.bodySmall,
                color = PonsivColors.SecondaryText,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
        }
    }

    // Logout confirmation dialog
    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = {
                Text("Cerrar sesión")
            },
            text = {
                Text("¿Estás seguro de que quieres cerrar sesión?")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showLogoutDialog = false
                        onLogout()
                    },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = PonsivColors.Destructive
                    )
                ) {
                    Text("Cerrar sesión")
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
private fun SettingsSection(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Column {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall.copy(
                fontWeight = FontWeight.SemiBold
            ),
            color = PonsivColors.SecondaryText,
            modifier = Modifier.padding(horizontal = PonsivSpacing.l, vertical = PonsivSpacing.s)
        )

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = PonsivSpacing.m),
            shape = RoundedCornerShape(PonsivRadii.m),
            color = PonsivColors.Surface
        ) {
            Column(content = content)
        }
    }
}

@Composable
private fun SettingsItem(
    icon: ImageVector,
    title: String,
    onClick: () -> Unit,
    isDestructive: Boolean = false
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(PonsivSpacing.l),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (isDestructive) PonsivColors.Destructive else PonsivColors.SecondaryText
        )

        Spacer(modifier = Modifier.width(PonsivSpacing.m))

        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge,
            color = if (isDestructive) PonsivColors.Destructive else PonsivColors.PrimaryText,
            modifier = Modifier.weight(1f)
        )

        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = PonsivColors.SecondaryText
        )
    }
}
