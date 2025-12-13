package com.example.recola.supplier

import android.util.Patterns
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.recola.supplier.data.Utility
import androidx.compose.foundation.layout.FlowRow


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SuppliersScreen(viewModel: SupplierViewModel, navController: NavController) {

    val suppliers by viewModel.suppliers.collectAsState()
    val filter by viewModel.currentFilter.collectAsState()

    var expandedFilter by remember { mutableStateOf(false) }

    var newName by remember { mutableStateOf("") }
    var newNotes by remember { mutableStateOf("") }
    var newEmail by remember { mutableStateOf("") }
    var selectedUtilities by remember { mutableStateOf(setOf<Utility>()) }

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
                value = filter?.name ?: "All",
                onValueChange = {},
                readOnly = true,
                label = { Text("Filter by Utility") },
                trailingIcon = {
                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedFilter)
                },
                modifier = Modifier
                    .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                    .fillMaxWidth()
            )

            DropdownMenu(
                expanded = expandedFilter,
                onDismissRequest = { expandedFilter = false }
            ) {
                DropdownMenuItem(
                    text = { Text("All") },
                    onClick = {
                        viewModel.setFilter(null)
                        expandedFilter = false
                    }
                )

                Utility.entries.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(option.name) },
                        onClick = {
                            viewModel.setFilter(option)
                            expandedFilter = false
                        }
                    )
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        suppliers.forEach { supplierWithUtility ->
            key(supplierWithUtility.supplier.supplierId) {

                val supplier = supplierWithUtility.supplier
                val utilityText = supplierWithUtility.utilities.joinToString { it.utility.name }

                var expanded by remember { mutableStateOf(false) }
                var editedDescription by remember { mutableStateOf(supplier.notes) }
                var editedContact by remember { mutableStateOf(supplier.contactEmail) }
                var editedSelectedUtilities by remember(supplierWithUtility) {
                    mutableStateOf(supplierWithUtility.utilities.map { it.utility }.toSet())
                }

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

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = supplier.name,
                                style = MaterialTheme.typography.titleMedium
                            )

                            Icon(
                                imageVector = Icons.Filled.Delete,
                                contentDescription = "Delete Supplier",
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.clickable {
                                    viewModel.deleteSupplier(supplier.supplierId)
                                }
                            )
                        }

                        Spacer(Modifier.height(4.dp))

                        Text(
                            text = "Utilities: $utilityText",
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

                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Utility.entries.forEach { option ->
                                    val selected = editedSelectedUtilities.contains(option)
                                    FilterChip(
                                        selected = selected,
                                        onClick = {
                                            editedSelectedUtilities =
                                                if (selected) editedSelectedUtilities - option
                                                else editedSelectedUtilities + option
                                        },
                                        label = { Text(option.name) }
                                    )
                                }
                            }

                            Spacer(Modifier.height(8.dp))

                            Row(
                                horizontalArrangement = Arrangement.End,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Button(
                                    onClick = {
                                        viewModel.updateSupplierDetails(
                                            id = supplier.supplierId,
                                            notes = editedDescription,
                                            contactEmail = editedContact,
                                            utilities = editedSelectedUtilities.toList()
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

        Spacer(Modifier.height(24.dp))
        Text("Add New Supplier", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))

        OutlinedTextField(
            value = newName,
            onValueChange = { newName = it },
            label = { Text("Name") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))

        OutlinedTextField(
            value = newNotes,
            onValueChange = { newNotes = it },
            label = { Text("Description") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))

        OutlinedTextField(
            value = newEmail,
            onValueChange = { newEmail = it },
            label = { Text("Contact Email") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))

        Text("What utilities do they provide? (Select All)", style = MaterialTheme.typography.bodyMedium)
        Spacer(Modifier.height(4.dp))

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Utility.entries.forEach { option ->
                val selected = selectedUtilities.contains(option)
                FilterChip(
                    selected = selected,
                    onClick = {
                        selectedUtilities =
                            if (selected) selectedUtilities - option
                            else selectedUtilities + option
                    },
                    label = { Text(option.name) }
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        val emailIsValid = Patterns.EMAIL_ADDRESS.matcher(newEmail).matches()
        val hasUtilities = selectedUtilities.isNotEmpty()

        Button(
            onClick = {
                if (emailIsValid && hasUtilities) {
                    viewModel.addSupplier(
                        newName,
                        newNotes,
                        newEmail,
                        selectedUtilities.toList()
                    )
                    newName = ""
                    newNotes = ""
                    newEmail = ""
                    selectedUtilities = emptySet()
                }
            }
        ) {
            Text("Add Supplier")
        }

        Spacer(Modifier.height(30.dp))
    }
}
