package com.example.recola.bill

import android.app.DatePickerDialog
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.Button
import androidx.compose.material3.DatePickerDefaults.dateFormatter
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import java.util.Locale
import androidx.navigation.NavController
import com.example.recola.tenant.data.TenantEntity
import java.text.SimpleDateFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddInvoiceScreen(viewModel: AddInvoiceViewModel, navController: NavController) {
    val billWithPropertyAndSupplier by viewModel.bill.collectAsState(null)


    var selectedTenant: TenantEntity? by remember(billWithPropertyAndSupplier) { mutableStateOf(billWithPropertyAndSupplier?.property?.tenants?.firstOrNull()) }

    var expandFilter by remember { mutableStateOf(false) }

    var amountToInvoice by remember { mutableDoubleStateOf(0.0) }
    val maxRemaining = billWithPropertyAndSupplier?.let { viewModel.getRemainingInvoiceValue(it) } ?: 0.0

    // Ensure amount doesn't exceed the new maximum when bill updates
    LaunchedEffect(maxRemaining) {
        if (amountToInvoice > maxRemaining) amountToInvoice = maxRemaining
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text("Add Invoice", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(16.dp))
        ExposedDropdownMenuBox(
            expanded = expandFilter,
            onExpandedChange = { expandFilter = it }
        ) {
            OutlinedTextField(
                value = selectedTenant?.let { "${it.forename} ${it.surname}" } ?: "Select Tenant",
                onValueChange = {},
                readOnly = true,
                label = { Text("Select Tenant") },
                trailingIcon = {
                    ExposedDropdownMenuDefaults.TrailingIcon(
                        expanded = expandFilter
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor()
            )
            DropdownMenu(
                expanded = expandFilter,
                onDismissRequest = { expandFilter = false }
            ) {
                billWithPropertyAndSupplier?.property?.tenants?.forEach {
                    tenant ->
                    DropdownMenuItem(
                        text = { Text("${tenant.forename} ${tenant.surname}") },
                        onClick = {
                            selectedTenant = tenant
                            expandFilter = false
                        }
                    )
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = if (amountToInvoice == 0.0) "" else amountToInvoice.toString(),
            onValueChange = { newValue ->
                val parsedValue = newValue.toDoubleOrNull() ?: 0.0
                amountToInvoice = when {
                    parsedValue < 0.0 -> 0.0
                    parsedValue > maxRemaining -> maxRemaining
                    else -> parsedValue
                }
            },
            label = { Text("Amount to Invoice (Max £${"%.2f".format(Locale.UK, maxRemaining)})") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))
        var dueDate by remember { mutableStateOf(LocalDate.now()) }
        var showDatePicker by remember { mutableStateOf(false) }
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
        Spacer(Modifier.height(16.dp))
        Button(
            onClick = {
                if (billWithPropertyAndSupplier != null && selectedTenant != null && amountToInvoice > 0.0) {
                    viewModel.addInvoice(
                        selectedTenant!!.tenantId,
                        billWithPropertyAndSupplier!!.bill.billId,
                        amountToInvoice,
                        false,
                        dueDate,
                        null
                    )
                    navController.popBackStack()
                }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = billWithPropertyAndSupplier != null && selectedTenant != null && amountToInvoice > 0.0
        ) {
            Text("Create Invoice")
        }
    }
}