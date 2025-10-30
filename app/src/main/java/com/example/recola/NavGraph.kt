package com.example.recola
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.filled.ShoppingCart // for Suppliers (alt)
import androidx.compose.material.icons.filled.List         // fallback for Bills
import androidx.compose.ui.graphics.vector.ImageVector

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.compose.material3.Text
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Settings
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp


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
        BottomNavItem("Contact", "contact", Icons.Filled.Phone),
        BottomNavItem("Bills", "bills", Icons.Filled.List),          // fallback
        BottomNavItem("Properties", "properties", Icons.Filled.Home),
        BottomNavItem("Suppliers", "suppliers", Icons.Filled.ShoppingCart),
        BottomNavItem("Settings", "settings", Icons.Filled.Settings)
    )


    val currentDestination = navController.currentBackStackEntryAsState().value?.destination?.route

    Surface(
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        tonalElevation = 6.dp,
        shadowElevation = 6.dp,
        color = Color.White,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(70.dp)
                .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                .background(Color.White)
        ) {
            items.forEach { item ->
                val isSelected = currentDestination == item.route
                val backgroundColor = if (isSelected) Color(0xFFF0F0F0) else Color.White

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .background(backgroundColor)
                        .clickable {
                            if (!isSelected) {
                                navController.navigate(item.route) {
                                    popUpTo("properties") { inclusive = false }
                                    launchSingleTop = true
                                }
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = item.icon,
                            contentDescription = item.label,
                            tint = if (isSelected) Color.Black else Color.Gray
                        )
                        Text(
                            text = item.label,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            color = if (isSelected) Color.Black else Color.Gray,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }
    }
}




data class BottomNavItem(
    val label: String,
    val route: String,
    val icon: ImageVector
)


