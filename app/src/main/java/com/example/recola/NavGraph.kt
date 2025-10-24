package com.example.recola
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.clickable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue



@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecolaApp() {
    val navController = rememberNavController()
    var isOnline by remember { mutableStateOf(false) }


    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(14.dp)
                                .background(
                                    color = if (isOnline) Color.Green else Color.Red,
                                    shape = CircleShape
                                )
                                .clickable { isOnline = !isOnline }
                        )

                        Spacer(Modifier.width(8.dp))
                        Text("ReCoLA")
                    }
                },
                actions = {
                    TextButton(onClick = { navController.navigate("signin") }) {
                        Text("Sign in")
                    }
                }
            )

        },
        bottomBar = {
            BottomNavBar(navController)
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "properties",
            modifier = Modifier.padding(innerPadding)
        ) {
            composable("properties") { PropertiesPage(navController) }
            composable("contact") { ContactPage(navController) }
            composable("bills") { BillsPage(navController) }
            composable("suppliers") { SuppliersPage(navController) }
            composable("settings") { SettingsPage(navController) }

            // keep all your other routes
            composable("signin") { SignInPage(navController) }
            composable("tenantsBills/{propertyId}") { back ->
                val id = back.arguments?.getString("propertyId") ?: "0"
                TenantsAndBillsPage(navController, id)
            }
            composable("customRent/{propertyId}") { back ->
                val id = back.arguments?.getString("propertyId") ?: "0"
                CustomRentAndBillsPage(navController, id)
            }
            composable("emailRequest/{billId}") { back ->
                val billId = back.arguments?.getString("billId") ?: "0"
                EmailRequestPage(navController, billId)
            }
            composable("contactHistory") { ContactHistoryPage(navController) }
            composable("settings/sound") { SoundPage(navController) }
            composable("settings/accessibility") { AccessibilityPage(navController) }
            composable("account") { AccountPage(navController) }
        }
    }
}
@Composable
fun BottomNavBar(navController: androidx.navigation.NavController) {
    val items = listOf(
        BottomNavItem("Contact", "contact"),
        BottomNavItem("Properties", "properties"),
        BottomNavItem("Bills", "bills"),
        BottomNavItem("Suppliers", "suppliers"),
        BottomNavItem("Settings", "settings")
    )

    NavigationBar {
        val currentDestination = navController.currentBackStackEntryAsState().value?.destination?.route

        items.forEach { item ->
            NavigationBarItem(
                selected = currentDestination == item.route,
                onClick = {
                    // Avoid reloading same screen
                    if (currentDestination != item.route) {
                        navController.navigate(item.route) {
                            popUpTo("properties") { inclusive = false }
                            launchSingleTop = true
                        }
                    }
                },
                label = { Text(item.label) },
                icon = {}
            )
        }
    }
}

data class BottomNavItem(val label: String, val route: String)


