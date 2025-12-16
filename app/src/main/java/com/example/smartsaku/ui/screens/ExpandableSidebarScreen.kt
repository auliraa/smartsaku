package com.example.smartsaku.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.Image
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.smartsaku.R

@Composable
fun ExpandableSidebarScreen(
    onSignOut: () -> Unit,
    onNavigateToScanReceipt: () -> Unit = {},
    onNavigateToReport: () -> Unit = {},
    onNavigateToProfile: () -> Unit = {},
    onNavigateToSettings: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var isExpanded by remember { mutableStateOf(false) } // Start collapsed on mobile

    Row(
        modifier = modifier
            .fillMaxSize()
            .background(colorResource(R.color.background_light))
    ) {
        // Expandable Sidebar
        CollapsibleSidebar(
            isExpanded = isExpanded,
            onToggle = { isExpanded = !isExpanded },
            onSignOut = onSignOut,
            onNavigateToScanReceipt = onNavigateToScanReceipt,
            onNavigateToReport = onNavigateToReport,
            onNavigateToProfile = onNavigateToProfile,
            onNavigateToSettings = onNavigateToSettings
        )

        // Chat Content
        ChatScreen(
            onMenuClick = { isExpanded = !isExpanded },
            modifier = Modifier.fillMaxSize()
        )
    }
}

@Composable
fun CollapsibleSidebar(
    isExpanded: Boolean,
    onToggle: () -> Unit,
    onSignOut: () -> Unit,
    onNavigateToScanReceipt: () -> Unit,
    onNavigateToReport: () -> Unit,
    onNavigateToProfile: () -> Unit,
    onNavigateToSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val sidebarItems = remember {
        listOf(
            SidebarItemData("Chat Pengeluaran", Icons.Default.Chat) { },
            SidebarItemData("Scan Struk", Icons.Default.CameraAlt, onNavigateToScanReceipt),
            SidebarItemData("Laporan Keuangan", Icons.Default.Analytics, onNavigateToReport),
            SidebarItemData("Profil", Icons.Default.Person, onNavigateToProfile),
            SidebarItemData("Settings", Icons.Default.Settings, onNavigateToSettings),
        )
    }

    Surface(
        modifier = modifier
            .width(if (isExpanded) 280.dp else 72.dp)
            .fillMaxHeight(),
        color = Color.White,
        shadowElevation = 8.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .padding(16.dp)
        ) {
            // Header with toggle
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val isDarkMode = isSystemInDarkTheme()
                val logoCollapsed = if (isDarkMode) {
                    R.drawable.logo_dark
                } else {
                    R.drawable.logo_light
                }

                if (!isExpanded) {
                    Image(
                        painter = painterResource(id = logoCollapsed),
                        contentDescription = "Smart Saku Logo",
                        modifier = Modifier
                            .height(32.dp)
                            .padding(end = 8.dp)
                    )
                }

                IconButton(onClick = onToggle) {
                    Icon(
                        imageVector = if (isExpanded) Icons.Default.MenuOpen else Icons.Default.Menu,
                        contentDescription = "Toggle Menu",
                        tint = colorResource(R.color.primary_blue)
                    )
                }

                AnimatedVisibility(
                    visible = isExpanded,
                    enter = slideInHorizontally(animationSpec = tween(300)),
                    exit = slideOutHorizontally(animationSpec = tween(300))
                ) {
                    val isDarkMode = isSystemInDarkTheme()
                    val logo = if (isDarkMode) {
                        R.drawable.logo_light
                    } else {
                        R.drawable.logo_dark
                    }

                    Image(
                        painter = painterResource(id = logo),
                        contentDescription = "Smart Saku Logo",
                        modifier = Modifier
                            .height(40.dp)
                            .padding(start = 8.dp)
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                sidebarItems.forEach { item ->
                    CollapsibleMenuItem(
                        title = item.title,
                        icon = item.icon,
                        isExpanded = isExpanded,
                        onClick = item.onClick
                    )
                }
            }

            // Sign Out
            Divider(
                color = colorResource(R.color.background_light),
                modifier = Modifier.padding(vertical = 16.dp)
            )

            CollapsibleMenuItem(
                title = "Keluar",
                icon = Icons.Default.ExitToApp,
                isExpanded = isExpanded,
                onClick = onSignOut,
                textColor = colorResource(R.color.error_red)
            )
        }
    }
}

@Composable
fun CollapsibleMenuItem(
    title: String,
    icon: ImageVector,
    isExpanded: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    textColor: Color = colorResource(R.color.text_primary)
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(8.dp),
        color = Color.Transparent
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = textColor,
                modifier = Modifier.size(24.dp)
            )

            AnimatedVisibility(
                visible = isExpanded,
                enter = slideInHorizontally(animationSpec = tween(300)),
                exit = slideOutHorizontally(animationSpec = tween(300))
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = textColor,
                        fontWeight = FontWeight.Medium
                    ),
                    modifier = Modifier.padding(start = 16.dp)
                )
            }
        }
    }
}

data class SidebarItemData(
    val title: String,
    val icon: ImageVector,
    val onClick: () -> Unit
)