package com.example.recola.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Message
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.ui.graphics.vector.ImageVector

sealed class BottomNavItem(
    val route: String,
    val label: String,
    val icon: ImageVector
) {

    object Bills : BottomNavItem(
        "bills",
        "Bills",
        Icons.AutoMirrored.Filled.List
    )
    object Properties : BottomNavItem(
        "properties",
        "Properties",
        Icons.Filled.Home
    )

    object Tenants : BottomNavItem(
        "tenants",
        "Tenants",
        Icons.Filled.People
    )

    object Suppliers : BottomNavItem(
        "suppliers",
        "Suppliers",
        Icons.Filled.ShoppingCart
    )

    object Settings : BottomNavItem(
        "settings",
        "Settings",
        Icons.Filled.Settings
    )

    object Contact: BottomNavItem(
        "contact",
        "Contact",
        Icons.Filled.Message
    )
}