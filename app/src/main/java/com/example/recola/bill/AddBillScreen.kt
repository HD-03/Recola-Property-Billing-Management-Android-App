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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.rememberTextFieldState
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.recola.property.data.relations.PropertyWithSuppliers
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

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
            value = if (amountInput == 0.0) "" else amountInput.toString(),
            onValueChange = { newValue ->
                val parsedValue = newValue.toDoubleOrNull() ?: 0.0
                amountInput = when {
                    parsedValue < 0.0 -> 0.0
                    else -> parsedValue
                }
            },
            label = {
                val maxRemaining = null
                Text("Amount")
            },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))
        var dueDate by remember { mutableStateOf<LocalDate>(LocalDate.now()) }
        var showDatePicker by remember { mutableStateOf(false) }
        var reminderDate by remember { mutableStateOf<LocalDate>(LocalDate.now()) }
        var showReminderDatePicker by remember { mutableStateOf(false) }
        val dateFormatter = DateTimeFormatter.ofPattern("d MMM yyyy", Locale.getDefault())
        OutlinedTextField(
            value = dueDate?.format(dateFormatter) ?: "",
            onValueChange = {},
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
            val context = LocalContext.current
            val calendar = java.util.Calendar.getInstance()
            android.app.DatePickerDialog(
                context,
                { _, year, month, dayOfMonth ->
                    // month returned by DatePickerDialog is 0-based, LocalDate month is 1-based
                    dueDate = LocalDate.of(year, month + 1, dayOfMonth)
                    showDatePicker = false
                },
                calendar.get(java.util.Calendar.YEAR),
                calendar.get(java.util.Calendar.MONTH),
                calendar.get(java.util.Calendar.DAY_OF_MONTH)
            ).apply { setOnCancelListener { showDatePicker = false } }.show()
        }
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = reminderDate?.format(dateFormatter) ?: "",
            onValueChange = {},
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
            val context = LocalContext.current
            val calendar = java.util.Calendar.getInstance()
            android.app.DatePickerDialog(
                context,
                { _, year, month, dayOfMonth ->
                    reminderDate = LocalDate.of(year, month + 1, dayOfMonth)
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
        var selectedImageUri by remember { mutableStateOf<Uri?>(null) }
        val context = LocalContext.current
        val imagePickerLauncher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.GetContent()
        ) { uri: Uri? ->
            uri?.let {
                try {
                    val inputStream = context.contentResolver.openInputStream(it)
                    val fileName = "bill_${System.currentTimeMillis()}.jpg"
                    val file = java.io.File(context.filesDir, fileName)

                    inputStream?.use { input ->
                        file.outputStream().use { output ->
                            input.copyTo(output)
                        }
                    }

                    selectedImageUri = Uri.fromFile(file)
                } catch (e: Exception) {
                    e.printStackTrace()
                    selectedImageUri = null
                }
            }
        }

        Button(
            onClick = { imagePickerLauncher.launch("image/*") },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Select Bill Image")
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
                        dueDate = dueDate,
                        reminderDate = reminderDate,
                        notes = notesInput,
                        imagePath = selectedImageUri?.path,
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
