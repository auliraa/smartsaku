package com.example.smartsaku.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.smartsaku.R

data class SidebarItem(
    val title: String,
    val icon: ImageVector,
    val onClick: () -> Unit
)

@Composable
fun SidebarDrawer(
    onSignOut: () -> Unit,
    onNavigateToChat: () -> Unit = {},
    onNavigateToScanReceipt: () -> Unit = {},
    onNavigateToReport: () -> Unit = {},
    onNavigateToProfile: () -> Unit = {},
    onNavigateToSettings: () -> Unit = {},
    modifier: Modifier = Modifier,
    profileViewModel: ProfileViewModel = viewModel()
) {
    val profileUiState by profileViewModel.uiState.collectAsState()

    val sidebarItems = remember {
        listOf(
            SidebarItem(
                title = "Chat Pengeluaran",
                icon = Icons.Default.Chat,
                onClick = onNavigateToChat
            ),
            SidebarItem(
                title = "Scan Struk",
                icon = Icons.Default.CameraAlt,
                onClick = onNavigateToScanReceipt
            ),
            SidebarItem(
                title = "Laporan Keuangan",
                icon = Icons.Default.Analytics,
                onClick = onNavigateToReport
            ),
            SidebarItem(
                title = "Pengaturan",
                icon = Icons.Default.Settings,
                onClick = onNavigateToSettings
            )
        )
    }

    Column(
        modifier = modifier
            .fillMaxHeight()
            .width(280.dp)
            .background(colorResource(R.color.surface_white))
    ) {
        // Profile Header Section with lighter background
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(colorResource(R.color.primary_50))
                .padding(16.dp)
        ) {
            Spacer(modifier = Modifier.height(24.dp))

            // User Profile Header
            when {
                profileUiState.isLoading -> {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Placeholder profile picture
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(colorResource(R.color.primary_200)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = "Profile",
                                tint = colorResource(R.color.text_secondary),
                                modifier = Modifier.size(24.dp)
                            )
                        }

                        Column {
                            Text(
                                text = "Loading...",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    color = colorResource(R.color.text_primary),
                                    fontWeight = FontWeight.SemiBold
                                )
                            )
                            Text(
                                text = "Kelola keuangan dengan cerdas",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = colorResource(R.color.text_secondary),
                                    fontSize = 12.sp
                                )
                            )
                        }
                    }
                }
                profileUiState.userProfile != null -> {
                    val user = profileUiState.userProfile!!
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Profile picture
                        if (user.profilePictureUrl != null) {
                            AsyncImage(
                                model = user.profilePictureUrl,
                                contentDescription = "Profile Picture",
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .border(2.dp, colorResource(R.color.primary_300), CircleShape),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(colorResource(R.color.primary_300)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Person,
                                    contentDescription = "Profile",
                                    tint = colorResource(R.color.primary_700),
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }

                        Column {
                            Text(
                                text = user.name,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    color = colorResource(R.color.text_primary),
                                    fontWeight = FontWeight.SemiBold
                                )
                            )
                            Text(
                                text = user.email,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = colorResource(R.color.text_secondary),
                                    fontSize = 12.sp
                                )
                            )
                        }
                    }
                }
                else -> {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Default profile picture
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(colorResource(R.color.primary_300)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = "Profile",
                                tint = colorResource(R.color.primary_700),
                                modifier = Modifier.size(24.dp)
                            )
                        }

                        Column {
                            Text(
                                text = "Smart Saku User",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    color = colorResource(R.color.text_primary),
                                    fontWeight = FontWeight.SemiBold
                                )
                            )
                            Text(
                                text = "smartsaku@example.com",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = colorResource(R.color.text_secondary),
                                    fontSize = 12.sp
                                )
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        // Bottom line after header
        HorizontalDivider(
            color = colorResource(R.color.primary_200),
            thickness = 1.dp
        )

        // Menu Items Section
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            sidebarItems.forEach { item ->
                SidebarMenuItem(
                    title = item.title,
                    icon = item.icon,
                    onClick = item.onClick
                )
            }
        }

        // Sign Out Section
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            SidebarMenuItem(
                title = "Keluar",
                icon = Icons.Default.ExitToApp,
                onClick = onSignOut,
                textColor = colorResource(R.color.error_red)
            )
        }
    }
}

@Composable
fun SidebarMenuItem(
    title: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    textColor: Color = colorResource(R.color.text_primary)
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .clickable { onClick() },
        color = Color.Transparent
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = textColor,
                modifier = Modifier.size(20.dp)
            )

            Spacer(modifier = Modifier.width(16.dp))

            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = textColor,
                    fontWeight = FontWeight.Medium
                )
            )
        }
    }
}