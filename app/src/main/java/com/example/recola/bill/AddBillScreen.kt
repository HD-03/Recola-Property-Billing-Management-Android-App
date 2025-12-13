package com.example.recola.bill

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.recola.property.data.relations.PropertyWithSuppliers

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddBillScreen(viewModel: BillViewModel, navController: NavController) {
    val propertiesWithSuppliers by viewModel.allPropertiesWithSuppliers.collectAsState(initial = emptyList())

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text("Add Bill", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(16.dp))
        var expandFilter by remember { mutableStateOf(false) }
        var selectedProperty: PropertyWithSuppliers? by remember(propertiesWithSuppliers) {
            mutableStateOf(
                propertiesWithSuppliers.firstOrNull()
            )
        }
        ExposedDropdownMenuBox(
            expanded = expandFilter,
            onExpandedChange = { expandFilter = !expandFilter }
        ) {
            OutlinedTextField(
                value = selectedProperty?.let { "${it.property.addressLine1}, ${it.property.postcode}" }
                    ?: "No properties available",
                onValueChange = {},
                readOnly = true,
                label = { Text("Property") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandFilter) },
                modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor()
            )
            ExposedDropdownMenu(
                expanded = expandFilter,
                onDismissRequest = { expandFilter = false }
            ) {
                propertiesWithSuppliers.forEach { pws ->
                    DropdownMenuItem(
                        text = { Text("${pws.property.addressLine1}, ${pws.property.postcode}") },
                        onClick = {
                            expandFilter = false
                            selectedProperty = pws
                        }
                    )
                }
            }
        }

        val utilitiesList =
            selectedProperty?.suppliers?.map { it.utility }?.distinct() ?: emptyList()
        var selectedUtility by remember(selectedProperty) {
            mutableStateOf(utilitiesList.firstOrNull())
        }
        Spacer(Modifier.height(8.dp))
        var expandUtility by remember { mutableStateOf(false) }
        ExposedDropdownMenuBox(
            expanded = expandUtility,
            onExpandedChange = { expandUtility = !expandUtility }
        ) {
            OutlinedTextField(
                value = selectedUtility?.name ?: "No utilities available",
                onValueChange = {},
                readOnly = true,
                label = { Text("Utility") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandUtility) },
                modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor()
            )
            DropdownMenu(
                expanded = expandUtility,
                onDismissRequest = { expandUtility = false }
            ) {
                utilitiesList.forEach { utility ->
                    DropdownMenuItem(
                        text = { Text(utility.name) },
                        onClick = {
                            expandUtility = false
                            selectedUtility = utility
                        }
                    )
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        var amountInput by remember { mutableDoubleStateOf(0.0) }

        OutlinedTextField(
            value = amountInput.toString(),
            onValueChange = { newValue ->
                amountInput = newValue.toDoubleOrNull() ?: 0.0
            },
            label = { Text("Amount") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))
        var dueDateInput by remember { mutableStateOf("") }
        var showDatePicker by remember { mutableStateOf(false) }
        var reminderDateInput by remember { mutableStateOf("") }
        var showReminderDatePicker by remember { mutableStateOf(false) }
        OutlinedTextField(
            value = dueDateInput,
            onValueChange = { dueDateInput = it },
            label = { Text("Due Date") },
            modifier = Modifier.fillMaxWidth(),
            readOnly = true,
            trailingIcon = {
                androidx.compose.material3.IconButton(onClick = { showDatePicker = true }) {
                    androidx.compose.material3.Icon(
                        imageVector = androidx.compose.material.icons.Icons.Filled.DateRange,
                        contentDescription = "Pick date"
                    )
                }
            }
        )
        if (showDatePicker) {
            val context = androidx.compose.ui.platform.LocalContext.current
            val calendar = java.util.Calendar.getInstance()
            android.app.DatePickerDialog(
                context,
                { _, year, month, dayOfMonth ->
                    val cal = java.util.Calendar.getInstance().apply {
                        set(java.util.Calendar.YEAR, year)
                        set(java.util.Calendar.MONTH, month)
                        set(java.util.Calendar.DAY_OF_MONTH, dayOfMonth)
                    }
                    val dateFormat = java.text.SimpleDateFormat("d MMM yyyy", java.util.Locale.getDefault())
                    dueDateInput = dateFormat.format(cal.time)
                    showDatePicker = false
                },
                calendar.get(java.util.Calendar.YEAR),
                calendar.get(java.util.Calendar.MONTH),
                calendar.get(java.util.Calendar.DAY_OF_MONTH)
            ).apply { setOnCancelListener { showDatePicker = false } }.show()
        }
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = reminderDateInput,
            onValueChange = { reminderDateInput = it },
            label = { Text("Reminder Date") },
            modifier = Modifier.fillMaxWidth(),
            readOnly = true,
            trailingIcon = {
                androidx.compose.material3.IconButton(onClick = { showReminderDatePicker = true }) {
                    androidx.compose.material3.Icon(
                        imageVector = androidx.compose.material.icons.Icons.Filled.DateRange,
                        contentDescription = "Pick reminder date"
                    )
                }
            }
        )
        if (showReminderDatePicker) {
            val context = androidx.compose.ui.platform.LocalContext.current
            val calendar = java.util.Calendar.getInstance()
            android.app.DatePickerDialog(
                context,
                { _, year, month, dayOfMonth ->
                    val cal = java.util.Calendar.getInstance().apply {
                        set(java.util.Calendar.YEAR, year)
                        set(java.util.Calendar.MONTH, month)
                        set(java.util.Calendar.DAY_OF_MONTH, dayOfMonth)
                    }
                    val dateFormat = java.text.SimpleDateFormat("d MMM yyyy", java.util.Locale.getDefault())
                    reminderDateInput = dateFormat.format(cal.time)
                    showReminderDatePicker = false
                },
                calendar.get(java.util.Calendar.YEAR),
                calendar.get(java.util.Calendar.MONTH),
                calendar.get(java.util.Calendar.DAY_OF_MONTH)
            ).apply { setOnCancelListener { showReminderDatePicker = false } }.show()
        }
        Spacer(Modifier.height(8.dp))
        var notesInput by remember { mutableStateOf("") }
        OutlinedTextField(
            value = notesInput,
            onValueChange = { notesInput = it },
            label = { Text("Notes") },
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp),
            singleLine = false,
            maxLines = 6
        )
        Spacer(Modifier.height(8.dp))
        var billImageUri by remember { mutableStateOf<Uri?>(null) }
        val billImagePickerLauncher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.GetContent()
        ) { uri: Uri? ->
            billImageUri = uri
        }
        Button(
            onClick = { billImagePickerLauncher.launch("image/*") },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = if (billImageUri != null) "Change Bill Image" else "Select Bill Image"
            )
        }
        if (billImageUri != null) {
            Text("Image selected ✓", modifier = Modifier.padding(top = 4.dp, bottom = 8.dp))
        } else {
            Spacer(Modifier.height(8.dp))
        }

        Button(
            onClick = {
                if (selectedProperty != null && selectedUtility != null) {
                    val supplierEntity = selectedProperty!!.suppliers.first { it.utility == selectedUtility }
                    viewModel.addBill(
                        property = selectedProperty!!.property,
                        supplier = supplierEntity,
                        utility = selectedUtility!!,
                        amount = amountInput,
                        dueDate = dueDateInput,
                        reminderDate = reminderDateInput,
                        notes = notesInput,
                        imagePath = billImageUri.toString(),
                        isPaid = false
                    )
                    navController.popBackStack()
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Add Bill")
        }
    }
}
