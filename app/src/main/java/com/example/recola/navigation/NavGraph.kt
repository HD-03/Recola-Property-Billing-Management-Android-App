package com.example.recola.navigation

import android.app.Application
import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.NavHostController
import com.example.recola.property.PropertiesScreen
import com.example.recola.bill.BillsScreen
import com.example.recola.data.ReColaDatabase
import com.example.recola.property.PropertiesViewModel
import com.example.recola.supplier.SuppliersScreen
import com.example.recola.setting.SettingsScreen


@Composable
fun NavGraph(navController : NavHostController) {
    NavHost(
        navController = navController,
        startDestination = BottomNavItem.Properties.route
    ) {
        composable("properties") { backStackEntry ->
            val vm: PropertiesViewModel = viewModel()
            PropertiesScreen(vm, navController)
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