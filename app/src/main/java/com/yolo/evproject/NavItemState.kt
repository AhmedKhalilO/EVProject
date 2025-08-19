package com.yolo.evproject

import androidx.compose.ui.graphics.vector.ImageVector

data class NavItemState(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
)
