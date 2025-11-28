package com.example.recola.tenant

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.recola.tenant.data.relations.TenantWithProperty

@Composable
fun TenantsScreen(viewModel: TenantViewModel, navController: NavController) {

    val tenants by viewModel.allTenants.collectAsState(initial = emptyList())

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {

        Text("Tenants", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(16.dp))

        tenants.forEach { t: TenantWithProperty ->

            val tenant = t.tenant
            val property = t.property

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp),
                shape = MaterialTheme.shapes.medium,
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
            ) {
                Column(Modifier.padding(16.dp)) {

                    Text("${tenant.forename} ${tenant.surname}", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(4.dp))

                    Text("Email: ${tenant.email}", style = MaterialTheme.typography.bodyMedium)
                    Text(
                        "Property: ${property.addressLine1}, ${property.postcode}",
                        style = MaterialTheme.typography.bodyMedium
                    )

                    if (!tenant.notes.isNullOrBlank()) {
                        Text("Notes: ${tenant.notes}", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }

        Spacer(Modifier.height(20.dp))

        Button(onClick = { /* navController.navigate("addTenant") */ }) {
            Text("Add New Tenant")
        }
    }
}
