package com.example.recola.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.NavHostController
import com.example.recola.bill.BillViewModel
import com.example.recola.contact.ContactHistoryPage
import com.example.recola.property.PropertyListScreen
import com.example.recola.bill.BillsScreen
import com.example.recola.contact.EmailRequestPage
import com.example.recola.property.PropertyDetailsScreen
import com.example.recola.property.PropertyViewModel
import com.example.recola.supplier.SuppliersScreen
import com.example.recola.setting.SettingsScreen
import com.example.recola.supplier.SupplierViewModel
import com.example.recola.tenant.AddTenantScreen
import com.example.recola.tenant.TenantViewModel
import com.example.recola.tenant.TenantsScreen


@Composable
fun NavGraph(navController : NavHostController) {
    NavHost(
        navController = navController,
        startDestination = BottomNavItem.Properties.route
    ) {
        // Property routes
        composable(BottomNavItem.Properties.route) { backStackEntry ->
            val vm: PropertyViewModel = viewModel()
            PropertyListScreen(vm, navController)
        }
        composable("properties/{propertyId}") { back ->
            val id = back.arguments?.getInt("propertyId") ?: 0
            PropertyDetailsScreen(navController, id)
        }

        // Bill routes
        composable(BottomNavItem.Bills.route) {
            BillsScreen(navController)
        }

        // Supplier routes
        composable(BottomNavItem.Suppliers.route) {
            val vm: SupplierViewModel = viewModel()
            SuppliersScreen(vm, navController)
        }

        // Tenants routes
        composable(BottomNavItem.Tenants.route) {
            val vm: TenantViewModel = viewModel()
            TenantsScreen(vm, navController)
        }
        composable("addTenant") {
            val vm: TenantViewModel = viewModel()
            AddTenantScreen(vm, navController)
        }


        // Setting routes
        composable(BottomNavItem.Settings.route) {
            SettingsScreen(navController)
        }

        // Contact routes
        composable (BottomNavItem.Contact.route) {
//            ContactHistoryPage(navController)
            val pvm: PropertyViewModel = viewModel()
            val tvm: TenantViewModel = viewModel()
            val bvm: BillViewModel = viewModel()

            EmailRequestPage(navController, "", pvm, tvm, bvm)
        }
    }
}