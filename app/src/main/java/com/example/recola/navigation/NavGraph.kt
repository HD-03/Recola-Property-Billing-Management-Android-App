package com.example.recola.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.NavHostController
import com.example.recola.property.PropertiesScreen
import com.example.recola.bill.BillsScreen
import com.example.recola.supplier.SuppliersScreen
import com.example.recola.setting.SettingsScreen


@Composable
fun NavGraph(navController : NavHostController) {
    NavHost(
        navController = navController,
        startDestination = BottomNavItem.Properties.route
    ) {
        composable(BottomNavItem.Properties.route) {
            PropertiesScreen(navController)
        }
        composable(BottomNavItem.Bills.route) {
            BillsScreen(navController)
        }
        composable(BottomNavItem.Suppliers.route) {
            SuppliersScreen(navController)
        }
        composable(BottomNavItem.Settings.route) {
            SettingsScreen(navController)
        }
    }
}