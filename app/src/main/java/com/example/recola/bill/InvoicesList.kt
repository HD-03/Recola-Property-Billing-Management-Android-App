package com.example.recola.bill

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.filled.DateRange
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
import com.example.recola.bill.data.relations.InvoiceWithTenantAndBillAndProperty
import com.example.recola.tenant.data.TenantEntity
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun InvoicesList(viewModel: BillViewModel, navController: NavController) {
    val invoices by viewModel.invoicesWithTenantAndBillAndProperty.collectAsState(initial = emptyList())
    TenantsDropdown(viewModel)
    LazyColumn(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        contentPadding = PaddingValues(vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Outstanding invoices", style = MaterialTheme.typography.titleMedium)
        }
        invoices.filter { !it.invoice.isPaid }.forEach { invoice ->
            if (viewModel.selectedTenant.value == null || invoice.tenant.tenantId == viewModel.selectedTenant.value?.tenant?.tenantId) {
                item {
                    InvoiceCard(viewModel, invoice, navController)
                }
            }
        }
        item {
            Text("Paid invoices", style = MaterialTheme.typography.titleMedium)
        }
        invoices.filter { it.invoice.isPaid }.forEach { invoice ->
            if (viewModel.selectedTenant.value == null || invoice.tenant.tenantId == viewModel.selectedTenant.value?.tenant?.tenantId) {
                item {
                    InvoiceCard(viewModel, invoice, navController)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TenantsDropdown(viewModel: BillViewModel) {
    val tenants by viewModel.tenants.collectAsState(initial = emptyList())
    var tenantFilterExpanded by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(
        expanded = tenantFilterExpanded,
        onExpandedChange = { tenantFilterExpanded = !tenantFilterExpanded },
        modifier = Modifier.fillMaxWidth().padding(16.dp)
    ) {
        OutlinedTextField(
            value = viewModel.selectedTenant.value?.let { "${it.tenant.forename}, ${it.tenant.surname}, ${it.property?.addressLine1}" }
                ?: "All Tenants",
            onValueChange = {},
            readOnly = true,
            label = { Text("Filter by Tenant") },
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(),
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = tenantFilterExpanded) },
        )

        ExposedDropdownMenu(
            expanded = tenantFilterExpanded,
            onDismissRequest = { tenantFilterExpanded = false }
        ) {
            DropdownMenuItem(
                text = { Text("All") },
                onClick = {
                    viewModel.selectedTenant.value = null
                    tenantFilterExpanded = false
                }
            )

            tenants.forEach { t ->
                DropdownMenuItem(
                    text = { Text("${t.tenant.forename}, ${t.tenant.surname}, ${t.property?.addressLine1}") },
                    onClick = {
                        viewModel.selectedTenant.value = t
                        tenantFilterExpanded = false
                    }
                )
            }
        }
    }
}


@Composable
private fun InvoiceCard(viewModel: BillViewModel, invoice: InvoiceWithTenantAndBillAndProperty, navController: NavController) {
    var isExpanded by remember { mutableStateOf(false) }
    val dateFormatter = DateTimeFormatter.ofPattern("dd, MMM, yyyy")
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
        ),
        onClick = { isExpanded = !isExpanded },
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = "Tenant: ${invoice.tenant.forename} ${invoice.tenant.surname}")
            Text(text = "Bill: ${invoice.billWithProperty.bill.utility} for ${invoice.billWithProperty.property.property.addressLine1}, ${invoice.billWithProperty.property.property.postcode}, ${invoice.billWithProperty.bill.dueDate.format(dateFormatter)}")
            Text(text = "Amount: £${invoice.invoice.amount}")
            Row() {
                Text(text = "Due Date: ${invoice.invoice.dueDate.format(dateFormatter)}")
                Spacer(Modifier.width(16.dp))
                if (invoice.invoice.dueDate.isBefore(java.time.LocalDate.now()) && !invoice.invoice.isPaid) {
                    Text(text = "Overdue", color = MaterialTheme.colorScheme.error)
                }
            }
            if (invoice.invoice.isPaid) {
                Text(text = "Paid", color = MaterialTheme.colorScheme.primary)
            } else {
                Text(text = "Unpaid", color = MaterialTheme.colorScheme.error)
            }
            if (isExpanded) {
                Spacer(Modifier.height(8.dp))
                var amountInput by remember { mutableDoubleStateOf(invoice.invoice.amount) }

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
                val dateFormatter = DateTimeFormatter.ofPattern("dd, MMM, yyyy")
                var editedDueDate by remember { mutableStateOf(invoice.invoice.dueDate) }
                var showDueDatePicker by remember { mutableStateOf(false) }
                OutlinedTextField(
                    value = editedDueDate.format(dateFormatter) ?: "",
                    onValueChange = {},
                    label = { Text("Due Date") },
                    modifier = Modifier.fillMaxWidth(),
                    readOnly = true,
                    trailingIcon = {
                        androidx.compose.material3.IconButton(onClick = { showDueDatePicker = true }) {
                            androidx.compose.material3.Icon(
                                imageVector = androidx.compose.material.icons.Icons.Filled.DateRange,
                                contentDescription = "Pick date"
                            )
                        }
                    }
                )
                if (showDueDatePicker) {
                    val context = LocalContext.current
                    val calendar = java.util.Calendar.getInstance()
                    android.app.DatePickerDialog(
                        context,
                        { _, year, month, dayOfMonth ->
                            // month returned by DatePickerDialog is 0-based, LocalDate month is 1-based
                            editedDueDate = LocalDate.of(year, month + 1, dayOfMonth)
                            showDueDatePicker = false
                        },
                        calendar.get(java.util.Calendar.YEAR),
                        calendar.get(java.util.Calendar.MONTH),
                        calendar.get(java.util.Calendar.DAY_OF_MONTH)
                    ).apply { setOnCancelListener { showDueDatePicker = false } }.show()
                }
                Spacer(Modifier.height(8.dp))
                var editedNotes by remember { mutableStateOf(invoice.invoice.notes ?: "") }
                OutlinedTextField(
                    value = editedNotes,
                    onValueChange = { editedNotes = it },
                    label = { Text("Notes") },
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    Button(
                        onClick = {
                            viewModel.updateInvoice(
                                invoice.invoice.copy(isPaid = !invoice.invoice.isPaid)
                            )
                            isExpanded = false
                        },
                        modifier = Modifier.padding(end = 8.dp)
                    ) {
                        if (invoice.invoice.isPaid) {
                            Text("Mark as Unpaid")
                        } else {
                            Text("Mark as Paid")
                        }
                    }
                    Button(
                        onClick = {
                            viewModel.updateInvoice(
                                invoice.invoice.copy(amount = amountInput, notes = editedNotes, dueDate = editedDueDate)
                            )
                            isExpanded = false
                        }
                    ) {
                        Text("Save")
                    }
                }
            }
        }
    }
}
