package com.example.recola

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.foundation.layout.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController

@Composable
fun PropertiesPage(navController: NavController) {
    Column(Modifier.padding(16.dp)) {
        Text(
            "View Properties (filters)",
            style = MaterialTheme.typography.titleLarge
        )
        Spacer(Modifier.height(12.dp))

        // Example: property list
        repeat(3) { idx ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp),
                onClick = { navController.navigate("tenantsBills/${idx + 1}") }
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text("Property #${idx + 1}")
                    Text("Tap to view tenants & bills", style = MaterialTheme.typography.bodyMedium)
                }
            }
        }

        Spacer(Modifier.height(16.dp))
        Text(
            "Use the bottom navigation bar to access other pages.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}



@Composable
fun BillsPage(navController: NavController) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Bills Page",
            style = MaterialTheme.typography.titleLarge
        )
        Spacer(Modifier.height(16.dp))

        Button(
            onClick = { navController.navigate("emailRequest/1") }, // '1' is a placeholder billId
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Go to Email Request Page")
        }

        Spacer(Modifier.height(12.dp))

        // Existing back button (optional)
        Button(
            onClick = { navController.popBackStack() },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Back")
        }
    }
}


@Composable
fun SuppliersPage(navController: NavController) {
    Column(Modifier.padding(16.dp)) {
        Text("Suppliers Page")
        Spacer(Modifier.height(8.dp))
        Button(onClick = { navController.popBackStack() }) { Text("Back") }
    }
}

@Composable
fun SettingsPage(navController: NavController) {
    Column(Modifier.padding(16.dp)) {
        Text("Settings", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(8.dp))
        Button(onClick = { navController.navigate("settings/sound") }) { Text("Sound") }
        Button(onClick = { navController.navigate("settings/accessibility") }, modifier = Modifier.padding(top = 8.dp)) {
            Text("Accessibility")
        }
    }
}

