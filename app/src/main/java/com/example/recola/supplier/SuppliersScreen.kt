package com.example.recola.supplier

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SuppliersScreen(navController: NavController) {
    data class Supplier(
        val id: Int,
        val name: String,
        val utility: String,
        var description: String,
        var contact: String
    )

    val suppliers = remember {
        mutableStateListOf(
            Supplier(1, "Sheffield Power Co.", "Electricity", "Provides domestic and commercial electricity services.", "support@sheffieldpower.co.uk"),
            Supplier(2, "Yorkshire Water", "Water", "Responsible for clean and wastewater management in the region.", "info@yorkshirewater.com"),
            Supplier(3, "BT Broadband", "Internet", "Provides broadband and digital phone connections.", "help@bt.com"),
            Supplier(4, "EcoHeat Ltd.", "Gas", "Specializes in sustainable heating solutions.", "hello@ecoheat.co.uk")
        )
    }

    var selectedUtility by remember { mutableStateOf("All") }
    var expandedFilter by remember { mutableStateOf(false) }

    val filteredSuppliers =
        if (selectedUtility == "All") suppliers else suppliers.filter { it.utility == selectedUtility }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text("Suppliers", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(16.dp))

        ExposedDropdownMenuBox(
            expanded = expandedFilter,
            onExpandedChange = { expandedFilter = !expandedFilter }
        ) {
            OutlinedTextField(
                value = selectedUtility,
                onValueChange = {},
                readOnly = true,
                label = { Text("Filter by Utility") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedFilter) },
                modifier = Modifier
                    .menuAnchor()
                    .fillMaxWidth()
            )

            ExposedDropdownMenu(
                expanded = expandedFilter,
                onDismissRequest = { expandedFilter = false }
            ) {
                listOf("All", "Electricity", "Water", "Internet", "Gas").forEach { option ->
                    DropdownMenuItem(
                        text = { Text(option) },
                        onClick = {
                            selectedUtility = option
                            expandedFilter = false
                        }
                    )
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        filteredSuppliers.forEachIndexed { index, supplier ->
            var expanded by remember { mutableStateOf(false) }
            var editedDescription by remember { mutableStateOf(supplier.description) }
            var editedContact by remember { mutableStateOf(supplier.contact) }

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp)
                    .animateContentSize()
                    .clickable { expanded = !expanded },
                shape = RoundedCornerShape(12.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text(
                        text = supplier.name,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Utility: ${supplier.utility}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary
                    )

                    if (expanded) {
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(
                            value = editedDescription,
                            onValueChange = { editedDescription = it },
                            label = { Text("Description") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(
                            value = editedContact,
                            onValueChange = { editedContact = it },
                            label = { Text("Contact Email") },
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(Modifier.height(8.dp))
                        Row(
                            horizontalArrangement = Arrangement.End,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Button(
                                onClick = {
                                    suppliers[index] = suppliers[index].copy(
                                        description = editedDescription,
                                        contact = editedContact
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

