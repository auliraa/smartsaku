package com.example.smartsaku.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatWithDrawerScreen(
    onSignOut: () -> Unit,
    onNavigateToScanReceipt: () -> Unit = {},
    onNavigateToReport: () -> Unit = {},
    onNavigateToProfile: () -> Unit = {},
    onNavigateToSettings: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            SidebarDrawer(
                onSignOut = {
                    scope.launch {
                        drawerState.close()
                    }
                    onSignOut()
                },
                onNavigateToChat = {
                    scope.launch {
                        drawerState.close()
                    }
                    // Already on chat screen, do nothing
                },
                onNavigateToScanReceipt = {
                    scope.launch {
                        drawerState.close()
                    }
                    onNavigateToScanReceipt()
                },
                onNavigateToReport = {
                    scope.launch {
                        drawerState.close()
                    }
                    onNavigateToReport()
                },
                onNavigateToProfile = {
                    scope.launch {
                        drawerState.close()
                    }
                    onNavigateToProfile()
                },
                onNavigateToSettings = {
                    scope.launch {
                        drawerState.close()
                    }
                    onNavigateToSettings()
                }
            )
        },
        modifier = modifier
    ) {
        ChatScreen(
            onMenuClick = {
                scope.launch {
                    if (drawerState.isOpen) {
                        drawerState.close()
                    } else {
                        drawerState.open()
                    }
                }
            }
        )
    }
}