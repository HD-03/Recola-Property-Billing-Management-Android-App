package com.example.recola.tenant

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.FilterAlt
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.compose.runtime.key
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.ui.Alignment
import com.example.recola.property.data.PropertyEntity

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TenantsScreen(viewModel: TenantViewModel, navController: NavController, initialPropertyId: Int? = null) {
    LaunchedEffect(initialPropertyId) {
        if (initialPropertyId != null) {
            viewModel.setPropertyFilter(initialPropertyId)
        }
    }

    val tenants by viewModel.filteredTenants.collectAsState(initial = emptyList())
    val properties by viewModel.allProperties.collectAsState(initial = emptyList())

    var search by remember { mutableStateOf("") }

    val currentPropertyFilter by viewModel.currentPropertyFilter.collectAsState()
    val selectedProperty: PropertyEntity? =
        properties.firstOrNull { it.propertyId == currentPropertyFilter }

    var propertyFilterExpanded by remember { mutableStateOf(false) }
    var invoiceFilterExpanded by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {

        Text("Tenants", style = MaterialTheme.typography.titleLarge)

        Spacer(Modifier.height(16.dp))

        Button(onClick = { navController.navigate("addTenant") }) {
            Text("Add New Tenant")
        }

        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = search,
            onValueChange = {
                search = it
                viewModel.setSearchQuery(it)
            },
            label = { Text("Search name or email") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            ExposedDropdownMenuBox(
                expanded = propertyFilterExpanded,
                onExpandedChange = { propertyFilterExpanded = !propertyFilterExpanded },
                modifier = Modifier.weight(1f)
            ) {
                OutlinedTextField(
                    value = selectedProperty?.let { "${it.addressLine1}, ${it.postcode}" }
                        ?: "All Properties",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Filter by Property") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = propertyFilterExpanded) },
                )

                ExposedDropdownMenu(
                    expanded = propertyFilterExpanded,
                    onDismissRequest = { propertyFilterExpanded = false }
                ) {
                    DropdownMenuItem(
                        text = { Text("All") },
                        onClick = {
                            viewModel.setPropertyFilter(null)
                            propertyFilterExpanded = false
                        }
                    )

                    properties.forEach { p ->
                        DropdownMenuItem(
                            text = { Text("${p.addressLine1}, ${p.postcode}") },
                            onClick = {
                                viewModel.setPropertyFilter(p.propertyId)
                                propertyFilterExpanded = false
                            }
                        )
                    }
                }
            }
            Box {
                OutlinedButton(
                    onClick = { invoiceFilterExpanded = true },
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.FilterAlt, contentDescription = "Filter")
                    Spacer(Modifier.width(2.dp))
                    Text(viewModel.selectedInvoiceFilter.value)
                }

                DropdownMenu(
                    expanded = invoiceFilterExpanded,
                    onDismissRequest = { invoiceFilterExpanded = false }
                ) {
                    DropdownMenuItem(
                        text = { Text("All Tenants") },
                        onClick = {
                            viewModel.selectedInvoiceFilter.value = "All"
                            invoiceFilterExpanded = false
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Tenants with outstanding invoices") },
                        onClick = {
                            viewModel.selectedInvoiceFilter.value = "Outstanding"
                            invoiceFilterExpanded = false
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Tenants with overdue invoices") },
                        onClick = {
                            viewModel.selectedInvoiceFilter.value = "Overdue"
                            invoiceFilterExpanded = false
                        }
                    )
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        tenants.forEach { twp ->
            key(twp.tenant.tenantId) {

                val tenant = twp.tenant
                val property = twp.property

                var expanded by remember { mutableStateOf(false) }

                var editedForename by remember { mutableStateOf(tenant.forename) }
                var editedSurname by remember { mutableStateOf(tenant.surname) }
                var editedEmail by remember { mutableStateOf(tenant.email) }
                var editedNotes by remember { mutableStateOf(tenant.notes ?: "") }

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp)
                        .clickable { expanded = !expanded }
                        .animateContentSize(),
                    shape = MaterialTheme.shapes.medium,
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                ) {
                    Column(Modifier.padding(16.dp)) {

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                "${tenant.forename} ${tenant.surname}",
                                style = MaterialTheme.typography.titleMedium
                            )

                            Icon(
                                imageVector = Icons.Default.Email,
                                contentDescription = "Contact tenant",
                                modifier = Modifier.clickable {
                                    navController.navigate("contact/${tenant.tenantId}")
                                }
                            )

                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Delete tenant",
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.clickable {
                                    viewModel.deleteTenant(tenant)
                                }
                            )
                        }

                        Spacer(Modifier.height(4.dp))

                        Text("Email: ${tenant.email}", style = MaterialTheme.typography.bodyMedium)
                        val propertyLabel = if (property != null) {
                            "${property.addressLine1}, ${property.postcode}"
                        } else {
                            "No property"
                        }

                        Text("Property: $propertyLabel", style = MaterialTheme.typography.bodyMedium)

                        if (expanded) {
                            Spacer(Modifier.height(12.dp))

                            OutlinedTextField(
                                value = editedForename,
                                onValueChange = { editedForename = it },
                                label = { Text("Forename") },
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(Modifier.height(8.dp))

                            OutlinedTextField(
                                value = editedSurname,
                                onValueChange = { editedSurname = it },
                                label = { Text("Surname") },
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(Modifier.height(8.dp))

                            OutlinedTextField(
                                value = editedEmail,
                                onValueChange = { editedEmail = it },
                                label = { Text("Email") },
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(Modifier.height(8.dp))

                            OutlinedTextField(
                                value = editedNotes,
                                onValueChange = { editedNotes = it },
                                label = { Text("Notes") },
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(Modifier.height(12.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                Button(
                                    onClick = {
                                        navController.navigate("bills/invoices/${tenant.tenantId}")
                                    },
                                    modifier = Modifier.padding(end = 8.dp)
                                ) {
                                    Text("Go to invoices")
                                }
                                Button(
                                    onClick = {
                                        viewModel.updateTenant(
                                            tenant.copy(
                                                forename = editedForename,
                                                surname = editedSurname,
                                                email = editedEmail,
                                                notes = editedNotes
                                            )
                                        )
                                        expanded = false
                                    }
                                ) {
                                    Text("Save")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
