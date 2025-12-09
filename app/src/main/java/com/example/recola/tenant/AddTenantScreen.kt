package com.example.recola.tenant
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.recola.property.data.PropertyEntity

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTenantScreen(viewModel: TenantViewModel, navController: NavController, initialPropertyId: Int? = null) {

    val properties by viewModel.allProperties.collectAsState(initial = emptyList())

    var forename by remember { mutableStateOf("") }
    var surname by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }

    var expanded by remember { mutableStateOf(false) }
    var selectedProperty: PropertyEntity? by remember { mutableStateOf(null) }

    LaunchedEffect(initialPropertyId, properties) {
        if (initialPropertyId != null) {
            selectedProperty = properties.firstOrNull { it.propertyId == initialPropertyId }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {

        Text("Add Tenant", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(16.dp))

        OutlinedTextField(
            value = forename,
            onValueChange = { forename = it },
            label = { Text("Forename") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(8.dp))

        OutlinedTextField(
            value = surname,
            onValueChange = { surname = it },
            label = { Text("Surname") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(8.dp))

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(12.dp))

        Text("Select Property (optional)", style = MaterialTheme.typography.bodyMedium)
        Spacer(Modifier.height(6.dp))

        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { expanded = !expanded }
        ) {
            OutlinedTextField(
                value = selectedProperty?.addressLine1 ?: "No property",
                onValueChange = {},
                readOnly = true,
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
                modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor()
            )

            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {

                DropdownMenuItem(
                    text = { Text("No property") },
                    onClick = {
                        selectedProperty = null
                        expanded = false
                    }
                )

                properties.forEach { p ->
                    DropdownMenuItem(
                        text = { Text("${p.addressLine1}, ${p.postcode}") },
                        onClick = {
                            selectedProperty = p
                            expanded = false
                        }
                    )
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = notes,
            onValueChange = { notes = it },
            label = { Text("Notes") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(20.dp))

        Button(
            onClick = {
                viewModel.addTenant(
                    propertyId = selectedProperty?.propertyId,
                    forename = forename,
                    surname = surname,
                    email = email,
                    notes = notes
                )
                navController.popBackStack()
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Save Tenant")
        }
    }
}
