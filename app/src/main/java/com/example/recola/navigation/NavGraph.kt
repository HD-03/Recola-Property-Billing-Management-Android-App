package com.example.recola.navigation

import android.app.Application
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.NavHostController
import com.example.recola.bill.AddBillScreen
import com.example.recola.bill.AddInvoiceScreen
import com.example.recola.bill.AddInvoiceViewModel
import com.example.recola.bill.BillViewModel
import com.example.recola.property.PropertyListScreen
import com.example.recola.bill.BillsScreen
import com.example.recola.contact.ContactViewModel
import com.example.recola.contact.EmailRequestPage
import com.example.recola.landlord.EditLandlordScreen
import com.example.recola.landlord.LandlordViewModel
import com.example.recola.property.PropertyDetailsScreen
import com.example.recola.property.PropertyDetailsViewModel
import com.example.recola.property.PropertyViewModel
import com.example.recola.property.mapLocation.AddPropertyScreen
import com.example.recola.property.mapLocation.MapSelectionScreen
import com.example.recola.supplier.SuppliersScreen
import com.example.recola.setting.SettingsScreen
import com.example.recola.supplier.SupplierViewModel
import com.example.recola.tenant.AddTenantScreen
import com.example.recola.tenant.TenantViewModel
import com.example.recola.tenant.TenantsScreen

@Composable
fun NavGraph(navController : NavHostController, startDestination: String) {
    val propertyVM: PropertyViewModel = viewModel()
    val tvm: TenantViewModel = viewModel()
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        // Property routes
        composable(BottomNavItem.Properties.route) { backStackEntry ->
            LaunchedEffect(Unit) {
                propertyVM.resetForNewProperty()
            }
            PropertyListScreen(propertyVM, navController)
        }
        composable("properties/{propertyId}") { back ->

            val propertyId = back.arguments?.getString("propertyId") ?: "0"
            val context = LocalContext.current
            val vm: PropertyDetailsViewModel = viewModel(factory = viewModelFactory {
                initializer {
                    PropertyDetailsViewModel(context.applicationContext as Application, propertyId.toInt())
                }
            })
            PropertyDetailsScreen(vm,propertyVM,navController)
        }

        // Bill routes
        composable(BottomNavItem.Bills.route) {
            val context = LocalContext.current
            val vm: BillViewModel = viewModel(factory = viewModelFactory {
                initializer {
                    BillViewModel(context.applicationContext as Application)
                }
            })
            BillsScreen(vm, navController)
        }

        composable("bills/add") {
            val context = LocalContext.current
            val vm: BillViewModel = viewModel(factory = viewModelFactory {
                initializer {
                    BillViewModel(context.applicationContext as Application)
                }
            })
            AddBillScreen(vm, navController)
        }

        composable("bills/invoices/add/{billId}") { backStackEntry ->
            val billId = backStackEntry.arguments?.getString("billId") ?: "0"
            val context = LocalContext.current
            val vm: AddInvoiceViewModel = viewModel(factory = viewModelFactory {
                initializer {
                    AddInvoiceViewModel(context.applicationContext as Application, billId.toInt())
                }
            })
            AddInvoiceScreen(vm, navController)
        }

        composable ("bills/invoices/{tenantId}") { backStackEntry ->
            val tenantId = backStackEntry.arguments?.getString("tenantId") ?: "0"
            val context = LocalContext.current
            val vm: BillViewModel = viewModel(factory = viewModelFactory {
                initializer {
                    BillViewModel(context.applicationContext as Application, tenantId.toInt())
                }
            })
            BillsScreen(vm, navController, 1)
        }

        // Supplier routes
        composable(BottomNavItem.Suppliers.route) {
            val vm: SupplierViewModel = viewModel()
            SuppliersScreen(vm, navController)
        }

        // Tenants routes
        composable(BottomNavItem.Tenants.route) {
            TenantsScreen(tvm, navController)
        }

        composable("addTenant?propertyId={propertyId}") { backStackEntry ->
            val propertyId = backStackEntry.arguments?.getString("propertyId")?.toIntOrNull()
            AddTenantScreen(viewModel = tvm, navController = navController, initialPropertyId = propertyId)
        }

        //map Selection page

        composable("map_select") {
            LaunchedEffect(Unit) {
                propertyVM.resetForNewProperty()
            }
            MapSelectionScreen(
                viewModel = propertyVM,
                onConfirm = { navController.popBackStack() }
            )
        }

        composable("addProperty"){
            LaunchedEffect(Unit) {
                propertyVM.resetForNewProperty()
            }
            AddPropertyScreen(viewModel =  propertyVM, navController = navController
            )
        }



        // Setting routes
        composable(BottomNavItem.Settings.route) {
            SettingsScreen(navController)
        }

        composable("contact/{tenantId}") { back ->
            val tenantId = back.arguments?.getString("tenantId") ?: "0"
            val context = LocalContext.current
            val vm: ContactViewModel = viewModel(factory = viewModelFactory {
                initializer {
                    ContactViewModel(context.applicationContext as Application, tenantId.toInt())
                }
            })
            EmailRequestPage(vm)
        }

        composable("editLandlord") {
            val lvm: LandlordViewModel = viewModel()
            EditLandlordScreen(
                lvm,
                onSaved = { navController.popBackStack() }
            )
        }

        composable("setupLandlord") {
            val context = LocalContext.current
            val lvm: LandlordViewModel = viewModel(factory = viewModelFactory {
                initializer {
                    LandlordViewModel(context.applicationContext as Application)
                }
            })

            EditLandlordScreen(
                lvm,
                onSaved = {
                    navController.navigate(BottomNavItem.Bills.route) {
                        popUpTo("editLandlord") { inclusive = true }
                    }
                }
            )
        }
    }
}