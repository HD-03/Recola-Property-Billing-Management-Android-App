package com.example.recola.navigation

import android.app.Application
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.NavHostController
import com.example.recola.bill.BillViewModel
import com.example.recola.property.PropertyListScreen
import com.example.recola.bill.BillsScreen
import com.example.recola.contact.EmailRequestPage
import com.example.recola.landlord.EditLandlordScreen
import com.example.recola.landlord.LandlordViewModel
import com.example.recola.property.PropertyDetailsScreen
import com.example.recola.property.PropertyDetailsViewModel
import com.example.recola.property.PropertyViewModel
import com.example.recola.supplier.SuppliersScreen
import com.example.recola.setting.SettingsScreen
import com.example.recola.supplier.SupplierViewModel
import com.example.recola.tenant.AddTenantScreen
import com.example.recola.tenant.TenantViewModel
import com.example.recola.tenant.TenantsScreen
import androidx.core.content.edit

@Composable
fun NavGraph(navController : NavHostController, startDestination: String) {
    NavHost(
        navController = navController,
        startDestination = startDestination //BottomNavItem.Properties.route
    ) {
        // Property routes
        composable(BottomNavItem.Properties.route) { backStackEntry ->
            val vm: PropertyViewModel = viewModel()
            PropertyListScreen(vm, navController)
        }
        composable("properties/{propertyId}") { back ->
            val mapVM: PropertyViewModel = viewModel()
            val propertyId = back.arguments?.getString("propertyId") ?: "0"
            val context = LocalContext.current
            val vm: PropertyDetailsViewModel = viewModel(factory = viewModelFactory {
                initializer {
                    PropertyDetailsViewModel(context.applicationContext as Application, propertyId.toInt())
                }
            })
            PropertyDetailsScreen(vm,mapVM,navController)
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

        composable("tenants?propertyId={propertyId}") { backStackEntry ->
            val propertyId = backStackEntry.arguments?.getString("propertyId")?.toIntOrNull()
            val vm: TenantViewModel = viewModel()
            TenantsScreen(viewModel = vm, navController = navController, initialPropertyId = propertyId)
        }

        // Setting routes
        composable(BottomNavItem.Settings.route) {
            SettingsScreen(navController)
        }

        composable("contact/{tenantId}") { back ->
            val tenantId = back.arguments?.getString("tenantId") ?: "0"

            val pvm: PropertyViewModel = viewModel()
            val tvm: TenantViewModel = viewModel()
            val bvm: BillViewModel = viewModel()
            val lvm: LandlordViewModel = viewModel()

            EmailRequestPage(
                propertyViewModel = pvm,
                tenantViewModel = tvm,
                billViewModel = bvm,
                landlordViewModel = lvm,
                tenantId = tenantId.toInt()
            )
        }

//        composable("setupLandlord") {
//            val context = LocalContext.current
//            val lvm: LandlordViewModel = viewModel()
//            EditLandlordScreen(
//                lvm,
//                onSaved = {
//                    context.getSharedPreferences("prefs", android.content.Context.MODE_PRIVATE)
//                        .edit {
//                            putBoolean("landlord_setup_complete", true)
//                        }
//
//                    navController.navigate(BottomNavItem.Properties.route) {
//                        popUpTo("setupLandlord") { inclusive = true }
//                    }
//                }
//            )
//        }

//        composable("editLandlord") {
//            val lvm: LandlordViewModel = viewModel()
//            EditLandlordScreen(
//                lvm,
//                onSaved = { navController.popBackStack() }
//            )
//        }

        composable("editLandlord") {
            val context = LocalContext.current
            val lvm: LandlordViewModel = viewModel(factory = viewModelFactory {
                initializer {
                    LandlordViewModel(context.applicationContext as Application)
                }
            })

            EditLandlordScreen(
                lvm,
                onSaved = {
                    navController.navigate(BottomNavItem.Properties.route) {
                        popUpTo("editLandlord") { inclusive = true }
                    }
                }
            )
        }


    }
}